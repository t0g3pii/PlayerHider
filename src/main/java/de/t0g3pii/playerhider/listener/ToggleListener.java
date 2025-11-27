package de.t0g3pii.playerhider.listener;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;

import java.util.Collections;
import java.util.Set;
import java.util.UUID;

public class ToggleListener implements Listener {

    private final Plugin plugin;
    private final Set<UUID> hiddenMode;
    private final NamespacedKey keyTool;

    public ToggleListener(Plugin plugin, Set<UUID> hiddenMode) {
        this.plugin = plugin;
        this.hiddenMode = hiddenMode;
        this.keyTool = new NamespacedKey(plugin, "ph_tool");
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;
        ItemStack item = event.getItem();
        if (item == null) return;
        if (item.getType() != Material.RED_DYE && item.getType() != Material.LIME_DYE) return;
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return;
        PersistentDataContainer pdc = meta.getPersistentDataContainer();
        if (!Boolean.TRUE.equals(pdc.has(keyTool, PersistentDataType.BYTE))) return;

        event.setCancelled(true);
        Player player = event.getPlayer();
        UUID uuid = player.getUniqueId();
        boolean hide = hiddenMode.contains(uuid);
        if (hide) {
            // switch to show mode
            hiddenMode.remove(uuid);
            showAllFor(player);
            applyVisual(item, false);
            player.sendMessage(ChatColor.GREEN + "Players are now visible.");
        } else {
            // switch to hide mode
            hiddenMode.add(uuid);
            hideAllFor(player);
            applyVisual(item, true);
            player.sendMessage(ChatColor.RED + "Players are now hidden.");
        }
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player joined = event.getPlayer();
        for (UUID uid : hiddenMode) {
            Player hider = Bukkit.getPlayer(uid);
            if (hider != null && hider.isOnline()) {
                hider.hidePlayer(plugin, joined);
            }
        }
    }

    private void hideAllFor(Player viewer) {
        for (Player other : Bukkit.getOnlinePlayers()) {
            if (other.getUniqueId().equals(viewer.getUniqueId())) continue;
            viewer.hidePlayer(plugin, other);
        }
    }

    private void showAllFor(Player viewer) {
        for (Player other : Bukkit.getOnlinePlayers()) {
            if (other.getUniqueId().equals(viewer.getUniqueId())) continue;
            viewer.showPlayer(plugin, other);
        }
    }

    private void applyVisual(ItemStack it, boolean hide) {
        ItemMeta im = it.getItemMeta();
        if (im == null) return;
        im.setDisplayName(hide ? (ChatColor.RED + "Hide Players") : (ChatColor.GREEN + "Show Players"));
        im.setLore(Collections.singletonList(ChatColor.GRAY + "Right-click to toggle"));
        it.setType(hide ? Material.RED_DYE : Material.LIME_DYE);
        it.setItemMeta(im);
    }
}

