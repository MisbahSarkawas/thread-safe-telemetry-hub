
package coop.dhenugiri.coldchain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.format.DateTimeParseException;

public final class ReadingParser {

    private ReadingParser() {
    }

    public static Reading parse(String line) throws BadLineException {
        try {
            if (line == null || line.isBlank()) {
                throw new BadLineException("empty line");
            }

            String[] p = line.split(",", -1);

            if (p.length != 7) {
                throw new BadLineException("expected 7 columns");
            }

            String coolerId = p[0].trim();

            if (!coolerId.matches("BMC-\\d{2}")) {
                throw new BadLineException("invalid cooler ID");
            }

            Instant when = parseTimestamp(p[1].trim());

            String tempText = p[2].trim();

            if (!tempText.matches("-?\\d+(\\.\\d)?")) {
                throw new BadLineException("invalid temperature format");
            }

            BigDecimal temperature = new BigDecimal(tempText);
            String unit = p[3].trim();

            if (unit.equals("F")) {
                temperature = temperature.subtract(BigDecimal.valueOf(32))
                        .multiply(BigDecimal.valueOf(5))
                        .divide(BigDecimal.valueOf(9), 10, RoundingMode.HALF_UP);
            } else if (!unit.equals("C")) {
                throw new BadLineException("unsupported unit");
            }

            temperature = temperature.setScale(1, RoundingMode.HALF_UP);

            if (temperature.compareTo(BigDecimal.valueOf(-5)) < 0
                    || temperature.compareTo(BigDecimal.valueOf(60)) > 0) {
                throw new BadLineException("temperature outside allowed range");
            }

            int tempTenths = temperature
                    .movePointRight(1)
                    .intValueExact();

            String volumeText = p[4].trim();

            if (!volumeText.matches("\\d+")) {
                throw new BadLineException("invalid volume format");
            }

            int volume = Integer.parseInt(volumeText);

            if (volume > 5000) {
                throw new BadLineException("volume outside allowed range");
            }

            String compressor = p[5].trim();

            if (!compressor.equals("ON") && !compressor.equals("OFF")) {
                throw new BadLineException("invalid compressor");
            }

            String powerText = p[6].trim();

            if (!powerText.equals("GRID")
                    && !powerText.equals("DG")
                    && !powerText.equals("NONE")) {
                throw new BadLineException("invalid power");
            }

            Power power = Power.valueOf(powerText);

            return new Reading(
                    coolerId,
                    when,
                    tempTenths,
                    volume,
                    compressor.equals("ON"),
                    power
            );

        } catch (BadLineException e) {
            throw e;
        } catch (IllegalArgumentException e) {
            throw new BadLineException("invalid telemetry value");
        }
    }

    private static Instant parseTimestamp(String value)
            throws BadLineException {

        try {
            if (value.matches("\\d+")) {
                return Instant.ofEpochSecond(Long.parseLong(value));
            }

            return OffsetDateTime.parse(value).toInstant();

        } catch (DateTimeParseException | NumberFormatException e) {
            throw new BadLineException("invalid timestamp: " + value);
        }
    }
}
