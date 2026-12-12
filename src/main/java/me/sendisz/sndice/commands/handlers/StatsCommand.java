package me.sendisz.sndice.commands.handlers;

import me.sendisz.sndice.commands.SubCommand;
import me.sendisz.sndice.files.LangFile;
import me.sendisz.sndice.managers.stats.PlayerStats;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.HashMap;

public class StatsCommand implements SubCommand {

    @Override
    public void execute(CommandSender sender, String[] args) {
        Player player;
        HashMap<String, String> placeholders = new HashMap<>();
        if (args.length == 1) {
            if (!(sender instanceof Player)) {
                LangFile.sendMessage(sender, "only_player");
                return;
            }else player = (Player) sender;
            placeholders.put("player", player.getName());
        }else{
            placeholders.put("player", args[1]);
            player = Bukkit.getPlayer(args[1]);
            if (player == null || !player.isOnline()){
                LangFile.sendFormattedMessage(sender, "player_is_not_found", placeholders);
                return;
            }
        }
        PlayerStats stats = new PlayerStats(player.getUniqueId());

        placeholders.put("games_played", String.valueOf(stats.getGamesPlayed()));
        placeholders.put("games_won", String.valueOf(stats.getGamesWon()));
        placeholders.put("profit", String.valueOf(stats.getProfit()));
        placeholders.put("last_game", stats.getLastPlayed().equalsIgnoreCase("Never")
                ? LangFile.getString("never") : stats.getLastPlayed());
        placeholders.put("blacklisted", stats.isBlacklisted()
                ? LangFile.getString("true") : LangFile.getString("false"));

        LangFile.sendFormattedMessage(sender, "stats", placeholders);
    }
}
