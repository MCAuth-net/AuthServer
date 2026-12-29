package net.mcauth.AuthServer.Util.WorldGen;

import net.hollowcube.schem.util.GameDataProvider;
import net.kyori.adventure.key.Key;
import net.mcauth.AuthServer.Main;
import net.minestom.server.MinecraftServer;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.instance.Instance;
import net.minestom.server.instance.InstanceContainer;
import net.minestom.server.instance.block.BlockHandler;
import net.minestom.server.tag.Tag;

import java.util.Collection;
import java.util.HashMap;
import java.util.concurrent.TimeUnit;
import java.util.List;

import static net.mcauth.AuthServer.Util.WorldGen.SchematicManager.getHash;

public class WorldManager {

    private static Main main = Main.getInstance();
    private static HashMap<String, InstanceContainer> maps = new HashMap<>();

    public static void init() {

        GameDataProvider.replaceGlobals(new LegacyBlockProvider());

        registerHandler("minecraft:banner", Tag.NBT("patterns"));
        registerHandler("minecraft:sign", Tag.NBT("front_text"), Tag.NBT("back_text"), Tag.Boolean("is_waxed"));

        for (String name : List.of("hopper", "campfire", "barrel", "chest", "lectern", "end_portal", "shulker_box", "beehive")) {

            registerHandler("minecraft:" + name);

        }

        main.logger.info(main.lang.getString("startup.init.worlds", "World manager initialized!"));

    }

    public static Instance loadWorld(String world) {

        String hash = getHash(world);
        InstanceContainer original = maps.get(hash);

        if (original == null) {

            original = WorldBase.getWorld();
            original.setChunkSupplier(CopyableLightingChunk::new);
            SchematicManager.pasteSchematic(original, new Pos(0, 40, 0), world)
                    .orTimeout(30, TimeUnit.SECONDS)
                    .join();

            maps.put(hash, original);
            original.saveChunksToStorage();

        }

        InstanceContainer copy = original.copy();
        MinecraftServer.getInstanceManager().registerInstance(copy);

        return copy;

    }

    record SimpleHandler(Key getKey, Collection<Tag<?>> getBlockEntityTags) implements BlockHandler {}

    public static void registerHandler(String name, Tag<?>... tags) {

        Key key = Key.key(name);
        MinecraftServer.getBlockManager().registerHandler(key, () -> new SimpleHandler(key, List.of(tags)));

    }

}
