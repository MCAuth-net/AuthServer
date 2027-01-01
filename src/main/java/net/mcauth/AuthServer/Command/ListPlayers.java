package net.mcauth.AuthServer.Command;

import net.mcauth.AuthServer.Util.Command.Command;
import net.minestom.server.MinecraftServer;
import net.minestom.server.entity.Player;

public class ListPlayers extends Command {

    public ListPlayers() {

        super("List", "Lists current online players.", "ls");

    }

    @Override
    public void execute(String[] args) {

        StringBuilder players = new StringBuilder();

        for (Player player : MinecraftServer.getConnectionManager().getOnlinePlayers()) {

            String newString = player.getUsername();

            if (players.length() < MinecraftServer.getConnectionManager().getOnlinePlayerCount() - 1) newString += ", ";

            players.append(newString);

        }

        main.logger.info("Connected players: {}", MinecraftServer.getConnectionManager().getOnlinePlayerCount());
        if (MinecraftServer.getConnectionManager().getOnlinePlayerCount() != 0) main.logger.info(players.toString());

    }

}
