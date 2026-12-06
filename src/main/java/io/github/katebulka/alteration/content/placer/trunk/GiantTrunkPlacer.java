package io.github.katebulka.alteration.content.placer.trunk;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.TreeFeature;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer.FoliageAttachment;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacerType;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;

// https://modrinth.com/mod/regions-unexplored
public class GiantTrunkPlacer extends ModTrunkPlacer {
	public static final MapCodec<GiantTrunkPlacer> CODEC = RecordCodecBuilder.mapCodec(i -> GiantTrunkPlacer.heightField(i).and(i.group(
			IntProvider.NON_NEGATIVE_CODEC.listOf().fieldOf("branch_counts").forGetter(p -> p.branchCounts),
			IntProvider.POSITIVE_CODEC.fieldOf("branch_offset").forGetter(p -> p.branchOffset),
			IntProvider.NON_NEGATIVE_CODEC.listOf(0, 4).fieldOf("base_trunk_heights").forGetter(p -> p.baseTrunkHeights),
			IntProvider.CODEC.optionalFieldOf("branch_slope", ConstantInt.of(0)).forGetter(p -> p.branchSlope),
			IntProvider.CODEC.optionalFieldOf("axis_drop", ConstantInt.of(1)).forGetter(p -> p.axisDrop),
			Codec.INT.optionalFieldOf("blob_min_length", 3).forGetter(p -> p.blobMinLength),
			Codec.BOOL.optionalFieldOf("place_dirt_below", true).forGetter(p -> p.placeDirtBelow)
	)).apply(i, GiantTrunkPlacer::new));

	public static final TrunkPlacerType<GiantTrunkPlacer> TYPE = new TrunkPlacerType<>(CODEC);

	protected final List<IntProvider> branchCounts;
	protected final IntProvider branchOffset;
	protected final List<IntProvider> baseTrunkHeights;
	protected final IntProvider branchSlope;
	protected final IntProvider axisDrop;
	protected final int blobMinLength;
	protected final boolean placeDirtBelow;

	public GiantTrunkPlacer(IntProvider height, List<IntProvider> branchCounts, IntProvider branchOffset, List<IntProvider> baseTrunkHeights, IntProvider branchSlope, IntProvider axisDrop, int blobMinLength, boolean placeDirtBelow) {
		super(height);

		this.branchCounts = branchCounts;
		this.branchOffset = branchOffset;
		this.baseTrunkHeights = baseTrunkHeights;
		this.branchSlope = branchSlope;
		this.axisDrop = axisDrop;
		this.blobMinLength = blobMinLength;
		this.placeDirtBelow = placeDirtBelow;
	}

	@Override
	protected TrunkPlacerType<?> type() {
		return TYPE;
	}

	@Override
	public List<FoliageAttachment> placeTrunk(LevelSimulatedReader level, BiConsumer<BlockPos, BlockState> trunkSetter, RandomSource random, int treeHeight, BlockPos origin, TreeConfiguration config) {
		List<FoliageAttachment> attachments = new ArrayList<>();

		// Base trunk
		placeLogColumn(level, trunkSetter, random, origin, treeHeight, config);
		for (Direction direction : Direction.Plane.HORIZONTAL) {
			placeLogColumn(level, trunkSetter, random, origin.relative(direction, 1), getTrunkHeight(random, 0), config);
			placeLogColumn(level, trunkSetter, random, origin.relative(direction).relative(direction.getClockWise()), getTrunkHeight(random, 1), config);
			placeLogColumn(level, trunkSetter, random, origin.relative(direction, 2), getTrunkHeight(random, 2), config);
			placeLogColumn(level, trunkSetter, random, origin.relative(direction, 2).relative(direction.getClockWise()), getTrunkHeight(random, 3), config);
			placeLogColumn(level, trunkSetter, random, origin.relative(direction).relative(direction.getClockWise(), 2), getTrunkHeight(random, 3), config);
		}

		// Branches
		BlockPos.MutableBlockPos placePos = origin.mutable().move(Direction.UP, treeHeight);
		attachments.add(attachment(placePos.immutable()));

		int length = 1;

		for (IntProvider branchLength : this.branchCounts) {
			int count = branchLength.sample(random);

			for (int i = 0; i < count; i++) {
				placePos.move(Direction.DOWN, this.branchOffset.sample(random));
				if (placePos.getY() <= origin.getY()) break;

				placeBranch(level, trunkSetter, random, length, placePos, config, attachments);
				if (length >= this.blobMinLength) {
					placeBlobsAround(attachments, placePos);
				}
			}

			length++;
		}

		return attachments;
	}

	private int getTrunkHeight(RandomSource random, int index) {
		if (this.baseTrunkHeights.size() <= index) return 0;
		return this.baseTrunkHeights.get(index).sample(random);
	}

	private void placeBlobsAround(List<FoliageAttachment> foliageSetter, BlockPos pos) {
		for (Direction direction : Direction.Plane.HORIZONTAL) {
			foliageSetter.add(attachment(pos.relative(direction).relative(direction.getClockWise())));
		}
	}

	private void placeBranch(LevelSimulatedReader level, BiConsumer<BlockPos, BlockState> trunkSetter, RandomSource random, int length, BlockPos pos, TreeConfiguration config, List<FoliageAttachment> foliageSetter) {
		Direction.Axis axis = Direction.Plane.HORIZONTAL.getRandomAxis(random);
		int drop = this.axisDrop.sample(random);

		for (Direction direction : Direction.Plane.HORIZONTAL) {
			BlockPos.MutableBlockPos currentPos = pos.mutable();

			if (axis != direction.getAxis()) {
				currentPos.move(Direction.DOWN, drop);
			}

			for (int i = 0; i < length; i++) {
				currentPos.move(direction);
				int slope = this.branchSlope.sample(random);
				if (slope != 0) {
					currentPos.move(Direction.UP, slope);
				}
				this.placeLog(level, trunkSetter, random, currentPos.immutable(), config, setAxis(direction));
			}

			foliageSetter.add(attachment(currentPos.immutable()));
		}
	}

	private void placeLogColumn(LevelSimulatedReader level, BiConsumer<BlockPos, BlockState> trunkSetter, RandomSource random, BlockPos pos, int columnHeight, TreeConfiguration config) {
		if (columnHeight == 0) return;

		if (this.placeDirtBelow) {
			super.placeDirtBelow(level, trunkSetter, pos);
		}

		BlockPos.MutableBlockPos currentPos = pos.mutable();

		for (int y = 0; y < columnHeight; y++) {
			if (this.placeLog(level, trunkSetter, random, currentPos.immutable(), config)) {
				currentPos.move(Direction.UP);
				continue;
			}
			return;
		}
	}

	@Override
	protected boolean validTreePos(final LevelSimulatedReader level, final BlockPos pos) {
		return TreeFeature.validTreePos(level, pos) || level.isStateAtPosition(pos, state -> state.is(BlockTags.LOGS));
	}
}
