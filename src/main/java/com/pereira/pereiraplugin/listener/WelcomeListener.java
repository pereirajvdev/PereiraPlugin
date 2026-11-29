package com.pereira.pereiraplugin.listener;

import com.pereira.pereiraplugin.PereiraPlugin;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

/** Mensagem de boas-vindas ao jogador e mensagem global de entrada (config.yml: boas-vindas). */
public final class WelcomeListener implements Listener {

    private final PereiraPlugin plugin;

    public WelcomeListener(PereiraPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        FileConfiguration config = plugin.getConfig();
        if (!config.getBoolean("boas-vindas.ativado", true)) {
            return;
        }
        Player player = event.getPlayer();
        String[] vars = {"player", player.getName(), "jogador", player.getName()};

        for (String line : config.getStringList("boas-vindas.mensagem-jogador")) {
            player.sendMessage(plugin.getMessages().parse(line, vars));
        }
        if (config.getBoolean("boas-vindas.mensagem-global.ativada", true)) {
            String text = config.getString("boas-vindas.mensagem-global.texto", "&e{player} &7entrou no servidor.");
            event.joinMessage(plugin.getMessages().parse(text, vars));
        }
    }
}
