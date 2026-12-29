
package coop.dhenugiri.coldchain.alerts;

import static coop.dhenugiri.coldchain.TestReadings.at;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.Test;

import coop.dhenugiri.coldchain.Power;
import coop.dhenugiri.coldchain.Reading;

class PowerGapRuleTest {

    private final PowerGapRule rule = new PowerGapRule();

    private Reading reading(String time, Power power) {
        Reading base = at(time, 36, 800);

        return new Reading(
                base.coolerId(),
                base.at(),
                base.tempTenths(),
                base.volumeLitres(),
                base.compressorOn(),
                power
        );
    }

    @Test
    void exactlyTwentyMinutesBeforeGridReturnsIsAnAlert() {

        List<Alert> alerts = rule.evaluate("BMC-99", List.of(
                reading("10:00", Power.NONE),
                reading("10:20", Power.GRID)
        ));

        assertEquals(1, alerts.size());
        assertEquals("restored=GRID", alerts.get(0).detail());
        assertEquals(20, alerts.get(0).minutes());
    }

    @Test
    void eighteenMinutesBeforeGridReturnsIsNotAnAlert() {

        List<Alert> alerts = rule.evaluate("BMC-99", List.of(
                reading("10:00", Power.NONE),
                reading("10:18", Power.GRID)
        ));

        assertEquals(0, alerts.size());
    }

    @Test
    void generatorRestorationShowsDG() {

        List<Alert> alerts = rule.evaluate("BMC-99", List.of(
                reading("10:00", Power.NONE),
                reading("10:25", Power.DG)
        ));

        assertEquals(1, alerts.size());
        assertEquals("restored=DG", alerts.get(0).detail());
        assertEquals(25, alerts.get(0).minutes());
    }

    @Test
    void powerNotRestoredUntilLastReading() {

        List<Alert> alerts = rule.evaluate("BMC-99", List.of(
                reading("10:00", Power.GRID),
                reading("10:05", Power.NONE),
                reading("10:30", Power.NONE)
        ));

        assertEquals(1, alerts.size());
        assertEquals("restored=NOT_RESTORED", alerts.get(0).detail());
        assertEquals(25, alerts.get(0).minutes());
    }
}
