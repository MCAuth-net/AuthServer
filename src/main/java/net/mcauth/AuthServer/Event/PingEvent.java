package net.mcauth.AuthServer.Event;

import net.mcauth.AuthServer.Main;
import net.mcauth.AuthServer.Util.Config;
import net.mcauth.AuthServer.Util.Event.Event;
import net.mcauth.AuthServer.Util.IPManager;
import net.mcauth.AuthServer.Util.LanguageManager;
import net.minestom.server.event.server.ServerListPingEvent;
import net.minestom.server.ping.Status;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

public class PingEvent {

    private static Main main = Main.getInstance();
    private byte[] image;

    @Event
    public void onPing(ServerListPingEvent event) {

        if (image == null) {

            Path imagePath = Path.of("MCAuth", main.config.getString("server.icon", "server-icon.png"));

            try {

                if (!Files.exists(imagePath)) {

                    Files.createDirectories(imagePath.getParent());

                    try (InputStream in = Main.class.getResourceAsStream("/server-icon.png")) {

                        if (in == null) {

                            throw new IllegalStateException("Default server-icon.png is missing from the jar");

                        }

                        Files.copy(in, imagePath);

                    }

                }


                BufferedImage scaled = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
                Graphics2D g = scaled.createGraphics();

                try {

                    g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
                    g.drawImage(ImageIO.read(imagePath.toFile()), 0, 0, 64, 64, null);

                } finally {

                    g.dispose();

                }

                ByteArrayOutputStream out = new ByteArrayOutputStream();
                ImageIO.write(scaled, "png", out);

                image = out.toByteArray();

            } catch (IOException e) {

                throw new RuntimeException("Could not load server icon", e);

            }

        }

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
                .favicon(image)
                .build()
        );

    }

}
