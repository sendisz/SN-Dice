package me.sendisz.sndice.listeners;

import me.sendisz.sndice.SNDice;
import me.sendisz.sndice.files.ConfigFile;
import me.sendisz.sndice.utils.UpdateChecker;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

public class JoinListener implements Listener {
    private final UpdateChecker updateChecker;

    public JoinListener(UpdateChecker checker) {
        this.updateChecker = checker;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        if (!ConfigFile.isUpdateCheckerInGame()) return;
        if (!player.hasPermission("sn-dice.admin")) return;
        if (!updateChecker.isUpdateAvailable()) return;

        Bukkit.getScheduler().runTaskLater(SNDice.getPlugin(), () -> {
            updateChecker.getUpdateMessages().forEach(msg ->
                    player.sendMessage(ChatColor.translateAlternateColorCodes('&', msg))
            );
        }, 40L);
    }
}
