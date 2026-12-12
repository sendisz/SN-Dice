package me.sendisz.sndice.commands.handlers;

import me.sendisz.sndice.commands.SubCommand;
import me.sendisz.sndice.files.LangFile;
import me.sendisz.sndice.managers.dice.DiceManager;
import me.sendisz.sndice.managers.dice.DiceOffer;
import me.sendisz.sndice.managers.economy.EconomyManager;
import me.sendisz.sndice.managers.region.RegionManager;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.HashMap;

public class AcceptCommand implements SubCommand {

    @Override
    public void execute(CommandSender sender, String[] args) {
        if (!(sender instanceof Player acceptor)) {
            LangFile.sendMessage(sender, "only_player");
            return;
        }

        if (args.length < 2) {
            LangFile.sendMessage(sender, "command_usages.accept");
            return;
        }

        String offerSenderName = args[1];
        Player offerSender = Bukkit.getPlayerExact(offerSenderName);

        HashMap<String, String> placeholders = new HashMap<>();
        placeholders.put("player", offerSenderName);
        if (offerSender == null || !offerSender.isOnline()) {
            LangFile.sendFormattedMessage(acceptor, "player_is_not_found", placeholders);
            return;
        }

        DiceOffer offer = DiceManager.getOffer(offerSender, acceptor);

        if (offer == null) {
            LangFile.sendFormattedMessage(acceptor, "offer_is_not_found", placeholders);
            return;
        }

        if (DiceManager.isPlaying(acceptor) || DiceManager.isPlaying(offerSender)) {
            placeholders.put("target", offerSender.getName());
            LangFile.sendFormattedMessage(acceptor, "already_in_game", placeholders);
            return;
        }
        if (RegionManager.isRegionEnabled() && !RegionManager.isInsideRegion(offerSender)){
            LangFile.sendMessage(offerSender, "player_is_outside_region");
            return;
        }
        if (RegionManager.isRegionEnabled() && !RegionManager.isInsideRegion(acceptor)){
            placeholders.put("target", acceptor.getName());
            LangFile.sendFormattedMessage(offerSender, "target_is_outside_region", placeholders);
            return;
        }

        if (!EconomyManager.get().hasEnough(acceptor, offer.getAmount())) {
            placeholders.put("economy", LangFile.getEconomyDisplayName());
            LangFile.sendFormattedMessage(acceptor, "not_enough", placeholders);
            return;
        }
        if (!EconomyManager.get().hasEnough(offerSender, offer.getAmount())) {
            placeholders.put("target", offerSender.getName());
            placeholders.put("economy", LangFile.getEconomyDisplayName());
            LangFile.sendFormattedMessage(acceptor, "not_enough_target", placeholders);
            return;
        }

        placeholders.put("player", offerSender.getName());
        placeholders.put("opponent", acceptor.getName());
        placeholders.put("amount", String.valueOf(offer.getAmount()));

        LangFile.broadcast("game.started", placeholders, offerSender, acceptor);
        DiceManager.startGame(offerSender, acceptor, offer.getAmount());
    }
}
