package me.sendisz.sndice.commands.handlers;

import me.sendisz.sndice.commands.SubCommand;
import me.sendisz.sndice.files.ConfigFile;
import me.sendisz.sndice.files.LangFile;
import org.bukkit.command.CommandSender;

public class ReloadCommand implements SubCommand {

    @Override
    public void execute(CommandSender sender, String[] args) {

        if (sender.hasPermission("sn-dice.admin")){
            ConfigFile.reload();
            LangFile.setup();
            LangFile.sendMessage(sender, "plugin_reloaded");
        }else LangFile.sendMessage(sender, "no_permission");
    }

}
