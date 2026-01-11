package pl.mromasze.prism.trade.server.commands;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import pl.mromasze.prism.trade.server.AuthPlugin;

import java.util.List;

public class HomeCommand implements CommandExecutor {

    private final AuthPlugin plugin;

    public HomeCommand(AuthPlugin plugin) {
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
            List<String> homes = plugin.getDatabaseManager().getHomeNames(player.getUniqueId());
            if (homes.isEmpty()) {
                player.sendMessage(Component.text("You have no homes set.", NamedTextColor.YELLOW));
            } else {
                player.sendMessage(Component.text("Your homes: " + String.join(", ", homes), NamedTextColor.GREEN));
            }
            return true;
        }

        String name = args[0];
        Location home = plugin.getDatabaseManager().getHome(player.getUniqueId(), name);

        if (home == null) {
            player.sendMessage(Component.text("Home '" + name + "' not found.", NamedTextColor.RED));
            return true;
        }

        player.teleport(home);
        player.sendMessage(Component.text("Teleported to home '" + name + "'.", NamedTextColor.GREEN));
        return true;
    }
}