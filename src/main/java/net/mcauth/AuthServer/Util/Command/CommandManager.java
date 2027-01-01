package net.mcauth.AuthServer.Util.Command;

import net.mcauth.AuthServer.Main;
import org.jline.reader.Candidate;
import org.jline.reader.Completer;
import org.jline.reader.LineReader;
import org.jline.reader.ParsedLine;

import java.util.*;

public class CommandManager implements Completer {

    private final Map<String, Command> lookup = new HashMap<>();
    private final List<Command> commands = new ArrayList<>();

    public void register(Command command) {

        List<String> keys = new ArrayList<>(command.aliases());
        keys.add(command.name());

        for (String key : keys) {

            if (lookup.putIfAbsent(key.toLowerCase(Locale.ROOT), command) != null) throw new IllegalArgumentException("Command already registered: " + key);

        }

        commands.add(command);

    }

    public void dispatch(String line) {

        if (line.isBlank()) return;

        String[] parts = line.strip().split("\\s+");
        Command command = lookup.get(parts[0].toLowerCase(Locale.ROOT));

        if (command == null) {

            Main.getInstance().logger.info("Unknown command: {}. Type 'help'.", parts[0]);
            return;

        }

        command.execute(Arrays.copyOfRange(parts, 1, parts.length));

    }

    public List<Command> commands() {

        return List.copyOf(commands);

    }

    @Override
    public void complete(LineReader reader, ParsedLine line, List<Candidate> candidates) {

        if (line.wordIndex() == 0) {

            commands.forEach(c -> candidates.add(new Candidate(c.name())));
            return;

        }

        Command command = lookup.get(line.words().getFirst().toLowerCase(Locale.ROOT));
        if (command == null) return;

        String[] args = line.words().subList(1, line.wordIndex() + 1).toArray(String[]::new);
        command.complete(args).forEach(s -> candidates.add(new Candidate(s)));

    }

}