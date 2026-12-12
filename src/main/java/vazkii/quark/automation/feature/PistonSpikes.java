package vazkii.quark.automation.feature;

import net.minecraft.block.Block;
import net.minecraft.block.material.EnumPushReaction;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import vazkii.arl.recipe.RecipeHandler;
import vazkii.arl.util.ProxyRegistry;
import vazkii.quark.automation.block.BlockIronRod;
import vazkii.quark.base.module.Feature;

public class PistonSpikes extends Feature {

	public static Block iron_rod;

	public static boolean ezRecipe;
	
	@Override
	public void setupConfig() {
		ezRecipe = loadPropBool("Enable Easy Recipe", "Replace the End Rod in the recipe with an Iron Ingot", false);
	}
	
	@Override
	public void preInit(FMLPreInitializationEvent event) {
		iron_rod = new BlockIronRod();
		
		RecipeHandler.addOreDictRecipe(ProxyRegistry.newStack(iron_rod), 
				"I", "I", "R",
				'I', "ingotIron",
				'R', (ezRecipe ? "ingotIron" : Blocks.END_ROD));
	}
	
	// Called through Piston API: whatever a moving rod points at breaks instead of being pushed
	public static EnumPushReaction getPushReaction(EnumPushReaction reaction, World world, BlockPos pos, BlockPos pistonPos, EnumFacing pistonFacing, EnumFacing moveDirection) {
		if (reaction == EnumPushReaction.BLOCK || reaction == EnumPushReaction.IGNORE)
			return reaction;

		// What a retracting sticky piston pulls has a resting block behind it, not a moving one
		if (pos.equals(pistonPos.offset(pistonFacing, pistonFacing == moveDirection ? 1 : 2)))
			return reaction;

		IBlockState behind = world.getBlockState(pos.offset(moveDirection.getOpposite()));
		if (behind.getBlock() != iron_rod || behind.getValue(BlockIronRod.FACING) != moveDirection)
			return reaction;

		IBlockState state = world.getBlockState(pos);
		return state.getBlock() == iron_rod && state.getValue(BlockIronRod.FACING) == moveDirection ? reaction : EnumPushReaction.DESTROY;
	}

	@Override
	public boolean requiresMinecraftRestartToEnable() {
		return true;
	}
	
}
