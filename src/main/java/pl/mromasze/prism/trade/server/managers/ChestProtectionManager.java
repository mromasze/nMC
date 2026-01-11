package pl.mromasze.prism.trade.server.managers;

import org.bukkit.Location;
import pl.mromasze.prism.trade.server.AuthPlugin;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ChestProtectionManager {

    private final AuthPlugin plugin;
    private final Map<UUID, ChestAction> pendingActions = new HashMap<>();

    public ChestProtectionManager(AuthPlugin plugin) {
        this.plugin = plugin;
    }

    public enum ActionType {
        ADD_OWNER,
        REMOVE_OWNER,
        INFO
    }

    public static class ChestAction {
        public final ActionType type;
        public final UUID targetPlayer;

        public ChestAction(ActionType type, UUID targetPlayer) {
            this.type = type;
            this.targetPlayer = targetPlayer;
        }
    }

    public void setPendingAction(UUID player, ActionType type, UUID target) {
        pendingActions.put(player, new ChestAction(type, target));
    }

    public ChestAction getPendingAction(UUID player) {
        return pendingActions.get(player);
    }

    public void removePendingAction(UUID player) {
        pendingActions.remove(player);
    }
}