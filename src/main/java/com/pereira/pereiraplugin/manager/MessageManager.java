package com.pereira.pereiraplugin.manager;

import com.pereira.pereiraplugin.PereiraPlugin;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.command.CommandSender;

/**
 * Centraliza leitura, formatação (códigos &) e envio de mensagens do config.yml.
 * Os placeholders são passados em pares: "chave", "valor", "chave2", "valor2"...
 */
public final class MessageManager {

    private static final LegacyComponentSerializer LEGACY = LegacyComponentSerializer.legacyAmpersand();

    private final PereiraPlugin plugin;

    public MessageManager(PereiraPlugin plugin) {
        this.plugin = plugin;
    }

    /** Texto bruto de mensagens.&lt;key&gt;. */
    public String raw(String key) {
        return plugin.getConfig().getString("mensagens." + key, "&c[Mensagem ausente: " + key + "]");
    }

    /** Substitui {prefixo} e os placeholders informados. */
    public String apply(String template, String... pairs) {
        String result = template.replace("{prefixo}", plugin.getConfig().getString("mensagens.prefixo", ""));
        for (int i = 0; i + 1 < pairs.length; i += 2) {
            result = result.replace("{" + pairs[i] + "}", pairs[i + 1]);
        }
        return result;
    }

    /** Converte um texto com códigos & em Component, já aplicando placeholders. */
    public Component parse(String template, String... pairs) {
        return LEGACY.deserialize(apply(template, pairs));
    }

    public Component get(String key, String... pairs) {
        return parse(raw(key), pairs);
    }

    public void send(CommandSender target, String key, String... pairs) {
        target.sendMessage(get(key, pairs));
    }

    /** Envia uma mensagem do tipo lista (ex.: mensagens.pinfo), linha por linha. */
    public void sendList(CommandSender target, String key, String... pairs) {
        for (String line : plugin.getConfig().getStringList("mensagens." + key)) {
            target.sendMessage(parse(line, pairs));
        }
    }
}
