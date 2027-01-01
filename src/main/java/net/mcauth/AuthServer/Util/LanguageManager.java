package net.mcauth.AuthServer.Util;

import net.mcauth.AuthServer.Main;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.*;
import java.util.*;

public class LanguageManager {

    private static Main main = Main.getInstance();

    private static HashMap<String, Config> languages = new HashMap<>();

    public static void init() {

        URL url = Main.class.getResource("/lang");

        if (url == null) throw new IllegalStateException("lang folder not found in resources");

        try {

            URI uri = url.toURI();

            if (uri.getScheme().equals("jar")) {

                try (FileSystem jar = FileSystems.newFileSystem(uri, Map.of())) {

                    loadFolder(jar.getPath("/lang"));

                }

            } else {

                loadFolder(Path.of(uri));

            }

            main.logger.info(main.lang.getString("startup.init.language.success", "Loaded {} languages!"), languages.size());

        } catch (IOException | URISyntaxException e) {

            main.logger.error(main.lang.getString("startup.init.language.error", "Failed to initialize language manager"), e);

        }

    }

    private static void loadFolder(Path langDir) throws IOException {

        try (DirectoryStream<Path> stream = Files.newDirectoryStream(langDir, "*.yml")) {

            for (Path file : stream) {

                if (!Files.isRegularFile(file)) continue;

                String name = file.getFileName().toString();
                Config language = new Config("MCAuth", "lang/" + name);
                languages.put(name.replace(".yml", "").toLowerCase(), language);

            }

        }

    }

    public static Config getLang(String countryCode) {

        Config language = languages.get(countryCode.toLowerCase());

        if (language == null) return main.lang;

        return language;

    }

    public static Set<String> allLanguages() {

        return languages.keySet();

    }

}
