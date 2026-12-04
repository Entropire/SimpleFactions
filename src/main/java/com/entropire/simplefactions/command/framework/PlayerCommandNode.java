package com.entropire.simplefactions.command.framework;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jspecify.annotations.Nullable;

import java.util.List;

public abstract class PlayerCommandNode extends CommandNode {
    public PlayerCommandNode(String commandName, String commandDescription, @Nullable String permission) {
        super(commandName, commandDescription, permission);
    }

    @Override
    public final boolean execute(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can perform this command!");
            return true;
        }
        return execute(player, args);
    }

    @Override
    public final List<String> tabComplete(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) return List.of();
        return tabComplete(player, args);
    }

    public abstract boolean execute(Player player, String[] args);

    public abstract List<String> tabComplete(Player player, String[] args);
}