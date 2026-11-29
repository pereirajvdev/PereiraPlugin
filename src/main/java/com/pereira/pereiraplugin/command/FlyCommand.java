package com.pereira.pereiraplugin.command;

import com.pereira.pereiraplugin.PereiraPlugin;
import org.bukkit.entity.Player;

/** /fly alterna a permissão de voo do próprio jogador. */
public final class FlyCommand extends PlayerCommand {

    public FlyCommand(PereiraPlugin plugin) {
        super(plugin, "pereiraplugin.fly");
    }

    @Override
    protected void execute(Player player, String[] args) {
        boolean enable = !player.getAllowFlight();
        player.setAllowFlight(enable);
        if (!enable && player.isFlying()) {
            player.setFlying(false);
        }
        plugin.getMessages().send(player, enable ? "fly-ativado" : "fly-desativado");
    }
}
