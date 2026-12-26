package net.mcauth.AuthServer.Event;

import net.kyori.adventure.sound.Sound;
import net.mcauth.AuthServer.Util.Event.Event;
import net.mcauth.AuthServer.Util.WorldGen.OptionsModern;
import net.minestom.server.entity.Player;
import net.minestom.server.event.player.PlayerHandAnimationEvent;
import net.minestom.server.event.player.PlayerMoveEvent;
import net.minestom.server.sound.SoundEvent;

public class MenuInteractEvent {

    @Event
    public void onMoveMouse(PlayerMoveEvent event) {

        Player player = event.getPlayer();
        OptionsModern options = OptionsModern.optionsModern.get(player);

        if (event.getNewPosition().sameView(player.getPreviousPosition())) return;

        if (options.shouldSoundUpdate()) player.playSound(Sound.sound(SoundEvent.UI_BUTTON_CLICK, Sound.Source.MASTER, 0.25f, 1.0f));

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
        else if (OptionsModern.isLookingAt(player, options.getConfirmButton())) options.clickConfirm();

    }

}

