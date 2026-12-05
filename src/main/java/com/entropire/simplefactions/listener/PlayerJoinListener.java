package com.entropire.simplefactions.listener;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import com.entropire.simplefactions.SimpleFactions;
import com.entropire.simplefactions.objects.Result;
import com.entropire.simplefactions.player.DisplayNameService;
import com.entropire.simplefactions.player.FactionPlayerService;

public class PlayerJoinListener implements Listener {

    private final FactionPlayerService playerService;
    private final DisplayNameService displayNameService;

    public PlayerJoinListener(FactionPlayerService playerService, DisplayNameService displayNameService){
        this.playerService = playerService;
        this.displayNameService = displayNameService;
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event){
        Player player = event.getPlayer();
        Result<Boolean> result = playerService.registerJoin(player.getUniqueId(), player.getName());
        Result.logIfFailed(SimpleFactions.getPluginLogger(), result, "Failed to register player " + player.getName() + " on join");

        displayNameService.refresh(player);
    }

    @EventHandler
    public void onPlayerLeave(PlayerQuitEvent event){
        Player player = event.getPlayer();
        Result<Boolean> result = playerService.registerLeave(player.getUniqueId());
        Result.logIfFailed(SimpleFactions.getPluginLogger(), result, "Failed to update last seen of player " + player.getName() + " on leave");
    }
}
