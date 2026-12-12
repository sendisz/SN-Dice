package me.sendisz.sndice.managers.numbers;

import me.sendisz.sndice.SNDice;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.io.File;
import java.util.*;

public class NumbersManager {
    public static class NumberData {
        public final ItemStack item;
        public final List<Integer> leftSlots;
        public final List<Integer> rightSlots;

        public NumberData(ItemStack item, List<Integer> left, List<Integer> right) {
            this.item = item;
            this.leftSlots = left;
            this.rightSlots = right;
        }
    }

    private static final Map<Integer, NumberData> numberDataMap = new HashMap<>();
    private static YamlConfiguration numbersConfig; // ✅ Add this line

    public static void load() {
        File file = new File(SNDice.getPlugin().getDataFolder(), "numbers.yml");
        if (!file.exists()) {
            SNDice.getPlugin().saveResource("numbers.yml", false);
        }
        numbersConfig = YamlConfiguration.loadConfiguration(file); // ✅ Store config here

        numberDataMap.clear();

        for (String key : numbersConfig.getConfigurationSection("numbers").getKeys(false)) {
            if (!key.matches("\\d")) continue;

            int num = Integer.parseInt(key);
            String materialName = numbersConfig.getString("numbers." + key + ".material", "REDSTONE_BLOCK");
            int cmd = numbersConfig.getInt("numbers." + key + ".custom_model_data", -1);
            int amount = numbersConfig.getInt("numbers." + key + ".amount", 1);
            boolean glowing = numbersConfig.getBoolean("numbers." + key + ".glowing", false);

            Material material = Material.matchMaterial(materialName);
            if (material == null) {
                Bukkit.getLogger().warning("[SNDice] Invalid material for number " + key);
                continue;
            }

            ItemStack item = new ItemStack(material, amount);
            ItemMeta meta = item.getItemMeta();
            if (meta != null) {
                if (cmd != -1) {
                    meta.setCustomModelData(cmd);
                }
                if (glowing) {
                    meta.addEnchant(Enchantment.DURABILITY, 1, true);
                    meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
                }
                item.setItemMeta(meta);
            }

            List<Integer> left = parseSlotList(numbersConfig.getString("numbers." + key + ".slots.left_side"));
            List<Integer> right = parseSlotList(numbersConfig.getString("numbers." + key + ".slots.right_side"));

            numberDataMap.put(num, new NumberData(item, left, right));
        }

        //Bukkit.getLogger().info("[SNDice] Loaded number formats from numbers.yml");
    }

    private static List<Integer> parseSlotList(String s) {
        if (s == null || s.isEmpty()) return List.of();
        String[] split = s.split(";");
        List<Integer> list = new ArrayList<>();
        for (String v : split) {
            try {
                list.add(Integer.parseInt(v.trim()));
            } catch (NumberFormatException ignored) {}
        }
        return list;
    }

    public static NumberData getNumberData(int number) {
        return numberDataMap.get(number);
    }

    public static int getRandomNumber() {
        return new Random().nextInt(6) + 1;
    }

    public static String getPlayerNameFormat() {
        return ChatColor.translateAlternateColorCodes('&', numbersConfig.getString("numbers.name.player", "&e%player%"));
    }

    public static String getOpponentNameFormat() {
        return ChatColor.translateAlternateColorCodes('&', numbersConfig.getString("numbers.name.opposite", "&c%opposite%"));
    }
}
