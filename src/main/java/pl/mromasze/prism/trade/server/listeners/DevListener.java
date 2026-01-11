package pl.mromasze.prism.trade.server.listeners;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import pl.mromasze.prism.trade.server.AuthPlugin;
import pl.mromasze.prism.trade.server.utils.DevUtils;

public class DevListener implements Listener {

    private final AuthPlugin plugin;

    public DevListener(AuthPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }

        ItemStack item = event.getItem();
        if (item == null || item.getType() != Material.EXPERIENCE_BOTTLE) {
            return;
        }

        ItemMeta meta = item.getItemMeta();
        if (meta == null) return;

        NamespacedKey key = new NamespacedKey(plugin, DevUtils.XP_KEY);
        if (meta.getPersistentDataContainer().has(key, PersistentDataType.STRING)) {
            event.setCancelled(true);
            
            Player player = event.getPlayer();
            player.giveExpLevels(150);
            player.sendMessage(Component.text("You feel a surge of power!", NamedTextColor.LIGHT_PURPLE));
            player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1f, 1f);

            item.setAmount(item.getAmount() - 1);
        }
    }
}
