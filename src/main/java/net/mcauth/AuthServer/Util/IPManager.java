package net.mcauth.AuthServer.Util;

import com.ibm.icu.util.ULocale;
import com.maxmind.geoip2.DatabaseReader;
import com.maxmind.geoip2.exception.GeoIp2Exception;
import net.mcauth.AuthServer.Main;
import net.minestom.server.entity.Player;

import java.io.IOException;
import java.io.InputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.SocketAddress;

public class IPManager {

    private static Main main = Main.getInstance();
    private static DatabaseReader reader;

    public static void init() {

        try (InputStream db = IPManager.class.getResourceAsStream("/dbip-country-lite-2026-12.mmdb")) {

            if (db == null) {

                main.logger.warn("dbip-country-lite-2026-12.mmdb not found in resources");

            }

            reader = new DatabaseReader.Builder(db).build();

            main.logger.info(main.lang.getString("startup.init.ip", "IP database initialized!"));

        } catch (IOException e) {

            main.logger.warn("Could not load GeoIP database", e);

        }

    }

    public static String getCountry(String stringAddress) {

        try {

            InetAddress address = InetAddress.getByName(stringAddress);

            return reader.tryCountry(address)
                    .map(response -> response.country().isoCode())
                    .orElse(null);

        } catch (IOException | GeoIp2Exception e) {

            return null;

        }

    }

    public static String getLanguage(String stringAddress) {

        String country = getCountry(stringAddress);

        if (country == null) return null;

        String language = ULocale.addLikelySubtags(new ULocale("und", country))
                .getLanguage();

        return language.isEmpty() || language.equals("und") ? null : language;

    }

    public static String pingLanguage(SocketAddress remote) {

        if (remote instanceof InetSocketAddress socket && socket.getAddress() != null) {

            String language = getLanguage(socket.getAddress().getHostAddress());

            if (language != null) return language;

        }

        return "en";

    }

}
