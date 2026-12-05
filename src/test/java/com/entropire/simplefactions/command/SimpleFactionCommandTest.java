package com.entropire.simplefactions.command;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.bukkit.command.CommandSender;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class SimpleFactionCommandTest {

    private final SimpleFactionCommand command = new SimpleFactionCommand(null, null, null, null);
    private final CommandSender sender = mock(CommandSender.class);

    @ParameterizedTest
    @ValueSource(strings = {"abc", "0", "-3", "99", "99999999999"})
    void anInvalidHelpPageDoesNotBreakTheHelp(String page) {
        when(sender.hasPermission(anyString())).thenReturn(true);
        String help = command.help(sender, new String[] {page}).build().toPlainText();

        assertTrue(help.contains("/f create"), "help should still list the commands, got: " + help);
    }

    @Test
    void helpDoesNotListCommandsWithoutPermission() {
        when(sender.hasPermission(anyString())).thenReturn(true);
        when(sender.hasPermission("simplefactions.create")).thenReturn(false);

        String help = command.help(sender, new String[0]).build().toPlainText();

        assertFalse(help.contains("/f create"), "help should not list create, got: " + help);
    }
}
