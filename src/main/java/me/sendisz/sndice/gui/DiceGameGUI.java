package me.sendisz.sndice.gui;

import me.sendisz.sndice.SNDice;
import me.sendisz.sndice.files.ConfigFile;
import me.sendisz.sndice.files.LangFile;
import me.sendisz.sndice.managers.dice.DiceManager;
import me.sendisz.sndice.managers.numbers.NumbersManager;
import me.sendisz.sndice.managers.sounds.SoundManager;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class DiceGameGUI {

    private static final Random random = new Random();

    public static void startRolling(Player p1, Player p2, double amount) {
        Inventory gui1 = Bukkit.createInventory(null, 54, formatTitle(p1, p2));
        Inventory gui2 = Bukkit.createInventory(null, 54, formatTitle(p2, p1));

        applyFiller(gui1);
        applyMiddleLine(gui1);
        applyFiller(gui2);
        applyMiddleLine(gui2);

        p1.openInventory(gui1);
        p2.openInventory(gui2);

        animateDiceRoll(p1, p2, gui1, gui2, amount);
    }

    private static String formatTitle(Player player, Player opponent) {
        return ChatColor.translateAlternateColorCodes('&', LangFile.applyHexColors(ConfigFile.getRawConfig()
                .getString("play_gui.title", "%player% VS %opposite%")
                .replace("%player%", player.getName())
                .replace("%opposite%", opponent.getName())));
    }
    private static void animateDiceRoll(Player p1, Player p2, Inventory gui1, Inventory gui2, double amount) {
        int ticksInterval = ConfigFile.getNumberChanging();
        int totalTicks = ConfigFile.getRollingTime() * 20;

        new BukkitRunnable() {
            int passedTicks = 0;
            @Override
            public void run() {
                if (passedTicks >= totalTicks) {
                    cancel();
                    int finalP1 = NumbersManager.getRandomNumber();
                    int finalP2 = NumbersManager.getRandomNumber();

                    updateGui(gui1, finalP1, true, p1, p1, amount);
                    updateGui(gui1, finalP2, false, p1, p2, amount);
                    updateGui(gui2, finalP2, true, p2, p2, amount);
                    updateGui(gui2, finalP1, false, p2, p1, amount);

                    SoundManager.playSound(p1, SoundManager.SoundType.ROLLING_TICK);
                    SoundManager.playSound(p2, SoundManager.SoundType.ROLLING_TICK);

                    if (finalP1 > finalP2) {
                        DiceManager.endGame(p1, p2, amount, finalP1, finalP2);
                    } else if (finalP2 > finalP1) {
                        DiceManager.endGame(p2, p1, amount, finalP2, finalP1);
                    } else {
                        DiceManager.draw(p1, p2, amount, finalP1, finalP2);
                    }

                    new BukkitRunnable() {
                        @Override
                        public void run() {
                            DiceManager.removePlayingPlayer(p1);
                            DiceManager.removePlayingPlayer(p2);

                            if (p1.isOnline()) p1.closeInventory();
                            if (p2.isOnline()) p2.closeInventory();
                        }
                    }.runTaskLater(SNDice.getPlugin(), ConfigFile.getCloseInvTicks());

                    return;
                }
                if (ConfigFile.isLogOffAutoLose()){
                    if (!p1.isOnline()){
                        DiceManager.logOff(p2, p1, amount);

                        DiceManager.removePlayingPlayer(p1);
                        DiceManager.removePlayingPlayer(p2);

                        if (p1.isOnline()) p1.closeInventory();
                        if (p2.isOnline()) p2.closeInventory();

                        cancel();
                        return;
                    }
                    else if (!p2.isOnline()){
                        DiceManager.logOff(p1, p2, amount);

                        DiceManager.removePlayingPlayer(p1);
                        DiceManager.removePlayingPlayer(p2);

                        if (p1.isOnline()) p1.closeInventory();
                        if (p2.isOnline()) p2.closeInventory();

                        cancel();
                        return;
                    }
                }

                int rand1 = NumbersManager.getRandomNumber();
                int rand2 = NumbersManager.getRandomNumber();

                updateGui(gui1, rand1, true, p1, p1, amount);     // left = self
                updateGui(gui1, rand2, false, p1, p2, amount);    // right = opponent

                updateGui(gui2, rand2, true, p2, p2, amount);     // left = self
                updateGui(gui2, rand1, false, p2, p1, amount);    // right = opponent

                SoundManager.playSound(p1, SoundManager.SoundType.ROLLING_TICK);
                SoundManager.playSound(p2, SoundManager.SoundType.ROLLING_TICK);

                passedTicks += ticksInterval;
            }
        }.runTaskTimer(SNDice.getPlugin(), 0, ticksInterval);
    }
    private static void updateGui(Inventory gui, int number, boolean isLeft, Player viewer, Player owner, double amount) {
        NumbersManager.NumberData data = NumbersManager.getNumberData(number);
        List<Integer> relevantSlots = isLeft ? getLeftSideSlots() : getRightSideSlots();

        for (int slot : relevantSlots) {
            gui.setItem(slot, getFillerItem());
        }

        String nameTemplate = isLeft
                ? NumbersManager.getPlayerNameFormat()
                : NumbersManager.getOpponentNameFormat();

        String displayName = ChatColor.translateAlternateColorCodes('&', LangFile.applyHexColors(nameTemplate
                .replace("%player%", viewer.getName())
                .replace("%opposite%", owner.getName()))
                .replace("%amount%", String.valueOf(amount)));

        ItemStack item = data.item.clone();
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(displayName);
            item.setItemMeta(meta);
        }

        List<Integer> numberSlots = isLeft ? data.leftSlots : data.rightSlots;
        for (int slot : numberSlots) {
            gui.setItem(slot, item.clone());
        }
    }


    private static void applyFiller(Inventory gui) {
        ItemStack filler = getFillerItem();
        for (int i = 0; i < gui.getSize(); i++) {
            gui.setItem(i, filler);
        }
    }

    private static ItemStack getFillerItem() {
        String matName = ConfigFile.getRawConfig().getString("play_gui.filler", "GRAY_STAINED_GLASS_PANE");
        Material mat = Material.matchMaterial(matName);
        if (mat == null) mat = Material.GRAY_STAINED_GLASS_PANE;
        ItemStack item = new ItemStack(mat);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(ChatColor.translateAlternateColorCodes('&', "&7"));
            item.setItemMeta(meta);
        }
        return item;
    }

    private static void applyMiddleLine(Inventory gui) {
        FileConfiguration cfg = ConfigFile.getRawConfig();
        String materialName = cfg.getString("play_gui.middle_line.material", "BLACK_WOOL");
        Material mat = Material.matchMaterial(materialName);
        if (mat == null) return;

        List<Integer> slots = new ArrayList<>();
        String rawSlots = cfg.getString("play_gui.middle_line.slots", "");
        for (String s : rawSlots.split(";")) {
            try {
                slots.add(Integer.parseInt(s));
            } catch (NumberFormatException ignored) {}
        }

        ItemStack item = new ItemStack(mat);
        if (item.getItemMeta() != null) {
            ItemMeta meta = item.getItemMeta();
            meta.setDisplayName(ChatColor.translateAlternateColorCodes('&', "&7"));
            item.setItemMeta(meta);
        }
        for (int i : slots) {
            if (i >= 0 && i < gui.getSize()) {
                gui.setItem(i, item.clone());
            }
        }
    }

    private static List<Integer> getLeftSideSlots() {
        return List.of(0,1,2,3,9,10,11,12,18,19,20,21,27,28,29,30,36,37,38,39,45,46,47,48);
    }

    private static List<Integer> getRightSideSlots() {
        return List.of(5,6,7,8,14,15,16,17,23,24,25,26,32,33,34,35,41,42,43,44,50,51,52,53);
    }
}
