package io.github.katebulka.alteration.content.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.state.BlockState;

// https://github.com/svenhjol/Charm/blob/1.21.0-fabric/src/main/java/svenhjol/charm/feature/redstone_sand/common/Block.java
public class RedstoneSandBlock extends FallingBlock {
	static final MapCodec<RedstoneSandBlock> CODEC = simpleCodec(RedstoneSandBlock::new);

	public RedstoneSandBlock(Properties p_53205_) {
		super(p_53205_);
	}

	@Override
	protected MapCodec<? extends FallingBlock> codec() {
		return CODEC;
	}

	@Override
	public boolean isSignalSource(BlockState state) {
		return true;
	}

	@Override
	public int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
		return 15;
	}
}
