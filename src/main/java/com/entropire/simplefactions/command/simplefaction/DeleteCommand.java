package com.entropire.simplefactions.command.simplefaction;

import java.util.List;
import java.util.UUID;
import java.util.logging.Level;

import com.entropire.simplefactions.SimpleFactions;
import com.entropire.simplefactions.chat.ChatMessage;
import com.entropire.simplefactions.command.framework.PlayerCommandNode;
import com.entropire.simplefactions.objects.Result;
import com.entropire.simplefactions.player.DisplayNameService;
import com.entropire.simplefactions.player.PlayerLookup;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import com.entropire.simplefactions.faction.FactionService;

public class DeleteCommand extends PlayerCommandNode {

    private final FactionService factionService;
    private final DisplayNameService displayNameService;
    private final PlayerLookup playerLookup;

    public DeleteCommand(FactionService factionService, DisplayNameService displayNameService, PlayerLookup playerLookup){
        super("delete", "Delete your faction.", "simplefactions.delete");
        this.factionService = factionService;
        this.displayNameService = displayNameService;
        this.playerLookup = playerLookup;
    }
    
    @Override
    public boolean execute(Player player, String[] args){
        Result<List<UUID>> result = factionService.deleteFaction(player.getUniqueId());
        if (result instanceof Result.Success<List<UUID>> success) {
            player.sendMessage("You have deleted your faction.");
            displayNameService.refresh(success.value());
            for (UUID uuid : success.value()) {
                if (uuid.equals(player.getUniqueId())) continue;
                Player member = playerLookup.getPlayer(uuid);
                if (member != null) member.sendMessage("Your faction has been deleted.");
            }
        } else if (result instanceof Result.Failure<List<UUID>> failure) {
            player.sendMessage(failure.message());
        } else if (result instanceof Result.Error<List<UUID>> error) {
            SimpleFactions.getPluginLogger().log(Level.SEVERE, error.message(), error.exception());
            player.sendMessage("Something went wrong while deleting your faction.");
        }
        return true;
    }

    @Override
    public List<String> tabComplete(Player player, String[] args){
        return List.of();
    }

    @Override
    public ChatMessage help(CommandSender sender, String[] args) {
        return new ChatMessage().text("/f delete");
    }
}
