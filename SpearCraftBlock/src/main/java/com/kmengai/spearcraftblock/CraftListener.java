package com.kmengai.spearcraftblock;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.CraftItemEvent;
import org.bukkit.event.inventory.PrepareItemCraftEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;

public class CraftListener implements Listener {

    private final SpearCraftBlockPlugin plugin;

    public CraftListener(SpearCraftBlockPlugin plugin) {
        this.plugin = plugin;
    }

    /**
     * Clears the crafting result before the player sees it, so the slot
     * appears empty and no item can be taken out.
     */
    @EventHandler(priority = EventPriority.HIGH)
    public void onPrepare(PrepareItemCraftEvent event) {
        ItemStack result = event.getInventory().getResult();
        if (result == null) return;

        if (isSpear(result)) {
            // Check if any viewer has bypass permission; if all viewers do, allow it.
            boolean allBypass = event.getViewers().stream()
                    .filter(h -> h instanceof Player)
                    .map(h -> (Player) h)
                    .allMatch(p -> p.hasPermission("spearcraftblock.bypass"));

            if (!allBypass) {
                event.getInventory().setResult(null);
            }
        }
    }

    /**
     * Safety net: cancel the event if a spear somehow ends up crafted
     * (e.g. shift-click bulk crafting that bypasses PrepareItemCraftEvent clearing).
     */
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onCraft(CraftItemEvent event) {
        ItemStack result = event.getRecipe().getResult();
        if (!isSpear(result)) return;

        if (event.getWhoClicked() instanceof Player player) {
            if (player.hasPermission("spearcraftblock.bypass")) return;
        }

        event.setCancelled(true);

        if (event.getWhoClicked() instanceof Player player) {
            String msg = plugin.getConfig().getString("deny-message", "&cYou cannot craft a spear!");
            player.sendMessage(SpearCraftBlockPlugin.colorize(msg));
        }
    }

    // -----------------------------------------------------------------------

    private boolean isSpear(ItemStack item) {
        if (item == null) return false;
        return isBlockedByName(item) || isBlockedByMaterial(item);
    }

    private boolean isBlockedByName(ItemStack item) {
        if (!plugin.getConfig().getBoolean("block-by-name", true)) return false;
        ItemMeta meta = item.getItemMeta();
        if (meta == null || !meta.hasDisplayName()) return false;
        return meta.getDisplayName().toLowerCase().contains("spear");
    }

    private boolean isBlockedByMaterial(ItemStack item) {
        List<String> blocked = plugin.getConfig().getStringList("blocked-materials");
        return blocked.stream()
                .anyMatch(mat -> mat.equalsIgnoreCase(item.getType().name()));
    }
}
