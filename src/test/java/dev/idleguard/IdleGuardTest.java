package dev.idleguard;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Disabled("MockBukkit 'No jar file selected' on Gradle 9 + JDK 25; see progress.md. Real-server load tests cover this instead.")
class IdleGuardTest {

    private ServerMock server;
    private IdleGuard plugin;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(IdleGuard.class);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void pluginLoadsAndEnables() {
        assertNotNull(plugin);
        assertEquals("IdleGuard", plugin.getName());
        assertTrue(plugin.isEnabled());
    }
}