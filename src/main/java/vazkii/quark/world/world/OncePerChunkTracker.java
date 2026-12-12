package vazkii.quark.world.world;

import java.lang.ref.WeakReference;

import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;

// Ore generation events fire once per vein, but features hooked into them only need to run once per chunk
public class OncePerChunkTracker {

	private WeakReference<World> lastWorld = new WeakReference<>(null);
	private long lastChunk;

	public boolean firstVisit(World world, int chunkX, int chunkZ) {
		long chunk = ChunkPos.asLong(chunkX, chunkZ);
		if (lastWorld.get() == world && lastChunk == chunk)
			return false;

		lastWorld = new WeakReference<>(world);
		lastChunk = chunk;
		return true;
	}

}
