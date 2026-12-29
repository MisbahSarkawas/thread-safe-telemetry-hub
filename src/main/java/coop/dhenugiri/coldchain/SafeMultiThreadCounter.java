
package coop.dhenugiri.coldchain;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public class SafeMultiThreadCounter {

    // Thread-safe total counter
    static AtomicInteger totalReadings = new AtomicInteger(0);

    // Thread-safe counter for each cooler
    static ConcurrentHashMap<String, AtomicInteger> coolerCounts =
            new ConcurrentHashMap<>();

    public static void main(String[] args) throws InterruptedException {

        String folderPath = "data/2026-11-21";

        // Create six worker threads
        ExecutorService executor = Executors.newFixedThreadPool(6);

        // Process six gateway files concurrently
        for (int i = 1; i <= 6; i++) {

            final int fileNumber = i;

            executor.submit(() -> {

                String fileName =
                        folderPath + "/gw-" + fileNumber + ".csv";

                try (BufferedReader reader =
                        Files.newBufferedReader(Path.of(fileName))) {

                    String line;

                    while ((line = reader.readLine()) != null) {

                        // Skip header and empty lines
                        if (line.isBlank()
                                || line.startsWith("cooler_id")) {
                            continue;
                        }

                        // Count every non-empty data line
                        totalReadings.incrementAndGet();

                        // Extract cooler ID
                        String[] columns = line.split(",", -1);

                        if (columns.length == 0) {
                            continue;
                        }

                        String coolerId = columns[0].trim();

                        // Accept only BMC-01 to BMC-24
                        if (!coolerId.matches("BMC-\\d{2}")) {
                            continue;
                        }

                        int coolerNumber =
                                Integer.parseInt(coolerId.substring(4));

                        if (coolerNumber < 1 || coolerNumber > 24) {
                            continue;
                        }

                        // Thread-safe cooler-wise counting
                        coolerCounts.computeIfAbsent(
                                coolerId,
                                key -> new AtomicInteger(0)
                        ).incrementAndGet();

                    }

                    System.out.println(
                            "Completed: gw-" + fileNumber + ".csv");

                } catch (IOException e) {
                    throw new RuntimeException(
                            "Error reading " + fileName, e);
                }
            });
        }

        // Stop accepting new tasks
        executor.shutdown();

        // Wait for all gateway tasks
        boolean completed =
                executor.awaitTermination(1, TimeUnit.HOURS);

        if (!completed) {
            executor.shutdownNow();
            throw new IllegalStateException(
                    "Gateway processing timed out");
        }

        // Display final results
        System.out.println("----------------------------");

        System.out.println(
                "Total readings: " + totalReadings.get());

        System.out.println(
                "Execution: Six Threads (AtomicInteger)");

        System.out.println("\nCooler-wise readings:");

        coolerCounts.entrySet()
                .stream()
                .sorted(Map.Entry.comparingByKey())
                .forEach(entry ->
                        System.out.println(
                                entry.getKey() + " = "
                                + entry.getValue().get()));
    }
}
