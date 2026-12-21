package net.mcauth.AuthServer.Util.WorldGen;

import net.hollowcube.schem.util.GameDataProvider;
import net.minestom.server.MinecraftServer;

public class LegacyBlockProvider implements GameDataProvider {

    @Override
    public int dataVersion() {

        return MinecraftServer.DATA_VERSION;

    }

    @Override
    public String upgradeBlockState(int fromVersion, int toVersion, String blockState) {

        int bracket = blockState.indexOf('[');
        String name = bracket == -1 ? blockState : blockState.substring(0, bracket);
        String properties = bracket == -1 ? "" : blockState.substring(bracket);

        String renamed = switch (name) {
            case "minecraft:grass" -> "minecraft:short_grass";
            case "minecraft:grass_path" -> "minecraft:dirt_path";
            case "minecraft:chain" -> "minecraft:iron_chain";
            default -> name;
        };

        return renamed + properties;

    }

}