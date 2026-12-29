
package coop.dhenugiri.coldchain;

/**
 * Background thread that keeps a one-line progress status
 * while a replay runs.
 */
final class ProgressReporter implements Runnable {

    private final Hub hub;

    private volatile boolean running = true;

    private int rejectedSeen;

    private String lastRejectReason = "";

    private String status = "starting";

    ProgressReporter(Hub hub) {
        this.hub = hub;
    }

    synchronized void noteRejected(String reason) {
        rejectedSeen++;
        lastRejectReason = reason;
    }

    @Override
    public void run() {
        while (running) {

            synchronized (this) {
                status = "lines=" + hub.linesSoFar()
                        + " coolers=" + hub.coolerCount()
                        + " rejected=" + rejectedSeen
                        + " last problem: " + lastRejectReason;
            }

            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }

        synchronized (this) {
            status = "lines=" + hub.linesSoFar()
                    + " coolers=" + hub.coolerCount()
                    + " rejected=" + rejectedSeen
                    + " last problem: " + lastRejectReason;
        }
    }

    void stop() {
        running = false;
    }

    synchronized String status() {
        return status;
    }
}
