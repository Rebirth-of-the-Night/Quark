package vazkii.quark.world.world;

import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.storage.ExtendedBlockStorage;
import vazkii.quark.base.handler.BiomeTypeConfigHandler;
import vazkii.quark.world.feature.RevampStoneGen.StoneInfo;

import java.util.Random;
import java.util.function.Supplier;

public class StoneInfoBasedGenerator extends MultiChunkFeatureGenerator {

	public final Supplier<StoneInfo> infoSupplier;
	public final String name;
	
	private final IBlockState state;
	private final long seedXor;
	
	public StoneInfoBasedGenerator(Supplier<StoneInfo> infoSupplier, IBlockState state, String name) {
		this.infoSupplier = infoSupplier;
		this.name = name;

		this.state = state;
		seedXor = name.hashCode();
	}

	@Override
	public boolean canGenerate(World world) {
		StoneInfo info = infoSupplier.get();
		return info.enabled && info.dims.canSpawnHere(world);
	}
	
	public boolean canGenerateInBiome(Biome b) {
		return BiomeTypeConfigHandler.biomeTypeIntersectCheck(infoSupplier.get().allowedBiomes, b);
	}
	
	@Override
	public boolean isSourceValid(World world, BlockPos pos) {
		return canGenerateInBiome(world.getBiome(pos));
	}
	
	@Override
	public long modifyWorldSeed(long seed) {
		return seed ^ seedXor;
	}

	@Override
	public int getFeatureRadius() {
		StoneInfo info = infoSupplier.get();
		return info.clusterSize;
	}

	@Override
	public void generateChunkPart(BlockPos src, Random random, int chunkX, int chunkZ, World world) {
		StoneInfo info = infoSupplier.get();
		int radius = info.clusterSize;
		int radiusSq = radius * radius;
		int minY = Math.max(info.lowerBound - radius, src.getY() - radius);
		int maxY = Math.min(info.upperBound + radius, src.getY() + radius);
		forEachChunkBlockNear(chunkX, chunkZ, src, radius, radius, minY, maxY, (pos) -> {
			if (pos.distanceSq(src) < radiusSq && canPlaceBlock(world, pos))
				replaceStone(world, pos);
		});
	}
	
	// Stone variants share light and shape with the stone they replace, so the full setBlockState update is not needed.
	// Like before, clients are not notified: chunks being populated have not been sent yet.
	private void replaceStone(World world, BlockPos pos) {
		Chunk chunk = world.getChunk(pos);
		ExtendedBlockStorage storage = chunk.getBlockStorageArray()[pos.getY() >> 4];
		if (storage == null) {
			world.setBlockState(pos, state, 16);
			return;
		}
		storage.set(pos.getX() & 15, pos.getY() & 15, pos.getZ() & 15, state);
		chunk.markDirty();
	}

	public boolean canPlaceBlock(World world, BlockPos pos) {
		return world.getBlockState(pos).getBlock() == Blocks.STONE;
	}

	@Override
	public BlockPos[] getSourcesInChunk(Random random, int chunkX, int chunkZ) {
		StoneInfo info = infoSupplier.get();
		int chance = info.clusterRarity;
		int amount = 1;

		if (info.clustersRarityPerChunk) {
			chance = 1;
			amount = info.clusterRarity;
		}
		
		BlockPos[] sources;
		if (chance > 0 && random.nextInt(chance) == 0) {
			sources = new BlockPos[amount];
			int lower = Math.abs(info.lowerBound);
			int range = Math.abs(info.upperBound - info.lowerBound);
			
			for (int i = 0; i < amount && range > 0; i++) {
				int x = chunkX * 16 + random.nextInt(16) + 8;
				int y = random.nextInt(range) + lower;
				int z = chunkZ * 16 + random.nextInt(16) + 8;

				BlockPos pos = new BlockPos(x, y, z);
				sources[i] = pos;
			}
		} else sources = new BlockPos[0];
			
		return sources;
	}
	
}
