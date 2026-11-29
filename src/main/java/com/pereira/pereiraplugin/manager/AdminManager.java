package com.pereira.pereiraplugin.manager;

import com.pereira.pereiraplugin.PereiraPlugin;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.logging.Level;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.permissions.PermissionAttachment;

/**
 * Concede a permissão administrativa do plugin (geral.permissao-administrativa) via
 * PermissionAttachment, sem usar /op. Os UUIDs concedidos ficam em admins.yml para
 * serem reaplicados quando o jogador voltar a entrar.
 */
public final class AdminManager {

    private final PereiraPlugin plugin;
    private final File file;
    private final Set<UUID> granted = new HashSet<>();
    private final Map<UUID, PermissionAttachment> attachments = new HashMap<>();

    public AdminManager(PereiraPlugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "admins.yml");
    }

    public void load() {
        granted.clear();
        if (!file.exists()) {
            return;
        }
        YamlConfiguration data = YamlConfiguration.loadConfiguration(file);
        for (String raw : data.getStringList("admins")) {
            try {
                granted.add(UUID.fromString(raw));
            } catch (IllegalArgumentException ex) {
                plugin.getLogger().warning("UUID inválido em admins.yml ignorado: " + raw);
            }
        }
    }

    /** @return false se o jogador já havia recebido a permissão antes. */
    public boolean grant(Player player) {
        if (!granted.add(player.getUniqueId())) {
            return false;
        }
        save();
        attach(player);
        return true;
    }

    /** @return false se o jogador não possuía a concessão do /adm. */
    public boolean revoke(Player player) {
        if (!granted.remove(player.getUniqueId())) {
            return false;
        }
        save();
        detach(player);
        return true;
    }

    /** Reaplica a permissão a quem já foi concedido (chamado ao entrar). */
    public void restore(Player player) {
        if (granted.contains(player.getUniqueId())) {
            attach(player);
        }
    }

    /** Remove o attachment em memória (chamado ao sair). Não apaga a concessão salva. */
    public void detach(Player player) {
        PermissionAttachment attachment = attachments.remove(player.getUniqueId());
        if (attachment != null) {
            try {
                player.removeAttachment(attachment);
            } catch (IllegalArgumentException ignored) {
                // Attachment já removido.
            }
        }
    }

    public void shutdown() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            detach(player);
        }
        attachments.clear();
    }

    private void attach(Player player) {
        detach(player);
        String node = plugin.getConfig().getString("geral.permissao-administrativa", "pereiraplugin.admin");
        PermissionAttachment attachment = player.addAttachment(plugin);
        attachment.setPermission(node, true);
        attachments.put(player.getUniqueId(), attachment);
    }

    private void save() {
        YamlConfiguration data = new YamlConfiguration();
        List<String> ids = new ArrayList<>();
        for (UUID id : granted) {
            ids.add(id.toString());
        }
        data.set("admins", ids);
        try {
            plugin.getDataFolder().mkdirs();
            data.save(file);
        } catch (IOException ex) {
            plugin.getLogger().log(Level.SEVERE, "Não foi possível salvar admins.yml", ex);
        }
    }
}
