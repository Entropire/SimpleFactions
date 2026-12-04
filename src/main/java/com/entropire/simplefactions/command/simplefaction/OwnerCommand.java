package com.entropire.simplefactions.command.simplefaction;

import java.util.List;
import java.util.logging.Level;

import com.entropire.simplefactions.SimpleFactions;
import com.entropire.simplefactions.chat.ChatMessage;
import com.entropire.simplefactions.command.framework.PlayerCommandNode;
import com.entropire.simplefactions.objects.Pageable;
import com.entropire.simplefactions.objects.Result;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import com.entropire.simplefactions.faction.FactionService;
import com.entropire.simplefactions.player.FactionPlayer;

public class OwnerCommand extends PlayerCommandNode {
    
    private final FactionService factionService;
    
    public OwnerCommand(FactionService factionService){
        super("owner", "Show the owner of a faction.", "simplefactions.owner");
        this.factionService = factionService;
    }

    @Override
    public boolean execute(Player player, String[] args){
        Result<FactionPlayer> result = args.length < 1
                ? factionService.getPlayerFactionOwner(player.getUniqueId())
                : factionService.getFactionOwner(args[0]);

        if (result instanceof Result.Success<FactionPlayer> success) {
            player.sendMessage(args.length < 1
                    ? "The owner of your faction is " + success.value().username() + "."
                    : "The owner of " + args[0] + " is " + success.value().username() + ".");
        } else if (result instanceof Result.Failure<FactionPlayer> failure) {
            player.sendMessage(failure.message());
        } else if (result instanceof Result.Error<FactionPlayer> error) {
            SimpleFactions.getPluginLogger().log(Level.SEVERE, error.message(), error.exception());
            player.sendMessage("Something went wrong while retrieving the owner of the faction.");
        }
        return true;
    }

    @Override
    public List<String> tabComplete(Player player, String[] args) {
        if (args.length != 1 || args[0].isEmpty()) return List.of();

        Result<Pageable<String>> result = factionService.getFactionNames(new Pageable<>(0, 20), args[0]);
        if (result instanceof Result.Success<Pageable<String>> success) return success.value().items();
        if (result instanceof Result.Error<Pageable<String>> error) {
            SimpleFactions.getPluginLogger().log(Level.SEVERE, error.message(), error.exception());
        }
        return List.of();
    }

    @Override
    public ChatMessage help(CommandSender sender, String[] args) {
        return new ChatMessage().text("/f owner <faction name>");
    }
}
