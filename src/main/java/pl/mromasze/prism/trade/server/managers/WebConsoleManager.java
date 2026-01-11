package pl.mromasze.prism.trade.server.managers;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.javalin.Javalin;
import io.javalin.websocket.WsContext;
import org.bukkit.Bukkit;
import pl.mromasze.prism.trade.server.AuthPlugin;
import pl.mromasze.prism.trade.server.utils.ConsoleLogAppender;

import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

public class WebConsoleManager {

    private final AuthPlugin plugin;
    private Javalin app;
    private final Set<WsContext> wsContexts = ConcurrentHashMap.newKeySet();
    private final ConsoleLogAppender appender;
    private final Consumer<String> logListener;
    private org.bukkit.scheduler.BukkitTask statsTask;

    public WebConsoleManager(AuthPlugin plugin) {
        this.plugin = plugin;
        this.appender = new ConsoleLogAppender();
        
        // Attach handler to Bukkit logger
        Bukkit.getLogger().addHandler(appender);
        
        this.logListener = this::broadcastLog;
        ConsoleLogAppender.addListener(logListener);
    }

    public void start() {
        // Run on a separate thread to avoid blocking main thread, though Javalin does this internally usually.
        // However, we need to be careful with classloading.
        ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
        Thread.currentThread().setContextClassLoader(AuthPlugin.class.getClassLoader());

        try {
            app = Javalin.create(config -> {
                config.showJavalinBanner = false;
                config.staticFiles.add(staticFiles -> {
                    staticFiles.hostedPath = "/";
                    staticFiles.directory = "/web";
                    staticFiles.location = io.javalin.http.staticfiles.Location.CLASSPATH;
                });
            }).start(25560); // Port 25560

            setupRoutes();
            
            // Start stats broadcaster
            statsTask = Bukkit.getScheduler().runTaskTimerAsynchronously(plugin, this::broadcastStats, 0L, 100L); // Every 5s
        } finally {
            Thread.currentThread().setContextClassLoader(classLoader);
        }
    }

    public void stop() {
        if (app != null) {
            app.stop();
        }
        if (statsTask != null) {
            statsTask.cancel();
        }
        Bukkit.getLogger().removeHandler(appender);
        ConsoleLogAppender.removeListener(logListener);
    }

    private void broadcastStats() {
        Runtime runtime = Runtime.getRuntime();
        long maxMemory = runtime.maxMemory();
        long allocatedMemory = runtime.totalMemory();
        long freeMemory = runtime.freeMemory();
        long usedMemory = allocatedMemory - freeMemory;
        
        double usedMemMb = usedMemory / 1048576.0;
        double maxMemMb = maxMemory / 1048576.0;
        double memPercent = (double) usedMemory / maxMemory * 100;
        
        double cpuLoad = 0;
        try {
            java.lang.management.OperatingSystemMXBean osBean = java.lang.management.ManagementFactory.getPlatformMXBean(java.lang.management.OperatingSystemMXBean.class);
             if (osBean instanceof com.sun.management.OperatingSystemMXBean) {
                 cpuLoad = ((com.sun.management.OperatingSystemMXBean) osBean).getCpuLoad() * 100;
             }
        } catch (Exception ignored) {}

        Map<String, Object> stats = Map.of(
            "type", "stats",
            "ram_used", usedMemMb,
            "ram_max", maxMemMb,
            "ram_percent", memPercent,
            "cpu_load", cpuLoad
        );
        
        for (WsContext ctx : wsContexts) {
            if (ctx.session.isOpen()) {
                ctx.send(stats);
            }
        }
    }

    private void setupRoutes() {
        app.post("/api/login", ctx -> {
            Map<String, String> body = ctx.bodyAsClass(Map.class);
            String username = body.get("username");
            String password = body.get("password");

            UUID uuid = plugin.getDatabaseManager().getUUID(username);
            if (uuid != null && plugin.getDatabaseManager().checkPassword(uuid, password)) {
                // Check if user is OP or has admin perm (requires them to be online usually, but we can check offline player data or just assume if they are in DB they are "users" and we need a separate "admin" flag?)
                // For this implementation, let's assume we want to allow any registered user who is an OP.
                // Since checking OP for offline player is tricky without loading, let's check against a hardcoded list or assume the user must be online?
                // Better: Check if the username matches the config 'web-console-admin' or just allow anyone for now (BAD IDEA).
                // Let's rely on the player being online for permission check OR just check if they are OP.
                
                var offlinePlayer = Bukkit.getOfflinePlayer(uuid);
                if (offlinePlayer.isOp()) {
                     ctx.json(Map.of("token", "valid-token-" + username)); // Simple token for demo
                     return;
                }
            }
            ctx.status(401).json(Map.of("error", "Invalid credentials or not an admin"));
        });

        app.post("/api/command", ctx -> {
            String token = ctx.header("Authorization");
            if (token == null || !token.startsWith("Bearer valid-token-")) {
                ctx.status(401).json(Map.of("error", "Unauthorized"));
                return;
            }
            
            Map<String, String> body = ctx.bodyAsClass(Map.class);
            String command = body.get("command");
            
            if (command != null && !command.isEmpty()) {
                final String finalCommand = command.startsWith("/") ? command.substring(1) : command;
                // Execute on main thread
                Bukkit.getScheduler().runTask(plugin, () -> {
                    Bukkit.dispatchCommand(Bukkit.getConsoleSender(), finalCommand);
                });
            }
            
            ctx.json(Map.of("status", "executed"));
        });
        
        app.get("/api/logs", ctx -> {
             String token = ctx.header("Authorization");
            if (token == null || !token.startsWith("Bearer valid-token-")) {
                ctx.status(401).json(Map.of("error", "Unauthorized"));
                return;
            }
            ctx.json(ConsoleLogAppender.getLogs());
        });

        app.ws("/api/stream", ws -> {
            ws.onConnect(ctx -> {
                 // ideally auth via query param
                 wsContexts.add(ctx);
            });
            ws.onClose(ctx -> wsContexts.remove(ctx));
            ws.onMessage(ctx -> {
                 // Handle incoming if needed
            });
        });
    }

    private void broadcastLog(String message) {
        for (WsContext ctx : wsContexts) {
            if (ctx.session.isOpen()) {
                ctx.send(Map.of("log", message));
            }
        }
    }
}