package com.pereira.pereiraplugin.command;

import com.pereira.pereiraplugin.PereiraPlugin;
import com.pereira.pereiraplugin.manager.SpawnManager;
import com.pereira.pereiraplugin.util.FormatUtil;
import org.bukkit.entity.Player;

/** /spawn teleporta para o spawn salvo, validando mundo e localização. */
public final class SpawnCommand extends PlayerCommand {

    public SpawnCommand(PereiraPlugin plugin) {
        super(plugin, "pereiraplugin.spawn");
    }

    @Override
    protected void execute(Player player, String[] args) {
        if (args.length > 0) {
            if (args.length != 1 || !args[0].equalsIgnoreCase("set")) {
                plugin.getMessages().send(player, "spawn-uso");
                return;
            }
            if (!player.hasPermission("pereiraplugin.spawn.set")) {
                plugin.getMessages().send(player, "sem-permissao");
                return;
            }
            var location = player.getLocation();
            if (!plugin.getSpawnManager().save(location)) {
                plugin.getMessages().send(player, "spawn-set-falha");
                return;
            }
            plugin.getMessages().send(player, "spawn-definido",
                    "mundo", player.getWorld().getName(),
                    "x", FormatUtil.coord(location.getX()),
                    "y", FormatUtil.coord(location.getY()),
                    "z", FormatUtil.coord(location.getZ()));
            return;
        }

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
