package net.mcauth.AuthServer.Event;

import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import net.mcauth.AuthServer.Main;
import net.mcauth.AuthServer.Util.Config;
import net.mcauth.AuthServer.Util.Event.Event;
import net.mcauth.AuthServer.Util.IPManager;
import net.mcauth.AuthServer.Util.LanguageManager;
import net.minestom.server.event.server.ServerListPingEvent;
import net.minestom.server.ping.Status;

public class PingEvent {

    private static Main main = Main.getInstance();

    @Event
    public void onPing(ServerListPingEvent event) {

        Config lang = LanguageManager.getLang(IPManager.pingLanguage(event.getConnection().getRemoteAddress()));

        event.setStatus(Status.builder()
                .description(
                        lang.getComponent("server.motd.first", "<#3c8527><b>MCAuth</b> <white>verification server")
                                .appendNewline()
                                .append(lang.getComponent("server.motd.second", "<white>Don't join if it wasn't you!"))
                )
                .playerInfo(Status.PlayerInfo.builder()
                        .onlinePlayers(main.config.getInt("server.players.current", 0))
                        .maxPlayers(main.config.getInt("server.players.max", 0))
                        .build()
                )
                .build()
        );

    }

}
