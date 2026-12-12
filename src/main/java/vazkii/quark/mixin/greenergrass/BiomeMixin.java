package vazkii.quark.mixin.greenergrass;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.biome.Biome;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import vazkii.quark.base.asm.mixin.QuarkModuleToggle;
import vazkii.quark.client.feature.GreenerGrass;

// Shifting the biome colors instead of block color handlers covers every block tinted by grass or foliage color, from any mod
@QuarkModuleToggle(module = "client", feature = "Greener grass")
@Mixin(Biome.class)
public abstract class BiomeMixin {

	@ModifyReturnValue(method = "getModdedBiomeGrassColor", at = @At("RETURN"), remap = false)
	private int quark_greenerGrass(int color) {
		return GreenerGrass.getGrassColor((Biome) (Object) this, color);
	}

	@ModifyReturnValue(method = "getModdedBiomeFoliageColor", at = @At("RETURN"), remap = false)
	private int quark_greenerFoliage(int color) {
		return GreenerGrass.getFoliageColor((Biome) (Object) this, color);
	}
}
