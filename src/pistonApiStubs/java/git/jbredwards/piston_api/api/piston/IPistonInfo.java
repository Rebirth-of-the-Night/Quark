package git.jbredwards.piston_api.api.piston;

import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;

// Compile-only copy of Piston API's interface, the real one comes from Piston API at runtime
public interface IPistonInfo {

	BlockPos getPistonPos();

	EnumFacing getPistonFacing();

	EnumFacing getMoveDirection();
}
