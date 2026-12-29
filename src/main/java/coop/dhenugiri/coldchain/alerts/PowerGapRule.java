
package coop.dhenugiri.coldchain.alerts;

import coop.dhenugiri.coldchain.Reading;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public final class PowerGapRule implements AlertRule {

    @Override
    public List<Alert> evaluate(String coolerId, List<Reading> timeOrdered) {

        List<Alert> alerts = new ArrayList<>();

        Reading gapStart = null;

        for (int i = 0; i < timeOrdered.size(); i++) {

            Reading current = timeOrdered.get(i);

            if (current.power() == coop.dhenugiri.coldchain.Power.NONE) {

                if (gapStart == null) {
                    gapStart = current;
                }

            } else {

                if (gapStart != null) {

                    long minutes = Duration.between(
                            gapStart.at(), current.at()
                    ).toMinutes();

                    if (minutes >= 20) {
                        String detail = "restored=" + current.power().name();

                        alerts.add(new Alert(
                                AlertType.POWER_GAP,
                                coolerId,
                                gapStart.at(),
                                current.at(),
                                detail
                        ));
                    }

                    gapStart = null;
                }
            }
        }

        // Handle a power gap continuing until the last reading.
        if (gapStart != null && !timeOrdered.isEmpty()) {

            Reading last = timeOrdered.get(timeOrdered.size() - 1);

            long minutes = Duration.between(
                    gapStart.at(), last.at()
            ).toMinutes();

            if (minutes >= 20) {
                alerts.add(new Alert(
                        AlertType.POWER_GAP,
                        coolerId,
                        gapStart.at(),
                        last.at(),
                        "restored=NOT_RESTORED"
                ));
            }
        }

        return alerts;
    }
}
