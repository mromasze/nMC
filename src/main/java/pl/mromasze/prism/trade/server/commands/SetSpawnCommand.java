package pl.mromasze.prism.trade.server.commands;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import pl.mromasze.prism.trade.server.AuthPlugin;

public class SetSpawnCommand implements CommandExecutor {

    private final AuthPlugin plugin;

    public SetSpawnCommand(AuthPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(Component.text("Only players can use this command.", NamedTextColor.RED));
            return true;
        }

        Player player = (Player) sender;
        if (!player.hasPermission("simpleauth.admin") && !player.isOp()) {
            player.sendMessage(Component.text("You do not have permission to use this command.", NamedTextColor.RED));
            return true;
        }

        plugin.getConfigManager().setSpawn(player.getLocation());
        player.sendMessage(Component.text("Spawn location set!", NamedTextColor.GREEN));
        return true;
    }
}