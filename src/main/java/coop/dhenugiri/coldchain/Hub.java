
package coop.dhenugiri.coldchain;

import coop.dhenugiri.coldchain.alerts.Alert;
import coop.dhenugiri.coldchain.alerts.AlertEngine;

import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;

public final class Hub {

    private final Path dayFolder;

    private final ConcurrentHashMap<String, CoolerStats> stats =
            new ConcurrentHashMap<>();

    private final ConcurrentHashMap<String, ConcurrentHashMap.KeySetView<java.time.Instant, Boolean>> seen =
            new ConcurrentHashMap<>();

    private final ConcurrentLinkedQueue<Reading> readings =
            new ConcurrentLinkedQueue<>();

    private final ConcurrentLinkedQueue<String> rejectedLines =
            new ConcurrentLinkedQueue<>();

    private final AtomicInteger files = new AtomicInteger();
    private final AtomicInteger lines = new AtomicInteger();
    private final AtomicInteger rejected = new AtomicInteger();
    private final AtomicInteger duplicates = new AtomicInteger();

    private volatile ProgressReporter progress;

    public Hub(Path dayFolder) {
        this.dayFolder = dayFolder;
    }

    public RunResult replay(int threads) throws IOException, InterruptedException {

        if (threads < 1) {
            throw new IllegalArgumentException("threads must be at least 1");
        }

        progress = new ProgressReporter(this);
        Thread reporter = new Thread(progress, "progress-reporter");
        reporter.setDaemon(true);
        reporter.start();

        ExecutorService pool = Executors.newFixedThreadPool(threads);
        List<Future<?>> futures = new ArrayList<>();

        try {
            try (DirectoryStream<Path> gatewayFiles =
                         Files.newDirectoryStream(dayFolder, "gw-*.csv")) {

                for (Path file : gatewayFiles) {
                    files.incrementAndGet();
                    futures.add(pool.submit(new GatewayFileTask(file, this)));
                }
            }

            pool.shutdown();

            for (Future<?> future : futures) {
                try {
                    future.get();
                } catch (java.util.concurrent.ExecutionException e) {
                    throw new IOException("Gateway task failed", e.getCause());
                }
            }

        } finally {
            pool.shutdownNow();
            progress.stop();
            reporter.join();
        }

        List<Reading> orderedReadings = new ArrayList<>(readings);

        orderedReadings.sort(
                Comparator.comparing(Reading::coolerId)
                        .thenComparing(Reading::at)
        );

        List<Alert> alerts =
                new AlertEngine().evaluate(orderedReadings);

        List<CoolerStats> coolerStats =
                new ArrayList<>(stats.values());

        coolerStats.sort(
                Comparator.comparing(CoolerStats::coolerId)
        );

        RunSummary summary = RunSummary.of(
                files.get(),
                lines.get(),
                orderedReadings.size(),
                duplicates.get(),
                rejected.get(),
                stats.size(),
                alerts
        );

        return new RunResult(
                summary,
                List.copyOf(alerts),
                List.copyOf(rejectedLines),
                List.copyOf(coolerStats)
        );
    }

    void countLine() {
        lines.incrementAndGet();
    }

    void accept(Reading reading) {

        CoolerStats coolerStats = stats.computeIfAbsent(
                reading.coolerId(),
                CoolerStats::new
        );

        coolerStats.record(reading);

        ConcurrentHashMap.KeySetView<java.time.Instant, Boolean> moments =
                seen.computeIfAbsent(
                        reading.coolerId(),
                        id -> ConcurrentHashMap.newKeySet()
                );

        if (moments.add(reading.at())) {
            readings.add(reading);
        } else {
            duplicates.incrementAndGet();
        }
    }

    void reject(String line, String reason) {
        rejected.incrementAndGet();
        rejectedLines.add(reason + " | " + line);

        ProgressReporter current = progress;
        if (current != null) {
            current.noteRejected(reason);
        }
    }

    int coolerCount() {
        return stats.size();
    }

    int linesSoFar() {
        return lines.get();
    }

    public String progressStatus() {
        ProgressReporter current = progress;
        return current == null ? "not started" : current.status();
    }
}
