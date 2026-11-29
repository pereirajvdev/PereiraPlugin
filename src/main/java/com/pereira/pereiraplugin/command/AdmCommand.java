package com.pereira.pereiraplugin.command;

import com.pereira.pereiraplugin.PereiraPlugin;
import org.bukkit.entity.Player;

/** /adm concede a permissão administrativa do plugin (sem /op). /adm remover retira a concessão. */
public final class AdmCommand extends PlayerCommand {

    public AdmCommand(PereiraPlugin plugin) {
        super(plugin, "pereiraplugin.adm");
    }

    @Override
    protected void execute(Player player, String[] args) {
        if (args.length > 0 && args[0].equalsIgnoreCase("remover")) {
            String key = plugin.getAdminManager().revoke(player) ? "adm-removido" : "adm-nao-possui";
            plugin.getMessages().send(player, key);
            return;
        }
        String key = plugin.getAdminManager().grant(player) ? "adm-concedido" : "adm-ja-possui";
        plugin.getMessages().send(player, key);
    }
}
