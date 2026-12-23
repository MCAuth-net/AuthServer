package net.mcauth.AuthServer.Event;

import net.mcauth.AuthServer.Util.Event.Event;
import net.mcauth.AuthServer.Util.WorldGen.OptionsModern;
import net.minestom.server.entity.Player;
import net.minestom.server.event.player.PlayerMoveEvent;

public class MenuInteractEvent {

    @Event
    public void onMoveMouse(PlayerMoveEvent event) {

        Player player = event.getPlayer();
        OptionsModern options = OptionsModern.optionsModern.get(player);

        if (event.getNewPosition().sameView(player.getPreviousPosition())) return;

        options.updateDisplay();

    }

}

