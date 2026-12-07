package pluginsfix.icetpslist.domain;

import java.util.Set;
import java.util.concurrent.atomic.AtomicLong;

public final class AlertTracker {

    private static final long NEVER_ALERTED = -1L;

    private final AtomicLong lastAlertMillis = new AtomicLong(NEVER_ALERTED);
    private volatile long cooldownMillis;

    public AlertTracker(long cooldownMillis) {
        if (cooldownMillis < 0L) {
            throw new IllegalArgumentException("Cooldown must be non-negative: " + cooldownMillis);
        }
        this.cooldownMillis = cooldownMillis;
    }

    public void updateCooldownMillis(long cooldownMillis) {
        if (cooldownMillis < 0L) {
            throw new IllegalArgumentException("Cooldown must be non-negative: " + cooldownMillis);
        }
        this.cooldownMillis = cooldownMillis;
    }

    public boolean shouldAlert(String statusKey, Set<String> alertStatuses, long nowMillis) {
        if (statusKey == null || alertStatuses == null || !alertStatuses.contains(statusKey)) {
            return false;
        }
        long currentCooldown = this.cooldownMillis;
        while (true) {
            long previous = lastAlertMillis.get();
            if (previous != NEVER_ALERTED && nowMillis - previous < currentCooldown) {
                return false;
            }
            if (lastAlertMillis.compareAndSet(previous, nowMillis)) {
                return true;
            }
        }
    }
}
