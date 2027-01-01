package net.mcauth.AuthServer.Util.Command;

import io.papermc.pearl.console.ConsoleKeys;
import io.papermc.pearl.console.PearlConsole;
import io.papermc.pearl.console.log4j.PearlConsoleAppender;
import net.mcauth.AuthServer.Command.*;
import net.mcauth.AuthServer.Main;
import net.minestom.server.MinecraftServer;
import org.jline.reader.LineReader;

import java.nio.file.Path;

public class Console {

    private static Main main = Main.getInstance();;
    private static PearlConsole console;
    private static final CommandManager commands = new CommandManager();

    public static void init() {

        commands.register(new Help(commands));
        commands.register(new Languages());
        commands.register(new Stop(Console::stop));
        commands.register(new ListPlayers());

        console = PearlConsole.builder()
                .logger(main.logger)
                .commands(commands::dispatch)
                .terminal(terminal -> terminal.prompt("> ")
                        .reader(builder -> {

                            LineReader reader = builder
                                    .variable(LineReader.HISTORY_FILE, Path.of(".console_history"))
                                    .completer(commands)
                                    .option(LineReader.Option.DISABLE_EVENT_EXPANSION, true)
                                    .build();

                            ConsoleKeys.bindKeypad(reader);

                            return reader;

                        })
                        .onInterrupt(line -> {

                            if (line.isEmpty()) {

                                stop();

                            }

                        })
                        .onEndOfFile(Console::stop))
                .plain(plain -> plain.onInputEnd(() -> main.logger.info("Console input ended")))
                .build();

        PearlConsoleAppender.attach(console);
        new Thread(console::run, "Console thread").start();

        main.logger.info("Console initialized!");

    }

    private static void stop() {

        console.stopping();
        MinecraftServer.stopCleanly();

    }

}