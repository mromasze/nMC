package pl.mromasze.prism.trade.server.commands;

import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import pl.mromasze.prism.trade.server.AuthPlugin;
import pl.mromasze.prism.trade.server.managers.VoteManager;

public class SleepCommand implements CommandExecutor {

    private final AuthPlugin plugin;

    public SleepCommand(AuthPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can use this command.");
            return true;
        }

        VoteManager voteManager = plugin.getVoteManager();
        if (voteManager.isVoteActive() && voteManager.getCurrentVoteType() == VoteManager.VoteType.NIGHT) {
            voteManager.handlePlayerVote(player);
        } else {
            player.sendMessage(plugin.getConfigManager().getMessage("no_vote_active"));
        }

        return true;
    }
}
