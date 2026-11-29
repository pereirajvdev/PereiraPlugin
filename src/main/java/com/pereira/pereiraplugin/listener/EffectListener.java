package com.pereira.pereiraplugin.listener;

import com.pereira.pereiraplugin.PereiraPlugin;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerRespawnEvent;

/** Aplica os efeitos do config.yml ao entrar (e, opcionalmente, ao renascer). */
public final class EffectListener implements Listener {

    private final PereiraPlugin plugin;

    public EffectListener(PereiraPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        if (plugin.getConfig().getBoolean("efeitos.aplicar-ao-entrar", true)) {
            plugin.getEffectManager().apply(event.getPlayer());
        }
    }

    @EventHandler
    public void onRespawn(PlayerRespawnEvent event) {
        if (!plugin.getConfig().getBoolean("efeitos.reaplicar-ao-renascer", true)) {
            return;
        }
        Player player = event.getPlayer();
        // Um tick depois, quando o jogador já está de fato no mundo.
        plugin.getServer().getScheduler().runTask(plugin, () -> {
            if (player.isOnline()) {
                plugin.getEffectManager().apply(player);
            }
        });
    }
}
