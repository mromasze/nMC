package pl.mromasze.prism.trade.server.commands;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import pl.mromasze.prism.trade.server.AuthPlugin;

public class SpawnCommand implements CommandExecutor {

    private final AuthPlugin plugin;

    public SpawnCommand(AuthPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(Component.text("Only players can use this command.", NamedTextColor.RED));
            return true;
        }

        Player player = (Player) sender;
        Location spawn = plugin.getConfigManager().getSpawn();

        if (spawn == null) {
            player.sendMessage(Component.text("Spawn location is not set.", NamedTextColor.RED));
            return true;
        }

        player.teleport(spawn);
        player.sendMessage(Component.text("Teleported to spawn.", NamedTextColor.GREEN));
        return true;
    }
}