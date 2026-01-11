package pl.mromasze.prism.trade.server.commands;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import pl.mromasze.prism.trade.server.AuthPlugin;
import pl.mromasze.prism.trade.server.managers.ChestProtectionManager;

import java.util.UUID;

public class ChestCommand implements CommandExecutor {

    private final AuthPlugin plugin;

    public ChestCommand(AuthPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(Component.text("Only players can use this command.", NamedTextColor.RED));
            return true;
        }

        Player player = (Player) sender;

        if (args.length == 0) {
            sendHelp(player);
            return true;
        }

        String subCommand = args[0].toLowerCase();

        switch (subCommand) {
            case "add":
                if (args.length != 2) {
                    player.sendMessage(Component.text("Usage: /chest add <player>", NamedTextColor.RED));
                    return true;
                }
                handleAdd(player, args[1]);
                break;
            case "remove":
                if (args.length != 2) {
                    player.sendMessage(Component.text("Usage: /chest remove <player>", NamedTextColor.RED));
                    return true;
                }
                handleRemove(player, args[1]);
                break;
            case "info":
                handleInfo(player);
                break;
            default:
                sendHelp(player);
                break;
        }

        return true;
    }

    private void handleAdd(Player player, String targetName) {
        UUID targetUUID = plugin.getDatabaseManager().getUUID(targetName);
        if (targetUUID == null) {
            player.sendMessage(Component.text("Player '" + targetName + "' not found in database.", NamedTextColor.RED));
            return;
        }

        plugin.getChestProtectionManager().setPendingAction(player.getUniqueId(), ChestProtectionManager.ActionType.ADD_OWNER, targetUUID);
        player.sendMessage(Component.text("Click on a chest to add " + targetName + " as an owner.", NamedTextColor.GREEN));
    }

    private void handleRemove(Player player, String targetName) {
        UUID targetUUID = plugin.getDatabaseManager().getUUID(targetName);
        if (targetUUID == null) {
            player.sendMessage(Component.text("Player '" + targetName + "' not found in database.", NamedTextColor.RED));
            return;
        }

        plugin.getChestProtectionManager().setPendingAction(player.getUniqueId(), ChestProtectionManager.ActionType.REMOVE_OWNER, targetUUID);
        player.sendMessage(Component.text("Click on a chest to remove " + targetName + " from owners.", NamedTextColor.GREEN));
    }

    private void handleInfo(Player player) {
        plugin.getChestProtectionManager().setPendingAction(player.getUniqueId(), ChestProtectionManager.ActionType.INFO, null);
        player.sendMessage(Component.text("Click on a chest to see its owners.", NamedTextColor.GREEN));
    }

    private void sendHelp(Player player) {
        player.sendMessage(Component.text("Chest Protection Commands:", NamedTextColor.GOLD));
        player.sendMessage(Component.text("/chest add <player> - Add an owner to a chest", NamedTextColor.YELLOW));
        player.sendMessage(Component.text("/chest remove <player> - Remove an owner from a chest", NamedTextColor.YELLOW));
        player.sendMessage(Component.text("/chest info - View chest owners", NamedTextColor.YELLOW));
    }
}