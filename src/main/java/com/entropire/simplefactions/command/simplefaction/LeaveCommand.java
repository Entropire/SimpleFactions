package com.entropire.simplefactions.command.simplefaction;

import com.entropire.simplefactions.command.framework.PlayerCommandNode;
import com.entropire.simplefactions.faction.membership.FactionMembershipService;
import com.entropire.simplefactions.SimpleFactions;
import com.entropire.simplefactions.chat.ChatMessage;
import com.entropire.simplefactions.faction.membership.FactionMembership;
import com.entropire.simplefactions.objects.Result;
import com.entropire.simplefactions.player.DisplayNameService;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.logging.Level;

public class LeaveCommand extends PlayerCommandNode {

    private final FactionMembershipService membershipService;
    private final DisplayNameService displayNameService;

    public LeaveCommand(FactionMembershipService membershipService, DisplayNameService displayNameService) {
        super("leave", "Leave your faction.", "simplefactions.leave");
        this.membershipService = membershipService;
        this.displayNameService = displayNameService;
    }

    @Override
    public boolean execute(Player player, String[] args) {
        Result<FactionMembership> result = membershipService.leaveFaction(player.getUniqueId());
        if (result instanceof Result.Success<FactionMembership>) {
            displayNameService.refresh(player);
            player.sendMessage("You have left your faction.");
        } else if (result instanceof Result.Failure<FactionMembership> failure) {
            player.sendMessage(failure.message());
        } else if (result instanceof Result.Error<FactionMembership> error) {
            SimpleFactions.getPluginLogger().log(Level.SEVERE, error.message(), error.exception());
            player.sendMessage("Something went wrong while leaving your faction.");
        }

        return true;
    }

    @Override
    public List<String> tabComplete(Player player, String[] args) {
        return List.of();
    }

    @Override
    public ChatMessage help(CommandSender sender, String[] args) {
        return new ChatMessage().text("/f leave");
    }
}
