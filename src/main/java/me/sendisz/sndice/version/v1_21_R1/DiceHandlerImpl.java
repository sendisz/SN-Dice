package me.sendisz.sndice.version.v1_21_R1;

import me.sendisz.sndice.DiceHandler;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import java.util.Random;

public class DiceHandlerImpl implements DiceHandler {

    private final Random random = new Random();

    @Override
    public void rollDice(Player player) {
        int result = random.nextInt(6) + 1;
        player.sendMessage(ChatColor.YELLOW + "You rolled a " + result + "!");
    }

}
