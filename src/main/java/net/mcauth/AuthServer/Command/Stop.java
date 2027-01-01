package net.mcauth.AuthServer.Command;

import net.mcauth.AuthServer.Util.Command.Command;

public class Stop extends Command {

    private final Runnable stopFunction;

    public Stop(Runnable stopFunction) {

        this.stopFunction = stopFunction;

        super("Stop", "Stops the server.", "end");

    }

    @Override
    public void execute(String[] args) {

        main.logger.info("Stopping server...");

        stopFunction.run();

    }

}
