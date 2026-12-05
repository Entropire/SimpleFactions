package com.entropire.simplefactions.command.simplefaction.modify;

import com.entropire.simplefactions.SimpleFactions;
import com.entropire.simplefactions.chat.ChatMessage;
import com.entropire.simplefactions.command.framework.PlayerCommandNode;
import com.entropire.simplefactions.faction.membership.FactionMembershipService;
import com.entropire.simplefactions.objects.Pageable;
import com.entropire.simplefactions.objects.Result;
import com.entropire.simplefactions.player.FactionPlayer;
import com.entropire.simplefactions.player.PlayerLookup;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.logging.Level;

public class ModifyOwnerCommand extends PlayerCommandNode {

    private final FactionMembershipService factionMembershipService;
    private final PlayerLookup playerLookup;

    public ModifyOwnerCommand(FactionMembershipService factionMembershipService, PlayerLookup playerLookup) {
        super("owner", "Change the owner of your faction.", "simplefactions.modify.owner");
        this.factionMembershipService = factionMembershipService;
        this.playerLookup = playerLookup;
    }

    @Override
    public boolean execute(Player player, String[] args) {
        if (args.length != 1) {
            help(player, args).sendTo(player);
            return true;
        }

        Result<FactionPlayer> result = factionMembershipService.setFactionOwner(player.getUniqueId(), args[0]);
        if (result instanceof Result.Success<FactionPlayer> success) {
            player.sendMessage("You have transferred the faction ownership to " + success.value().username() + ".");
            Player newOwner = playerLookup.getPlayer(success.value().uuid());
            if (newOwner != null) newOwner.sendMessage("You are now the owner of your faction.");
        } else if (result instanceof Result.Failure<FactionPlayer> failure) {
            player.sendMessage(failure.message());
        } else if (result instanceof Result.Error<FactionPlayer> error) {
            SimpleFactions.getPluginLogger().log(Level.SEVERE, error.message(), error.exception());
            player.sendMessage("Something went wrong while transferring the faction ownership.");
        }
        return true;
    }

    @Override
    public List<String> tabComplete(Player player, String[] args) {
        if (args.length != 1) return List.of();

        Result<Pageable<String>> result = factionMembershipService.getFactionMemberNames(new Pageable<>(0, 20), player.getUniqueId(), args[0]);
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
        return new ChatMessage().text("/f modify owner <member name>");
    }
}
