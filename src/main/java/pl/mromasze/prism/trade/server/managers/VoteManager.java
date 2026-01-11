package pl.mromasze.prism.trade.server.managers;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.entity.Player;
import pl.mromasze.prism.trade.server.AuthPlugin;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class VoteManager {

    private final AuthPlugin plugin;
    private final Set<UUID> votes = new HashSet<>();
    private boolean voteActive = false;
    private VoteType currentVoteType = null;
    private boolean nightSkippedForToday = false;
    private boolean rainSkippedForToday = false; // "For today" might mean for this current rain event

    public enum VoteType {
        NIGHT,
        RAIN
    }

    public VoteManager(AuthPlugin plugin) {
        this.plugin = plugin;
        startSchedulers();
    }

    private void startSchedulers() {
        // Check for night every 5 seconds (100 ticks)
        Bukkit.getScheduler().runTaskTimer(plugin, this::checkNight, 100L, 100L);
    }

    private void checkNight() {
        World world = Bukkit.getWorlds().get(0); // Assuming main world is 0 or "world"
        if (world == null) return;

        long time = world.getTime();
        boolean isNight = time >= 13000 && time < 23000;

        if (!isNight) {
            nightSkippedForToday = false; // Reset when it's day
            if (voteActive && currentVoteType == VoteType.NIGHT) {
                endVote(false); // Cancel vote if it turns day naturally
            }
        } else {
            if (!voteActive && !nightSkippedForToday) {
                 startVote(VoteType.NIGHT);
            }
        }
    }

    public void startVote(VoteType type) {
        if (voteActive) return;

        this.voteActive = true;
        this.currentVoteType = type;
        this.votes.clear();

        String msgKey = (type == VoteType.NIGHT) ? "night_start_message" : "rain_start_message";
        Component message = plugin.getConfigManager().getMessage(msgKey);
        
        Bukkit.broadcast(message);
    }

    public void startRainVote() {
        if (!voteActive) {
            startVote(VoteType.RAIN);
        }
    }

    public void handlePlayerVote(Player player) {
        if (!voteActive) {
            player.sendMessage(plugin.getConfigManager().getMessage("no_vote_active"));
            return;
        }

        if (votes.contains(player.getUniqueId())) {
            player.sendMessage(plugin.getConfigManager().getMessage("already_voted"));
            return;
        }

        votes.add(player.getUniqueId());

        double percentage = plugin.getConfig().getDouble("settings.vote_percentage_required", 0.5);
        int onlinePlayers = Bukkit.getOnlinePlayers().size();
        int required = (int) Math.ceil(onlinePlayers * percentage);

        Component tallyMsg = plugin.getConfigManager().getMessage("vote_tally",
                "%votes%", String.valueOf(votes.size()),
                "%required%", String.valueOf(required));
        
        Bukkit.broadcast(tallyMsg);

        if (votes.size() >= required) {
            passVote();
        }
    }

    private void passVote() {
        Bukkit.broadcast(plugin.getConfigManager().getMessage("vote_success"));
        World world = Bukkit.getWorlds().get(0);

        if (currentVoteType == VoteType.NIGHT) {
            if (world != null) world.setTime(0);
            nightSkippedForToday = true;
        } else if (currentVoteType == VoteType.RAIN) {
            if (world != null) {
                world.setStorm(false);
                world.setThundering(false);
            }
            rainSkippedForToday = true;
        }

        endVote(true);
    }

    private void endVote(boolean passed) {
        voteActive = false;
        currentVoteType = null;
        votes.clear();
    }
    
    public boolean isVoteActive() {
        return voteActive;
    }
    
    public VoteType getCurrentVoteType() {
        return currentVoteType;
    }
}
