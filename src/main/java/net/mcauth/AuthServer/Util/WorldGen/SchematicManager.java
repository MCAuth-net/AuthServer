package net.mcauth.AuthServer.Util.WorldGen;

import net.hollowcube.schem.Schematic;
import net.hollowcube.schem.reader.SchematicReader;
import net.mcauth.AuthServer.Main;
import net.minestom.server.coordinate.Point;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.instance.Chunk;
import net.minestom.server.instance.Instance;
import net.minestom.server.instance.batch.RelativeBlockBatch;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import static net.mcauth.AuthServer.Util.Crypto.sha256;

public class SchematicManager {

    private static Main main = Main.getInstance();

    public static CompletableFuture<Void> pasteSchematic(Instance instance, Pos origin, String map) {

        CompletableFuture<Void> done = new CompletableFuture<>();
        String path = "/maps/" + map + ".schem";

        try (InputStream in = SchematicManager.class.getResourceAsStream(path)) {

            if (in == null) {
                done.completeExceptionally(new IllegalStateException("Schematic not found: " + path));
                return done;
            }

            Schematic schem = SchematicReader.detecting().read(in.readAllBytes());
            RelativeBlockBatch batch = schem.createBatch();

            Point min = origin.add(schem.offset());
            Point max = min.add(schem.size()).sub(1);

            List<CompletableFuture<Chunk>> chunks = new ArrayList<>();

            for (int x = min.chunkX(); x <= max.chunkX(); x++) {

                for (int z = min.chunkZ(); z <= max.chunkZ(); z++) {

                    chunks.add(instance.loadChunk(x, z));

                }

            }

            CompletableFuture.allOf(chunks.toArray(CompletableFuture[]::new)).join();

            batch.apply(instance, origin, inverse -> {

                main.logger.info(main.lang.getString("schematic.placed", "Schematic placed!"));
                done.complete(null);

            });

            return done;

        } catch (Exception e) {

            main.logger.warn(main.lang.getString("schematic.failed", "Failed to place schematic {}"), map, e);
            done.completeExceptionally(e);

        }

        return done;

    }

    public static String getHash(String map) {

        String path = "/maps/" + map + ".schem";

        try (InputStream in = SchematicManager.class.getResourceAsStream(path)) {

            if (in == null) {

                main.logger.warn(main.lang.getString("schematic.not-found", "Schematic not found in resources: {}"), path);
                return "";

            }

            return sha256(Arrays.toString(in.readAllBytes()));

        } catch (Exception e) {

            main.logger.warn("Failed to hash schematic {}", map, e);

        }

        return "";

    }

}
