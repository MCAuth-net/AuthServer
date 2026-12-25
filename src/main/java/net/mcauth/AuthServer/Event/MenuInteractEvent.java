package net.mcauth.AuthServer.Event;

import net.mcauth.AuthServer.Util.Event.Event;
import net.mcauth.AuthServer.Util.WorldGen.OptionsModern;
import net.minestom.server.entity.Player;
import net.minestom.server.event.player.PlayerHandAnimationEvent;
import net.minestom.server.event.player.PlayerMoveEvent;

public class MenuInteractEvent {

    @Event
    public void onMoveMouse(PlayerMoveEvent event) {

        Player player = event.getPlayer();
        OptionsModern options = OptionsModern.optionsModern.get(player);

        if (event.getNewPosition().sameView(player.getPreviousPosition())) return;

        options.updateOnChange();

    }

    @Event
    public void onClick(PlayerHandAnimationEvent event) {

        Player player = event.getPlayer();
        OptionsModern options = OptionsModern.optionsModern.get(player);

        if (!options.isOn()) return;

        if (options.hasChosen() && OptionsModern.isLookingAt(player, options.getCancelButton())) options.clickCancel();
        else if (OptionsModern.isLookingAt(player, options.getAgreeButton())) options.clickAgree();
        else if (OptionsModern.isLookingAt(player, options.getDenyButton())) options.clickDeny();

    }

}

