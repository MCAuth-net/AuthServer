package net.mcauth.AuthServer.Util;

import net.mcauth.AuthServer.Main;

import java.io.IOException;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;

public class LanguageManager {

    private static Main main = Main.getInstance();

    private static HashMap<String, Config> languages = new HashMap<>();

    public static void init() {

        URL url = Main.class.getResource("/lang");

        if (url == null) throw new IllegalStateException("lang folder not found in resources");

        try {

            Path langDir = Path.of(url.toURI());

            DirectoryStream<Path> stream = Files.newDirectoryStream(langDir);

            int size = 0;

            for (Path file : stream) {

                if (!Files.isRegularFile(file)) continue;

                Config language = new Config("MCAuth", "lang/" + file.getFileName().toString());
                languages.put(file.getFileName().toString().replace(".yml", ""), language);

                size++;

            }

            main.logger.info(main.lang.getString("startup.init.language.success", "Loaded {} languages!"), size);

        } catch (IOException | URISyntaxException e) {

            main.logger.error(main.lang.getString("startup.init.language.error", "Failed to initialize language manager"));

        }

    }

    public static Config getLang(String countryCode) {

        Config language = languages.get(countryCode.toLowerCase());

        if (language == null) return main.lang;

        return language;

    }

}
