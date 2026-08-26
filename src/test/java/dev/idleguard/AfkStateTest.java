package dev.idleguard;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AfkStateTest {

    @Test
    void unknownPlayersReportMinusOne() {
        AfkState state = new AfkState();
        assertEquals(-1, state.afkMillis(UUID.randomUUID()));
    }

    @Test
    void markingRecordsActivityAndTimeGrows() throws Exception {
        AfkState state = new AfkState();
        UUID id = UUID.randomUUID();
        state.mark(id);
        Thread.sleep(30);
        long first = state.afkMillis(id);
        assertTrue(first >= 0);
        Thread.sleep(60);
        long second = state.afkMillis(id);
        assertTrue(second > first, "afk time should grow between reads");
        assertEquals(1, state.size());
    }

    @Test
    void removeClearsEntry() {
        AfkState state = new AfkState();
        UUID id = UUID.randomUUID();
        state.mark(id);
        assertNotEquals(-1, state.afkMillis(id));
        state.remove(id);
        assertEquals(-1, state.afkMillis(id));
        assertEquals(0, state.size());
    }
}