package com.pereira.pereiraplugin.command;

import com.pereira.pereiraplugin.PereiraPlugin;
import org.bukkit.entity.Player;

/** /heal recupera vida e fome do próprio jogador. */
public final class HealCommand extends PlayerCommand {

    public HealCommand(PereiraPlugin plugin) {
        super(plugin, "pereiraplugin.heal");
    }

    @Override
    @SuppressWarnings("deprecation")
    protected void execute(Player player, String[] args) {
        player.setHealth(player.getMaxHealth());
        player.setFoodLevel(20);
        player.setSaturation(20f);
        player.setExhaustion(0f);
        plugin.getMessages().send(player, "heal-sucesso");
    }
}
