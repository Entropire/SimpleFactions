package com.entropire.simplefactions.testsupport;

import static org.mockito.Mockito.mock;

import java.util.List;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;

import com.entropire.simplefactions.command.SimpleFactionCommand;
import com.entropire.simplefactions.faction.Faction;

public final class TestCommands {

    private final TestDatabase test;
    private final SimpleFactionCommand command;
    private final Command bukkitCommand = mock(Command.class);

    public TestCommands(TestDatabase test) {
        this.test = test;
        this.command = new SimpleFactionCommand(test.factionService, test.membershipService, test.displayNameService, test.onlinePlayers::get);
    }

    public TestPlayer online(String name) {
        TestPlayer player = offline(name);
        test.onlinePlayers.put(player.uuid, player.player);
        return player;
    }

    public TestPlayer offline(String name) {
        return new TestPlayer(test.given.player(name), name);
    }

    public Faction faction(String name, TestPlayer owner) {
        return test.given.faction(name, owner.uuid);
    }

    public void member(Faction faction, TestPlayer player) {
        test.given.member(faction, player.uuid);
    }

    public void run(TestPlayer player, String arguments) {
        run(player.player, arguments);
    }

    public void run(CommandSender sender, String arguments) {
        String[] args = arguments.isEmpty() ? new String[0] : arguments.split(" ");
        command.onCommand(sender, bukkitCommand, "f", args);
    }

    public List<String> tabComplete(TestPlayer player, String arguments) {
        return command.onTabComplete(player.player, bukkitCommand, "f", arguments.split(" ", -1));
    }
}
