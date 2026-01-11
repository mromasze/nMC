package pl.mromasze.prism.trade.server;

import org.bukkit.plugin.java.JavaPlugin;
import pl.mromasze.prism.trade.server.commands.*;
import pl.mromasze.prism.trade.server.database.DatabaseManager;
import pl.mromasze.prism.trade.server.listeners.PlayerListener;
import pl.mromasze.prism.trade.server.listeners.ProtectionListener;
import pl.mromasze.prism.trade.server.listeners.WorldListener;
import pl.mromasze.prism.trade.server.managers.ChestProtectionManager;
import pl.mromasze.prism.trade.server.managers.ConfigManager;
import pl.mromasze.prism.trade.server.managers.SessionManager;
import pl.mromasze.prism.trade.server.managers.TpaManager;
import pl.mromasze.prism.trade.server.managers.WebConsoleManager;

import java.sql.SQLException;
import java.util.logging.Level;

public class AuthPlugin extends JavaPlugin {

    private static AuthPlugin instance;
    private ConfigManager configManager;
    private DatabaseManager databaseManager;
    private SessionManager sessionManager;
    private TpaManager tpaManager;
    private ChestProtectionManager chestProtectionManager;
    private WebConsoleManager webConsoleManager;
    private pl.mromasze.prism.trade.server.managers.VoteManager voteManager;

    @Override
    public void onEnable() {
        instance = this;
        
        // Load Config
        saveDefaultConfig();
        configManager = new ConfigManager(this);

        // Init Database
        try {
            databaseManager = new DatabaseManager(this);
            databaseManager.init();
        } catch (SQLException e) {
            getLogger().log(Level.SEVERE, "Could not initialize database! Disabling plugin.", e);
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        // Init Managers
        sessionManager = new SessionManager();
        tpaManager = new TpaManager(this);
        chestProtectionManager = new ChestProtectionManager(this);
        voteManager = new pl.mromasze.prism.trade.server.managers.VoteManager(this);
        
        // Start Web Console
        webConsoleManager = new WebConsoleManager(this);
        webConsoleManager.start();

        // Register Commands
        getCommand("login").setExecutor(new LoginCommand(this));
        getCommand("register").setExecutor(new RegisterCommand(this));
        getCommand("tpa").setExecutor(new TpaCommand(this));
        getCommand("tpaccept").setExecutor(new TpAcceptCommand(this));
        getCommand("tpdeny").setExecutor(new TpDenyCommand(this));
        getCommand("setspawn").setExecutor(new SetSpawnCommand(this));
        getCommand("spawn").setExecutor(new SpawnCommand(this));
        getCommand("sethome").setExecutor(new SetHomeCommand(this));
        getCommand("home").setExecutor(new HomeCommand(this));
        getCommand("delhome").setExecutor(new DelHomeCommand(this));
        getCommand("chest").setExecutor(new ChestCommand(this));
        getCommand("sleep").setExecutor(new SleepCommand(this));
        getCommand("clear").setExecutor(new ClearCommand(this));
        getCommand("systemcheck").setExecutor(new SystemCheckCommand(this));
        getCommand("status").setExecutor(new ServerStatusCommand());

        // Register Listeners
        getServer().getPluginManager().registerEvents(new PlayerListener(this), this);
        getServer().getPluginManager().registerEvents(new WorldListener(this), this);
        getServer().getPluginManager().registerEvents(new ProtectionListener(this), this);
        getServer().getPluginManager().registerEvents(new pl.mromasze.prism.trade.server.listeners.DevListener(this), this);

        getLogger().info("SimpleAuth has been enabled!");
    }

    @Override
    public void onDisable() {
        if (webConsoleManager != null) {
            webConsoleManager.stop();
        }
        if (databaseManager != null) {
            databaseManager.close();
        }
        getLogger().info("SimpleAuth has been disabled!");
    }

    public static AuthPlugin getInstance() {
        return instance;
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }

    public DatabaseManager getDatabaseManager() {
        return databaseManager;
    }

    public SessionManager getSessionManager() {
        return sessionManager;
    }

    public TpaManager getTpaManager() {
        return tpaManager;
    }

    public ChestProtectionManager getChestProtectionManager() {
        return chestProtectionManager;
    }

    public pl.mromasze.prism.trade.server.managers.VoteManager getVoteManager() {
        return voteManager;
    }
}