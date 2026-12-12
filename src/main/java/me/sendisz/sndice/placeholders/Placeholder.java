package me.sendisz.sndice.placeholders;

import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import me.sendisz.sndice.files.LangFile;
import me.sendisz.sndice.managers.stats.PlayerStats;
import org.bukkit.OfflinePlayer;
import org.jetbrains.annotations.NotNull;

public class Placeholder extends PlaceholderExpansion {

    @Override
    public @NotNull String getIdentifier() {return "sn-dice";}

    @Override
    public @NotNull String getAuthor() {return "sendisz";}

    @Override
    public @NotNull String getVersion() {return "1.0";}

    @Override
    public String onRequest(OfflinePlayer p, String params){
        PlayerStats stats = new PlayerStats(p.getUniqueId());
        //sn-dice_stats_gamesplayed
        if (params.equalsIgnoreCase("stats_gamesplayed")){
            return String.valueOf(stats.getGamesPlayed());
        }
        //sn-dice_stats_gameswon
        if (params.equalsIgnoreCase("stats_gameswon")){
            return String.valueOf(stats.getGamesWon());
        }
        //sn-dice_stats_profit
        if (params.equalsIgnoreCase("stats_profit")){
            return String.valueOf(stats.getProfit());
        }
        //sn-dice_stats_blacklisted
        if (params.equalsIgnoreCase("stats_blacklisted")){
            return stats.isBlacklisted()
                    ? LangFile.getString("true") : LangFile.getString("false");
        }
        return "sn-dice_"+params;
    }
}
