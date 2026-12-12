package me.sendisz.sndice.listeners;

import me.sendisz.sndice.managers.dice.DiceManager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.entity.Player;

public class DiceInventoryListener implements Listener {

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        if (!(event.getPlayer() instanceof Player player)) return;

        if (DiceManager.isPlaying(player)) {
            new BukkitRunnable() {
                @Override
                public void run() {
                    player.openInventory(event.getInventory());
                }
            }.runTaskLater(me.sendisz.sndice.SNDice.getPlugin(), 1);
        }
    }
    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;

        if (DiceManager.isPlaying(player)) {
            event.setCancelled(true);
        }
    }

}
