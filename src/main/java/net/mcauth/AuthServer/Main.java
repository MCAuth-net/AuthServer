package net.mcauth.AuthServer;

import com.viaversion.minestom.ViaMinestom;
import io.papermc.pearl.console.log4j.ConsoleShutdown;
import net.mcauth.AuthServer.Util.Config;
import net.mcauth.AuthServer.Util.Command.Console;
import net.mcauth.AuthServer.Util.Database.Database;
import net.mcauth.AuthServer.Util.Event.EventManager;
import net.mcauth.AuthServer.Util.IPManager;
import net.mcauth.AuthServer.Util.LanguageManager;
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

        lang = new Config("MCAuth", "lang/en.yml");

        logger.info(lang.getString("startup.init.config", "Config initialized!"));

        long started = System.currentTimeMillis();

        System.setProperty("minestom.proxy-protocol.mutable", "true");
        System.setProperty("minestom.proxy-protocol.required.mutable", "true");

        server = MinecraftServer.init(new Auth.Online());
        instanceManager = MinecraftServer.getInstanceManager();
        instance = this;
        MinecraftServer.setBrandName(lang.getString("server.brand", "MCAuth Auth Server"));

        Console.init();
        EventManager.init();
        WorldManager.init();
        IPManager.init();
        LanguageManager.init();

        database = new Database();

        database.init();

        ViaMinestom.create().start(
                server,
                config.getString("server.address"),
                config.getInt("server.port")
        );

        float took = (System.currentTimeMillis() - started) / 1000f;
        logger.info(lang.getString("startup.finish", "Server now available on port {} [{}s]"), config.getInt("server.port"), took);

        ConsoleShutdown.disableDefaultHooks();

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {

            logger.info(lang.getString("shutdown.server", "Shutting down..."));

            database.close();

            ConsoleShutdown.shutdown();

        }));

    }

    public static Main getInstance() {

        return instance;

    }

}
