package de.t0g3pii.playerhider.command;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;

import java.util.Collections;
import java.util.Set;
import java.util.UUID;

public class PlayerHiderCommand implements CommandExecutor {
    private final Plugin plugin;
    private final Set<UUID> hiddenMode;
    private final NamespacedKey keyTool;

    public PlayerHiderCommand(Plugin plugin, Set<UUID> hiddenMode) {
        this.plugin = plugin;
        this.hiddenMode = hiddenMode;
        this.keyTool = new NamespacedKey(plugin, "ph_tool");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("Only players can use this command.");
            return true;
        }
        Player player = (Player) sender;
        if (!player.hasPermission("playerhider.use")) {
            player.sendMessage(ChatColor.RED + "No permission.");
            return true;
        }
        boolean hide = hiddenMode.contains(player.getUniqueId());
        ItemStack item = createTool(hide);
        player.getInventory().addItem(item);
        player.sendMessage(ChatColor.YELLOW + "PlayerHider item added to your inventory.");
        return true;
    }

    private ItemStack createTool(boolean hide) {
        ItemStack it = new ItemStack(hide ? Material.RED_DYE : Material.LIME_DYE);
        ItemMeta im = it.getItemMeta();
        im.setDisplayName(hide ? (ChatColor.RED + "Hide Players") : (ChatColor.GREEN + "Show Players"));
        im.setLore(Collections.singletonList(ChatColor.GRAY + "Right-click to toggle"));
        PersistentDataContainer pdc = im.getPersistentDataContainer();
        pdc.set(keyTool, PersistentDataType.BYTE, (byte) 1);
        it.setItemMeta(im);
        return it;
    }
}

