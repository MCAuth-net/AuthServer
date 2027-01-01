package net.mcauth.AuthServer.Command;

import net.mcauth.AuthServer.Util.Command.Command;
import net.mcauth.AuthServer.Util.Command.CommandManager;
import net.mcauth.AuthServer.Util.LanguageManager;

public class Languages extends Command {

    public Languages() {

        super("Languages", "List the loaded languages, or load new ones.", "lang", "langs");

    }

    @Override
    public void execute(String[] args) {

        main.logger.info("Loaded languages: {}", LanguageManager.allLanguages().size());

        for (String lang : LanguageManager.allLanguages()) main.logger.info("- {}", lang);

    }

}
