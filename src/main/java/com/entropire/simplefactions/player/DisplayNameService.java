package com.entropire.simplefactions.player;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import com.entropire.simplefactions.SimpleFactions;
import com.entropire.simplefactions.faction.Faction;
import com.entropire.simplefactions.faction.FactionService;
import com.entropire.simplefactions.objects.Result;

import net.md_5.bungee.api.ChatColor;

public class DisplayNameService {

    private final FactionService factionService;

    public DisplayNameService(FactionService factionService) {
        this.factionService = factionService;
    }

    public void refresh(UUID playerUuid) {
        Player player = Bukkit.getPlayer(playerUuid);
        if (player == null) return;

        refresh(player);
    }

    public void refresh(Player player) {
        Result<Optional<Faction>> factionResult = factionService.findPlayerFaction(player.getUniqueId());
        if (!(factionResult instanceof Result.Success<Optional<Faction>> factionSuccess)) {
            Result.logIfFailed(SimpleFactions.getPluginLogger(), factionResult, "Failed to refresh display name of " + player.getName());
            return;
        }

        String name = format(player.getName(), factionSuccess.value().orElse(null));
        player.setDisplayName(name);
        player.setPlayerListName(name);
    }

    public void refreshFactionOf(Player player) {
        Result<List<UUID>> membersResult = factionService.getPlayerFactionMemberUuids(player.getUniqueId());
        if (!(membersResult instanceof Result.Success<List<UUID>> membersSuccess)) {
            Result.logIfFailed(SimpleFactions.getPluginLogger(), membersResult, "Failed to refresh faction member names of " + player.getName());
            return;
        }

        refresh(membersSuccess.value());
    }

    public void refresh(Collection<UUID> playerUuids) {
        for (UUID uuid : playerUuids) {
            refresh(uuid);
        }
    }

    static String format(String name, Faction faction) {
        if (faction == null) return name;

        ChatColor color = ChatColor.of(faction.color().value());
        return color + "[" + faction.name().value() + "] " + name + ChatColor.RESET;
    }
}