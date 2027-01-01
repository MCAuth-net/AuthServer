package net.mcauth.AuthServer.Util.Command;

import net.mcauth.AuthServer.Main;

import java.util.List;

public abstract class Command {

    public Main main = Main.getInstance();

    private final String name;
    private final String description;
    private final List<String> aliases;

    protected Command(String name, String description, String... aliases) {

        this.name = name;
        this.description = description;
        this.aliases = List.of(aliases);

    }

    public abstract void execute(String[] args);

    public List<String> complete(String[] args) {

        return List.of();

    }

    public String name() { return name; }
    public String description() { return description; }
    public List<String> aliases() { return aliases; }

}
