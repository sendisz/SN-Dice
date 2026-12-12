package me.sendisz.sndice.commands.handlers;

import me.sendisz.sndice.commands.SubCommand;
import me.sendisz.sndice.files.LangFile;
import me.sendisz.sndice.managers.stats.PlayerStats;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.HashMap;

public class ResetStatsCommand implements SubCommand {
    @Override
    public void execute(CommandSender sender, String[] args) {
        if (!sender.hasPermission("sn-dice.admin")){
            LangFile.sendMessage(sender, "no_permission");
            return;
        }
        if (args.length == 2){
            HashMap<String, String> placeholders = new HashMap<>();
            placeholders.put("player", args[1]);
            Player player = Bukkit.getPlayer(args[1]);
            if (player == null || !player.isOnline()){
                LangFile.sendFormattedMessage(sender, "player_is_not_found", placeholders);
                return;
            }
            PlayerStats stats = new PlayerStats(player.getUniqueId());
            stats.reset();
            placeholders.put("player", player.getName());
            LangFile.sendFormattedMessage(sender, "reset_player_stats", placeholders);
        }else LangFile.sendMessage(sender, "command_usages.resetstats");
    }
}
