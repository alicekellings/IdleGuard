package dev.idleguard;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MacroDetectorTest {

    private final MacroDetector detector = new MacroDetector(new MacroDetector.Settings(3, 50_000));

    @Test
    void distinctMessagesNeverFlag() {
        UUID id = UUID.randomUUID();
        long t = 1000;
        assertFalse(detector.record(id, "chat:hi", t += 1000));
        assertFalse(detector.record(id, "chat:hello", t += 1000));
        assertFalse(detector.record(id, "chat:anyone here", t += 1000));
        assertFalse(detector.record(id, "chat:gg", t += 1000));
    }

    @Test
    void repeatedIdenticalMessageFlagsAtThreshold() {
        UUID id = UUID.randomUUID();
        long t = 1000;
        assertFalse(detector.record(id, "chat:hello there", t += 1000));
        assertFalse(detector.record(id, "chat:hello there", t += 1000));
        assertTrue(detector.record(id, "chat:hello there", t += 1000));
    }

    @Test
    void oldRepeatsExpireOutsideWindow() {
        UUID id = UUID.randomUUID();
        long t = 0;
        detector.record(id, "chat:same", t + 1000);
        detector.record(id, "chat:same", t + 10_000);
        // 100s later: previous two are outside the 50s window
        assertFalse(detector.record(id, "chat:same", t + 110_000));
        assertFalse(detector.record(id, "chat:same", t + 115_000));
        assertTrue(detector.record(id, "chat:same", t + 120_000)); // 3 inside last 50s
    }

    @Test
    void playersAreTrackedIndependently() {
        UUID a = UUID.randomUUID();
        UUID b = UUID.randomUUID();
        long t = 1000;
        assertFalse(detector.record(a, "chat:x", t));
        assertFalse(detector.record(b, "chat:x", t + 1000));
        assertFalse(detector.record(a, "chat:x", t + 2000));
        assertTrue(detector.record(a, "chat:x", t + 3000));
        // player b only recorded once; still safe
        assertFalse(detector.record(b, "chat:y", t + 4000));
    }
}