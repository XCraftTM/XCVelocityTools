package dev.xcrafttm.xcvelocitytools.util;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.UUID;
import org.junit.jupiter.api.Test;

class CooldownTrackerTest {

    @Test
    void enforcesCooldownPerPlayer() throws InterruptedException {
        CooldownTracker tracker = new CooldownTracker(80L);
        UUID playerA = UUID.randomUUID();
        UUID playerB = UUID.randomUUID();

        assertTrue(tracker.tryAcquire(playerA));
        assertFalse(tracker.tryAcquire(playerA));
        assertTrue(tracker.tryAcquire(playerB));

        Thread.sleep(100L);
        assertTrue(tracker.tryAcquire(playerA));
    }

    @Test
    void zeroCooldownAlwaysAllows() {
        CooldownTracker tracker = new CooldownTracker(0L);
        UUID player = UUID.randomUUID();
        assertTrue(tracker.tryAcquire(player));
        assertTrue(tracker.tryAcquire(player));
    }
}
