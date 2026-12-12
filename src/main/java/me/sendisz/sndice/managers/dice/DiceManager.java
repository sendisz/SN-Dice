package me.sendisz.sndice.managers.dice;

import me.sendisz.sndice.SNDice;
import me.sendisz.sndice.files.ConfigFile;
import me.sendisz.sndice.files.LangFile;
import me.sendisz.sndice.gui.DiceGameGUI;
import me.sendisz.sndice.managers.economy.EconomyManager;
import me.sendisz.sndice.managers.logs.LogsManager;
import me.sendisz.sndice.managers.sounds.SoundManager;
import me.sendisz.sndice.managers.stats.PlayerStats;
import me.sendisz.sndice.managers.webhooks.DiscordMessageManager;
import me.sendisz.sndice.utils.TimeUtil;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.*;

public class DiceManager {

    private static final Map<UUID, DiceOffer> offers = new HashMap<>();
    private static final Set<UUID> playingPlayers = new HashSet<>();
    private static final Map<UUID, Long> cooldowns = new HashMap<>();

    public static boolean isPlaying(Player player) {
        return playingPlayers.contains(player.getUniqueId());
    }

    public static boolean hasOutgoingOffer(Player player) {
        return offers.containsKey(player.getUniqueId());
    }

    public static boolean hasIncomingOffer(Player player) {
        return offers.values().stream()
                .anyMatch(offer -> offer.getTarget().equals(player.getUniqueId()));
    }

    public static DiceOffer getOfferFrom(Player sender) {
        return offers.get(sender.getUniqueId());
    }

    public static DiceOffer getOffer(Player sender, Player receiver) {
        DiceOffer offer = getOfferFrom(sender);
        return offer != null && offer.getTarget().equals(receiver.getUniqueId()) ? offer : null;
    }

    public static List<DiceOffer> getIncomingOffers(Player receiver) {
        return offers.values().stream()
                .filter(offer -> offer.getTarget().equals(receiver.getUniqueId()))
                .sorted(Comparator.comparingLong(DiceOffer::getSentAtMillis))
                .toList();
    }

    public static int getIncomingOfferCount(Player receiver) {
        return (int) offers.values().stream()
                .filter(offer -> offer.getTarget().equals(receiver.getUniqueId()))
                .count();
    }

    public static boolean sendOffer(Player from, Player to, double amount) {
        if (getRemainingCooldownSeconds(from) > 0 || getRemainingCooldownSeconds(to) > 0) return false;

        if (isPlaying(from) || isPlaying(to)) return false;
        if (hasOutgoingOffer(from)) return false;
        int maxIncomingOffers = ConfigFile.getMaxIncomingOffers();
        if (maxIncomingOffers > 0 && getIncomingOfferCount(to) >= maxIncomingOffers) return false;
        if (from.getUniqueId().equals(to.getUniqueId())) return false;

        DiceOffer offer = new DiceOffer(from.getUniqueId(), to.getUniqueId(), amount);
        offers.put(from.getUniqueId(), offer);

        SoundManager.playSound(from, SoundManager.SoundType.OFFER);
        SoundManager.playSound(to, SoundManager.SoundType.OFFER);

        startCountdown(to, from, offer, ConfigFile.getTimeToAccept());
        LogsManager.logOffer(from.getName() + " sent dice offer to " + to.getName() + " for " + amount);

        HashMap<String, String> placeholders = new HashMap<>();
        placeholders.put("player", from.getName());
        placeholders.put("target", to.getName());
        placeholders.put("amount", String.format("%.2f", amount));
        DiscordMessageManager.send(
                DiscordMessageManager.WebhookType.LOG_EVENTS,
                "discord_webhooks.log_events.offered",
                placeholders
        );

        return true;
    }
    private static void startCountdown(Player receiver, Player sender, DiceOffer offer, int seconds) {
        String type = ConfigFile.getTimeRunningOutType();
        HashMap<String, String> placeholders = new HashMap<>();
        placeholders.put("sender", sender.getName());
        placeholders.put("receiver", receiver.getName());

        new BukkitRunnable() {
            int timeLeft = seconds;

            @Override
            public void run() {
                if (!receiver.isOnline()) {
                    cancel();
                    LangFile.sendFormattedMessage(sender, "receiver_log_off", placeholders);
                    clearOffer(offer);
                    return;
                }
                if (!sender.isOnline()){
                    cancel();
                    LangFile.sendFormattedMessage(receiver, "sender_log_off", placeholders);
                    clearOffer(offer);
                    return;
                }

                if (!isOfferActive(offer)) {
                    cancel();
                    return;
                }
                placeholders.put("time", String.valueOf(timeLeft));

                switch (type.toUpperCase()) {
                    case "ACTIONBAR" -> LangFile.sendActionBar(receiver, "time_running_out.actionbar", placeholders);
                    case "TITLE" -> LangFile.sendTitle(receiver, "time_running_out.title.title", "time_running_out.title.subtitle", placeholders, 5, 20, 5);
                    case "MESSAGE" -> LangFile.sendFormattedMessage(receiver, "time_running_out.message", placeholders);
                }

                if (timeLeft <= 0) {
                    LangFile.sendFormattedMessage(sender, "offer_expired_sender", placeholders);
                    LangFile.sendFormattedMessage(receiver, "offer_expired_receiver", placeholders);
                    clearOffer(offer);
                    cancel();
                    return;
                }

                timeLeft--;
            }
        }.runTaskTimer(SNDice.getPlugin(), 0L, 20L);
    }


    public static void startGame(Player p1, Player p2, double amount) {
        playingPlayers.add(p1.getUniqueId());
        playingPlayers.add(p2.getUniqueId());
        clearOffersForStartedGame(p1, p2);
        EconomyManager.get().withdraw(p1, amount);
        EconomyManager.get().withdraw(p2, amount);
        DiceGameGUI.startRolling(p1, p2, amount);

    }

    public static void endGame(Player winner, Player loser, double amount,
                               int winner_dice, int loser_dice) {

        HashMap<String, String> placeholders = new HashMap<>();

        double profit = Math.round(amount * (1 - ConfigFile.getTax()) * 100.0) / 100.0;
        double winnings = Math.round(amount * 2 * (1 - ConfigFile.getTax()) * 100.0) / 100.0;

        placeholders.put("winner", winner.getName());
        placeholders.put("loser", loser.getName());
        placeholders.put("winner_dice", String.valueOf(winner_dice));
        placeholders.put("loser_dice", String.valueOf(loser_dice));
        placeholders.put("amount", String.format("%.2f", winnings));
        placeholders.put("tax", String.format("%.2f", ConfigFile.getTax() * 100));

        LangFile.broadcast("game.ending", placeholders, winner, loser);
        LogsManager.logGame(winner.getName() + " won against " + loser.getName() + " for " + amount + " (Tax: " + (ConfigFile.getTax()*100) + "%)");

        EconomyManager.get().deposit(winner, winnings);

        PlayerStats winnerStats = new PlayerStats(winner.getUniqueId());
        PlayerStats loserStats = new PlayerStats(loser.getUniqueId());

        winnerStats.incrementGamesPlayed();
        winnerStats.incrementGamesWon();
        winnerStats.addProfit(profit);
        winnerStats.setLastPlayed(TimeUtil.getFormattedNow());

        loserStats.incrementGamesPlayed();
        loserStats.addProfit(-amount);
        loserStats.setLastPlayed(TimeUtil.getFormattedNow());
        applyCooldown(winner, loser);

        SoundManager.playSound(winner, SoundManager.SoundType.WIN);
        SoundManager.playSound(loser, SoundManager.SoundType.LOSE);

        DiscordMessageManager.send(
                DiscordMessageManager.WebhookType.LOG_EVENTS,
                "discord_webhooks.log_events.won",
                placeholders
        );

        DiscordMessageManager.sendMultiline(
                DiscordMessageManager.WebhookType.GAME_ANNOUNCEMENTS,
                "discord_webhooks.game_announcements",
                placeholders
        );


    }
    public static void removePlayingPlayer(Player p){
        playingPlayers.remove(p.getUniqueId());
    }

    public static void draw(Player p1, Player p2, double amount,
                            int player_dice, int opponent_dice){
        HashMap<String, String> placeholders = new HashMap<>();

        placeholders.put("player", p1.getName());
        placeholders.put("opponent", p2.getName());
        placeholders.put("player_dice", String.valueOf(player_dice));
        placeholders.put("opponent_dice", String.valueOf(opponent_dice));
        placeholders.put("amount", String.format("%.2f", amount));

        LangFile.broadcast("game.draw", placeholders, p1, p2);
        LogsManager.logGame("Draw between " + p1.getName() + " and " + p2.getName() + " for " + amount);
        EconomyManager.get().deposit(p1, amount);
        EconomyManager.get().deposit(p2, amount);

        PlayerStats stats1 = new PlayerStats(p1.getUniqueId());
        PlayerStats stats2 = new PlayerStats(p2.getUniqueId());

        stats1.incrementGamesPlayed();
        stats2.incrementGamesPlayed();

        stats1.setLastPlayed(TimeUtil.getFormattedNow());
        stats2.setLastPlayed(TimeUtil.getFormattedNow());
        applyCooldown(p1, p2);

        SoundManager.playSound(p1, SoundManager.SoundType.DRAW);
        SoundManager.playSound(p2, SoundManager.SoundType.DRAW);

        DiscordMessageManager.send(
                DiscordMessageManager.WebhookType.LOG_EVENTS,
                "discord_webhooks.log_events.won",
                placeholders
        );

        DiscordMessageManager.sendMultiline(
                DiscordMessageManager.WebhookType.GAME_ANNOUNCEMENTS,
                "discord_webhooks.game_announcements",
                placeholders
        );

    }
    public static void logOff(Player winner, Player loser, double amount) {

        HashMap<String, String> placeholders = new HashMap<>();

        double profit = Math.round(amount * (1 - ConfigFile.getTax()) * 100.0) / 100.0;
        double winnings = Math.round(amount * 2 * (1 - ConfigFile.getTax()) * 100.0) / 100.0;

        placeholders.put("winner", winner.getName());
        placeholders.put("loser", loser.getName());
        placeholders.put("amount", String.format("%.2f", winnings));
        placeholders.put("tax", String.format("%.2f", ConfigFile.getTax() * 100));

        LangFile.broadcast("game.log_off", placeholders, winner, loser);
        LogsManager.logGame(winner.getName() + " won against " + loser.getName() + " for " + amount + " (Tax: " + (ConfigFile.getTax()*100) + "%) (LOG OFF)");

        EconomyManager.get().deposit(winner, winnings);

        PlayerStats winnerStats = new PlayerStats(winner.getUniqueId());
        PlayerStats loserStats = new PlayerStats(loser.getUniqueId());

        winnerStats.incrementGamesPlayed();
        winnerStats.incrementGamesWon();
        winnerStats.addProfit(profit);
        winnerStats.setLastPlayed(TimeUtil.getFormattedNow());

        loserStats.incrementGamesPlayed();
        loserStats.addProfit(-amount);
        loserStats.setLastPlayed(TimeUtil.getFormattedNow());

        SoundManager.playSound(winner, SoundManager.SoundType.WIN);
        SoundManager.playSound(loser, SoundManager.SoundType.LOSE);

        applyCooldown(winner, loser);

        DiscordMessageManager.send(
                DiscordMessageManager.WebhookType.LOG_EVENTS,
                "discord_webhooks.log_events.won",
                placeholders
        );

        DiscordMessageManager.sendMultiline(
                DiscordMessageManager.WebhookType.GAME_ANNOUNCEMENTS,
                "discord_webhooks.game_announcements",
                placeholders
        );

    }
    private static void applyCooldown(Player... players) {
        for (Player p : players) {
            int cooldownSeconds = ConfigFile.getCooldown(p);
            if (cooldownSeconds <= 0) {
                cooldowns.remove(p.getUniqueId());
            } else {
                cooldowns.put(p.getUniqueId(), System.currentTimeMillis() + (cooldownSeconds * 1000L));
            }
        }
    }

    public static long getRemainingCooldownSeconds(Player player) {
        if (ConfigFile.isCooldownBypassed(player)) return 0;

        long remainingMillis = cooldowns.getOrDefault(player.getUniqueId(), 0L) - System.currentTimeMillis();
        if (remainingMillis <= 0) {
            cooldowns.remove(player.getUniqueId());
            return 0;
        }
        return (remainingMillis + 999L) / 1000L;
    }

    public static void clearOffer(DiceOffer offer) {
        offers.remove(offer.getSender(), offer);
    }

    private static boolean isOfferActive(DiceOffer offer) {
        return offers.get(offer.getSender()) == offer;
    }

    private static void clearOffersForStartedGame(Player p1, Player p2) {
        Set<UUID> battlers = Set.of(p1.getUniqueId(), p2.getUniqueId());
        for (DiceOffer offer : new ArrayList<>(offers.values())) {
            if (!battlers.contains(offer.getSender()) && !battlers.contains(offer.getTarget())) continue;

            Player sender = Bukkit.getPlayer(offer.getSender());
            Player target = Bukkit.getPlayer(offer.getTarget());
            HashMap<String, String> placeholders = new HashMap<>();

            if (sender != null && !battlers.contains(sender.getUniqueId()) && target != null) {
                placeholders.put("player", target.getName());
                LangFile.sendFormattedMessage(sender, "offer_cancelled_target_busy", placeholders);
            }
            if (target != null && !battlers.contains(target.getUniqueId()) && sender != null) {
                placeholders.put("player", sender.getName());
                LangFile.sendFormattedMessage(target, "offer_cancelled_sender_busy", placeholders);
            }
            clearOffer(offer);
        }
    }

    public static void clearAllOffers() {
        offers.clear();
    }
}
