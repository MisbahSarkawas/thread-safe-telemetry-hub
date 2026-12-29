
package coop.dhenugiri.coldchain.alerts;

import coop.dhenugiri.coldchain.Reading;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public final class WarmMilkRule implements AlertRule {

    private static final int WARM_TEMP = 40;
    private static final int MIN_VOLUME = 200;
    private static final int POUR_INCREASE = 10;

    @Override
    public List<Alert> evaluate(String coolerId, List<Reading> timeOrdered) {

        List<Alert> alerts = new ArrayList<>();

        if (timeOrdered == null || timeOrdered.size() < 2) {
            return alerts;
        }

        Reading previous = null;
        Reading warmStart = null;
        Reading warmEnd = null;

        int maxTemp = Integer.MIN_VALUE;
        java.time.Instant lastPour = null;

        for (Reading current : timeOrdered) {

            // Detect a pour: volume increased by at least 10 litres.
            if (previous != null &&
                    current.volumeLitres() - previous.volumeLitres() >= POUR_INCREASE) {
                lastPour = current.at();
            }

            // Check the 150-minute grace period.
            boolean inGrace = lastPour != null
                    && !current.at().isBefore(lastPour)
                    && current.at().isBefore(lastPour.plus(Duration.ofMinutes(150)));

            // Check whether this reading is warm.
            boolean isWarm = current.tempTenths() > WARM_TEMP
                    && current.volumeLitres() > MIN_VOLUME
                    && !inGrace;

            if (isWarm) {

                if (warmStart == null) {
                    warmStart = current;
                    maxTemp = current.tempTenths();
                }

                warmEnd = current;
                maxTemp = Math.max(maxTemp, current.tempTenths());

            } else {

                // Finish the previous warm run.
                if (warmStart != null) {
                    addAlertIfLongEnough(
                            alerts, coolerId, warmStart, warmEnd, maxTemp);
                }

                warmStart = null;
                warmEnd = null;
                maxTemp = Integer.MIN_VALUE;
            }

            previous = current;
        }

        // Finish a warm run that continues to the final reading.
        if (warmStart != null) {
            addAlertIfLongEnough(
                    alerts, coolerId, warmStart, warmEnd, maxTemp);
        }

        return alerts;
    }

    private void addAlertIfLongEnough(
            List<Alert> alerts,
            String coolerId,
            Reading start,
            Reading end,
            int maxTemp) {

        long duration = Duration.between(start.at(), end.at()).toMinutes();

        if (duration >= 30) {
            String detail = String.format(
                    java.util.Locale.ROOT,
                    "max=%.1fC",
                    maxTemp / 10.0
            );

            alerts.add(new Alert(
                    AlertType.WARM_MILK,
                    coolerId,
                    start.at(),
                    end.at(),
                    detail
            ));
        }
    }
}
