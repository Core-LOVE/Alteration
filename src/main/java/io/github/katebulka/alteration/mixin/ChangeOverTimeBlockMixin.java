package io.github.katebulka.alteration.mixin;

import io.github.katebulka.alteration.ModConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.ChangeOverTimeBlock;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
		value = ChangeOverTimeBlock.class
)
public interface ChangeOverTimeBlockMixin {
	@Inject(method = "changeOverTime", at = @At("HEAD"), cancellable = true)
	private void alteration$changeOverTime(BlockState state, ServerLevel level, BlockPos pos, RandomSource random, CallbackInfo ci) {
		if (ModConfig.INSTANCE.copperOxidize != ModConfig.CopperOxidize.ONLY_NEXT_TO_WATER) {
			return;
		}

		if (!(state.getBlock() instanceof WeatheringCopper)) return;

		boolean raining = level.isRainingAt(pos.above());

		if (!raining && !alteration$nearWater(level, pos)) ci.cancel();
	}

	@ModifyConstant(method = "changeOverTime", constant = @Constant(floatValue = 0.05688889F))
	private float alteration$changeOverTimeConstant(float original, BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		if (!(state.getBlock() instanceof WeatheringCopper)) return original;

		if (ModConfig.INSTANCE.copperOxidize != ModConfig.CopperOxidize.FASTER_TO_WATER) {
			return original;
		}

		boolean raining = level.isRainingAt(pos.above());

		if (alteration$nearWater(level, pos) || raining) return original * 2.0F;

		return original;
	}

	@Unique
	private static boolean alteration$nearWater(ServerLevel level, BlockPos pos) {
		if (level.getFluidState(pos).is(FluidTags.WATER)) return true;

		for (Direction direction : Direction.values()) {
			if (level.getFluidState(pos.relative(direction)).is(FluidTags.WATER)) return true;
		}

		return false;
	}
}
