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

/** Monta e entrega o kit com posições definidas no inventário. */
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
        addArmorSet(items, netherite, 5);
        items.add(createSlowFallingArrows());
        addArmorSet(items, diamond, 5);

        addArmorSet(items, netherite, 30);
        items.add(createSplashPotion(PotionType.STRONG_STRENGTH));
        addArmorSet(items, diamond, 30);

        addArmorSet(items, netherite, 70);
        items.add(createSplashPotion(PotionType.STRONG_SWIFTNESS));
        addArmorSet(items, diamond, 70);

        items.add(createCrossbow());
        items.add(new ItemStack(Material.ENCHANTED_GOLDEN_APPLE, 64));
        items.add(new ItemStack(Material.AIR)); // Mantém vazia a terceira posição da última linha.
        items.add(createSword(true));
        items.add(createSword(false));
        addArmorSet(items, diamond, 100);

        // Equipamento fora das 36 posições do inventário: netherite 100% e totem.
        addArmorSet(items, netherite, 100);
        items.add(new ItemStack(Material.TOTEM_OF_UNDYING));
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
        if (knockback) meta.addEnchant(Enchantment.KNOCKBACK, 6, true);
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

    private ItemStack createSplashPotion(PotionType type) {
        ItemStack potion = new ItemStack(Material.SPLASH_POTION);
        PotionMeta meta = (PotionMeta) potion.getItemMeta();
        meta.setBasePotionType(type);
        potion.setItemMeta(meta);
        return potion;
    }
}
