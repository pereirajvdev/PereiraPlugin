package com.pereira.pereiraplugin.listener;

import com.pereira.pereiraplugin.PereiraPlugin;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

/** Reaplica a permissão administrativa concedida via /adm quando o jogador entra. */
public final class AdminListener implements Listener {

    private final PereiraPlugin plugin;

    public AdminListener(PereiraPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        plugin.getAdminManager().restore(event.getPlayer());
    }
}
