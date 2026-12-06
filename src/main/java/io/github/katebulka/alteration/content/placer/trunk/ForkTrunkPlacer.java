package io.github.katebulka.alteration.content.placer.trunk;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.util.valueproviders.FloatProvider;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.util.valueproviders.UniformFloat;
import net.minecraft.world.level.LevelSimulatedReader;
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
public class ForkTrunkPlacer extends ModTrunkPlacer {
	public static final MapCodec<ForkTrunkPlacer> CODEC = RecordCodecBuilder.mapCodec(i -> ForkTrunkPlacer.heightField(i).and(i.group(
			IntProvider.POSITIVE_CODEC.fieldOf("primary_branch_length").forGetter(t -> t.primaryBranchLength),
			IntProvider.POSITIVE_CODEC.fieldOf("secondary_branch_length").forGetter(t -> t.secondaryBranchLength),
			IntProvider.NON_NEGATIVE_CODEC.optionalFieldOf("secondary_branch_count", ConstantInt.of(1)).forGetter(t -> t.secondaryBranchCount),
			IntProvider.POSITIVE_CODEC.optionalFieldOf("primary_horizontal_interval", ConstantInt.of(3)).forGetter(t -> t.primaryHorizontalInterval),
			FloatProvider.codec(0.0F, 1.5F).optionalFieldOf("secondary_pitch", UniformFloat.of(0.35F, 0.75F)).forGetter(t -> t.secondaryPitch),
			IntProvider.NON_NEGATIVE_CODEC.optionalFieldOf("branch_start_offset", ConstantInt.of(0)).forGetter(t -> t.branchStartOffset),
			Codec.BOOL.optionalFieldOf("rotate_secondary_logs", true).forGetter(t -> t.rotateSecondaryLogs)
	)).apply(i, ForkTrunkPlacer::new));

	public static final TrunkPlacerType<ForkTrunkPlacer> TYPE = new TrunkPlacerType<>(CODEC);

	protected final IntProvider primaryBranchLength;
	protected final IntProvider secondaryBranchLength;
	protected final IntProvider secondaryBranchCount;
	protected final IntProvider primaryHorizontalInterval;
	protected final FloatProvider secondaryPitch;
	protected final IntProvider branchStartOffset;
	protected final boolean rotateSecondaryLogs;

	public ForkTrunkPlacer(IntProvider height, IntProvider primaryBranchLength, IntProvider secondaryBranchLength, IntProvider secondaryBranchCount, IntProvider primaryHorizontalInterval, FloatProvider secondaryPitch, IntProvider branchStartOffset, boolean rotateSecondaryLogs) {
		super(height);

		this.primaryBranchLength = primaryBranchLength;
		this.secondaryBranchLength = secondaryBranchLength;
		this.secondaryBranchCount = secondaryBranchCount;
		this.primaryHorizontalInterval = primaryHorizontalInterval;
		this.secondaryPitch = secondaryPitch;
		this.branchStartOffset = branchStartOffset;
		this.rotateSecondaryLogs = rotateSecondaryLogs;
	}

	@Override
	protected TrunkPlacerType<?> type() {
		return TYPE;
	}

	@Override
	public List<FoliageAttachment> placeTrunk(LevelSimulatedReader level, BiConsumer<BlockPos, BlockState> trunkSetter, RandomSource random, int treeHeight, BlockPos origin, TreeConfiguration config) {
		List<FoliageAttachment> attachments = new ArrayList<>();

		for (int y = 0; y < treeHeight; ++y) {
			this.placeLog(level, trunkSetter, random, origin.above(y), config);
		}

		Direction primaryDir = Direction.Plane.HORIZONTAL.getRandomDirection(random);

		int pHorizInterval = this.primaryHorizontalInterval.sample(random);
		BlockPos.MutableBlockPos pos = origin.above(treeHeight - 1).mutable();

		for (int i = 0; i < this.primaryBranchLength.sample(random); i++) {
			if (i % pHorizInterval == 0) {
				pos.move(primaryDir);
			} else {
				pos.move(Direction.UP);
			}

			this.placeLog(level, trunkSetter, random, pos.immutable(), config);
		}

		attachments.add(attachment(pos.immutable()));

		int count = this.secondaryBranchCount.sample(random);

		if (count > 0) {
			float baseYaw = primaryDir.getOpposite().toYRot() * Mth.DEG_TO_RAD;
			float angleStep = Mth.TWO_PI / count;

			for (int b = 0; b < count; b++) {
				float yaw = baseYaw + (angleStep * b) + (random.nextFloat() - 0.5F) * (angleStep * 0.4F);
				float pitch = this.secondaryPitch.sample(random);

				int length = this.secondaryBranchLength.sample(random);
				int yOffset = Math.min(this.branchStartOffset.sample(random), treeHeight - 1);
				BlockPos startPos = origin.above(treeHeight - 1 - yOffset);

				float dx = -Mth.sin(yaw) * Mth.cos(pitch);
				float dy = Mth.sin(pitch);
				float dz = Mth.cos(yaw) * Mth.cos(pitch);

				Direction dominantDir = Direction.getNearest(dx, 0.0F, dz);
				BlockPos lastPos = startPos;

				for (int step = 1; step <= length; step++) {
					BlockPos nextPos = BlockPos.containing(startPos.getX() + 0.5D + dx * step, startPos.getY() + 0.5D + dy * step, startPos.getZ() + 0.5D + dz * step);

					if (!nextPos.equals(lastPos)) {
						if (this.rotateSecondaryLogs) {
							this.placeLog(level, trunkSetter, random, nextPos, config, setAxis(dominantDir));
						} else {
							this.placeLog(level, trunkSetter, random, nextPos, config);
						}

						lastPos = nextPos;
					}
				}

				attachments.add(attachment(lastPos));
			}
		}

		return attachments;
	}
}
