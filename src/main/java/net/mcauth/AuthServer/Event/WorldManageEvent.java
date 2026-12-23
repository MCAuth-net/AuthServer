package net.mcauth.AuthServer.Event;

import net.mcauth.AuthServer.Util.Event.Event;
import net.mcauth.AuthServer.Util.WorldGen.OptionsModern;
import net.mcauth.AuthServer.Util.WorldGen.WorldManager;
import net.minestom.server.MinecraftServer;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.GameMode;
import net.minestom.server.entity.Player;
import net.minestom.server.event.player.AsyncPlayerConfigurationEvent;
import net.minestom.server.event.player.PlayerDisconnectEvent;
import net.minestom.server.event.player.PlayerSpawnEvent;
import net.minestom.server.instance.Instance;

public class WorldManageEvent {

    @Event
    public void playerJoinEvent(AsyncPlayerConfigurationEvent event) {

        Player player = event.getPlayer();
        event.setSpawningInstance(WorldManager.loadWorld("normal"));
        player.setRespawnPoint(new Pos(0.5, 40, 0.5));
        player.setGameMode(GameMode.ADVENTURE);

    }

    @Event
    public void playerSpawnEvent(PlayerSpawnEvent event) {

        if (!event.isFirstSpawn()) return;

        Player player = event.getPlayer();

        OptionsModern options = new OptionsModern(player);
        OptionsModern.optionsModern.put(player, options);
        options.place();

    }

    @Event
    public void playerLeaveEvent(PlayerDisconnectEvent event) {

        Instance instance = event.getPlayer().getInstance();

        if (instance == null) return;

        MinecraftServer.getSchedulerManager().scheduleNextTick(() -> {

            MinecraftServer.getInstanceManager().unregisterInstance(instance);

        });

    }

}
