package com.entropire.simplefactions.command.simplefaction;

import java.util.List;
import java.util.logging.Level;

import com.entropire.simplefactions.SimpleFactions;
import com.entropire.simplefactions.chat.ChatMessage;
import com.entropire.simplefactions.command.framework.PlayerCommandNode;
import com.entropire.simplefactions.faction.Faction;
import com.entropire.simplefactions.objects.Result;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import com.entropire.simplefactions.faction.FactionService;

public class CreateCommand extends PlayerCommandNode {
    
    private final FactionService factionService;
    
    public CreateCommand(FactionService factionService){
        super("create", "Create a new faction.", "simplefactions.create");
        this.factionService = factionService;
    }

    @Override
    public boolean execute(Player player, String[] args){
        if(args.length < 1){
            help(player, args).sendTo(player);
            return true;
        }

        String color = args.length > 1 ? args[1] : "#ffffff";

        Result<Faction> result = factionService.createFaction(args[0], color, player.getUniqueId());

        if (result instanceof Result.Success<Faction> success) {
            player.sendMessage("You have created the faction " + success.value().name().value() + ".");
        } else if (result instanceof Result.Failure<Faction> failure) {
            player.sendMessage(failure.message());
        } else if (result instanceof Result.Error<Faction> error) {
            SimpleFactions.getPluginLogger().log(Level.SEVERE, error.message(), error.exception());
            player.sendMessage("Something went wrong while creating your faction.");
        }
        return true;
    }

    @Override
    public List<String> tabComplete(Player player, String[] args){
        return List.of();
    }

    @Override
    public ChatMessage help(CommandSender sender, String[] args) {
        return new ChatMessage().text("/f create <faction name>");
    }
}