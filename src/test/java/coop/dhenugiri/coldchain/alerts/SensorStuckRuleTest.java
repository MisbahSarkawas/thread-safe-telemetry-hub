
package coop.dhenugiri.coldchain.alerts;

import static coop.dhenugiri.coldchain.TestReadings.at;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import coop.dhenugiri.coldchain.Reading;

class SensorStuckRuleTest {

    private final SensorStuckRule rule = new SensorStuckRule();

    private List<Reading> sameTemperature(int count) {
        List<Reading> readings = new ArrayList<>();

        for (int i = 0; i < count; i++) {
            readings.add(at("10:00", 36, 800).at().plusSeconds(i * 60) == null
                    ? null
                    : new Reading(
                            "BMC-99",
                            at("10:00", 36, 800).at().plusSeconds(i * 60),
                            36,
                            800,
                            true,
                            coop.dhenugiri.coldchain.Power.GRID
                    ));
        }

        return readings;
    }

    @Test
    void nineteenIdenticalReadingsDoNotRaiseAlert() {
        List<Alert> alerts = rule.evaluate("BMC-99", sameTemperature(19));

        assertEquals(0, alerts.size());
    }

    @Test
    void twentyIdenticalReadingsRaiseAlert() {
        List<Alert> alerts = rule.evaluate("BMC-99", sameTemperature(20));

        assertEquals(1, alerts.size());
        assertEquals("value=3.6C readings=20", alerts.get(0).detail());
    }

    @Test
    void differentTemperatureInMiddleSplitsTheRun() {
        List<Reading> readings = new ArrayList<>(sameTemperature(10));

        Reading base = at("10:00", 40, 800);
        readings.add(new Reading(
                "BMC-99", base.at().plusSeconds(600),
                40, 800, true, coop.dhenugiri.coldchain.Power.GRID
        ));

        for (int i = 11; i < 21; i++) {
            Reading first = at("10:00", 36, 800);
            readings.add(new Reading(
                    "BMC-99",
                    first.at().plusSeconds(i * 60),
                    36, 800, true, coop.dhenugiri.coldchain.Power.GRID
            ));
        }

        List<Alert> alerts = rule.evaluate("BMC-99", readings);

        assertEquals(0, alerts.size());
    }

    @Test
    void detailContainsCorrectTemperatureAndReadingCount() {
        List<Alert> alerts = rule.evaluate("BMC-99", sameTemperature(41));

        assertEquals(1, alerts.size());
        assertEquals("value=3.6C readings=41", alerts.get(0).detail());
    }
}
