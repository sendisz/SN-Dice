package me.sendisz.sndice.commands.handlers;

import me.sendisz.sndice.commands.SubCommand;
import me.sendisz.sndice.files.ConfigFile;
import me.sendisz.sndice.files.LangFile;
import me.sendisz.sndice.managers.dice.DiceManager;
import me.sendisz.sndice.managers.economy.EconomyManager;
import me.sendisz.sndice.managers.region.RegionManager;
import me.sendisz.sndice.managers.stats.PlayerStats;
import me.sendisz.sndice.utils.AmountParser;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.HashMap;

public class OfferCommand implements SubCommand {

    @Override
    public void execute(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) {
            LangFile.sendMessage(sender, "only_player");
            return;
        }

        if (args.length < 3) {
            LangFile.sendMessage(sender, "command_usages.offer");
            return;
        }

        String targetName = args[1];
        String amountRaw = args[2];

        HashMap<String, String> placeholders = new HashMap<>();

        Player target = Bukkit.getPlayerExact(targetName);
        if (target == null) {
            placeholders.put("player", targetName);
            LangFile.sendFormattedMessage(player, "player_is_not_found", placeholders);
            return;
        }

        if (target.getName().equalsIgnoreCase(player.getName())){
            LangFile.sendMessage(player, "cant_use_yourself");
            return;
        }

        placeholders.put("min_bet", String.valueOf(ConfigFile.getMinBet()));
        placeholders.put("max_bet", String.valueOf(ConfigFile.getMaxBet()));
        placeholders.put("max_decimals", String.valueOf(ConfigFile.getSmartAmountsMaxDecimalPlaces()));
        AmountParser.Result parsedAmount = AmountParser.parse(amountRaw);
        if (parsedAmount.error() == AmountParser.Error.TOO_MANY_DECIMALS) {
            LangFile.sendFormattedMessage(player, "too_much_decimals", placeholders);
            return;
        }
        if (!parsedAmount.isSuccess()) {
            LangFile.sendFormattedMessage(player, "wrong_amount", placeholders);
            return;
        }
        double amount = parsedAmount.amount();
        if (amount < ConfigFile.getMinBet() || ConfigFile.getMaxBet() < amount) {
            LangFile.sendFormattedMessage(player, "wrong_amount", placeholders);
            return;
        }

        placeholders.put("target", target.getName());

        if (RegionManager.isRegionEnabled() && !RegionManager.isInsideRegion(player)){
            LangFile.sendMessage(player, "player_is_outside_region");
            return;
        }
        if (RegionManager.isRegionEnabled() && !RegionManager.isInsideRegion(target)){
            LangFile.sendFormattedMessage(player, "target_is_outside_region", placeholders);
            return;
        }
        long secondsLeft = DiceManager.getRemainingCooldownSeconds(player);
        if (secondsLeft > 0) {
            placeholders.put("seconds", String.valueOf(secondsLeft));
            LangFile.sendFormattedMessage(player, "player_on_cooldown", placeholders);
            return;
        }
        secondsLeft = DiceManager.getRemainingCooldownSeconds(target);
        if (secondsLeft > 0) {
            placeholders.put("seconds", String.valueOf(secondsLeft));
            LangFile.sendFormattedMessage(player, "target_on_cooldown", placeholders);
            return;
        }

        if (!EconomyManager.get().hasEnough(player, amount)) {
            placeholders.put("economy", LangFile.getEconomyDisplayName());
            LangFile.sendFormattedMessage(player, "not_enough", placeholders);
            return;
        }
        if (!EconomyManager.get().hasEnough(target, amount)) {
            placeholders.put("economy", LangFile.getEconomyDisplayName());
            LangFile.sendFormattedMessage(player, "not_enough_target", placeholders);
            return;
        }

        if (DiceManager.isPlaying(target)) {
            LangFile.sendFormattedMessage(player, "already_in_game", placeholders);
            return;
        }

        if (DiceManager.hasOutgoingOffer(player)) {
            LangFile.sendMessage(player, "already_sent_offer");
            return;
        }
        int maxIncomingOffers = ConfigFile.getMaxIncomingOffers();
        if (maxIncomingOffers > 0 && DiceManager.getIncomingOfferCount(target) >= maxIncomingOffers) {
            placeholders.put("limit", String.valueOf(maxIncomingOffers));
            LangFile.sendFormattedMessage(player, "target_offer_limit_reached", placeholders);
            return;
        }
        PlayerStats target_stats = new PlayerStats(target.getUniqueId());
        PlayerStats player_stats = new PlayerStats(player.getUniqueId());
        if (target_stats.isBlacklisted()){
            LangFile.sendFormattedMessage(player, "target_cant_play_in_blacklist", placeholders);
            return;
        }
        if (player_stats.isBlacklisted()){
            LangFile.sendMessage(player, "cant_play_in_blacklist");
            return;
        }

        placeholders.put("amount", String.valueOf(amount));
        placeholders.put("player", player.getName());
        placeholders.put("time", String.valueOf(ConfigFile.getTimeToAccept()));

        boolean success = DiceManager.sendOffer(player, target, amount);
        if (!success) {
            LangFile.sendMessage(player, "offer_failed"); // fallback
            return;
        }

        if (ConfigFile.getOfferType().equalsIgnoreCase("none")) return;
        if (ConfigFile.getOfferType().equalsIgnoreCase("ACTIONBAR")) {
            LangFile.sendActionBar(target, "offer.actionbar", placeholders);
        }else if (ConfigFile.getOfferType().equalsIgnoreCase("TITLE")){
            LangFile.sendTitle(target, "offer.title.title", "offer.title.subtitle", placeholders, 20, 20, 20);
        }else if (ConfigFile.getOfferType().equalsIgnoreCase("MESSAGE")){
            LangFile.sendFormattedMessage(target, "offer.message", placeholders);
        }
        placeholders.put("player", target.getName());
        LangFile.sendFormattedMessage(player, "offer.sent", placeholders);
    }
}
