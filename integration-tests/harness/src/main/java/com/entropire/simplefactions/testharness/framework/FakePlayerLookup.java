package com.entropire.simplefactions.testharness.framework;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.ServicePriority;
import org.bukkit.plugin.java.JavaPlugin;

import com.entropire.simplefactions.player.PlayerLookup;

final class FakePlayerLookup {

    private static final Map<UUID, Player> ONLINE = new ConcurrentHashMap<>();
    private static volatile boolean registered;

    private FakePlayerLookup() {}

    static synchronized void markOnline(FakePlayer player) {
        if (!registered) {
            PlayerLookup lookup = uuid -> ONLINE.containsKey(uuid) ? ONLINE.get(uuid) : Bukkit.getPlayer(uuid);
            Bukkit.getServicesManager().register(PlayerLookup.class, lookup,
                    JavaPlugin.getProvidingPlugin(FakePlayerLookup.class), ServicePriority.Highest);
            registered = true;
        }
        ONLINE.put(player.uuid(), player.player());
    }
}
