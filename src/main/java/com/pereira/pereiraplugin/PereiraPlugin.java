package com.pereira.pereiraplugin;

import com.pereira.pereiraplugin.command.AdmCommand;
import com.pereira.pereiraplugin.command.ClearInvCommand;
import com.pereira.pereiraplugin.command.EfeitosCommand;
import com.pereira.pereiraplugin.command.FlyCommand;
import com.pereira.pereiraplugin.command.GameModeCommand;
import com.pereira.pereiraplugin.command.HealCommand;
import com.pereira.pereiraplugin.command.KitCommand;
import com.pereira.pereiraplugin.command.LimpaCommand;
import com.pereira.pereiraplugin.command.PinfoCommand;
import com.pereira.pereiraplugin.command.SpawnCommand;
import com.pereira.pereiraplugin.listener.AdminListener;
import com.pereira.pereiraplugin.listener.CpsListener;
import com.pereira.pereiraplugin.listener.EffectListener;
import com.pereira.pereiraplugin.listener.PlayerQuitListener;
import com.pereira.pereiraplugin.listener.SpawnJoinListener;
import com.pereira.pereiraplugin.listener.WelcomeListener;
import com.pereira.pereiraplugin.listener.WorldSpawnListener;
import com.pereira.pereiraplugin.manager.AdminManager;
import com.pereira.pereiraplugin.manager.CpsManager;
import com.pereira.pereiraplugin.manager.EffectManager;
import com.pereira.pereiraplugin.manager.MessageManager;
import com.pereira.pereiraplugin.manager.KitManager;
import com.pereira.pereiraplugin.manager.SpawnManager;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.PluginCommand;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Classe principal: apenas inicializa managers, registra listeners e comandos.
 * Toda a regra de negócio fica nos managers, listeners e comandos.
 */
public final class PereiraPlugin extends JavaPlugin {

    private MessageManager messageManager;
    private EffectManager effectManager;
    private SpawnManager spawnManager;
    private AdminManager adminManager;
    private CpsManager cpsManager;
    private KitManager kitManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        messageManager = new MessageManager(this);
        effectManager = new EffectManager(this);
        effectManager.load();
        spawnManager = new SpawnManager(this);
        spawnManager.load();
        adminManager = new AdminManager(this);
        adminManager.load();
        cpsManager = new CpsManager(this);
        kitManager = new KitManager(this);
        kitManager.load();

        registerListeners();
        registerCommands();

        // Segurança caso o plugin seja carregado com jogadores online.
        for (Player player : Bukkit.getOnlinePlayers()) {
            adminManager.restore(player);
        }

        getLogger().info("PereiraPlugin " + getPluginMeta().getVersion() + " habilitado.");
    }

    @Override
    public void onDisable() {
        if (adminManager != null) {
            adminManager.shutdown();
        }
    }

    private void registerListeners() {
        register(new WelcomeListener(this));
        register(new EffectListener(this));
        register(new AdminListener(this));
        register(new SpawnJoinListener(this));
        register(new CpsListener(cpsManager));
        register(new WorldSpawnListener(this));
        register(new PlayerQuitListener(this));
    }

    private void registerCommands() {
        registerCommand("creativo", new GameModeCommand(this, "pereiraplugin.creativo",
                GameMode.CREATIVE, "gamemode-criativo"));
        registerCommand("gmc", new GameModeCommand(this, "pereiraplugin.gamemode",
                GameMode.CREATIVE, "gamemode-criativo"));
        registerCommand("gms", new GameModeCommand(this, "pereiraplugin.gamemode",
                GameMode.SURVIVAL, "gamemode-sobrevivencia"));
        registerCommand("adm", new AdmCommand(this));
        registerCommand("efeitos", new EfeitosCommand(this));
        registerCommand("limpa", new LimpaCommand(this));
        registerCommand("spawn", new SpawnCommand(this));
        registerCommand("heal", new HealCommand(this));
        registerCommand("fly", new FlyCommand(this));
        registerCommand("pinfo", new PinfoCommand(this));
        registerCommand("kit", new KitCommand(this));
        registerCommand("clearinv", new ClearInvCommand(this));
    }

    private void register(Listener listener) {
        getServer().getPluginManager().registerEvents(listener, this);
    }

    private void registerCommand(String name, CommandExecutor executor) {
        PluginCommand command = getCommand(name);
        if (command == null) {
            getLogger().severe("Comando '" + name + "' não está declarado no plugin.yml.");
            return;
        }
        command.setExecutor(executor);
    }

    public MessageManager getMessages() {
        return messageManager;
    }

    public EffectManager getEffectManager() {
        return effectManager;
    }

    public SpawnManager getSpawnManager() {
        return spawnManager;
    }

    public AdminManager getAdminManager() {
        return adminManager;
    }

    public CpsManager getCpsManager() {
        return cpsManager;
    }

    public KitManager getKitManager() {
        return kitManager;
    }
}
