package me.sendisz.sndice.managers.sounds;

import me.sendisz.sndice.SNDice;
import me.sendisz.sndice.files.ConfigFile;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

public class SoundManager {
    public enum SoundType {
        OFFER, DRAW, WIN, LOSE, ROLLING_TICK
    }

    public static void playSound(Player player, SoundType type) {
        String key = switch (type) {
            case OFFER -> "sounds.offer";
            case DRAW -> "sounds.draw";
            case WIN -> "sounds.win";
            case LOSE -> "sounds.lose";
            case ROLLING_TICK -> "sounds.rolling_tick";
        };

        String soundName = ConfigFile.getRawConfig().getString(key, "NONE");
        if (soundName == null || soundName.equalsIgnoreCase("NONE")) return;

        try {
            player.stopAllSounds();
            Sound sound = Sound.valueOf(soundName.toUpperCase());
            player.playSound(player.getLocation(), sound, 1f, 1f);
        } catch (IllegalArgumentException e) {
            Bukkit.getLogger().warning("[SN-Dice] Invalid sound: " + soundName + " for " + type.name().toLowerCase());
        }
    }
}
