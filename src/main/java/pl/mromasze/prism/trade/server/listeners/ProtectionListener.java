package pl.mromasze.prism.trade.server.listeners;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import pl.mromasze.prism.trade.server.AuthPlugin;
import pl.mromasze.prism.trade.server.managers.ChestProtectionManager;
import pl.mromasze.prism.trade.server.managers.ChestProtectionManager.ChestAction;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class ProtectionListener implements Listener {

    private final AuthPlugin plugin;

    public ProtectionListener(AuthPlugin plugin) {
        this.plugin = plugin;
    }

    private boolean isProtectable(Block block) {
        return block.getType() == Material.CHEST ||
               block.getType() == Material.TRAPPED_CHEST ||
               block.getType() == Material.BARREL ||
               block.getType().name().endsWith("SHULKER_BOX");
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onPlace(BlockPlaceEvent event) {
        if (event.isCancelled()) return;
        if (isProtectable(event.getBlock())) {
            plugin.getDatabaseManager().addChestOwner(event.getBlock().getLocation(), event.getPlayer().getUniqueId());
            event.getPlayer().sendMessage(Component.text("Chest protected automatically.", NamedTextColor.GREEN));
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onBreak(BlockBreakEvent event) {
        if (event.isCancelled()) return;
        if (isProtectable(event.getBlock())) {
            List<UUID> owners = plugin.getDatabaseManager().getChestOwners(event.getBlock().getLocation());
            if (!owners.isEmpty()) {
                if (!owners.contains(event.getPlayer().getUniqueId()) && !event.getPlayer().hasPermission("simpleauth.admin")) {
                    event.setCancelled(true);
                    event.getPlayer().sendMessage(Component.text("This chest is protected.", NamedTextColor.RED));
                } else {
                    plugin.getDatabaseManager().deleteChestProtection(event.getBlock().getLocation());
                    event.getPlayer().sendMessage(Component.text("Chest protection removed.", NamedTextColor.GREEN));
                }
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onInteract(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK && event.getAction() != Action.LEFT_CLICK_BLOCK) return;
        if (event.getClickedBlock() == null) return;

        Block block = event.getClickedBlock();
        if (!isProtectable(block)) return;

        Player player = event.getPlayer();
        ChestAction action = plugin.getChestProtectionManager().getPendingAction(player.getUniqueId());

        // Handle Pending Actions
        if (action != null && event.getAction() == Action.LEFT_CLICK_BLOCK) {
            event.setCancelled(true); // Don't punch the chest
            List<UUID> owners = plugin.getDatabaseManager().getChestOwners(block.getLocation());
            
            // Check ownership before modifying (unless admin)
            if (!owners.contains(player.getUniqueId()) && !player.hasPermission("simpleauth.admin") && action.type != ChestProtectionManager.ActionType.INFO) {
                 player.sendMessage(Component.text("You must be an owner to modify this chest.", NamedTextColor.RED));
                 plugin.getChestProtectionManager().removePendingAction(player.getUniqueId());
                 return;
            }

            switch (action.type) {
                case ADD_OWNER:
                    if (owners.contains(action.targetPlayer)) {
                         player.sendMessage(Component.text("Player is already an owner.", NamedTextColor.RED));
                    } else {
                        plugin.getDatabaseManager().addChestOwner(block.getLocation(), action.targetPlayer);
                        String name = plugin.getDatabaseManager().getUsername(action.targetPlayer);
                        player.sendMessage(Component.text("Added " + (name != null ? name : "unknown") + " to chest.", NamedTextColor.GREEN));
                    }
                    break;
                case REMOVE_OWNER:
                    if (!owners.contains(action.targetPlayer)) {
                        player.sendMessage(Component.text("Player is not an owner.", NamedTextColor.RED));
                    } else {
                        plugin.getDatabaseManager().removeChestOwner(block.getLocation(), action.targetPlayer);
                        String name = plugin.getDatabaseManager().getUsername(action.targetPlayer);
                        player.sendMessage(Component.text("Removed " + (name != null ? name : "unknown") + " from chest.", NamedTextColor.GREEN));
                    }
                    break;
                case INFO:
                    if (owners.isEmpty()) {
                        player.sendMessage(Component.text("This chest is not protected.", NamedTextColor.YELLOW));
                    } else {
                        List<String> names = owners.stream()
                                .map(uuid -> plugin.getDatabaseManager().getUsername(uuid))
                                .map(name -> name != null ? name : "Unknown")
                                .collect(Collectors.toList());
                        player.sendMessage(Component.text("Owners: " + String.join(", ", names), NamedTextColor.GOLD));
                    }
                    break;
            }
            plugin.getChestProtectionManager().removePendingAction(player.getUniqueId());
            return;
        }

        // Handle Access Control
        // Only check right click (opening)
        if (event.getAction() == Action.RIGHT_CLICK_BLOCK) {
            List<UUID> owners = plugin.getDatabaseManager().getChestOwners(block.getLocation());
            if (!owners.isEmpty()) {
                if (!owners.contains(player.getUniqueId()) && !player.hasPermission("simpleauth.admin")) {
                    event.setCancelled(true);
                    player.sendMessage(Component.text("This chest is locked.", NamedTextColor.RED));
                }
            }
        }
    }
}