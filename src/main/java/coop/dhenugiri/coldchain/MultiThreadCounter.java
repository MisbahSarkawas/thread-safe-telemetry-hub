
package coop.dhenugiri.coldchain;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class MultiThreadCounter {

    // Shared normal int counter
    static int totalReadings = 0;

    public static void main(String[] args) throws InterruptedException {

        String folderPath = "data/2026-11-21";

        // Create six threads
        ExecutorService executor = Executors.newFixedThreadPool(6);

        // Submit one file to each thread
        for (int i = 1; i <= 6; i++) {

            final int fileNumber = i;

            executor.submit(() -> {

                String fileName = folderPath + "/gw-" + fileNumber + ".csv";

                try (BufferedReader reader =
                        Files.newBufferedReader(Path.of(fileName))) {

                    String line;

                    while ((line = reader.readLine()) != null) {

                        if (line.isBlank() || line.startsWith("cooler_id")) {
                            continue;
                        }

                        // Unsafe shared counter
                        totalReadings++;
                    }

                    System.out.println("Completed: gw-" + fileNumber + ".csv");

                } catch (IOException e) {
                    e.printStackTrace();
                }
            });
        }

        // Wait for all six threads
        executor.shutdown();
        executor.awaitTermination(1, TimeUnit.HOURS);

        System.out.println("----------------------------");
        System.out.println("Total readings: " + totalReadings);
        System.out.println("Execution: Six Threads (normal int)");
    }
}
