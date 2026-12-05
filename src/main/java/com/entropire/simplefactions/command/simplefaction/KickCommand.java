package com.entropire.simplefactions.command.simplefaction;

import com.entropire.simplefactions.command.framework.PlayerCommandNode;
import com.entropire.simplefactions.faction.membership.FactionMembershipService;
import com.entropire.simplefactions.SimpleFactions;
import com.entropire.simplefactions.chat.ChatMessage;
import com.entropire.simplefactions.faction.membership.FactionMembership;
import com.entropire.simplefactions.objects.Pageable;
import com.entropire.simplefactions.objects.Result;
import com.entropire.simplefactions.player.DisplayNameService;
import com.entropire.simplefactions.player.PlayerLookup;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.logging.Level;

public class KickCommand extends PlayerCommandNode {

    private final FactionMembershipService membershipService;
    private final DisplayNameService displayNameService;
    private final PlayerLookup playerLookup;

    public KickCommand(FactionMembershipService membershipService, DisplayNameService displayNameService, PlayerLookup playerLookup) {
        super("kick", "Kick a member from your faction.", "simplefactions.kick");
        this.membershipService = membershipService;
        this.displayNameService = displayNameService;
        this.playerLookup = playerLookup;
    }

    @Override
    public boolean execute(Player player, String[] args) {
        if (args.length == 0) {
            help(player, args).sendTo(player);
            return true;
        }

        String memberName = args[0];

        Result<FactionMembership> result = membershipService.kickFactionMember(player.getUniqueId(), memberName);
        if (result instanceof Result.Success<FactionMembership> success) {
            player.sendMessage("You have kicked " + memberName + " from your faction.");
            Player member = playerLookup.getPlayer(success.value().playerUuid());
            if (member != null) {
                displayNameService.refresh(member);
                member.sendMessage("You have been kicked from your faction.");
            }
        } else if (result instanceof Result.Failure<FactionMembership> failure) {
            player.sendMessage(failure.message());
        } else if (result instanceof Result.Error<FactionMembership> error) {
            SimpleFactions.getPluginLogger().log(Level.SEVERE, error.message(), error.exception());
            player.sendMessage("Something went wrong while kicking " + memberName + " from your faction.");
        }

        return true;
    }

    @Override
    public List<String> tabComplete(Player player, String[] args) {
        if (args.length != 1) return List.of();

        Result<Pageable<String>> result = membershipService.getFactionMemberNames(new Pageable<>(0, 20), player.getUniqueId(), args[0]);
        if (result instanceof Result.Success<Pageable<String>> success) {
            return success.value().items().stream()
                    .filter(name -> !name.equalsIgnoreCase(player.getName()))
                    .toList();
        }
        if (result instanceof Result.Error<Pageable<String>> error) {
            SimpleFactions.getPluginLogger().log(Level.SEVERE, error.message(), error.exception());
        }
        return List.of();
    }

    @Override
    public ChatMessage help(CommandSender sender, String[] args) {
        return new ChatMessage().text("/f kick <member name>");
    }
}
