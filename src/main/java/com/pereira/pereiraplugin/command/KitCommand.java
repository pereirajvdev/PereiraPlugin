package com.pereira.pereiraplugin.command;

import com.pereira.pereiraplugin.PereiraPlugin;
import com.pereira.pereiraplugin.manager.KitManager.Result;
import java.util.ArrayList;
import java.util.List;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.entity.Player;

/** /kit delivers the one-time starter kit. */
public final class KitCommand extends PlayerCommand {

    public KitCommand(PereiraPlugin plugin) {
        super(plugin, "plugin.kit");
    }

    @Override
    protected void execute(Player player, String[] args) {
        Result result = plugin.getKitManager().give(player, createKit());
        switch (result) {
            case DELIVERED -> plugin.getMessages().send(player, "kit-entregue");
            case DELIVERED_WITH_PENDING -> plugin.getMessages().send(player, "kit-entregue-pendente");
            case ALREADY_CLAIMED -> plugin.getMessages().send(player, "kit-ja-recebido");
            case PENDING_DELIVERED -> plugin.getMessages().send(player, "kit-pendentes-entregues");
            case PENDING_REMAINS -> plugin.getMessages().send(player, "kit-pendentes-restantes");
            case SAVE_FAILED -> plugin.getMessages().send(player, "kit-falha-salvamento");
        }
    }

    private List<ItemStack> createKit() {
        List<ItemStack> items = new ArrayList<>();
        items.add(createArmor(Material.DIAMOND_HELMET));
        items.add(createArmor(Material.DIAMOND_CHESTPLATE));
        items.add(createArmor(Material.DIAMOND_LEGGINGS));
        items.add(createArmor(Material.DIAMOND_BOOTS));
        items.add(createWeapon());
        items.add(new ItemStack(Material.COOKED_BEEF, 64));
        items.add(new ItemStack(Material.GOLDEN_APPLE, 16));
        return items;
    }

    private ItemStack createArmor(Material material) {
        ItemStack armor = new ItemStack(material);
        ItemMeta meta = armor.getItemMeta();
        meta.addEnchant(Enchantment.PROTECTION, 5, true);
        meta.addEnchant(Enchantment.UNBREAKING, 4, true);
        armor.setItemMeta(meta);
        return armor;
    }

    private ItemStack createWeapon() {
        ItemStack sword = new ItemStack(Material.DIAMOND_SWORD);
        ItemMeta meta = sword.getItemMeta();
        meta.addEnchant(Enchantment.SHARPNESS, 6, true);
        sword.setItemMeta(meta);
        return sword;
    }
}
