package net.mcauth.AuthServer.Util;

import com.maxmind.geoip2.DatabaseReader;
import com.maxmind.geoip2.exception.GeoIp2Exception;
import net.mcauth.AuthServer.Main;

import java.io.IOException;
import java.io.InputStream;
import java.net.InetAddress;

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

}
