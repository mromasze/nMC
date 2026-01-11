package pl.mromasze.prism.trade.server.managers;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;
import pl.mromasze.prism.trade.server.AuthPlugin;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class TpaManager {

    private final AuthPlugin plugin;
    // Map<ReceiverUUID, SenderUUID> - stores who requested to tp to whom
    private final Map<UUID, UUID> requests = new HashMap<>();
    // Map<ReceiverUUID, TaskID> - stores the timeout task
    private final Map<UUID, BukkitTask> requestTasks = new HashMap<>();

    public TpaManager(AuthPlugin plugin) {
        this.plugin = plugin;
    }

    public void sendRequest(Player sender, Player receiver) {
        UUID senderId = sender.getUniqueId();
        UUID receiverId = receiver.getUniqueId();

        // Cancel previous request if exists
        if (requests.containsKey(receiverId)) {
             cancelRequest(receiverId);
        }

        requests.put(receiverId, senderId);
        
        int timeout = plugin.getConfigManager().getInt("settings.tpa_timeout");
        BukkitTask task = Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (requests.containsKey(receiverId) && requests.get(receiverId).equals(senderId)) {
                requests.remove(receiverId);
                requestTasks.remove(receiverId);
                Player s = Bukkit.getPlayer(senderId);
                if (s != null) {
                    s.sendMessage(plugin.getConfigManager().getMessage("tpa_expired"));
                }
            }
        }, timeout * 20L);
        
        requestTasks.put(receiverId, task);

        sender.sendMessage(plugin.getConfigManager().getMessage("tpa_sent", "%player%", receiver.getName()));
        receiver.sendMessage(plugin.getConfigManager().getMessage("tpa_received", "%player%", sender.getName()));
    }

    public void acceptRequest(Player receiver) {
        UUID receiverId = receiver.getUniqueId();
        
        if (!requests.containsKey(receiverId)) {
            receiver.sendMessage(plugin.getConfigManager().getMessage("tpa_no_request"));
            return;
        }

        UUID senderId = requests.get(receiverId);
        Player sender = Bukkit.getPlayer(senderId);

        cancelRequest(receiverId); // Remove request

        if (sender != null && sender.isOnline()) {
            sender.teleport(receiver);
            sender.sendMessage(plugin.getConfigManager().getMessage("tpa_accepted_sender"));
            receiver.sendMessage(plugin.getConfigManager().getMessage("tpa_accepted_receiver"));
        } else {
             receiver.sendMessage(plugin.getConfigManager().getMessage("tpa_player_not_found"));
        }
    }

    public void denyRequest(Player receiver) {
        UUID receiverId = receiver.getUniqueId();

        if (!requests.containsKey(receiverId)) {
            receiver.sendMessage(plugin.getConfigManager().getMessage("tpa_no_request"));
            return;
        }

        UUID senderId = requests.get(receiverId);
        Player sender = Bukkit.getPlayer(senderId);

        cancelRequest(receiverId);

        receiver.sendMessage(plugin.getConfigManager().getMessage("tpa_denied_receiver"));
        if (sender != null && sender.isOnline()) {
            sender.sendMessage(plugin.getConfigManager().getMessage("tpa_denied_sender"));
        }
    }

    private void cancelRequest(UUID receiverId) {
        requests.remove(receiverId);
        if (requestTasks.containsKey(receiverId)) {
            requestTasks.get(receiverId).cancel();
            requestTasks.remove(receiverId);
        }
    }
}
