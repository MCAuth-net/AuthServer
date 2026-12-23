package net.mcauth.AuthServer.Util.WorldGen;

import net.kyori.adventure.sound.Sound;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.Style;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.entity.Entity;
import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.Player;
import net.minestom.server.entity.metadata.display.AbstractDisplayMeta;
import net.minestom.server.entity.metadata.display.BlockDisplayMeta;
import net.minestom.server.entity.metadata.display.TextDisplayMeta;
import net.minestom.server.instance.Instance;
import net.minestom.server.instance.block.Block;
import net.minestom.server.sound.SoundEvent;
import net.minestom.server.timer.TaskSchedule;

import java.util.function.Supplier;

public class OptionsModern {

    private boolean canChose;
    private Player player;
    private Instance instance;

    private Entity agreeTitle;
    private Entity agreeDescription;
    private Entity agreeButton;
    private Entity agreeBackgroundX;
    private Entity agreeBackgroundY;
    private Entity agreeBackgroundZ;

    private Entity denyTitle;
    private Entity denyDescription;
    private Entity denyButton;
    private Entity denyBackgroundX;
    private Entity denyBackgroundY;
    private Entity denyBackgroundZ;

    public OptionsModern(Player player) {

        this.canChose = false;
        this.player = player;
        this.instance = player.getInstance();

        this.agreeTitle = new Entity(EntityType.TEXT_DISPLAY);
        this.agreeDescription = new Entity(EntityType.TEXT_DISPLAY);
        this.agreeButton = new Entity(EntityType.BLOCK_DISPLAY);
        this.agreeBackgroundX = new Entity(EntityType.BLOCK_DISPLAY);
        this.agreeBackgroundY = new Entity(EntityType.BLOCK_DISPLAY);
        this.agreeBackgroundZ = new Entity(EntityType.BLOCK_DISPLAY);

        this.denyTitle = new Entity(EntityType.TEXT_DISPLAY);
        this.denyDescription = new Entity(EntityType.TEXT_DISPLAY);
        this.denyButton = new Entity(EntityType.BLOCK_DISPLAY);
        this.denyBackgroundX = new Entity(EntityType.BLOCK_DISPLAY);
        this.denyBackgroundY = new Entity(EntityType.BLOCK_DISPLAY);
        this.denyBackgroundZ = new Entity(EntityType.BLOCK_DISPLAY);

    }

    public void place() {

        final int[] seconds = {3};

        Instance instance = player.getInstance();
        lockPlayer(player);

        Entity title = new Entity(EntityType.TEXT_DISPLAY);
        Entity description = new Entity(EntityType.TEXT_DISPLAY);

        title.editEntityMeta(TextDisplayMeta.class, meta -> {

            meta.setText(Component.text("Welcome to ", Style.style(TextDecoration.BOLD))
                    .append(Component.text("MCAuth", TextColor.color(0x3c8527)))
                    .append(Component.text("!", TextColor.color(0xffffff))));
            meta.setShadow(true);
            meta.setAlignment(TextDisplayMeta.Alignment.CENTER);
            meta.setBillboardRenderConstraints(AbstractDisplayMeta.BillboardConstraints.FIXED);
            meta.setBackgroundColor(0x00000000);
            meta.setScale(new Vec(2.0d));

        });

        description.editEntityMeta(TextDisplayMeta.class, meta -> {

            meta.setText(
                    Component.text("You can log in in ", TextColor.color(0xb0b0b0))
                            .append(Component.text(seconds[0] + "s", TextColor.color(0xffffff)))
                            .append(Component.text(".", TextColor.color(0xb0b0b0)))
            );
            meta.setShadow(true);
            meta.setAlignment(TextDisplayMeta.Alignment.CENTER);
            meta.setBillboardRenderConstraints(AbstractDisplayMeta.BillboardConstraints.FIXED);
            meta.setBackgroundColor(0x00000000);
            meta.setScale(new Vec(1.5d));

        });

        title.setNoGravity(true);
        title.setInstance(instance, player.getPosition()
                .add(0.0d, 3.5d, 5.0d)
                .withView(180.0f, 10f));

        description.setNoGravity(true);
        description.setInstance(instance, player.getPosition()
                .add(0.0d, 2.8d, 5.0d)
                .withView(180.0f, 10f));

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
                                Component.text("You can log in!", TextColor.color(0xb0b0b0))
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
                            Component.text("You can log in in ", TextColor.color(0xb0b0b0))
                                    .append(Component.text(seconds[0] + "s", TextColor.color(0xffffff)))
                                    .append(Component.text(".", TextColor.color(0xb0b0b0)))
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

                player.playSound(Sound.sound(SoundEvent.BLOCK_BEACON_AMBIENT, Sound.Source.MASTER, 0.6f, 1.0f));

                return TaskSchedule.seconds(5);

            }

        });

        placeAgree();
        placeDeny();

        updateDisplay();

    }

    public void placeAgree() {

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

        agreeBackgroundX.setNoGravity(true);
        agreeBackgroundX.setInstance(instance, player.getPosition()
                .add(4.35d, -0.85d, 4.85d)
                .withView(165.0f, 0f));

        agreeBackgroundY.setNoGravity(true);
        agreeBackgroundY.setInstance(instance, player.getPosition()
                .add(4.35d, -0.85d, 4.85d)
                .withView(165.0f, 0f));

        agreeBackgroundZ.setNoGravity(true);
        agreeBackgroundZ.setInstance(instance, player.getPosition()
                .add(4.35d, -0.85d, 4.85d)
                .withView(165.0f, 0f));

    }

    public void placeDeny() {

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

        denyBackgroundX.setNoGravity(true);
        denyBackgroundX.setInstance(instance, player.getPosition()
                .add(-2.225d, -0.85d, 5.419d)
                .withView(-165.0f, 0f));

        denyBackgroundY.setNoGravity(true);
        denyBackgroundY.setInstance(instance, player.getPosition()
                .add(-2.225d, -0.85d, 5.419d)
                .withView(-165.0f, 0f));

        denyBackgroundZ.setNoGravity(true);
        denyBackgroundZ.setInstance(instance, player.getPosition()
                .add(-4.349d, -0.85d, 4.85d)
                .withView(-165.0f, 0f));

    }

    public void updateDisplay() {

        agreeTitle.editEntityMeta(TextDisplayMeta.class, meta -> {

            meta.setText(Component.text("Agree", TextColor.color(0x00ff00)));
            meta.setShadow(true);
            meta.setAlignment(TextDisplayMeta.Alignment.CENTER);
            meta.setBillboardRenderConstraints(AbstractDisplayMeta.BillboardConstraints.FIXED);
            meta.setScale(new Vec(1.3d));

        });

        agreeDescription.editEntityMeta(TextDisplayMeta.class, meta -> {

            meta.setText(Component.text("Are you sure you\nwant to log in?"));
            meta.setShadow(true);
            meta.setAlignment(TextDisplayMeta.Alignment.CENTER);
            meta.setBillboardRenderConstraints(AbstractDisplayMeta.BillboardConstraints.FIXED);
            meta.setBackgroundColor(0x00000000);
            meta.setScale(new Vec(1.1d));

        });

        agreeButton.editEntityMeta(BlockDisplayMeta.class, meta -> {

            meta.setBlockState(canChose ? Block.EMERALD_BLOCK : Block.COAL_BLOCK);
            meta.setScale(new Vec(2d));

        });

        if (canChose) {

            agreeButton.editEntityMeta(BlockDisplayMeta.class, meta -> {

                meta.setBlockState(canChose ? Block.EMERALD_BLOCK : Block.COAL_BLOCK);
                meta.setScale(new Vec(2d));

            });

            agreeBackgroundX.editEntityMeta(BlockDisplayMeta.class, meta -> {

                meta.setBlockState(Block.BLACK_CONCRETE);
                meta.setScale(new Vec(2.2d, 2.2d, 0.001d));

            });

            agreeBackgroundY.editEntityMeta(BlockDisplayMeta.class, meta -> {

                meta.setBlockState(Block.BLACK_CONCRETE);
                meta.setScale(new Vec(2.2d, 0.001d, 2.2d));

            });

            agreeBackgroundZ.editEntityMeta(BlockDisplayMeta.class, meta -> {

                meta.setBlockState(Block.BLACK_CONCRETE);
                meta.setScale(new Vec(0.001d, 2.2d, 2.2d));

            });

        }

        denyTitle.editEntityMeta(TextDisplayMeta.class, meta -> {

            meta.setText(Component.text("Decline", TextColor.color(0xff0000)));
            meta.setShadow(true);
            meta.setAlignment(TextDisplayMeta.Alignment.CENTER);
            meta.setBillboardRenderConstraints(AbstractDisplayMeta.BillboardConstraints.FIXED);
            meta.setScale(new Vec(1.3d));

        });

        denyDescription.editEntityMeta(TextDisplayMeta.class, meta -> {

            meta.setText(Component.text("Decline if it was \nnot you."));
            meta.setShadow(true);
            meta.setAlignment(TextDisplayMeta.Alignment.CENTER);
            meta.setBillboardRenderConstraints(AbstractDisplayMeta.BillboardConstraints.FIXED);
            meta.setBackgroundColor(0x00000000);
            meta.setScale(new Vec(1.1d));

        });

        denyButton.editEntityMeta(BlockDisplayMeta.class, meta -> {

            meta.setBlockState(canChose ? Block.REDSTONE_BLOCK : Block.COAL_BLOCK);
            meta.setScale(new Vec(2d));

        });

        if (canChose) {

            denyBackgroundX.editEntityMeta(BlockDisplayMeta.class, meta -> {

                meta.setBlockState(Block.BLACK_CONCRETE);
                meta.setScale(new Vec(2.2d, 2.2d, 0.001d));

            });

            denyBackgroundY.editEntityMeta(BlockDisplayMeta.class, meta -> {

                meta.setBlockState(Block.BLACK_CONCRETE);
                meta.setScale(new Vec(2.2d, 0.001d, 2.2d));

            });

            denyBackgroundZ.editEntityMeta(BlockDisplayMeta.class, meta -> {

                meta.setBlockState(Block.BLACK_CONCRETE);
                meta.setScale(new Vec(0.001d, 2.2d, 2.2d));

            });

        }

    }

    private void lockPlayer(Player player) {

        player.setFlying(true);
        player.setFlyingSpeed(0.0f);

    }

    private void unlockPlayer(Player player) {

        player.setFlying(false);
        player.setFlyingSpeed(1.0f);

    }

}
