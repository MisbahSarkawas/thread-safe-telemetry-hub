
package coop.dhenugiri.coldchain.alerts;

import coop.dhenugiri.coldchain.Reading;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class SensorStuckRule implements AlertRule {

    private static final int MIN_READINGS = 20;

    @Override
    public List<Alert> evaluate(String coolerId, List<Reading> timeOrdered) {

        List<Alert> alerts = new ArrayList<>();

        if (timeOrdered == null || timeOrdered.isEmpty()) {
            return alerts;
        }

        int runStart = 0;

        for (int i = 1; i <= timeOrdered.size(); i++) {

            boolean temperatureChanged =
                    i == timeOrdered.size()
                    || timeOrdered.get(i).tempTenths()
                    != timeOrdered.get(runStart).tempTenths();

            if (temperatureChanged) {

                int runLength = i - runStart;

                if (runLength >= MIN_READINGS) {

                    Reading first = timeOrdered.get(runStart);
                    Reading last = timeOrdered.get(i - 1);

                    String detail = String.format(
                            Locale.ROOT,
                            "value=%.1fC readings=%d",
                            first.tempTenths() / 10.0,
                            runLength
                    );

                    alerts.add(new Alert(
                            AlertType.SENSOR_STUCK,
                            coolerId,
                            first.at(),
                            last.at(),
                            detail
                    ));
                }

                runStart = i;
            }
        }

        return alerts;
    }
}
