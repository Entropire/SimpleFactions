package com.entropire.simplefactions.command.simplefaction.modify;

import com.entropire.simplefactions.SimpleFactions;
import com.entropire.simplefactions.chat.ChatMessage;
import com.entropire.simplefactions.command.framework.PlayerCommandNode;
import com.entropire.simplefactions.faction.FactionName;
import com.entropire.simplefactions.faction.FactionService;
import com.entropire.simplefactions.objects.Result;
import com.entropire.simplefactions.player.DisplayNameService;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.logging.Level;

public class ModifyNameCommand extends PlayerCommandNode {

    private final FactionService factionService;
    private final DisplayNameService displayNameService;

    public ModifyNameCommand(FactionService factionService, DisplayNameService displayNameService) {
        super("name", "Modify the name of your faction.", "simplefactions.modify.name");
        this.factionService = factionService;
        this.displayNameService = displayNameService;
    }

    @Override
    public boolean execute(Player player, String[] args) {
        if (args.length != 1) {
            help(player, args).sendTo(player);
            return true;
        }

        Result<FactionName> result = factionService.setFactionName(player.getUniqueId(), args[0]);
        if (result instanceof Result.Success<FactionName> success) {
            player.sendMessage("Your faction has been renamed to " + success.value().value() + ".");
            displayNameService.refreshFactionOf(player);
        } else if (result instanceof Result.Failure<FactionName> failure) {
            player.sendMessage(failure.message());
        } else if (result instanceof Result.Error<FactionName> error) {
            SimpleFactions.getPluginLogger().log(Level.SEVERE, error.message(), error.exception());
            player.sendMessage("Something went wrong while renaming your faction.");
        }
        return true;
    }

    @Override
    public List<String> tabComplete(Player player, String[] args) {
        return List.of();
    }

    @Override
    public ChatMessage help(CommandSender sender, String[] args) {
        return new ChatMessage().text("/f modify name <new name>");
    }
}
