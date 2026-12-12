package me.sendisz.sndice.commands.handlers;

import me.sendisz.sndice.commands.SubCommand;
import me.sendisz.sndice.files.LangFile;
import me.sendisz.sndice.managers.stats.PlayerStats;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.io.File;
import java.util.Objects;
import java.util.UUID;

public class ResetAllStats implements SubCommand {
    @Override
    public void execute(CommandSender sender, String[] args) {
        if (sender instanceof Player player) {
            LangFile.sendMessage(player, "only_console");
            return;
        }

        File dataFolder = new File(Bukkit.getPluginManager().getPlugin("SN-Dice").getDataFolder(), "playerdata");
        if (!dataFolder.exists() || !dataFolder.isDirectory()) {
            LangFile.sendMessage(sender, "no_stats_found");
            return;
        }

        int count = 0;
        for (File file : Objects.requireNonNull(dataFolder.listFiles((dir, name) -> name.endsWith(".yml")))) {
            try {
                String uuidStr = file.getName().replace(".yml", "");
                UUID uuid = UUID.fromString(uuidStr);
                PlayerStats stats = new PlayerStats(uuid);
                stats.reset();
                count++;
            } catch (Exception e) {
                sender.sendMessage("§c[SN-Dice] Failed to reset stats for file: " + file.getName());
                e.printStackTrace();
            }
        }

        LangFile.sendMessage(sender, "reset_all_stats"); // Optionally include %count% if needed
    }
}
