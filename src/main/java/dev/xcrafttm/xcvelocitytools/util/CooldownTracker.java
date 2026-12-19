package dev.xcrafttm.xcvelocitytools.util;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

public final class CooldownTracker {

    private static final int PRUNE_THRESHOLD = 1024;

    private final long cooldownNanos;
    private final ConcurrentHashMap<UUID, Long> timestamps = new ConcurrentHashMap<>();

    public CooldownTracker(long cooldownMillis) {
        this.cooldownNanos = cooldownMillis <= 0 ? 0L : TimeUnit.MILLISECONDS.toNanos(cooldownMillis);
    }

    public boolean tryAcquire(UUID playerId) {
        if (this.cooldownNanos <= 0L) {
            return true;
        }

        long now = System.nanoTime();
        AtomicBoolean acquired = new AtomicBoolean(false);
        this.timestamps.compute(playerId, (id, previous) -> {
            if (previous == null || (now - previous) >= this.cooldownNanos) {
                acquired.set(true);
                return now;
            }
            return previous;
        });

        if (this.timestamps.size() > PRUNE_THRESHOLD) {
            this.timestamps.entrySet().removeIf(entry -> (now - entry.getValue()) >= this.cooldownNanos);
        }

        return acquired.get();
    }

    public void clear() {
        this.timestamps.clear();
    }
}
