package net.mcauth.AuthServer.Command;

import net.mcauth.AuthServer.Util.Command.Command;
import net.mcauth.AuthServer.Util.Command.CommandManager;

public class Help extends Command {

    private final CommandManager manager;

    public Help(CommandManager manager) {

        super("Help", "Shows you the commands you can use!", "?");

        this.manager = manager;

    }

    @Override
    public void execute(String[] args) {

        for (Command c : manager.commands()) {

            main.logger.info("{} - {}", c.name(), c.description());

        }

    }

}
