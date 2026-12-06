package io.github.katebulka.alteration.content.placer.trunk;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer.FoliageAttachment;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacerType;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;

// https://modrinth.com/mod/regions-unexplored
public class SproutTrunkPlacer extends ModTrunkPlacer{
	public static final MapCodec<SproutTrunkPlacer> CODEC = RecordCodecBuilder.mapCodec(i -> SproutTrunkPlacer.heightField(i).and(
			i.group(
					Codec.floatRange(0.0F, 1.0F).fieldOf("bend_chance").forGetter(t -> t.bendChance),
					IntProvider.NON_NEGATIVE_CODEC.fieldOf("bend_offset_from_top").forGetter(t -> t.bendOffsetFromTop),
					Codec.floatRange(0.0F, 1.0F).fieldOf("branch_chance").forGetter(t -> t.branchChance),
					IntProvider.POSITIVE_CODEC.fieldOf("branch_length").forGetter(t -> t.branchLength)
			)
	).apply(i, SproutTrunkPlacer::new));

	public static final TrunkPlacerType<SproutTrunkPlacer> TYPE = new TrunkPlacerType<>(CODEC);

	protected final float bendChance;
	protected final IntProvider bendOffsetFromTop;
	protected final float branchChance;
	protected final IntProvider branchLength;

	public SproutTrunkPlacer(IntProvider height, float bendChance, IntProvider bendOffsetFromTop, float branchChance, IntProvider branchLength) {
		super(height);
		this.bendChance = bendChance;
		this.bendOffsetFromTop = bendOffsetFromTop;
		this.branchChance = branchChance;
		this.branchLength = branchLength;
	}

	@Override
	protected TrunkPlacerType<?> type() {
		return TYPE;
	}

	@Override
	public List<FoliageAttachment> placeTrunk(LevelSimulatedReader level, BiConsumer<BlockPos, BlockState> trunkSetter, RandomSource random, int treeHeight, BlockPos origin, TreeConfiguration config) {
		List<FoliageAttachment> attachments = new ArrayList<>();
		BlockPos.MutableBlockPos pos = origin.mutable();

		int by = Math.max(1, treeHeight - this.bendOffsetFromTop.sample(random));

		for (int y = 0; y < treeHeight; ++y) {
			if (y == by && random.nextFloat() < this.bendChance) {
				Direction bendDirection = Direction.Plane.HORIZONTAL.getRandomDirection(random);
				pos.move(bendDirection);

				if (random.nextFloat() < this.branchChance) {
					Direction branchDirection = bendDirection.getOpposite();
					int length = this.branchLength.sample(random);

					BlockPos.MutableBlockPos branchPos = pos.immutable().below().relative(branchDirection).mutable();

					for (int b = 0; b < length; b++) {
						branchPos.move(branchDirection);
						this.placeLog(level, trunkSetter, random, branchPos.immutable(), config, setAxis(branchDirection));
					}

					attachments.add(attachment(branchPos.above().immutable()));
				}
			}

			this.placeLog(level, trunkSetter, random, pos.immutable(), config);
			pos.move(Direction.UP);
		}

		attachments.add(attachment(pos.immutable()));

		return attachments;
	}
}
