package com.entropire.simplefactions.command.simplefaction;

import com.entropire.simplefactions.chat.ChatMessage;
import com.entropire.simplefactions.command.framework.CommandNode;
import com.entropire.simplefactions.command.framework.PlayerCommandNode;
import com.entropire.simplefactions.command.simplefaction.modify.ModifyColorCommand;
import com.entropire.simplefactions.command.simplefaction.modify.ModifyNameCommand;
import com.entropire.simplefactions.command.simplefaction.modify.ModifyOwnerCommand;
import com.entropire.simplefactions.faction.FactionService;
import com.entropire.simplefactions.faction.membership.FactionMembershipService;
import com.entropire.simplefactions.player.DisplayNameService;
import com.entropire.simplefactions.player.PlayerLookup;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;

public class ModifyCommand extends PlayerCommandNode {
    public ModifyCommand(FactionService factionService, FactionMembershipService factionMembershipService, DisplayNameService displayNameService, PlayerLookup playerLookup) {
        super("modify", "Modify your faction.", "simplefactions.modify");
        register(new ModifyOwnerCommand(factionMembershipService, playerLookup));
        register(new ModifyColorCommand(factionService, displayNameService));
        register(new ModifyNameCommand(factionService, displayNameService));
    }

    @Override
    public boolean execute(Player player, String[] args) {
        help(player, args).sendTo(player);
        return true;
    }

    @Override
    public List<String> tabComplete(Player player, String[] args) {
        return List.of();
    }

    @Override
    public ChatMessage help(CommandSender sender, String[] args) {
        String options = String.join("|", getChildren(sender).stream().map(CommandNode::getCommandName).sorted().toList());
        return new ChatMessage().text("/f modify <" + options + ">");
    }
}
