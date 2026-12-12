package me.sendisz.sndice.commands;

import me.sendisz.sndice.commands.handlers.*;
import me.sendisz.sndice.files.LangFile;
import me.sendisz.sndice.managers.dice.DiceManager;
import me.sendisz.sndice.managers.dice.DiceOffer;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class DiceCommand implements CommandExecutor, TabCompleter {

    private final Map<String, SubCommand> subCommands = new HashMap<>();
    private final Set<String> adminCommands = Set.of("reload", "resetstats", "resetallstats", "blacklist");

    public DiceCommand() {
        subCommands.put("offer", new OfferCommand());
        subCommands.put("help", new HelpCommand());
        subCommands.put("accept", new AcceptCommand());
        subCommands.put("deny", new DenyCommand());
        subCommands.put("stats", new StatsCommand());

        // ADMIN
        subCommands.put("reload", new ReloadCommand());
        subCommands.put("resetstats", new ResetStatsCommand());
        subCommands.put("resetallstats", new ResetAllStats());
        subCommands.put("blacklist", new BlackListCommand());
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            subCommands.get("help").execute(sender, args);
            return true;
        }

        SubCommand sub = subCommands.get(args[0].toLowerCase());
        if (sub == null) {
            LangFile.sendMessage(sender, "unknown_subcommand");
            return true;
        }

        sub.execute(sender, args);
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 1) {
            return subCommands.keySet().stream()
                    .filter(name -> {
                        boolean isAdmin = adminCommands.contains(name);
                        return name.startsWith(args[0].toLowerCase()) &&
                                (!isAdmin || sender.hasPermission("sn-dice.admin"));
                    })
                    .sorted()
                    .collect(Collectors.toList());
        }

        if (args.length == 2 && args[0].equalsIgnoreCase("blacklist")) {
            if (sender.hasPermission("sn-dice.admin")) {
                return Stream.of("add", "remove")
                        .filter(sub -> sub.startsWith(args[1].toLowerCase()))
                        .collect(Collectors.toList());
            }
        }
        if (args.length == 2 && sender instanceof Player player &&
                (args[0].equalsIgnoreCase("accept") || args[0].equalsIgnoreCase("deny"))) {
            String input = args[1].toLowerCase(Locale.ROOT);
            return DiceManager.getIncomingOffers(player).stream()
                    .map(offer -> Bukkit.getOfflinePlayer(offer.getSender()).getName())
                    .filter(Objects::nonNull)
                    .filter(name -> name.toLowerCase(Locale.ROOT).startsWith(input))
                    .distinct()
                    .sorted(String.CASE_INSENSITIVE_ORDER)
                    .collect(Collectors.toList());
        }
        if (args.length == 2 && (args[0].equalsIgnoreCase("offer") || args[0].equalsIgnoreCase("stats")
                || (args[0].equalsIgnoreCase("resetstats") && sender.hasPermission("sn-dice.admin")))){
            return null;
        }

        if (args.length == 3 && args[0].equalsIgnoreCase("blacklist") &&
                (args[1].equalsIgnoreCase("add") || args[1].equalsIgnoreCase("remove"))) {
            return null;
        }

        return Collections.emptyList();
    }
}
