package com.entropire.simplefactions.player;

import java.util.UUID;

import org.bukkit.entity.Player;
import org.jspecify.annotations.Nullable;

@FunctionalInterface
public interface PlayerLookup {
    @Nullable Player getPlayer(UUID uuid);
}
