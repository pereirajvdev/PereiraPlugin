package com.pereira.pereiraplugin.manager;

import com.pereira.pereiraplugin.PereiraPlugin;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.logging.Level;
import org.bukkit.Material;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

/** Keeps one-time kit claims and undelivered overflow in kits.yml. */
public final class KitManager {

    private final PereiraPlugin plugin;
    private final File file;
    private final Set<UUID> claimed = new HashSet<>();
    private final YamlConfiguration data = new YamlConfiguration();

    public KitManager(PereiraPlugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "kits.yml");
    }

    public void load() {
        claimed.clear();
        if (!file.exists()) return;
        YamlConfiguration loaded = YamlConfiguration.loadConfiguration(file);
        for (String raw : loaded.getStringList("claimed")) {
            try {
                claimed.add(UUID.fromString(raw));
            } catch (IllegalArgumentException ex) {
                plugin.getLogger().warning("UUID inválido em kits.yml ignorado: " + raw);
            }
        }
        for (String key : loaded.getConfigurationSection("pending") == null
                ? Set.<String>of() : loaded.getConfigurationSection("pending").getKeys(false)) {
            data.set("pending." + key, loaded.get("pending." + key));
        }
    }

    /** Gives a fresh kit on every use and retries any previously stored overflow. */
    public Result give(Player player, List<ItemStack> kit) {
        UUID id = player.getUniqueId();
        String key = id.toString();
        List<ItemStack> toDeliver = readPending(key);
        toDeliver.addAll(kit);
        // Persist a recoverable copy before touching inventory. If persistence fails,
        // the player receives nothing and can safely retry the command.
        setPending(key, toDeliver);
        if (!save()) {
            return Result.SAVE_FAILED;
        }

        List<ItemStack> overflow = add(player, toDeliver);
        setPending(key, overflow);
        return save() ? (overflow.isEmpty() ? Result.DELIVERED : Result.DELIVERED_WITH_PENDING)
                : Result.SAVE_FAILED;
    }

    private List<ItemStack> add(Player player, List<ItemStack> items) {
        List<ItemStack> overflow = new ArrayList<>();
        PlayerInventory inventory = player.getInventory();
        for (int index = 0; index < items.size(); index++) {
            ItemStack item = items.get(index);
            if (item == null || item.getAmount() <= 0) continue;
            if (item.getType() == Material.AIR) continue;
            if (isFullNetheriteArmor(item)) {
                ItemStack replaced = getArmorSlot(inventory, item.getType());
                if (replaced != null && replaced.getType() != Material.AIR) {
                    overflow.addAll(inventory.addItem(replaced).values());
                }
                setArmorSlot(inventory, item);
                continue;
            }
            if (item.getType() == Material.TOTEM_OF_UNDYING
                    && inventory.getItemInOffHand().getType() == Material.AIR) {
                inventory.setItemInOffHand(item.clone());
                continue;
            }
            if (index < inventory.getStorageContents().length
                    && inventory.getItem(index) == null) {
                inventory.setItem(index, item.clone());
                continue;
            }
            var leftovers = inventory.addItem(item.clone());
            overflow.addAll(leftovers.values());
        }
        return overflow;
    }

    private boolean isFullNetheriteArmor(ItemStack item) {
        if (!item.getType().name().startsWith("NETHERITE_") || item.getItemMeta() == null
                || !(item.getItemMeta() instanceof Damageable damageable) || damageable.getDamage() != 0) {
            return false;
        }
        return item.getType() == Material.NETHERITE_HELMET || item.getType() == Material.NETHERITE_CHESTPLATE
                || item.getType() == Material.NETHERITE_LEGGINGS || item.getType() == Material.NETHERITE_BOOTS;
    }

    private ItemStack getArmorSlot(PlayerInventory inventory, Material type) {
        return switch (type) {
            case NETHERITE_HELMET -> inventory.getHelmet();
            case NETHERITE_CHESTPLATE -> inventory.getChestplate();
            case NETHERITE_LEGGINGS -> inventory.getLeggings();
            case NETHERITE_BOOTS -> inventory.getBoots();
            default -> null;
        };
    }

    private void setArmorSlot(PlayerInventory inventory, ItemStack item) {
        switch (item.getType()) {
            case NETHERITE_HELMET -> inventory.setHelmet(item.clone());
            case NETHERITE_CHESTPLATE -> inventory.setChestplate(item.clone());
            case NETHERITE_LEGGINGS -> inventory.setLeggings(item.clone());
            case NETHERITE_BOOTS -> inventory.setBoots(item.clone());
            default -> { }
        }
    }

    private List<ItemStack> readPending(String key) {
        List<ItemStack> items = new ArrayList<>();
        for (Object value : data.getList("pending." + key, List.of())) {
            if (value instanceof ItemStack item) items.add(item.clone());
        }
        return items;
    }

    private void setPending(String key, List<ItemStack> items) {
        data.set("pending." + key, items.isEmpty() ? null : items);
    }

    private boolean save() {
        List<String> ids = claimed.stream().map(UUID::toString).sorted().toList();
        data.set("claimed", ids);
        try {
            plugin.getDataFolder().mkdirs();
            data.save(file);
            return true;
        } catch (IOException ex) {
            plugin.getLogger().log(Level.SEVERE, "Não foi possível salvar kits.yml", ex);
            return false;
        }
    }

    public enum Result {
        DELIVERED, DELIVERED_WITH_PENDING, ALREADY_CLAIMED, PENDING_DELIVERED, PENDING_REMAINS, SAVE_FAILED
    }
}
