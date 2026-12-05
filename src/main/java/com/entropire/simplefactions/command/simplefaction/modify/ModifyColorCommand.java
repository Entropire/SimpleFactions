package com.entropire.simplefactions.command.simplefaction.modify;

import com.entropire.simplefactions.SimpleFactions;
import com.entropire.simplefactions.chat.ChatMessage;
import com.entropire.simplefactions.command.framework.PlayerCommandNode;
import com.entropire.simplefactions.faction.FactionColor;
import com.entropire.simplefactions.faction.FactionService;
import com.entropire.simplefactions.objects.Result;
import com.entropire.simplefactions.player.DisplayNameService;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.logging.Level;

public class ModifyColorCommand extends PlayerCommandNode {

    private final FactionService factionService;
    private final DisplayNameService displayNameService;

    public ModifyColorCommand(FactionService factionService, DisplayNameService displayNameService) {
        super("color", "Modify the color of your faction.", "simplefactions.modify.color");
        this.factionService = factionService;
        this.displayNameService = displayNameService;
    }

    @Override
    public boolean execute(Player player, String[] args) {
        if (args.length != 1) {
            help(player, args).sendTo(player);
            return true;
        }

        Result<FactionColor> result = factionService.setFactionColor(player.getUniqueId(), args[0]);
        if (result instanceof Result.Success<FactionColor> success) {
            player.sendMessage("Your faction color has been changed to " + success.value().value() + ".");
            displayNameService.refreshFactionOf(player);
        } else if (result instanceof Result.Failure<FactionColor> failure) {
            player.sendMessage(failure.message());
        } else if (result instanceof Result.Error<FactionColor> error) {
            SimpleFactions.getPluginLogger().log(Level.SEVERE, error.message(), error.exception());
            player.sendMessage("Something went wrong while changing your faction color.");
        }
        return true;
    }

    @Override
    public List<String> tabComplete(Player player, String[] args) {
        return List.of();
    }

    @Override
    public ChatMessage help(CommandSender sender, String[] args) {
        return new ChatMessage().text("/f modify color <hex code>");
    }
}
