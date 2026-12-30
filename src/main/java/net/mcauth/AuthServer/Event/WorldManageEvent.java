package net.mcauth.AuthServer.Event;

import com.viaversion.minestom.ViaMinestom;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.mcauth.AuthServer.Main;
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

    private static Main main = Main.getInstance();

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

        String address = player.getPlayerConnection().getServerAddress();
        String suffix = main.config.getString("server.suffix", "mcauth.net");
        String dotSuffix = "." + suffix;

        StringBuilder kickStringMessage = new StringBuilder();

        if (!address.endsWith(dotSuffix)) {

            for (String line : main.lang.getStringList("menu.modern.kick.wrong-address")) {

                kickStringMessage.append(line).append("<newline>");

            }

            player.kick(MiniMessage.miniMessage().deserialize(kickStringMessage.toString()));
            return;

        }

        String mnemonic = address.substring(0, address.length() - dotSuffix.length());

        if (mnemonic.isEmpty() || !address.endsWith(suffix)) {

            for (String line : main.lang.getStringList("menu.modern.kick.wrong-address")) {

                kickStringMessage.append(line).append("<newline>");

            }

            player.kick(MiniMessage.miniMessage().deserialize(kickStringMessage.toString()));
            return;

        }

        if (!main.database.exists("mnemonic:" + mnemonic)) {

            for (String line : main.lang.getStringList("menu.modern.kick.mnemonic-not-found")) {

                kickStringMessage.append(line).append("<newline>");

            }

            player.kick(MiniMessage.miniMessage().deserialize(kickStringMessage.toString()));
            return;

        }

        String token = main.database.get("mnemonic:" + mnemonic);

        main.database.delete("mnemonic:" + mnemonic);

        if (player.getPlayerConnection().getProtocolVersion() > 762) {

            OptionsModern options = new OptionsModern(player, token);
            OptionsModern.optionsModern.put(player, options);
            options.place();

        } else {

            for (String line : main.lang.getStringList("menu.kick.not-supported")) {

                kickStringMessage.append(line).append("<newline>");

            }

            player.kick(MiniMessage.miniMessage().deserialize(kickStringMessage.toString()));

        }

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
