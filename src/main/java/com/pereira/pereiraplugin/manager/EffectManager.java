package com.pereira.pereiraplugin.manager;

import com.pereira.pereiraplugin.PereiraPlugin;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

/** Única fonte de verdade para aplicar e remover efeitos (usado por entrada, /efeitos e /limpa). */
public final class EffectManager {

    private final PereiraPlugin plugin;
    private List<PotionEffect> effects = List.of();

    public EffectManager(PereiraPlugin plugin) {
        this.plugin = plugin;
    }

    /** Lê efeitos.lista do config.yml. Entradas inválidas são ignoradas com aviso no console. */
    public void load() {
        List<PotionEffect> loaded = new ArrayList<>();
        ConfigurationSection list = plugin.getConfig().getConfigurationSection("efeitos.lista");
        if (list != null) {
            for (String id : list.getKeys(false)) {
                ConfigurationSection section = list.getConfigurationSection(id);
                if (section == null) {
                    plugin.getLogger().warning("Efeito '" + id + "' ignorado: formato inválido.");
                    continue;
                }
                PotionEffect effect = buildEffect(id, section);
                if (effect != null) {
                    loaded.add(effect);
                }
            }
        }
        effects = List.copyOf(loaded);
        plugin.getLogger().info(effects.size() + " efeito(s) carregado(s) do config.yml.");
    }

    private PotionEffect buildEffect(String id, ConfigurationSection section) {
        NamespacedKey key = NamespacedKey.fromString(id.toLowerCase(Locale.ROOT));
        PotionEffectType type = key == null ? null : PotionEffectType.getByKey(key);
        if (type == null) {
            plugin.getLogger().warning("Efeito '" + id + "' ignorado: tipo desconhecido.");
            return null;
        }
        int seconds = section.getInt("duracao", -1);
        int duration = seconds < 0 ? PotionEffect.INFINITE_DURATION : seconds * 20;
        int amplifier = Math.max(0, section.getInt("amplificador", 0));
        boolean ambient = section.getBoolean("ambiente", false);
        boolean particles = section.getBoolean("particulas", true);
        boolean icon = section.getBoolean("icone", true);
        return new PotionEffect(type, duration, amplifier, ambient, particles, icon);
    }

    /** Aplica os efeitos configurados ao jogador. Retorna quantos foram aplicados. */
    public int apply(Player player) {
        int applied = 0;
        for (PotionEffect effect : effects) {
            if (player.addPotionEffect(effect)) {
                applied++;
            }
        }
        return applied;
    }

    /** Remove todos os efeitos ativos do jogador informado. Retorna quantos foram removidos. */
    public int clear(Player player) {
        int removed = 0;
        for (PotionEffect active : new ArrayList<>(player.getActivePotionEffects())) {
            player.removePotionEffect(active.getType());
            removed++;
        }
        return removed;
    }
}
