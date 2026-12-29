
package coop.dhenugiri.coldchain;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class SingleThreadCounter {

    public static void main(String[] args) {

        String folderPath = "data/2026-11-21";

        int totalReadings = 0;

      
        for (int i = 1; i <= 6; i++) {

            String fileName = folderPath + "/gw-" + i + ".csv";

            try (BufferedReader reader = Files.newBufferedReader(Path.of(fileName))) {

                String line;

               
                while ((line = reader.readLine()) != null) {

                  
                    if (line.isBlank() || line.startsWith("cooler_id")) {
                        continue;
                    }

                    totalReadings++;
                }

                System.out.println("Completed: gw-" + i + ".csv");

            } catch (IOException e) {
                System.out.println("Error reading " + fileName);
                e.printStackTrace();
                return;
            }
        }

        System.out.println("----------------------------");
        System.out.println("Total readings: " + totalReadings);
        System.out.println("Execution: Single Thread");
    }
}
