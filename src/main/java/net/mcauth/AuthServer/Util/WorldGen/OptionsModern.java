package net.mcauth.AuthServer.Util.WorldGen;

import net.kyori.adventure.sound.Sound;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.Style;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.minestom.server.collision.BoundingBox;
import net.minestom.server.coordinate.Pos;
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

import java.util.HashMap;
import java.util.function.Supplier;

public class OptionsModern {

    public static HashMap<Player, OptionsModern> optionsModern = new HashMap<>();

    private boolean canChose;
    private Player player;
    private Instance instance;

    private Entity agreeTitle;
    private Entity agreeDescription;
    private Entity agreeButton;

    private Entity denyTitle;
    private Entity denyDescription;
    private Entity denyButton;

    public OptionsModern(Player player) {

        this.canChose = false;
        this.player = player;
        this.instance = player.getInstance();

        this.agreeTitle = new Entity(EntityType.TEXT_DISPLAY);
        this.agreeDescription = new Entity(EntityType.TEXT_DISPLAY);
        this.agreeButton = new Entity(EntityType.BLOCK_DISPLAY);

        this.denyTitle = new Entity(EntityType.TEXT_DISPLAY);
        this.denyDescription = new Entity(EntityType.TEXT_DISPLAY);
        this.denyButton = new Entity(EntityType.BLOCK_DISPLAY);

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

        agreeButton.editEntityMeta(BlockDisplayMeta.class, meta -> {

            meta.setBlockState(canChose ? Block.EMERALD_BLOCK : Block.COAL_BLOCK);
            meta.setScale(new Vec(2d));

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

        if (canChose) {

            boolean isLooking = isLookingAt(player, agreeButton);

            agreeButton.editEntityMeta(BlockDisplayMeta.class, meta -> {

                meta.setBlockState(canChose ? Block.EMERALD_BLOCK : Block.COAL_BLOCK);
                meta.setScale(new Vec(2d));
                meta.setHasGlowingEffect(isLooking);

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

        if (canChose) {

            boolean isLooking = isLookingAt(player, denyButton);

            denyButton.editEntityMeta(BlockDisplayMeta.class, meta -> {

                meta.setBlockState(canChose ? Block.REDSTONE_BLOCK : Block.COAL_BLOCK);
                meta.setScale(new Vec(2d));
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

    public boolean isOn() {

        return isLookingAt(player, denyButton) || isLookingAt(player, agreeButton);

    }

    private void lockPlayer(Player player) {

        player.setFlying(true);
        player.setFlyingSpeed(0.0f);

    }

    private void unlockPlayer(Player player) {

        player.setFlying(false);
        player.setFlyingSpeed(1.0f);

    }

    public static boolean isLookingAt(Player player, Entity button) {

        Pos pos = button.getPosition();
        double yaw = Math.toRadians(pos.yaw());

        double x = pos.x() + Math.cos(yaw) - Math.sin(yaw);
        double z = pos.z() + Math.sin(yaw) + Math.cos(yaw);

        BoundingBox box = new BoundingBox(2, 2, 2, new Vec(-1, 0, -1));
        Vec eye = player.getPosition().add(0, player.getEyeHeight(), 0).asVec();

        return box.boundingBoxRayIntersectionCheck(eye, player.getPosition().direction(), new Pos(x, pos.y(), z));

    }

}
