package com.pereira.pereiraplugin.command;

import com.pereira.pereiraplugin.PereiraPlugin;
import org.bukkit.entity.Player;

/** /limpa remove todos os efeitos ativos de quem executou (nunca de outros jogadores). */
public final class LimpaCommand extends PlayerCommand {

    public LimpaCommand(PereiraPlugin plugin) {
        super(plugin, "pereiraplugin.limpa");
    }

    @Override
    protected void execute(Player player, String[] args) {
        int removed = plugin.getEffectManager().clear(player);
        plugin.getMessages().send(player, "efeitos-removidos", "quantidade", String.valueOf(removed));
    }
}
