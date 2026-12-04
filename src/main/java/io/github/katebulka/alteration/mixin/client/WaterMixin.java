package io.github.katebulka.alteration.mixin.client;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.WaterFluid;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
		value = WaterFluid.class
)
public abstract class WaterMixin extends FlowingFluid {
	@Inject(method = "animateTick", at = @At("HEAD"))
	private void alteration$animateTick(Level level, BlockPos pos, FluidState state, RandomSource random, CallbackInfo cl) {
		if (random.nextInt(2) != 0) return;

		if (state.isSource() && !state.getValue(FALLING)) {
			BlockPos belowPos = pos.below();
			BlockState block = level.getBlockState(belowPos);

//			AlterationMod.LOGGER.info("WHAT");
			if (block.isSolid()) {
				BlockPos downPos = belowPos.below();
				BlockState downBlock = level.getBlockState(belowPos);

				if (downBlock.isAir()) {
					level.addParticle(ParticleTypes.ANGRY_VILLAGER, pos.getX(), pos.getY(), pos.getZ(), 0.0D, 0.0D, 0.0D);
				}
			}
		}
	}
}
