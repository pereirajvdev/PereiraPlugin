package com.pereira.pereiraplugin.manager;

import com.pereira.pereiraplugin.PereiraPlugin;
import java.io.File;
import java.io.IOException;
import java.util.logging.Level;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.file.YamlConfiguration;

/** Persiste e valida o spawn do plugin em plugins/PereiraPlugin/spawn.yml. */
public final class SpawnManager {

    public enum Status { OK, NOT_CONFIGURED, WORLD_MISSING, INVALID_LOCATION }

    public record Result(Status status, Location location, String worldName) {
    }

    private final PereiraPlugin plugin;
    private final File file;
    private YamlConfiguration data = new YamlConfiguration();

    public SpawnManager(PereiraPlugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "spawn.yml");
    }

    public void load() {
        data = file.exists() ? YamlConfiguration.loadConfiguration(file) : new YamlConfiguration();
    }

    /** Salva mundo, X, Y, Z, yaw e pitch. @return false se a localização for inválida ou a gravação falhar. */
    public boolean save(Location location) {
        World world = location.getWorld();
        if (world == null || !isValid(world, location)) {
            return false;
        }
        data.set("spawn.world", world.getName());
        data.set("spawn.x", location.getX());
        data.set("spawn.y", location.getY());
        data.set("spawn.z", location.getZ());
        data.set("spawn.yaw", (double) location.getYaw());
        data.set("spawn.pitch", (double) location.getPitch());
        try {
            plugin.getDataFolder().mkdirs();
            data.save(file);
            return true;
        } catch (IOException ex) {
            plugin.getLogger().log(Level.SEVERE, "Não foi possível salvar spawn.yml", ex);
            return false;
        }
    }

    /** Lê o spawn salvo e verifica se o mundo existe e se a localização é válida. */
    public Result getSpawn() {
        String worldName = data.getString("spawn.world");
        if (worldName == null || worldName.isBlank()) {
            return new Result(Status.NOT_CONFIGURED, null, null);
        }
        World world = Bukkit.getWorld(worldName);
        if (world == null) {
            return new Result(Status.WORLD_MISSING, null, worldName);
        }
        if (!data.contains("spawn.x") || !data.contains("spawn.y") || !data.contains("spawn.z")) {
            return new Result(Status.INVALID_LOCATION, null, worldName);
        }
        Location location = new Location(world,
                data.getDouble("spawn.x"),
                data.getDouble("spawn.y"),
                data.getDouble("spawn.z"),
                (float) data.getDouble("spawn.yaw", 0.0),
                (float) data.getDouble("spawn.pitch", 0.0));
        if (!isValid(world, location)) {
            return new Result(Status.INVALID_LOCATION, null, worldName);
        }
        return new Result(Status.OK, location, worldName);
    }

    private boolean isValid(World world, Location loc) {
        if (!Double.isFinite(loc.getX()) || !Double.isFinite(loc.getY()) || !Double.isFinite(loc.getZ())
                || !Float.isFinite(loc.getYaw()) || !Float.isFinite(loc.getPitch())) {
            return false;
        }
        if (loc.getY() < world.getMinHeight() || loc.getY() > world.getMaxHeight()) {
            return false;
        }
        return world.getWorldBorder().isInside(loc);
    }
}
