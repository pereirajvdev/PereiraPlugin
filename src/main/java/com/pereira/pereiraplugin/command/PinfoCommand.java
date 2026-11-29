package com.pereira.pereiraplugin.command;

import com.pereira.pereiraplugin.PereiraPlugin;
import com.pereira.pereiraplugin.util.FormatUtil;
import java.util.Locale;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;

/** /pinfo [jogador] exibe nome, UUID, ping, modo de jogo, coordenadas e CPS atual. */
public final class PinfoCommand extends PlayerCommand {

    public PinfoCommand(PereiraPlugin plugin) {
        super(plugin, "pereiraplugin.pinfo");
    }

    @Override
    protected void execute(Player sender, String[] args) {
        Player target = sender;
        if (args.length > 0) {
            target = Bukkit.getPlayerExact(args[0]);
            if (target == null) {
                plugin.getMessages().send(sender, "jogador-nao-encontrado", "jogador", args[0]);
                return;
            }
        }
        Location loc = target.getLocation();
        String world = loc.getWorld() == null ? "?" : loc.getWorld().getName();
        plugin.getMessages().sendList(sender, "pinfo",
                "jogador", target.getName(),
                "player", target.getName(),
                "uuid", target.getUniqueId().toString(),
                "ping", String.valueOf(target.getPing()),
                "modo", target.getGameMode().name().toLowerCase(Locale.ROOT),
                "mundo", world,
                "x", FormatUtil.coord(loc.getX()),
                "y", FormatUtil.coord(loc.getY()),
                "z", FormatUtil.coord(loc.getZ()),
                "cps", String.valueOf(plugin.getCpsManager().getCps(target.getUniqueId())));
    }
}
