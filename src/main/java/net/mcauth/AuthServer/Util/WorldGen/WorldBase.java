package net.mcauth.AuthServer.Util.WorldGen;

import net.mcauth.AuthServer.Main;
import net.minestom.server.entity.Player;
import net.minestom.server.instance.InstanceContainer;
import net.minestom.server.instance.LightingChunk;
import net.minestom.server.instance.block.Block;

import java.util.HashMap;
import java.util.UUID;

public class WorldBase {

    private static Main main = Main.getInstance();
    public static HashMap<UUID, InstanceContainer> playerInstances = new HashMap<>();

    public static InstanceContainer getWorld(Player player) {

        InstanceContainer instanceContainer = main.instanceManager.createInstanceContainer();

        instanceContainer.setChunkSupplier(LightingChunk::new);
        instanceContainer.setBlock(0, 40, 0, Block.AMETHYST_BLOCK);

        playerInstances.put(player.getUuid(), instanceContainer);

        return instanceContainer;

    }

    public static InstanceContainer getWorld() {

        InstanceContainer instanceContainer = main.instanceManager.createInstanceContainer();

        instanceContainer.setChunkSupplier(LightingChunk::new);

        return instanceContainer;

    }

    public static void disposeContainer(Player player) {

        main.instanceManager.unregisterInstance(playerInstances.get(player.getUuid()));

    }

}
