package net.mcauth.AuthServer.Util.WorldGen;

import net.kyori.adventure.sound.Sound;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import net.mcauth.AuthServer.Main;
import net.mcauth.AuthServer.Util.Config;
import net.mcauth.AuthServer.Util.Database.DatabaseCalls;
import net.mcauth.AuthServer.Util.Event.Event;
import net.mcauth.AuthServer.Util.IPManager;
import net.mcauth.AuthServer.Util.LanguageManager;
import net.minestom.server.collision.BoundingBox;
import net.minestom.server.color.Color;
import net.minestom.server.component.DataComponents;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.entity.Entity;
import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.Player;
import net.minestom.server.entity.metadata.display.AbstractDisplayMeta;
import net.minestom.server.entity.metadata.display.BlockDisplayMeta;
import net.minestom.server.entity.metadata.display.TextDisplayMeta;
import net.minestom.server.entity.metadata.projectile.FireworkRocketMeta;
import net.minestom.server.instance.Instance;
import net.minestom.server.instance.block.Block;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.minestom.server.item.component.FireworkExplosion;
import net.minestom.server.item.component.FireworkList;
import net.minestom.server.sound.SoundEvent;
import net.minestom.server.timer.TaskSchedule;

import java.util.HashMap;
import java.util.function.Supplier;
import java.util.List;

public class OptionsModern {

    public static HashMap<Player, OptionsModern> optionsModern = new HashMap<>();

    private static Main main = Main.getInstance();

    private Player player;
    private String token;
    private boolean canChose;
    private Instance instance;
    private Config lang;

    private boolean onAgree;
    private boolean onDeny;
    private boolean inTransition;

    private Entity title;
    private Entity description;

    private Entity agreeTitle;
    private Entity agreeDescription;
    private Entity agreeButton;

    private Entity denyTitle;
    private Entity denyDescription;
    private Entity denyButton;

    private Entity cancelButton;
    private Entity confirmButton;

    public OptionsModern(Player player, String token) {

        this.player = player;
        this.token = token;
        this.instance = player.getInstance();
        this.lang = LanguageManager.getLang(IPManager.pingLanguage(player.getPlayerConnection().getRemoteAddress()));
        this.canChose = false;

        this.inTransition = false;

        this.title = new Entity(EntityType.TEXT_DISPLAY);
        this.description = new Entity(EntityType.TEXT_DISPLAY);

        this.agreeTitle = new Entity(EntityType.TEXT_DISPLAY);
        this.agreeDescription = new Entity(EntityType.TEXT_DISPLAY);
        this.agreeButton = new Entity(EntityType.BLOCK_DISPLAY);

        this.denyTitle = new Entity(EntityType.TEXT_DISPLAY);
        this.denyDescription = new Entity(EntityType.TEXT_DISPLAY);
        this.denyButton = new Entity(EntityType.BLOCK_DISPLAY);

        this.cancelButton = new Entity(EntityType.TEXT_DISPLAY);
        this.confirmButton = new Entity(EntityType.TEXT_DISPLAY);
        this.confirmButton.editEntityMeta(TextDisplayMeta.class, meta -> meta.setBackgroundColor(0x00000000));

    }

    public void place() {

        final int[] seconds = {3};

        Instance instance = player.getInstance();
        lockPlayer(player);

        title.setNoGravity(true);
        title.setInstance(instance, player.getPosition()
                .add(0.0d, 3.9d, 5.0d)
                .withView(180.0f, 10.0f));

        description.setNoGravity(true);
        description.setInstance(instance, player.getPosition()
                .add(0.0d, 3.2d, 5.0d)
                .withView(180.0f, 10.0f));

        title.editEntityMeta(TextDisplayMeta.class, meta -> {

            meta.setText(lang.getComponent("menu.modern.components.title", "<white><b>Welcome to <#3c8527>MCAuth<white>!"));
            meta.setShadow(true);
            meta.setAlignment(TextDisplayMeta.Alignment.CENTER);
            meta.setBillboardRenderConstraints(AbstractDisplayMeta.BillboardConstraints.FIXED);
            meta.setBackgroundColor(0x00000000);
            meta.setTransformationInterpolationDuration(10);
            meta.setTransformationInterpolationStartDelta(0);
            meta.setScale(new Vec(2.0d));

        });

        description.editEntityMeta(TextDisplayMeta.class, meta -> {

            meta.setText(
                    lang.getComponent(
                            "menu.modern.components.description_timer",
                            "<#b0b0b0>You can log in in <#ffffff><time><#b0b0b0>.",
                            TagResolver.resolver(
                                    Placeholder.unparsed("time", seconds[0] + "s")
                            )
                    )
            );
            meta.setShadow(true);
            meta.setAlignment(TextDisplayMeta.Alignment.CENTER);
            meta.setBillboardRenderConstraints(AbstractDisplayMeta.BillboardConstraints.FIXED);
            meta.setBackgroundColor(0x00000000);
            meta.setTransformationInterpolationDuration(10);
            meta.setTransformationInterpolationStartDelta(0);
            meta.setScale(new Vec(1.5d));

        });

        cancelButton.editEntityMeta(TextDisplayMeta.class, meta -> {

            meta.setText(lang.getComponent("menu.modern.components.cancel", "CANCEL", TextColor.color(0xffffaaaa)));
            meta.setBackgroundColor(0x77ff0000);
            meta.setShadow(true);
            meta.setTranslation(new Vec(0.0d, -1.0d, 0.0d));

        });

        cancelButton.setNoGravity(true);
        cancelButton.setInstance(instance, player.getPosition()
                .add(0.0d, 0.5d, 0.75d)
                .withView(180.0f, -25.0f));
        cancelButton.setBoundingBox(new BoundingBox(0.7, 0.2, 0.1, new Vec(-0.35, 0.4, -0.1d)));

        player.scheduler().submitTask(new Supplier<>() {

            boolean first = true;

            @Override
            public TaskSchedule get() {

                if (first) {

                    first = false;
                    updateDisplay();
                    return TaskSchedule.seconds(1);

                }

                if (seconds[0] <= 0) {

                    description.editEntityMeta(TextDisplayMeta.class, meta -> {

                        meta.setText(
                                lang.getComponent(
                                        "menu.modern.components.description",
                                        "<#b0b0b0>You can log in!"
                                )
                        );

                    });
                    player.playSound(Sound.sound(SoundEvent.ITEM_TRIDENT_RETURN, Sound.Source.MASTER, 1.0f, 1.0f));

                    canChose = true;
                    updateDisplay();

                    return TaskSchedule.stop();

                }

                player.playSound(Sound.sound(SoundEvent.BLOCK_NOTE_BLOCK_BIT, Sound.Source.MASTER, 1f, 2.0f - seconds[0] * 0.3f));

                description.editEntityMeta(TextDisplayMeta.class, meta -> {

                    meta.setText(
                            lang.getComponent(
                                    "menu.modern.components.description_timer",
                                    "<#b0b0b0>You can log in in <#ffffff><time><#b0b0b0>.",
                                    TagResolver.resolver(
                                            Placeholder.unparsed("time", seconds[0] + "s")
                                    )
                            )
                    );

                });

                seconds[0]--;
                updateDisplay();

                return TaskSchedule.seconds(1);

            }

        });

        player.scheduler().submitTask(new Supplier<>() {

            @Override
            public TaskSchedule get() {

                if (!canChose) return TaskSchedule.seconds(1);

                player.playSound(Sound.sound(SoundEvent.BLOCK_BEACON_AMBIENT, Sound.Source.MASTER, 0.3f, 1.0f));

                return TaskSchedule.seconds(5);

            }

        });

        placeAgree();
        placeDeny();

        updateDisplay();

    }

    public void placeAgree() {

        agreeButton.editEntityMeta(BlockDisplayMeta.class, meta -> {

            meta.setBlockState(canChose ? Block.EMERALD_BLOCK : Block.COAL_BLOCK);
            meta.setScale(new Vec(2d));

        });

        agreeTitle.editEntityMeta(TextDisplayMeta.class, meta -> {

            meta.setText(lang.getComponent("menu.modern.components.agree.title", "<#00ff00>Agree"));
            meta.setShadow(true);
            meta.setAlignment(TextDisplayMeta.Alignment.CENTER);
            meta.setBillboardRenderConstraints(AbstractDisplayMeta.BillboardConstraints.FIXED);
            meta.setScale(new Vec(1.3d));

        });

        agreeDescription.editEntityMeta(TextDisplayMeta.class, meta -> {

            meta.setText(lang.getComponent("menu.modern.components.agree.description", "Are you sure you\nwant to log in?"));
            meta.setShadow(true);
            meta.setAlignment(TextDisplayMeta.Alignment.CENTER);
            meta.setBillboardRenderConstraints(AbstractDisplayMeta.BillboardConstraints.FIXED);
            meta.setBackgroundColor(0x00000000);
            meta.setScale(new Vec(1.1d));

        });

        agreeTitle.setNoGravity(true);
        agreeTitle.setInstance(instance, player.getPosition()
                .add(2.75d, 2.5d, 3.7d)
                .withView(165.0f, 0f));

        agreeDescription.setNoGravity(true);
        agreeDescription.setInstance(instance, player.getPosition()
                .add(2.75d, 1.8d, 3.7d)
                .withView(165.0f, 0f));

        agreeButton.setNoGravity(true);
        agreeButton.setInstance(instance, player.getPosition()
                .add(4.25d, -0.75d, 4.75d)
                .withView(165.0f, 0f));
        agreeButton.setBoundingBox(new BoundingBox(2.2, 2.2, 2.2, Vec.ZERO));

    }

    public void placeDeny() {

        denyButton.editEntityMeta(BlockDisplayMeta.class, meta -> {

            meta.setBlockState(canChose ? Block.REDSTONE_BLOCK : Block.COAL_BLOCK);
            meta.setScale(new Vec(2d));

        });

        denyTitle.editEntityMeta(TextDisplayMeta.class, meta -> {

            meta.setText(lang.getComponent("menu.modern.components.deny.title", "<#ff0000>Decline", TextColor.color(0xff0000)));
            meta.setShadow(true);
            meta.setAlignment(TextDisplayMeta.Alignment.CENTER);
            meta.setBillboardRenderConstraints(AbstractDisplayMeta.BillboardConstraints.FIXED);
            meta.setScale(new Vec(1.3d));

        });

        denyDescription.editEntityMeta(TextDisplayMeta.class, meta -> {

            meta.setText(lang.getComponent("menu.modern.components.deny.description", "Decline if it was \nnot you."));
            meta.setShadow(true);
            meta.setAlignment(TextDisplayMeta.Alignment.CENTER);
            meta.setBillboardRenderConstraints(AbstractDisplayMeta.BillboardConstraints.FIXED);
            meta.setBackgroundColor(0x00000000);
            meta.setScale(new Vec(1.1d));

        });

        denyTitle.setNoGravity(true);
        denyTitle.setInstance(instance, player.getPosition()
                .add(-2.75d, 2.5d, 3.7d)
                .withView(-165.0f, 0f));

        denyDescription.setNoGravity(true);
        denyDescription.setInstance(instance, player.getPosition()
                .add(-2.75d, 1.8d, 3.7d)
                .withView(-165.0f, 0f));

        denyButton.setNoGravity(true);
        denyButton.setInstance(instance, player.getPosition()
                .add(-2.318d, -0.75d, 5.268d)
                .withView(-165.0f, 0f));
        denyButton.setBoundingBox(new BoundingBox(2.2, 2.2, 2.2, Vec.ZERO));

    }

    public void updateDisplay() {

        if (hasChosen()) {

            boolean isLooking = isLookingAt(player, cancelButton);

            cancelButton.editEntityMeta(TextDisplayMeta.class, meta -> {

                meta.setText(lang.getComponent("menu.modern.components.cancel", "CANCEL", TextColor.color(isLooking ? 0xffffffff : 0xffffaaaa)));
                meta.setBackgroundColor(isLooking ? 0x77ff4444 : 0x77ff0000);
                meta.setShadow(true);

            });

        }

        if (canChose) {

            boolean isLooking = isLookingAt(player, agreeButton);

            agreeButton.editEntityMeta(BlockDisplayMeta.class, meta -> {

                meta.setBlockState(canChose ? Block.EMERALD_BLOCK : Block.COAL_BLOCK);
                meta.setHasGlowingEffect(isLooking);

            });

        }

        if (canChose) {

            boolean isLooking = isLookingAt(player, denyButton);

            denyButton.editEntityMeta(BlockDisplayMeta.class, meta -> {

                meta.setBlockState(canChose ? Block.REDSTONE_BLOCK : Block.COAL_BLOCK);
                meta.setHasGlowingEffect(isLooking);

            });

        }

        if (onAgree) {

            boolean isLooking = isLookingAt(player, confirmButton);

            agreeButton.editEntityMeta(BlockDisplayMeta.class, meta -> {

                meta.setHasGlowingEffect(isLooking);

            });

        }

        if (onDeny) {

            boolean isLooking = isLookingAt(player, confirmButton);

            denyButton.editEntityMeta(BlockDisplayMeta.class, meta -> {

                meta.setHasGlowingEffect(isLooking);

            });

        }

    }

    public Entity getAgreeButton() {

        return agreeButton;

    }

    public Entity getDenyButton() {

        return denyButton;

    }

    public Entity getCancelButton() {

        return cancelButton;

    }

    public Entity getConfirmButton() {

        return confirmButton;

    }

    public boolean isOn()  {

        return isOn(player.getPosition());

    }

    public boolean isOn(Pos position) {

        return (isLookingAt(player, position, agreeButton) || isLookingAt(player, position, denyButton)) && canChose || (isLookingAt(player, position, cancelButton) || isLookingAt(player, position, confirmButton)) && hasChosen();

    }

    public void clickAgree() {

        if (!canChose || onAgree || onDeny) return;

        this.onAgree = true;
        this.onDeny = false;
        this.canChose = false;

        updateDisplay();

        title.editEntityMeta(TextDisplayMeta.class, meta -> {

            meta.setTransformationInterpolationDuration(5);
            meta.setTransformationInterpolationStartDelta(0);
            meta.setScale(Vec.ZERO);

        });

        description.editEntityMeta(TextDisplayMeta.class, meta -> {

            meta.setTransformationInterpolationDuration(5);
            meta.setTransformationInterpolationStartDelta(0);
            meta.setScale(Vec.ZERO);

        });

        agreeTitle.editEntityMeta(TextDisplayMeta.class, meta -> {

            meta.setTransformationInterpolationStartDelta(1);
            meta.setTransformationInterpolationDuration(5);
            meta.setPosRotInterpolationDuration(5);
            meta.setTranslation(new Vec(2.75d, 1.0d, 1.6d));

        });

        agreeDescription.editEntityMeta(TextDisplayMeta.class, meta -> {

            meta.setTransformationInterpolationStartDelta(1);
            meta.setTransformationInterpolationDuration(5);
            meta.setPosRotInterpolationDuration(5);
            meta.setScale(new Vec(0.75));
            meta.setTranslation(new Vec(2.75d, 0.70d, 1.6d));

        });

        agreeButton.editEntityMeta(BlockDisplayMeta.class, meta -> {

            meta.setScale(new Vec(1.25d));
            meta.setTransformationInterpolationStartDelta(1);
            meta.setTransformationInterpolationDuration(5);
            meta.setPosRotInterpolationDuration(5);
            meta.setTranslation(new Vec(3.6, 1.5d, 1.5d));
            meta.setHasGlowingEffect(false);

        });

        denyTitle.editEntityMeta(TextDisplayMeta.class, meta -> {

            meta.setTransformationInterpolationStartDelta(1);
            meta.setTransformationInterpolationDuration(5);
            meta.setPosRotInterpolationDuration(5);
            meta.setTranslation(new Vec(-2.75d, -0.5d, -2.0d));
            meta.setScale(Vec.ZERO);

        });

        denyDescription.editEntityMeta(TextDisplayMeta.class, meta -> {

            meta.setTransformationInterpolationStartDelta(1);
            meta.setTransformationInterpolationDuration(5);
            meta.setPosRotInterpolationDuration(5);
            meta.setScale(Vec.ZERO);
            meta.setTranslation(new Vec(-2.75d, -0.5d, -2.0d));

        });

        denyButton.editEntityMeta(BlockDisplayMeta.class, meta -> {

            meta.setScale(Vec.ZERO);
            meta.setTransformationInterpolationStartDelta(1);
            meta.setTransformationInterpolationDuration(5);
            meta.setPosRotInterpolationDuration(5);
            meta.setTranslation(new Vec(-3.0d, 0.5d, -2.0d));
            meta.setHasGlowingEffect(false);

        });

        cancelButton.editEntityMeta(TextDisplayMeta.class, meta -> {

            meta.setTranslation(new Vec(0.0d, 0.25d, 0.0d));

        });

        agreeTitle.setView(180.0f, 30.0f);
        agreeDescription.setView(180.0f, 15.0f);

        confirmButton.setNoGravity(true);
        confirmButton.setInstance(instance, player.getPosition()
                .add(-0.6d, 0.75d, 2.0d));
        confirmButton.setBoundingBox(new BoundingBox(1.3d, 1.3d, 1.3d, Vec.ZERO));

        player.playSound(Sound.sound(SoundEvent.BLOCK_RESPAWN_ANCHOR_CHARGE, Sound.Source.MASTER, 0.75f, 1.0f));

        agreeButton.teleport(agreeButton.getPosition()
                .withView(180.0f, 0.0f));

        updateDisplay();

    }

    public void clickDeny() {

        if (!canChose || onAgree || onDeny) return;

        this.onAgree = false;
        this.onDeny = true;
        this.canChose = false;

        updateDisplay();

        title.editEntityMeta(TextDisplayMeta.class, meta -> {

            meta.setTransformationInterpolationDuration(5);
            meta.setTransformationInterpolationStartDelta(0);
            meta.setScale(Vec.ZERO);

        });

        description.editEntityMeta(TextDisplayMeta.class, meta -> {

            meta.setTransformationInterpolationDuration(5);
            meta.setTransformationInterpolationStartDelta(0);
            meta.setScale(Vec.ZERO);

        });

        denyTitle.editEntityMeta(TextDisplayMeta.class, meta -> {

            meta.setTransformationInterpolationStartDelta(1);
            meta.setTransformationInterpolationDuration(5);
            meta.setPosRotInterpolationDuration(5);
            meta.setTranslation(new Vec(-2.75d, 1.0d, 1.6d));

        });

        denyDescription.editEntityMeta(TextDisplayMeta.class, meta -> {

            meta.setTransformationInterpolationStartDelta(1);
            meta.setTransformationInterpolationDuration(5);
            meta.setPosRotInterpolationDuration(5);
            meta.setScale(new Vec(0.75));
            meta.setTranslation(new Vec(-2.75d, 0.70d, 1.6d));

        });

        denyButton.editEntityMeta(BlockDisplayMeta.class, meta -> {

            meta.setScale(new Vec(1.25d));
            meta.setTransformationInterpolationStartDelta(1);
            meta.setTransformationInterpolationDuration(5);
            meta.setPosRotInterpolationDuration(5);
            meta.setTranslation(new Vec(-2.968d, 1.5d, 2.018d));
            meta.setHasGlowingEffect(false);

        });

        agreeTitle.editEntityMeta(TextDisplayMeta.class, meta -> {

            meta.setTransformationInterpolationStartDelta(1);
            meta.setTransformationInterpolationDuration(5);
            meta.setPosRotInterpolationDuration(5);
            meta.setTranslation(new Vec(2.75d, -0.5d, -2.0d));
            meta.setScale(Vec.ZERO);

        });

        agreeDescription.editEntityMeta(TextDisplayMeta.class, meta -> {

            meta.setTransformationInterpolationStartDelta(1);
            meta.setTransformationInterpolationDuration(5);
            meta.setPosRotInterpolationDuration(5);
            meta.setScale(Vec.ZERO);
            meta.setTranslation(new Vec(2.75d, -0.5d, -2.0d));

        });

        agreeButton.editEntityMeta(BlockDisplayMeta.class, meta -> {

            meta.setScale(Vec.ZERO);
            meta.setTransformationInterpolationStartDelta(1);
            meta.setTransformationInterpolationDuration(5);
            meta.setPosRotInterpolationDuration(5);
            meta.setTranslation(new Vec(3.0d, 0.5d, -2.0d));
            meta.setHasGlowingEffect(false);

        });

        cancelButton.editEntityMeta(TextDisplayMeta.class, meta -> {

            meta.setTranslation(new Vec(0.0d, 0.25d, 0.0d));

        });

        denyTitle.setView(180.0f, 30.0f);
        denyDescription.setView(180.0f, 15.0f);

        confirmButton.setNoGravity(true);
        confirmButton.setInstance(instance, player.getPosition()
                .add(-0.6d, 0.75d, 2.0d));
        confirmButton.setBoundingBox(new BoundingBox(1.3d, 1.3d, 1.3d, Vec.ZERO));

        player.playSound(Sound.sound(SoundEvent.BLOCK_RESPAWN_ANCHOR_CHARGE, Sound.Source.MASTER, 0.75f, 1.0f));

        denyButton.teleport(denyButton.getPosition()
                .withView(180.0f, 0.0f));

        updateDisplay();

    }

    public void clickCancel() {

        agreeTitle.editEntityMeta(TextDisplayMeta.class, meta -> {

            meta.setTransformationInterpolationStartDelta(1);
            meta.setTransformationInterpolationDuration(5);
            meta.setPosRotInterpolationDuration(5);
            meta.setScale(new Vec(1.5d));
            meta.setTranslation(Vec.ZERO);

        });

        agreeDescription.editEntityMeta(TextDisplayMeta.class, meta -> {

            meta.setTransformationInterpolationStartDelta(1);
            meta.setTransformationInterpolationDuration(5);
            meta.setPosRotInterpolationDuration(5);
            meta.setScale(new Vec(1.0d));
            meta.setTranslation(Vec.ZERO);

        });

        agreeButton.editEntityMeta(BlockDisplayMeta.class, meta -> {

            meta.setScale(new Vec(2d));
            meta.setTransformationInterpolationStartDelta(1);
            meta.setTransformationInterpolationDuration(5);
            meta.setPosRotInterpolationDuration(5);
            meta.setTranslation(Vec.ZERO);

        });

        denyTitle.editEntityMeta(TextDisplayMeta.class, meta -> {

            meta.setTransformationInterpolationStartDelta(1);
            meta.setTransformationInterpolationDuration(5);
            meta.setPosRotInterpolationDuration(5);
            meta.setScale(new Vec(1.5d));
            meta.setTranslation(Vec.ZERO);

        });

        denyDescription.editEntityMeta(TextDisplayMeta.class, meta -> {

            meta.setTransformationInterpolationStartDelta(1);
            meta.setTransformationInterpolationDuration(5);
            meta.setPosRotInterpolationDuration(5);
            meta.setScale(new Vec(1.0d));
            meta.setTranslation(Vec.ZERO);

        });

        denyButton.editEntityMeta(BlockDisplayMeta.class, meta -> {

            meta.setScale(new Vec(2d));
            meta.setTransformationInterpolationStartDelta(1);
            meta.setTransformationInterpolationDuration(5);
            meta.setPosRotInterpolationDuration(5);
            meta.setTranslation(Vec.ZERO);

        });

        cancelButton.editEntityMeta(TextDisplayMeta.class, meta -> {

            meta.setTranslation(new Vec(0.0d, -1.0d, 0.0d));

        });

        title.editEntityMeta(TextDisplayMeta.class, meta -> {

            meta.setTransformationInterpolationDuration(5);
            meta.setTransformationInterpolationStartDelta(0);
            meta.setScale(new Vec(2.0d));

        });

        description.editEntityMeta(TextDisplayMeta.class, meta -> {

            meta.setTransformationInterpolationDuration(5);
            meta.setTransformationInterpolationStartDelta(0);
            meta.setScale(new Vec(1.5d));

        });

        denyTitle.setInstance(instance, denyTitle.getPosition()
                .withView(-165.0f, 0.0f));

        denyDescription.setInstance(instance, denyDescription.getPosition()
                .withView(-165.0f, 0.0f));

        denyButton.setInstance(instance, denyButton.getPosition()
                .withView(-165.0f, 0.0f));

        agreeTitle.setInstance(instance, agreeTitle.getPosition()
                .withView(165.0f, 0.0f));

        agreeDescription.setInstance(instance, agreeDescription.getPosition()
                .withView(165.0f, 0.0f));

        agreeButton.setInstance(instance, agreeButton.getPosition()
                .withView(165.0f, 0.0f));

        confirmButton.setBoundingBox(new BoundingBox(Vec.ZERO, Vec.ZERO));

        this.onDeny = false;
        this.onAgree = false;
        this.canChose = true;

        player.playSound(Sound.sound(SoundEvent.BLOCK_BEACON_DEACTIVATE, Sound.Source.MASTER, 0.75f, 1.0f));
        player.playSound(Sound.sound(SoundEvent.ENTITY_EXPERIENCE_ORB_PICKUP, Sound.Source.MASTER, 0.25f, 1.0f));

        updateDisplay();

    }

    public void clickConfirm() {

        if (!onAgree && !onDeny) return;

        agreeTitle.editEntityMeta(TextDisplayMeta.class, meta -> {

            meta.setTransformationInterpolationStartDelta(1);
            meta.setTransformationInterpolationDuration(5);
            meta.setPosRotInterpolationDuration(5);
            meta.setScale(Vec.ZERO);

        });

        agreeDescription.editEntityMeta(TextDisplayMeta.class, meta -> {

            meta.setTransformationInterpolationStartDelta(1);
            meta.setTransformationInterpolationDuration(5);
            meta.setPosRotInterpolationDuration(5);
            meta.setScale(Vec.ZERO);

        });

        agreeButton.editEntityMeta(BlockDisplayMeta.class, meta -> {

            meta.setTransformationInterpolationStartDelta(1);
            meta.setTransformationInterpolationDuration(5);
            meta.setPosRotInterpolationDuration(5);
            meta.setScale(Vec.ZERO);

        });

        denyTitle.editEntityMeta(TextDisplayMeta.class, meta -> {

            meta.setTransformationInterpolationStartDelta(1);
            meta.setTransformationInterpolationDuration(5);
            meta.setPosRotInterpolationDuration(5);
            meta.setScale(Vec.ZERO);

        });

        denyDescription.editEntityMeta(TextDisplayMeta.class, meta -> {

            meta.setTransformationInterpolationStartDelta(1);
            meta.setTransformationInterpolationDuration(5);
            meta.setPosRotInterpolationDuration(5);
            meta.setScale(Vec.ZERO);

        });

        denyButton.editEntityMeta(BlockDisplayMeta.class, meta -> {

            meta.setTransformationInterpolationStartDelta(1);
            meta.setTransformationInterpolationDuration(5);
            meta.setPosRotInterpolationDuration(5);
            meta.setScale(Vec.ZERO);

        });

        cancelButton.editEntityMeta(TextDisplayMeta.class, meta -> {

            meta.setTransformationInterpolationDuration(5);
            meta.setTransformationInterpolationStartDelta(0);
            meta.setScale(Vec.ZERO);

        });

        title.editEntityMeta(TextDisplayMeta.class, meta -> {

            meta.setTransformationInterpolationDuration(5);
            meta.setTransformationInterpolationStartDelta(0);
            meta.setScale(Vec.ZERO);

        });

        description.editEntityMeta(TextDisplayMeta.class, meta -> {

            meta.setTransformationInterpolationDuration(5);
            meta.setTransformationInterpolationStartDelta(0);
            meta.setScale(Vec.ZERO);

        });

        confirmButton.setBoundingBox(new BoundingBox(Vec.ZERO, Vec.ZERO));

        player.playSound(Sound.sound(SoundEvent.ENTITY_PLAYER_LEVELUP, Sound.Source.MASTER, 0.75f, 1.0f));

        FireworkExplosion explosion = new FireworkExplosion(
                FireworkExplosion.Shape.LARGE_BALL,
                List.of(new Color(onDeny ? 255 : 0, onAgree ? 255 : 0, 0), new Color(255, 255, 255)),
                List.of(new Color(onDeny ? 255 : 0, onAgree ? 255 : 0, 0)),
                true,
                true
        );

        ItemStack rocket = ItemStack.of(Material.FIREWORK_ROCKET)
                .with(DataComponents.FIREWORKS, new FireworkList(1, List.of(explosion)));

        Entity firework = new Entity(EntityType.FIREWORK_ROCKET);

        firework.editEntityMeta(FireworkRocketMeta.class, meta -> {

            meta.setFireworkInfo(rocket);

        });

        firework.setNoGravity(true);
        firework.setVelocity(new Vec(0, 10, 0));

        firework.setInstance(instance, player.getPosition());

        firework.scheduler().buildTask(() -> {

            firework.triggerStatus((byte) 17);
            firework.remove();

        }).delay(TaskSchedule.tick(1)).schedule();

        player.sendActionBar(
                onAgree
                        ? lang.getComponent("menu.modern.finished.agree", "<#00ff00>You've logged in successfully!")
                        : lang.getComponent("menu.modern.finished.deny", "<#ff0000>You've denied the login request!")
        );

        for (int i = 0; i < 3; i++) {

            instance.scheduler().buildTask(() -> {

                firework.setInstance(instance, player.getPosition())
                        .thenRun(() -> firework.setVelocity(new Vec(0, 15, 0)));

                player.playSound(Sound.sound(SoundEvent.ENTITY_FIREWORK_ROCKET_LAUNCH, Sound.Source.MASTER, 1.0f, 1.0f));

                instance.scheduler().buildTask(firework::remove)
                        .delay(TaskSchedule.tick(15))
                        .schedule();

            }).delay(TaskSchedule.tick(10 * i + 1)).schedule();

        }

        unlockPlayer(player);

        StringBuilder kickStringMessage = new StringBuilder();

        if (onAgree && DatabaseCalls.createToken(player.getUuid(), token, player.getPlayerConnection())) {

            for (String line : lang.getStringList("menu.modern.kick.agree")) {

                kickStringMessage.append(line).append("<newline>");

            }

        } else if (onDeny) {

            for (String line : lang.getStringList("menu.modern.kick.deny")) {

                kickStringMessage.append(line).append("<newline>");

            }

        } else {

            for (String line : lang.getStringList("menu.modern.kick.error")) {

                kickStringMessage.append(line).append("<newline>");

            }

        }

        Component playerHead = MiniMessage.miniMessage().deserialize("<head:" + player.getUuid() + ">");
        Component kickMessage = MiniMessage.miniMessage().deserialize(
                kickStringMessage.toString(),
                TagResolver.resolver(
                        Placeholder.component("player", playerHead),
                        Placeholder.unparsed("name", player.getUsername())
                )
        );

        this.onDeny = false;
        this.onAgree = false;
        this.canChose = false;

        instance.scheduler().buildTask(() -> {

            player.kick(kickMessage);

        }).delay(TaskSchedule.tick(120)).schedule();

    }

    private void lockPlayer(Player player) {

        player.setFlying(true);
        player.setFlyingSpeed(0.0f);

    }

    private void unlockPlayer(Player player) {

        player.setFlying(false);
        player.setFlyingSpeed(1.0f);

    }

    public boolean hasChosen() {

        return onAgree || onDeny;

    }

    public static boolean isLookingAt(Player player, Entity button) {

        return isLookingAt(player, player.getPosition(), button);

    }

    public static boolean isLookingAt(Player player, Pos view, Entity button) {

        Vec eye = view.asVec().add(0, player.getEyeHeight(), 0);
        Pos pos = button.getPosition();

        if (button.getEntityType() != EntityType.BLOCK_DISPLAY) {

            return button.getBoundingBox().boundingBoxRayIntersectionCheck(eye, view.direction(), pos);

        }

        double yaw = Math.toRadians(pos.yaw());
        double x = pos.x() + Math.cos(yaw) - Math.sin(yaw);
        double z = pos.z() + Math.sin(yaw) + Math.cos(yaw);

        BoundingBox box = new BoundingBox(2, 2, 2, new Vec(-1, 0, -1));
        return box.boundingBoxRayIntersectionCheck(eye, view.direction(), new Pos(x, pos.y(), z));

    }

    public void updateOnChange() {

        if (!isOn(player.getPreviousPosition()) && isOn() || isOn(player.getPreviousPosition()) && !isOn()) updateDisplay();

    }

    public boolean isNewUpdate() {

        return !isOn(player.getPreviousPosition()) && isOn() || isOn(player.getPreviousPosition()) && !isOn();

    }

    public boolean shouldSoundUpdate() {

        return !isOn(player.getPreviousPosition()) && isOn(player.getPosition());

    }

}
