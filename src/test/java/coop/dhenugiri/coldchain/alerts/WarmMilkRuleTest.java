
package coop.dhenugiri.coldchain.alerts;

import static coop.dhenugiri.coldchain.TestReadings.at;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import coop.dhenugiri.coldchain.Power;
import coop.dhenugiri.coldchain.Reading;

class WarmMilkRuleTest {

    private final WarmMilkRule rule = new WarmMilkRule();

    private Reading reading(int minutes, int tempTenths, int volume) {
        Reading base = at("10:00", tempTenths, volume);

        return new Reading(
                "BMC-99",
                base.at().plusSeconds(minutes * 60L),
                tempTenths,
                volume,
                true,
                Power.GRID
        );
    }

    @Test
    void warmRunOfExactlyThirtyMinutesRaisesAlert() {
        List<Alert> alerts = rule.evaluate("BMC-99", List.of(
                reading(0, 50, 250),
                reading(30, 62, 250)
        ));

        assertEquals(1, alerts.size());
        assertEquals("max=6.2C", alerts.get(0).detail());
        assertEquals(30, alerts.get(0).minutes());
    }

    @Test
    void warmRunOfTwentyEightMinutesDoesNotRaiseAlert() {
        List<Alert> alerts = rule.evaluate("BMC-99", List.of(
                reading(0, 50, 250),
                reading(28, 55, 250)
        ));

        assertEquals(0, alerts.size());
    }

    @Test
    void pourGracePeriodEndsAtExactlyOneHundredFiftyMinutes() {

        List<Alert> alerts = rule.evaluate("BMC-99", List.of(
                reading(0, 30, 250),
                reading(10, 50, 260),   // Pour: increase of 10 litres
                reading(159, 55, 260),  // Inside grace period
                reading(160, 55, 260),  // Grace period has ended
                reading(190, 62, 260)
        ));

        assertEquals(1, alerts.size());
        assertEquals(30, alerts.get(0).minutes());
        assertEquals("max=6.2C", alerts.get(0).detail());
    }

    @Test
    void nineLitreIncreaseIsNotAPourButTenLitreIncreaseIs() {

        List<Alert> nineLitreIncrease = rule.evaluate("BMC-99", List.of(
                reading(0, 30, 250),
                reading(10, 50, 259),
                reading(40, 55, 259)
        ));

        List<Alert> tenLitreIncrease = rule.evaluate("BMC-99", List.of(
                reading(0, 30, 250),
                reading(10, 50, 260),
                reading(40, 55, 260),
                reading(70, 55, 260)
        ));

        assertEquals(1, nineLitreIncrease.size());
        assertEquals(0, tenLitreIncrease.size());
    }

    @Test
    void exactlyFourDegreesAndTwoHundredLitresAreNotWarm() {

        List<Alert> alerts = rule.evaluate("BMC-99", List.of(
                reading(0, 40, 250),  // Exactly 4.0 C
                reading(30, 50, 250),
                reading(60, 55, 200)  // Exactly 200 litres
        ));

        assertEquals(0, alerts.size());
    }
}
