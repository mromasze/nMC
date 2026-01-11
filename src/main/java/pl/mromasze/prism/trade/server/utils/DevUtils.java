package pl.mromasze.prism.trade.server.utils;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import pl.mromasze.prism.trade.server.AuthPlugin;

import java.util.ArrayList;
import java.util.List;

public class DevUtils {

    public static final String XP_KEY = "dev_xp_bottle";

    public static List<ItemStack> getDevKit(AuthPlugin plugin) {
        List<ItemStack> items = new ArrayList<>();

        // Armor
        items.add(createArmor(Material.DIAMOND_HELMET));
        items.add(createArmor(Material.DIAMOND_CHESTPLATE));
        items.add(createArmor(Material.DIAMOND_LEGGINGS));
        items.add(createArmor(Material.DIAMOND_BOOTS));

        // Pickaxe: Eff 6, Fort 3, Unb 3
        ItemStack pick = new ItemStack(Material.DIAMOND_PICKAXE);
        ItemMeta pickMeta = pick.getItemMeta();
        pickMeta.addEnchant(Enchantment.EFFICIENCY, 6, true); // Unsafe for lvl 6
        pickMeta.addEnchant(Enchantment.FORTUNE, 3, true);
        pickMeta.addEnchant(Enchantment.UNBREAKING, 3, true);
        pick.setItemMeta(pickMeta);
        items.add(pick);

        // Sword: Sharp 5, Fire 2
        ItemStack sword = new ItemStack(Material.DIAMOND_SWORD);
        ItemMeta swordMeta = sword.getItemMeta();
        swordMeta.addEnchant(Enchantment.SHARPNESS, 5, true);
        swordMeta.addEnchant(Enchantment.FIRE_ASPECT, 2, true);
        sword.setItemMeta(swordMeta);
        items.add(sword);

        // Bow: Power 5, Punch 3, Infinity
        ItemStack bow = new ItemStack(Material.BOW);
        ItemMeta bowMeta = bow.getItemMeta();
        bowMeta.addEnchant(Enchantment.POWER, 5, true);
        bowMeta.addEnchant(Enchantment.PUNCH, 3, true); // Unsafe for lvl 3
        bowMeta.addEnchant(Enchantment.INFINITY, 1, true);
        bow.setItemMeta(bowMeta);
        items.add(bow);
        
        // Arrow for infinity bow
        items.add(new ItemStack(Material.ARROW));

        // Diamonds
        items.add(new ItemStack(Material.DIAMOND, 64));

        // XP Bottle
        ItemStack bottle = new ItemStack(Material.EXPERIENCE_BOTTLE);
        ItemMeta bottleMeta = bottle.getItemMeta();
        bottleMeta.displayName(Component.text("Dev Essence", NamedTextColor.LIGHT_PURPLE));
        bottleMeta.getPersistentDataContainer().set(
                new NamespacedKey(plugin, XP_KEY),
                PersistentDataType.STRING,
                "true"
        );
        List<Component> lore = new ArrayList<>();
        lore.add(Component.text("Grants 150 Levels", NamedTextColor.GRAY));
        bottleMeta.lore(lore);
        bottle.setItemMeta(bottleMeta);
        items.add(bottle);

        return items;
    }

    private static ItemStack createArmor(Material mat) {
        ItemStack item = new ItemStack(mat);
        ItemMeta meta = item.getItemMeta();
        meta.addEnchant(Enchantment.PROTECTION, 4, true);
        meta.addEnchant(Enchantment.UNBREAKING, 3, true);
        item.setItemMeta(meta);
        return item;
    }
}
