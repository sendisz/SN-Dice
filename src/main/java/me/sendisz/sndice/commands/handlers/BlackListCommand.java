package me.sendisz.sndice.commands.handlers;

import me.sendisz.sndice.commands.SubCommand;
import me.sendisz.sndice.files.LangFile;
import me.sendisz.sndice.managers.stats.PlayerStats;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.HashMap;

public class BlackListCommand implements SubCommand {
    @Override
    public void execute(CommandSender sender, String[] args) {

        if (!sender.hasPermission("sn-dice.admin")){
            LangFile.sendMessage(sender, "no_permission");
            return;
        }

        if (args.length != 3 || (!args[1].equalsIgnoreCase("add") && !args[1].equalsIgnoreCase("remove"))){
            LangFile.sendMessage(sender, "command_usages.blacklist");
            return;
        }
        HashMap<String, String> placeholders = new HashMap<>();
        placeholders.put("player", args[2]);

        Player player = Bukkit.getPlayer(args[2]);
        if (player == null || !player.isOnline()){
            LangFile.sendFormattedMessage(sender, "player_is_not_found", placeholders);
            return;
        }
        placeholders.put("player", player.getName());
        PlayerStats stats = new PlayerStats(player.getUniqueId());

        if (args[1].equalsIgnoreCase("add")){
            if (stats.isBlacklisted()){
                LangFile.sendFormattedMessage(sender, "already_in_blacklist", placeholders);
                return;
            }
            stats.setBlacklisted(true);
            LangFile.sendFormattedMessage(sender, "added_to_blacklist", placeholders);
        }else if (args[1].equalsIgnoreCase("remove")){
            if (!stats.isBlacklisted()){
                LangFile.sendFormattedMessage(sender, "not_in_blacklist", placeholders);
                return;
            }
            stats.setBlacklisted(false);
            LangFile.sendFormattedMessage(sender, "removed_from_blacklist", placeholders);
        }

    }
}
