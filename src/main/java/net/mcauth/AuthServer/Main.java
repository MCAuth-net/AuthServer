package net.mcauth.AuthServer;

import com.viaversion.minestom.ViaMinestom;
import net.mcauth.AuthServer.Util.Config;
import net.mcauth.AuthServer.Util.Database.Database;
import net.mcauth.AuthServer.Util.Event.EventManager;
import net.mcauth.AuthServer.Util.IPManager;
import net.mcauth.AuthServer.Util.WorldGen.WorldManager;
import net.minestom.server.Auth;
import net.minestom.server.MinecraftServer;
import net.minestom.server.instance.InstanceManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Main {

    public static Main instance;

    public MinecraftServer server;
    public InstanceManager instanceManager;
    public Logger logger;
    public Config config;
    public Config lang;
    public Database database;

    void main() {

        logger = LoggerFactory.getLogger(Main.class);

        logger.info("Starting up MCAuth server...");

        config = new Config("MCAuth", "config.yml");

        String langString = config.getString("server.lang", "en_US");

        try {

            Config language = new Config("MCAuth", "lang/" + langString + ".yml");

            lang = language;

        } catch (Exception e) {

            logger.error("Failed to use lang {}: ", langString, e);
            lang = new Config("MCAuth", "lang/en_US.yml");

        }

        logger.info(lang.getString("startup.init.config", "Config initialized!"));

        long started = System.currentTimeMillis();

        server = MinecraftServer.init(new Auth.Online());
        instanceManager = MinecraftServer.getInstanceManager();
        instance = this;
        MinecraftServer.setBrandName(lang.getString("server.brand", "MCAuth Auth Server"));

        EventManager.init();
        WorldManager.init();
        IPManager.init();

        database = new Database();

        database.init();

        ViaMinestom.create().start(
                server,
                config.getString("server.address"),
                config.getInt("server.port")
        );

        float took = (System.currentTimeMillis() - started) / 1000f;
        logger.info(lang.getString("startup.finish", "Server now available on port {} [{}s]"), config.getInt("server.port"), took);

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {

            logger.info(lang.getString("shutdown.server", "Shutting down..."));

            database.close();

        }));

    }

    public static Main getInstance() {

        return instance;

    }

}
