package com.pereira.pereiraplugin.listener;

import com.pereira.pereiraplugin.PereiraPlugin;
import com.pereira.pereiraplugin.util.FormatUtil;
import java.util.Arrays;
import java.util.Locale;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.server.ServerCommandEvent;

/**
 * Integra o /setworldspawn vanilla: o comando continua executando normalmente e, um tick depois,
 * o spawn do mundo resultante é salvo também em spawn.yml (mundo, X, Y, Z, yaw, pitch).
 *
 * Sem argumentos (jogador): yaw/pitch são os do jogador no momento do comando.
 * Com coordenadas (x y z [ângulo]): yaw = ângulo informado (ou 0) e pitch = 0.
 */
public final class WorldSpawnListener implements Listener {

    private static final String PERMISSION = "minecraft.command.setworldspawn";

    private final PereiraPlugin plugin;

    public WorldSpawnListener(PereiraPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlayerCommand(PlayerCommandPreprocessEvent event) {
        String[] args = parseSetWorldSpawnArgs(event.getMessage());
        Player player = event.getPlayer();
        if (args == null || !player.hasPermission(PERMISSION) || !isArgCountPlausible(args, true)) {
            return;
        }
        World world = player.getWorld();
        Location snapshot = player.getLocation();
        float yaw = snapshot.getYaw();
        float pitch = snapshot.getPitch();
        // O comando vanilla roda logo após este evento; lemos o resultado no próximo tick.
        Bukkit.getScheduler().runTask(plugin, () -> saveFromWorld(player, world, args, yaw, pitch));
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onConsoleCommand(ServerCommandEvent event) {
        if (!(event.getSender() instanceof ConsoleCommandSender)) {
            return;
        }
        String[] args = parseSetWorldSpawnArgs(event.getCommand());
        if (args == null || !isArgCountPlausible(args, false) || Bukkit.getWorlds().isEmpty()) {
            return;
        }
        World world = Bukkit.getWorlds().get(0);
        CommandSender sender = event.getSender();
        Bukkit.getScheduler().runTask(plugin, () -> saveFromWorld(sender, world, args, 0f, 0f));
    }

    private void saveFromWorld(CommandSender sender, World world, String[] args, float playerYaw, float playerPitch) {
        float yaw = 0f;
        float pitch = 0f;
        if (args.length == 0) {
            yaw = playerYaw;
            pitch = playerPitch;
        } else if (args.length >= 4) {
            yaw = FormatUtil.parseFloat(args[3], 0f);
        }

        Location vanilla = world.getSpawnLocation();
        // Centraliza no bloco para o /spawn não colocar o jogador na quina.
        Location target = new Location(world, vanilla.getBlockX() + 0.5, vanilla.getBlockY(),
                vanilla.getBlockZ() + 0.5, yaw, pitch);

        if (!plugin.getSpawnManager().save(target)) {
            plugin.getLogger().warning("Não foi possível salvar o spawn do plugin para o mundo " + world.getName() + ".");
            return;
        }
        if (!(sender instanceof Player p) || p.isOnline()) {
            plugin.getMessages().send(sender, "spawn-definido",
                    "mundo", world.getName(),
                    "x", FormatUtil.coord(target.getX()),
                    "y", FormatUtil.coord(target.getY()),
                    "z", FormatUtil.coord(target.getZ()));
        }
    }

    /** Retorna os argumentos se o texto for /setworldspawn (inclusive minecraft:setworldspawn); senão null. */
    private static String[] parseSetWorldSpawnArgs(String raw) {
        String text = raw.trim();
        if (text.startsWith("/")) {
            text = text.substring(1);
        }
        String[] parts = text.split("\\s+");
        String name = parts[0].toLowerCase(Locale.ROOT);
        if (name.startsWith("minecraft:")) {
            name = name.substring("minecraft:".length());
        }
        if (!name.equals("setworldspawn")) {
            return null;
        }
        return Arrays.copyOfRange(parts, 1, parts.length);
    }

    /** Evita salvar quando os argumentos claramente fariam o comando vanilla falhar. */
    private static boolean isArgCountPlausible(String[] args, boolean fromPlayer) {
        if (args.length == 0) {
            return fromPlayer; // o console precisa informar a posição
        }
        return args.length == 3 || args.length == 4;
    }
}
