package com.pereira.pereiraplugin.listener;

import com.pereira.pereiraplugin.PereiraPlugin;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

/** Limpa dados temporários do jogador ao sair, evitando vazamento de memória. */
public final class PlayerQuitListener implements Listener {

    private final PereiraPlugin plugin;

    public PlayerQuitListener(PereiraPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        plugin.getCpsManager().remove(event.getPlayer().getUniqueId());
        plugin.getAdminManager().detach(event.getPlayer());
    }
}
