package com.entropire.simplefactions.command.simplefaction.modify;

import com.entropire.simplefactions.chat.ChatMessage;
import com.entropire.simplefactions.command.framework.PlayerCommandNode;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;

public class ModifyColorCommand extends PlayerCommandNode {
    public ModifyColorCommand() {
        super("color", "Modify the color of your faction.", "simplefactions.modify.color");
    }

    @Override
    public boolean execute(Player player, String[] args) {
        return false;
    }

    @Override
    public List<String> tabComplete(Player player, String[] args) {
        return List.of();
    }

    @Override
    public ChatMessage help(CommandSender sender, String[] args) {
        return new ChatMessage().text("/f modify color <color name | hash code>");
    }
}
