package io.github.katebulka.alteration.content.decorator;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import java.util.ArrayList;
import java.util.List;

import io.github.katebulka.alteration.registry.ModDecorators;
import net.minecraft.core.BlockPos;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockBehaviour.BlockStateBase;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.level.levelgen.feature.TreeFeature;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecorator;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecorator.Context;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecoratorType;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.core.BlockPos.MutableBlockPos;

public class PlaceOnGroundDecorator extends TreeDecorator {
	public static final MapCodec<PlaceOnGroundDecorator> CODEC = RecordCodecBuilder.mapCodec(
			i -> i.group(
					ExtraCodecs.POSITIVE_INT.optionalFieldOf("tries", 128).forGetter(p -> p.tries),
					ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("radius", 2).forGetter(p -> p.radius),
					ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("height", 1).forGetter(p -> p.height),
					BlockStateProvider.CODEC.fieldOf("block_state_provider").forGetter(p -> p.blockStateProvider)
			).apply(i, PlaceOnGroundDecorator::new)
	);

	private final int tries;
	private final int radius;
	private final int height;
	private final BlockStateProvider blockStateProvider;

	public PlaceOnGroundDecorator(int tries, int radius, int height, BlockStateProvider blockStateProvider) {
		this.tries = tries;
		this.radius = radius;
		this.height = height;
		this.blockStateProvider = blockStateProvider;
	}

	@Override
	protected TreeDecoratorType<?> type() {
		return ModDecorators.PLACE_ON_GROUND.get();
	}

	@Override
	public void place(Context context) {
		List<BlockPos> blockPositions = new ArrayList<>();
		blockPositions.addAll(context.logs());
		blockPositions.addAll(context.roots());

		if (blockPositions.isEmpty()) return;

		BlockPos origin = blockPositions.get(0);

		int minY = origin.getY();
		int minX = origin.getX();
		int maxX = origin.getX();
		int minZ = origin.getZ();
		int maxZ = origin.getZ();

		for (BlockPos position : blockPositions) {
			if (position.getY() == minY) {
				minX = Math.min(minX, position.getX());
				maxX = Math.max(maxX, position.getX());
				minZ = Math.min(minZ, position.getZ());
				maxZ = Math.max(maxZ, position.getZ());
			}
		}

		RandomSource random = context.random();
		BoundingBox bb = new BoundingBox(minX, minY, minZ, maxX, minY, maxZ).inflatedBy(this.radius, this.height, this.radius);
		MutableBlockPos pos = new MutableBlockPos();

		for (int i = 0; i < this.tries; i++) {
			pos.set(
					random.nextIntBetweenInclusive(bb.minX(), bb.maxX()),
					random.nextIntBetweenInclusive(bb.minY(), bb.maxY()),
					random.nextIntBetweenInclusive(bb.minZ(), bb.maxZ())
			);

			this.attemptToPlaceBlockAbove(context, pos);
		}
	}

	private void attemptToPlaceBlockAbove(Context context, BlockPos pos) {
		BlockPos above = pos.above();

		if (context.level().isStateAtPosition(above, state -> state.isAir() || state.is(Blocks.VINE))
				&& context.level().isStateAtPosition(pos, state -> state.canOcclude())
				&& context.level().getHeightmapPos(Types.MOTION_BLOCKING_NO_LEAVES, pos).getY() <= above.getY()) {
			context.setBlock(above, this.blockStateProvider.getState(context.random(), above));
		}
	}
}
