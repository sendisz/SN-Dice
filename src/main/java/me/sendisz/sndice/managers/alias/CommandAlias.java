package me.sendisz.sndice.managers.alias;

import org.bukkit.Bukkit;
import org.bukkit.command.*;
import org.bukkit.command.defaults.BukkitCommand;
import org.bukkit.entity.Player;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class CommandAlias {

    public static void register(List<String> aliases, String originalCommand) {
        try {
            Field commandMapField = Bukkit.getServer().getClass().getDeclaredField("commandMap");
            commandMapField.setAccessible(true);
            CommandMap commandMap = (CommandMap) commandMapField.get(Bukkit.getServer());

            Command original = Bukkit.getPluginCommand(originalCommand);
            if (original == null) {
                Bukkit.getLogger().warning("[SNDice] Failed to find original command: " + originalCommand);
                return;
            }

            for (String alias : aliases) {
                BukkitCommand aliasCommand = new BukkitCommand(alias) {

                    @Override
                    public boolean execute(CommandSender sender, String label, String[] args) {
                        StringBuilder fullCommand = new StringBuilder(originalCommand);
                        if (args.length > 0) {
                            fullCommand.append(" ").append(String.join(" ", args));
                        }

                        if (sender instanceof Player player) {
                            player.performCommand(fullCommand.toString());
                        } else {
                            Bukkit.dispatchCommand(sender, fullCommand.toString());
                        }
                        return true;
                    }

                    @Override
                    public List<String> tabComplete(CommandSender sender, String alias, String[] args) {
                        return original.tabComplete(sender, originalCommand, args);
                    }
                };

                commandMap.register(alias, aliasCommand);
                //Bukkit.getLogger().info("[SNDice] Registered alias: /" + alias);
            }

        } catch (Exception e) {
            Bukkit.getLogger().severe("[SNDice] Failed to register command aliases dynamically.");
            e.printStackTrace();
        }
    }
}
