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

    /** Gives the kit once, or retries only previously stored overflow. */
    public Result give(Player player, List<ItemStack> kit) {
        UUID id = player.getUniqueId();
        String key = id.toString();
        if (claimed.contains(id)) {
            List<ItemStack> pending = readPending(key);
            if (pending.isEmpty()) return Result.ALREADY_CLAIMED;
            List<ItemStack> overflow = add(player, pending);
            setPending(key, overflow);
            return save() ? (overflow.isEmpty() ? Result.PENDING_DELIVERED : Result.PENDING_REMAINS)
                    : Result.SAVE_FAILED;
        }

        claimed.add(id);
        // Persist a recoverable copy before touching inventory. If persistence fails,
        // the player receives nothing and can safely retry the command.
        setPending(key, kit);
        if (!save()) {
            claimed.remove(id);
            setPending(key, List.of());
            return Result.SAVE_FAILED;
        }

        List<ItemStack> overflow = add(player, kit);
        setPending(key, overflow);
        return save() ? (overflow.isEmpty() ? Result.DELIVERED : Result.DELIVERED_WITH_PENDING)
                : Result.SAVE_FAILED;
    }

    private List<ItemStack> add(Player player, List<ItemStack> items) {
        List<ItemStack> overflow = new ArrayList<>();
        for (ItemStack item : items) {
            if (item == null || item.getAmount() <= 0) continue;
            if (item.getType() == org.bukkit.Material.TOTEM_OF_UNDYING
                    && player.getInventory().getItemInOffHand().getType() == org.bukkit.Material.AIR) {
                player.getInventory().setItemInOffHand(item.clone());
                continue;
            }
            var leftovers = player.getInventory().addItem(item.clone());
            overflow.addAll(leftovers.values());
        }
        return overflow;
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
