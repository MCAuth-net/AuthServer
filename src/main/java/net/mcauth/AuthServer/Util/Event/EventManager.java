package net.mcauth.AuthServer.Util.Event;

import net.mcauth.AuthServer.Main;
import net.minestom.server.MinecraftServer;
import net.minestom.server.event.GlobalEventHandler;
import io.github.classgraph.*;
import java.lang.reflect.*;

public class EventManager {

    private static Main main = Main.getInstance();
    public static GlobalEventHandler eventHandler;

    public static void init() {

        eventHandler = MinecraftServer.getGlobalEventHandler();
        registerAll("net.mcauth.AuthServer.Event");

        main.logger.info(main.lang.getString("startup.init.events", "Event manager initialized!"));

    }

    public static void registerAll(String packageName) {

        try (ScanResult scan = new ClassGraph()
                .enableAllInfo()
                .acceptPackages(packageName)
                .scan()) {

            for (ClassInfo info : scan.getClassesWithMethodAnnotation(Event.class.getName())) {

                try {

                    var constructor = info.loadClass().getDeclaredConstructor();
                    constructor.setAccessible(true);
                    register(constructor.newInstance());

                } catch (ReflectiveOperationException e) {

                    throw new RuntimeException("Could not create " + info.getName(), e);

                }

            }

        }

    }

    public static void register(Object listener) {

        for (Method method : listener.getClass().getDeclaredMethods()) {

            if (!method.isAnnotationPresent(Event.class)) continue;

            if (method.getParameterCount() != 1 || !net.minestom.server.event.Event.class.isAssignableFrom(method.getParameterTypes()[0])) {

                throw new IllegalStateException("@Event method needs exactly one event parameter: " + method);

            }

            method.setAccessible(true);
            addListener(method.getParameterTypes()[0].asSubclass(net.minestom.server.event.Event.class), listener, method);

        }

    }

    private static <E extends net.minestom.server.event.Event> void addListener(Class<E> eventType, Object listener, Method method) {

        main.logger.info(main.lang.getString("", "Registered {}"), method.getName());

        MinecraftServer.getGlobalEventHandler().addListener(eventType, event -> {

            try {

                method.invoke(listener, event);

            } catch (ReflectiveOperationException e) {

                throw new RuntimeException("Error in " + method, e);

            }

        });

    }

}
