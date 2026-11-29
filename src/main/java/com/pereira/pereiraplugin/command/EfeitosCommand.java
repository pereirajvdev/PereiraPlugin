package com.pereira.pereiraplugin.command;

import com.pereira.pereiraplugin.PereiraPlugin;
import org.bukkit.entity.Player;

/** /efeitos aplica os efeitos do config.yml (via EffectManager). */
public final class EfeitosCommand extends PlayerCommand {

    public EfeitosCommand(PereiraPlugin plugin) {
        super(plugin, "pereiraplugin.efeitos");
    }

    @Override
    protected void execute(Player player, String[] args) {
        int applied = plugin.getEffectManager().apply(player);
        plugin.getMessages().send(player, "efeitos-aplicados", "quantidade", String.valueOf(applied));
    }
}
