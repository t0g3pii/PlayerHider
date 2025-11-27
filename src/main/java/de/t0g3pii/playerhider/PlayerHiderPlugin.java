package de.t0g3pii.playerhider;

import de.t0g3pii.playerhider.command.PlayerHiderCommand;
import de.t0g3pii.playerhider.listener.ToggleListener;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class PlayerHiderPlugin extends JavaPlugin {

    // Tracks players who currently hide others
    private final Set<UUID> hiddenMode = new HashSet<>();

    @Override
    public void onEnable() {
        ToggleListener toggleListener = new ToggleListener(this, hiddenMode);
        getServer().getPluginManager().registerEvents(toggleListener, this);
        getCommand("playerhider").setExecutor(new PlayerHiderCommand(this, hiddenMode));

        // Ensure joiners are hidden for players in hiddenMode
        Bukkit.getOnlinePlayers().forEach(joined -> {
            for (UUID uid : hiddenMode) {
                Bukkit.getPlayer(uid).hidePlayer(this, joined);
            }
        });

        getLogger().info("PlayerHider enabled.");
    }

    @Override
    public void onDisable() {
        // On disable, reveal everyone to avoid lingering hidden state after reloads
        Bukkit.getOnlinePlayers().forEach(p -> Bukkit.getOnlinePlayers().forEach(other -> p.showPlayer(this, other)));
        hiddenMode.clear();
        getLogger().info("PlayerHider disabled.");
    }
}

