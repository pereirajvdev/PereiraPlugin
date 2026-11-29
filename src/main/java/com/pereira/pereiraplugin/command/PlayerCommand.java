package com.pereira.pereiraplugin.command;

import com.pereira.pereiraplugin.PereiraPlugin;
import java.util.logging.Level;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

/**
 * Base dos comandos: valida remetente (jogador), permissão própria e trata exceções.
 * As mensagens de erro vêm do config.yml.
 */
public abstract class PlayerCommand implements CommandExecutor {

    protected final PereiraPlugin plugin;
    private final String permission;

    protected PlayerCommand(PereiraPlugin plugin, String permission) {
        this.plugin = plugin;
        this.permission = permission;
    }

    @Override
    public final boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            plugin.getMessages().send(sender, "apenas-jogadores");
            return true;
        }
        if (!player.hasPermission(permission)) {
            plugin.getMessages().send(player, "sem-permissao");
            return true;
        }
        try {
            execute(player, args);
        } catch (Exception ex) {
            plugin.getLogger().log(Level.SEVERE, "Erro ao executar /" + command.getName(), ex);
            plugin.getMessages().send(player, "erro-interno");
        }
        return true;
    }

    protected abstract void execute(Player player, String[] args);
}
