package com.pereira.pereiraplugin.command;

import com.pereira.pereiraplugin.PereiraPlugin;
import com.pereira.pereiraplugin.manager.KitManager.Result;
import java.util.ArrayList;
import java.util.List;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.potion.PotionType;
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
        Material[] netherite = {Material.NETHERITE_HELMET, Material.NETHERITE_CHESTPLATE,
                Material.NETHERITE_LEGGINGS, Material.NETHERITE_BOOTS};
        Material[] diamond = {Material.DIAMOND_HELMET, Material.DIAMOND_CHESTPLATE,
                Material.DIAMOND_LEGGINGS, Material.DIAMOND_BOOTS};
        for (int remaining : new int[] {100, 70, 30, 5}) {
            addArmorSet(items, netherite, remaining);
        }
        for (int remaining : new int[] {100, 70, 30, 5}) {
            addArmorSet(items, diamond, remaining);
        }
        items.add(createSword(false));
        items.add(createSword(true));
        items.add(new ItemStack(Material.TOTEM_OF_UNDYING));
        items.add(createCrossbow());
        items.add(createSlowFallingArrows());
        return items;
    }

    private void addArmorSet(List<ItemStack> items, Material[] pieces, int remainingPercent) {
        for (Material piece : pieces) items.add(createArmor(piece, remainingPercent));
    }

    private ItemStack createArmor(Material material, int remainingPercent) {
        ItemStack armor = new ItemStack(material);
        ItemMeta meta = armor.getItemMeta();
        meta.addEnchant(Enchantment.PROTECTION, 5, true);
        meta.addEnchant(Enchantment.UNBREAKING, 4, true);
        if (meta instanceof Damageable damageable) {
            int maxDurability = material.getMaxDurability();
            damageable.setDamage((int) Math.round(maxDurability * (100 - remainingPercent) / 100.0));
        }
        armor.setItemMeta(meta);
        return armor;
    }

    private ItemStack createSword(boolean knockback) {
        ItemStack sword = new ItemStack(Material.NETHERITE_SWORD);
        ItemMeta meta = sword.getItemMeta();
        meta.addEnchant(Enchantment.SHARPNESS, 6, true);
        if (knockback) meta.addEnchant(Enchantment.KNOCKBACK, 2, true);
        sword.setItemMeta(meta);
        return sword;
    }

    private ItemStack createCrossbow() {
        ItemStack crossbow = new ItemStack(Material.CROSSBOW);
        ItemMeta meta = crossbow.getItemMeta();
        meta.addEnchant(Enchantment.QUICK_CHARGE, 3, true);
        meta.addEnchant(Enchantment.MULTISHOT, 1, true);
        meta.addEnchant(Enchantment.UNBREAKING, 3, true);
        meta.addEnchant(Enchantment.MENDING, 1, true);
        crossbow.setItemMeta(meta);
        return crossbow;
    }

    private ItemStack createSlowFallingArrows() {
        ItemStack arrows = new ItemStack(Material.TIPPED_ARROW, 64);
        PotionMeta meta = (PotionMeta) arrows.getItemMeta();
        meta.setBasePotionType(PotionType.SLOW_FALLING);
        arrows.setItemMeta(meta);
        return arrows;
    }
}
