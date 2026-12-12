package vazkii.quark.world.world.underground;

import net.minecraft.block.Block;
import net.minecraft.block.BlockStone;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.Rotation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.biome.Biome;
import vazkii.quark.base.module.ConfigHelper;
import vazkii.quark.world.feature.RevampStoneGen;
import vazkii.quark.world.world.UndergroundBiomeGenerator.UndergroundBiomeGenerationContext;

import java.util.function.Predicate;

public abstract class UndergroundBiome {

	public double dungeonChance;
	
	public static final Predicate<IBlockState> STONE_PREDICATE = state -> {
		if (state != null) {
			Block block = state.getBlock();
			if (block == Blocks.STONE) {
				BlockStone.EnumType type = state.getValue(BlockStone.VARIANT);
				return type.isNatural();
			}
			
			return block == RevampStoneGen.limestone || block == RevampStoneGen.marble;
		}

		return false;
	};

	public void fill(World world, BlockPos pos, UndergroundBiomeGenerationContext context) {
		IBlockState state = world.getBlockState(pos);
		if (state.getBlockHardness(world, pos) == -1 || canBlockSeeSky(world, pos, context))
			return;

		if (isFloor(world, pos, state)) {
			context.floorList.add(pos);
			fillFloor(world, pos, state);
		} else if (isCeiling(world, pos, state)) {
			context.ceilingList.add(pos);
			fillCeiling(world, pos, state);
		} else {
			EnumFacing wallSide = getWallSide(world, pos, state);
			if (wallSide != null) {
				context.wallMap.put(pos, wallSide);
				fillWall(world, pos, state);
			} else if (isInside(state)) {
				context.insideList.add(pos);
				fillInside(world, pos, state);
			}
		}
	}

	// Same result as World#canBlockSeeSky, but the column scan below sea level is done once per column.
	// Positions are visited bottom-up per column, so blocks filled so far never lie above a later position.
	private static boolean canBlockSeeSky(World world, BlockPos pos, UndergroundBiomeGenerationContext context) {
		int seaLevel = world.getSeaLevel();
		if (pos.getY() >= seaLevel)
			return world.canSeeSky(pos);

		int column = (pos.getX() & 15) << 4 | (pos.getZ() & 15);
		int blockedBelowOrAt = context.skyBlockingY[column];
		if (blockedBelowOrAt == UndergroundBiomeGenerationContext.UNKNOWN) {
			blockedBelowOrAt = findSkyBlockingY(world, pos.getX(), pos.getZ(), seaLevel);
			context.skyBlockingY[column] = blockedBelowOrAt;
		}
		return pos.getY() >= blockedBelowOrAt;
	}

	private static int findSkyBlockingY(World world, int x, int z, int seaLevel) {
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(x, seaLevel, z);
		if (!world.canSeeSky(pos))
			return Integer.MAX_VALUE;

		for (int y = seaLevel - 1; y >= 0; y--) {
			pos.setY(y);
			IBlockState state = world.getBlockState(pos);
			if (state.getLightOpacity(world, pos) > 0 && !state.getMaterial().isLiquid())
				return y;
		}
		return Integer.MIN_VALUE + 1;
	}

	private EnumFacing getWallSide(World world, BlockPos pos, IBlockState state) {
		if (!state.isFullBlock() || !state.isOpaqueCube() || !STONE_PREDICATE.test(state))
			return null;
		return getBorderSide(world, pos, state);
	}

	public abstract void fillFloor(World world, BlockPos pos, IBlockState state);
	public abstract void fillCeiling(World world, BlockPos pos, IBlockState state);
	public abstract void fillWall(World world, BlockPos pos, IBlockState state);
	public abstract void fillInside(World world, BlockPos pos, IBlockState state);
	
	public void finalFloorPass(World world, BlockPos pos) {
		// NO-OP
	}

	public void finalCeilingPass(World world, BlockPos pos) {
		// NO-OP
	}

	public void finalWallPass(World world, BlockPos pos) {
		// NO-OP
	}

	@SuppressWarnings({"EmptyMethod"})
	public void finalInsidePass(World world, BlockPos pos) {
		// NO-OP
	}
	
	public final void setupBaseConfig(String category) {
		if (hasDungeon())
			dungeonChance = ConfigHelper.loadLegacyPropChance("Dungeon Spawn Percentage Chance", category,
					"Dungeon Spawn Chance",
					"The chance that dungeons will spawn any given chunk of the biome. The lower the value, the fewer dungeons will spawn.",
					getDungeonChance());
		
		setupConfig(category);
	}

	public void setupConfig(String category) {
		// NO-OP
	}
	
	public boolean isValidBiome(Biome biome) {
		return true;
	}
	
	public boolean hasDungeon() {
		return false;
	}
 
	public float getDungeonChance() {
		return 0.05F;
	}
	
	public void spawnDungeon(WorldServer world, BlockPos pos, EnumFacing face) {
		// NO-OP
	}

	public boolean isFloor(World world, BlockPos pos, IBlockState state) {
		if (!state.isFullBlock() || !state.isOpaqueCube())
			return false;

		BlockPos upPos = pos.up();
		return isOpen(world, upPos);
	}

	public boolean isCeiling(World world, BlockPos pos, IBlockState state) {
		if (!state.isFullBlock() || !state.isOpaqueCube())
			return false;

		BlockPos downPos = pos.down();
		return isOpen(world, downPos);
	}

	public boolean isWall(World world, BlockPos pos, IBlockState state) {
		if (!state.isFullBlock() || !state.isOpaqueCube() || !STONE_PREDICATE.test(state))
			return false;

		return isBorder(world, pos);
	}

	public EnumFacing getBorderSide(World world, BlockPos pos) {
		return getBorderSide(world, pos, world.getBlockState(pos));
	}

	private static boolean isOpen(World world, BlockPos pos) {
		IBlockState state = world.getBlockState(pos);
		return state.getBlock().isAir(state, world, pos) || state.getBlock().isReplaceable(world, pos);
	}

	private static EnumFacing getBorderSide(World world, BlockPos pos, IBlockState state) {
		for (EnumFacing facing : EnumFacing.HORIZONTALS) {
			BlockPos offsetPos = pos.offset(facing);
			IBlockState stateAt = world.getBlockState(offsetPos);
			
			if (state != stateAt && stateAt.getBlock().isAir(stateAt, world, offsetPos) || stateAt.getBlock().isReplaceable(world, offsetPos))
				return facing;
		}

		return null;
	}
	
	public boolean isBorder(World world, BlockPos pos) {
		return getBorderSide(world, pos) != null;
	}

	public boolean isInside(IBlockState state) {
		return STONE_PREDICATE.test(state);
	}
	
	public static Rotation rotationFromFacing(EnumFacing facing) {
		switch (facing) {
		case SOUTH:
			return Rotation.CLOCKWISE_180;
		case WEST:
			return Rotation.COUNTERCLOCKWISE_90;
		case EAST:
			return Rotation.CLOCKWISE_90;
		default:
			return Rotation.NONE;
		}
	}

}
