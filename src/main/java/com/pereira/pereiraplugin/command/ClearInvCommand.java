package com.pereira.pereiraplugin.command;

import com.pereira.pereiraplugin.PereiraPlugin;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

/** /clearinv limpa o inventário, a armadura e a mão secundária do jogador. */
public final class ClearInvCommand extends PlayerCommand {

    public ClearInvCommand(PereiraPlugin plugin) {
        super(plugin, "pereiraplugin.clearinv");
    }

    @Override
    protected void execute(Player player, String[] args) {
        player.getInventory().clear();
        player.getInventory().setArmorContents(null);
        player.getInventory().setItemInOffHand(new ItemStack(Material.AIR));
        player.setItemOnCursor(null);
        plugin.getMessages().send(player, "inventario-limpo");
    }
}
