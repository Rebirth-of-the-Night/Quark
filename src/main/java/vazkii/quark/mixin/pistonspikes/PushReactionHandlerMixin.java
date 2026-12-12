package vazkii.quark.mixin.pistonspikes;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import git.jbredwards.piston_api.api.piston.IPistonInfo;
import net.minecraft.block.material.EnumPushReaction;
import net.minecraft.dispenser.IBlockSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import vazkii.quark.automation.feature.PistonSpikes;
import vazkii.quark.base.asm.mixin.QuarkModuleToggle;

@QuarkModuleToggle(module = "automation", feature = "Piston Block Breakers")
@Pseudo
@Mixin(targets = "git.jbredwards.piston_api.mod.asm.PushReactionHandler", remap = false)
public abstract class PushReactionHandlerMixin {

	@ModifyReturnValue(method = "getPushReaction(Lnet/minecraft/dispenser/IBlockSource;Lgit/jbredwards/piston_api/api/piston/IPistonInfo;)Lnet/minecraft/block/material/EnumPushReaction;", at = @At("RETURN"))
	private static EnumPushReaction quark_ironRodBreaks(EnumPushReaction reaction, IBlockSource source, IPistonInfo pistonInfo) {
		return PistonSpikes.getPushReaction(reaction, source.getWorld(), source.getBlockPos(), pistonInfo.getPistonPos(), pistonInfo.getPistonFacing(), pistonInfo.getMoveDirection());
	}
}
