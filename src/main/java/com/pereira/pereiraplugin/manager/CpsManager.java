package com.pereira.pereiraplugin.manager;

import com.pereira.pereiraplugin.PereiraPlugin;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;

/**
 * Mede cliques por segundo (janela deslizante de 1s) e alerta quando o limite é excedido.
 * Apenas monitoramento: nenhuma punição é aplicada.
 *
 * Fontes de clique:
 *  - Swing do braço (ataque / clique esquerdo), exceto swings repetidos de quebra contínua de bloco.
 *  - Início de quebra de bloco (um clique por vez que o botão é pressionado sobre um bloco).
 *  - Clique direito com a mão principal (o swing que o cliente envia logo depois é ignorado,
 *    evitando contar o mesmo clique duas vezes).
 */
public final class CpsManager {

    private static final long WINDOW_NANOS = TimeUnit.SECONDS.toNanos(1);
    /** Se não houver swing por este tempo, considera-se que a quebra contínua terminou. */
    private static final long MINING_TIMEOUT_NANOS = TimeUnit.MILLISECONDS.toNanos(500);
    /** Janela em que o swing seguinte a um clique direito é tratado como parte do mesmo clique. */
    private static final long RIGHT_CLICK_SWING_NANOS = TimeUnit.MILLISECONDS.toNanos(50);

    private final PereiraPlugin plugin;
    private final Map<UUID, ClickData> data = new HashMap<>();

    public CpsManager(PereiraPlugin plugin) {
        this.plugin = plugin;
    }

    private static final class ClickData {
        final ArrayDeque<Long> clicks = new ArrayDeque<>();
        boolean mining;
        long lastMiningActivity;
        boolean ignoreNextSwing;
        long ignoreSwingSince;
        boolean alerted;
        long lastAlert;
    }

    /** Início de quebra de bloco: conta UM clique e passa a ignorar os swings repetidos. */
    public void onBlockDamageStart(Player player) {
        ClickData d = dataOf(player);
        long now = System.nanoTime();
        d.mining = true;
        d.lastMiningActivity = now;
        registerClick(player, d, now);
    }

    /** O jogador soltou o botão (ou trocou de bloco): fim da quebra contínua. */
    public void onBlockDamageStop(Player player) {
        ClickData d = data.get(player.getUniqueId());
        if (d != null) {
            d.mining = false;
        }
    }

    public void onSwing(Player player) {
        ClickData d = dataOf(player);
        long now = System.nanoTime();

        if (d.ignoreNextSwing) {
            d.ignoreNextSwing = false;
            if (now - d.ignoreSwingSince <= RIGHT_CLICK_SWING_NANOS) {
                return; // swing que acompanha um clique direito já contado
            }
        }
        if (d.mining) {
            if (now - d.lastMiningActivity <= MINING_TIMEOUT_NANOS) {
                d.lastMiningActivity = now;
                return; // swing repetido enquanto mantém o botão pressionado no bloco
            }
            d.mining = false;
        }
        registerClick(player, d, now);
    }

    public void onRightClick(Player player) {
        ClickData d = dataOf(player);
        long now = System.nanoTime();
        d.ignoreNextSwing = true;
        d.ignoreSwingSince = now;
        registerClick(player, d, now);
    }

    /** CPS atual (cliques nos últimos 1000 ms). */
    public int getCps(UUID uuid) {
        ClickData d = data.get(uuid);
        if (d == null) {
            return 0;
        }
        prune(d, System.nanoTime());
        return d.clicks.size();
    }

    /** Remove os dados temporários do jogador (chamar ao sair). */
    public void remove(UUID uuid) {
        data.remove(uuid);
    }

    private ClickData dataOf(Player player) {
        return data.computeIfAbsent(player.getUniqueId(), id -> new ClickData());
    }

    private void registerClick(Player player, ClickData d, long now) {
        d.clicks.addLast(now);
        prune(d, now);

        FileConfiguration config = plugin.getConfig();
        if (!config.getBoolean("cps.ativado", true)) {
            return;
        }
        int cps = d.clicks.size();
        int limit = config.getInt("cps.limite", 20);
        if (cps <= limit) {
            return;
        }
        long interval = TimeUnit.SECONDS.toNanos(Math.max(1L, config.getLong("cps.intervalo-alertas-segundos", 5L)));
        if (d.alerted && now - d.lastAlert < interval) {
            return;
        }
        d.alerted = true;
        d.lastAlert = now;
        sendAlert(player, cps, limit);
    }

    private void prune(ClickData d, long now) {
        while (!d.clicks.isEmpty() && now - d.clicks.peekFirst() > WINDOW_NANOS) {
            d.clicks.removeFirst();
        }
    }

    private void sendAlert(Player player, int cps, int limit) {
        FileConfiguration config = plugin.getConfig();
        Component message = plugin.getMessages().parse(
                config.getString("cps.mensagem-alerta", "{prefixo}&c{player} &7CPS: &e{cps}"),
                "player", player.getName(),
                "jogador", player.getName(),
                "cps", String.valueOf(cps),
                "limite", String.valueOf(limit));
        if (config.getBoolean("cps.alerta-somente-permissao", false)) {
            Bukkit.broadcast(message, "pereiraplugin.cps.alerta");
        } else {
            Bukkit.broadcast(message);
        }
    }
}
