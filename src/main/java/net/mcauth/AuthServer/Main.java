package net.mcauth.AuthServer;

import com.viaversion.minestom.ViaMinestom;
import net.mcauth.AuthServer.Util.Config;
import net.mcauth.AuthServer.Util.Event.EventManager;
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

    void main() {

        logger = LoggerFactory.getLogger(Main.class);

        logger.info("Starting up MCAuth server...");

        long started = System.currentTimeMillis();

        server = MinecraftServer.init(new Auth.Online());
        instanceManager = MinecraftServer.getInstanceManager();
        instance = this;

        EventManager.init();

        logger.info("Event manager initialized!");

        config = new Config("MCAuth", "config.yml");

        logger.info("Config initialized!");

        WorldManager.init();

        logger.info("World manager initialized!");

        ViaMinestom.create().start(
                server,
                config.getString("server.address"),
                config.getInt("server.port")
        );

        float took = (System.currentTimeMillis() - started) / 1000f;
        logger.info("Server now available on port {} [{}s]", config.getInt("server.port"), took);

    }

    public static Main getInstance() {

        return instance;

    }

}
