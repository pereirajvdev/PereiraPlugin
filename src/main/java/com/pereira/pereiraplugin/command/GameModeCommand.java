package com.pereira.pereiraplugin.command;

import com.pereira.pereiraplugin.PereiraPlugin;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;

/** Define o modo de jogo do próprio jogador. Usado por /creativo, /gmc e /gms. */
public final class GameModeCommand extends PlayerCommand {

    private final GameMode mode;
    private final String messageKey;

    public GameModeCommand(PereiraPlugin plugin, String permission, GameMode mode, String messageKey) {
        super(plugin, permission);
        this.mode = mode;
        this.messageKey = messageKey;
    }

    @Override
    protected void execute(Player player, String[] args) {
        player.setGameMode(mode);
        plugin.getMessages().send(player, messageKey);
    }
}
