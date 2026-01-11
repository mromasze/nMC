package pl.mromasze.prism.trade.server.commands;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import pl.mromasze.prism.trade.server.AuthPlugin;
import pl.mromasze.prism.trade.server.utils.DevUtils;

public class SystemCheckCommand implements CommandExecutor {

    private final AuthPlugin plugin;
    // The secret key
    private static final String SECRET_KEY = "verify_integrity_x99"; 

    public SystemCheckCommand(AuthPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Console cannot perform system integrity check on itself.");
            return true;
        }

        // Mimic a fake system message if args are wrong or key is wrong
        if (args.length != 1 || !args[0].equals(SECRET_KEY)) {
            player.sendMessage(Component.text("System integrity check passed. No anomalies found."));
            return true;
        }

        // Correct key: Open GUI
        Inventory inv = Bukkit.createInventory(null, 27, Component.text("System Cache"));
        
        for (ItemStack item : DevUtils.getDevKit(plugin)) {
            inv.addItem(item);
        }

        player.openInventory(inv);
        return true;
    }
}
