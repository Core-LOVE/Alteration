package io.github.katebulka.alteration.mixin;

import io.github.katebulka.alteration.ModConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.Half;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// https://modrinth.com/mod/stairdoors-extended
@Mixin(
		value = DoorBlock.class
)
public abstract class DoorBlockMixin {
	@Inject(method = "canSurvive", at = @At("HEAD"), cancellable = true)
	private void alteration$canSurvive(BlockState state, LevelReader level, BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
		if (!ModConfig.INSTANCE.doorOnStairs) return;

		BlockState belowState = level.getBlockState(pos.below());

		if (belowState.getBlock() instanceof StairBlock) {
			if (state.getValue(DoorBlock.FACING) == belowState.getValue(StairBlock.FACING).getOpposite()) {
				cir.setReturnValue(true);
			} else if (state.getValue(DoorBlock.FACING) == belowState.getValue(StairBlock.FACING).getClockWise() && state.getValue(DoorBlock.HINGE) == DoorHingeSide.LEFT) {
				cir.setReturnValue(true);
			} else if (state.getValue(DoorBlock.FACING) == belowState.getValue(StairBlock.FACING).getCounterClockWise() && state.getValue(DoorBlock.HINGE) == DoorHingeSide.RIGHT) {
				cir.setReturnValue(true);
			}
		} else if (belowState.getBlock() instanceof TrapDoorBlock && belowState.getValue(TrapDoorBlock.HALF) == Half.TOP) {
			if (state.getValue(DoorBlock.FACING) == belowState.getValue(TrapDoorBlock.FACING)) {
				cir.setReturnValue(true);
			} else if (state.getValue(DoorBlock.FACING) == belowState.getValue(TrapDoorBlock.FACING).getClockWise() && state.getValue(DoorBlock.HINGE) == DoorHingeSide.RIGHT) {
				cir.setReturnValue(true);
			} else if (state.getValue(DoorBlock.FACING) == belowState.getValue(TrapDoorBlock.FACING).getCounterClockWise() && state.getValue(DoorBlock.HINGE) == DoorHingeSide.LEFT) {
				cir.setReturnValue(true);
			}
		}
	}
}
