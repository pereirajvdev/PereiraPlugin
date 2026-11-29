package com.pereira.pereiraplugin.listener;

import com.pereira.pereiraplugin.PereiraPlugin;
import com.pereira.pereiraplugin.manager.SpawnManager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

/** Teleporta ao spawn do plugin ao entrar, se spawn.teleportar-ao-entrar estiver ativo. */
public final class SpawnJoinListener implements Listener {

    private final PereiraPlugin plugin;

    public SpawnJoinListener(PereiraPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        if (!plugin.getConfig().getBoolean("spawn.teleportar-ao-entrar", false)) {
            return;
        }
        SpawnManager.Result result = plugin.getSpawnManager().getSpawn();
        if (result.status() == SpawnManager.Status.OK) {
            event.getPlayer().teleport(result.location());
        }
    }
}
