package com.pereira.pereiraplugin.command;

import com.pereira.pereiraplugin.PereiraPlugin;
import com.pereira.pereiraplugin.manager.SpawnManager;
import org.bukkit.entity.Player;

/** /spawn teleporta para o spawn salvo, validando mundo e localização. */
public final class SpawnCommand extends PlayerCommand {

    public SpawnCommand(PereiraPlugin plugin) {
        super(plugin, "pereiraplugin.spawn");
    }

    @Override
    protected void execute(Player player, String[] args) {
        SpawnManager.Result result = plugin.getSpawnManager().getSpawn();
        switch (result.status()) {
            case NOT_CONFIGURED -> plugin.getMessages().send(player, "spawn-nao-configurado");
            case WORLD_MISSING -> plugin.getMessages().send(player, "spawn-mundo-inexistente",
                    "mundo", String.valueOf(result.worldName()));
            case INVALID_LOCATION -> plugin.getMessages().send(player, "spawn-invalido");
            case OK -> {
                if (player.teleport(result.location())) {
                    plugin.getMessages().send(player, "spawn-teletransportado");
                } else {
                    plugin.getMessages().send(player, "spawn-falha-teleporte");
                }
            }
        }
    }
}
