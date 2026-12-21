package net.mcauth.AuthServer.Util.WorldGen;

import net.minestom.server.instance.Chunk;
import net.minestom.server.instance.Instance;
import net.minestom.server.instance.LightingChunk;
import net.minestom.server.instance.Section;

import java.util.List;

public class CopyableLightingChunk extends LightingChunk {

    public CopyableLightingChunk(Instance instance, int chunkX, int chunkZ) {

        super(instance, chunkX, chunkZ);

    }

    private CopyableLightingChunk(Instance instance, int chunkX, int chunkZ, List<Section> sections) {

        super(instance, chunkX, chunkZ, sections);

    }

    @Override
    public Chunk copy(Instance instance, int chunkX, int chunkZ) {

        List<Section> copied = this.sections.stream().map(Section::clone).toList();
        copied.forEach(Section::invalidate);
        CopyableLightingChunk chunk = new CopyableLightingChunk(instance, chunkX, chunkZ, copied);
        chunk.entries.putAll(entries);
        chunk.onLoad();
        return chunk;

    }

}