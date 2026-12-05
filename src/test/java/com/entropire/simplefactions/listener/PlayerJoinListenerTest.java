package com.entropire.simplefactions.listener;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.nio.file.Path;
import java.util.UUID;

import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.entropire.simplefactions.testsupport.PluginLog;
import com.entropire.simplefactions.testsupport.TestDatabase;

class PlayerJoinListenerTest {

    @TempDir
    Path tempDir;

    private final Player alice = mock(Player.class);
    private PlayerJoinListener listener;
    private PluginLog log;

    @BeforeEach
    void setUp() throws Exception {
        when(alice.getUniqueId()).thenReturn(UUID.randomUUID());
        when(alice.getName()).thenReturn("Alice");
        TestDatabase test = TestDatabase.create(tempDir);
        listener = new PlayerJoinListener(test.playerService, test.displayNameService);
        log = PluginLog.capture();
        test.corruptFile();
    }

    @Test
    void aDatabaseErrorOnJoinIsLoggedNotThrown() {
        assertDoesNotThrow(() -> listener.onPlayerJoin(new PlayerJoinEvent(alice, "")));
        assertTrue(log.hasSevere());
    }

    @Test
    void aDatabaseErrorOnQuitIsLoggedNotThrown() {
        assertDoesNotThrow(() -> listener.onPlayerLeave(new PlayerQuitEvent(alice, "")));
        assertTrue(log.hasSevere());
    }
}
