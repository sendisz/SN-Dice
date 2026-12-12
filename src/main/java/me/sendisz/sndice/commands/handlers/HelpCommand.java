package me.sendisz.sndice.commands.handlers;

import me.sendisz.sndice.commands.SubCommand;
import me.sendisz.sndice.files.LangFile;
import org.bukkit.command.CommandSender;

public class HelpCommand implements SubCommand {

    @Override
    public void execute(CommandSender sender, String[] args){
        LangFile.sendMessage(sender, "help");
        if (sender.hasPermission("sn-dice.admin")){
            LangFile.sendMessage(sender, "admin_help");
        }
    }

}
