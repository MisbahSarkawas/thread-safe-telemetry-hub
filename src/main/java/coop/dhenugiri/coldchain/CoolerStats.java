
package coop.dhenugiri.coldchain;

import java.time.Instant;

/**
 * Running statistics for one cooler.
 * Thread-safe updates from multiple gateway threads.
 */
public final class CoolerStats {

    private final String coolerId;

    private int linesAccepted;

    private int maxTempTenths = Integer.MIN_VALUE;

    private Instant lastSeen;

    public CoolerStats(String coolerId) {
        this.coolerId = coolerId;
    }

    /**
     * Called for every valid parsed line, including duplicates.
     */
    public synchronized void record(Reading r) {
        linesAccepted++;

        if (r.tempTenths() > maxTempTenths) {
            maxTempTenths = r.tempTenths();
        }

        if (lastSeen == null || r.at().isAfter(lastSeen)) {
            lastSeen = r.at();
        }
    }

    public String coolerId() {
        return coolerId;
    }

    public synchronized int linesAccepted() {
        return linesAccepted;
    }

    public synchronized int maxTempTenths() {
        return maxTempTenths;
    }

    public synchronized Instant lastSeen() {
        return lastSeen;
    }
}
