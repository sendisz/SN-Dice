package me.sendisz.sndice.commands.handlers;

import me.sendisz.sndice.commands.SubCommand;
import me.sendisz.sndice.files.LangFile;
import me.sendisz.sndice.managers.dice.DiceManager;
import me.sendisz.sndice.managers.dice.DiceOffer;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.HashMap;

public class DenyCommand implements SubCommand {

    @Override
    public void execute(CommandSender sender, String[] args) {
        if (!(sender instanceof Player receiver)) {
            LangFile.sendMessage(sender, "only_player");
            return;
        }

        if (args.length < 2) {
            LangFile.sendMessage(sender, "command_usages.deny");
            return;
        }

        String offerSenderName = args[1];
        Player offerSender = Bukkit.getPlayerExact(offerSenderName);
        HashMap<String, String> placeholders = new HashMap<>();
        placeholders.put("player", offerSenderName);

        if (offerSender == null) {
            LangFile.sendFormattedMessage(receiver, "offer_is_not_found", placeholders);
            return;
        }

        DiceOffer offer = DiceManager.getOffer(offerSender, receiver);
        if (offer == null) {
            LangFile.sendFormattedMessage(receiver, "offer_is_not_found", placeholders);
            return;
        }

        DiceManager.clearOffer(offer);

        placeholders.put("player", offerSender.getName());
        LangFile.sendFormattedMessage(receiver, "offer_denied_receiver", placeholders);
        placeholders.put("player", receiver.getName());
        LangFile.sendFormattedMessage(offerSender, "offer_denied_sender", placeholders);
    }
}
