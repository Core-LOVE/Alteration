package io.github.katebulka.alteration.content.placer.foliage;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacerType;

public class HangConiferousFoliagePlacer extends FoliagePlacer {
	public static final MapCodec<HangConiferousFoliagePlacer> CODEC = RecordCodecBuilder.mapCodec(instance -> {
		return foliagePlacerParts(instance)
				.and(instance.group(
						IntProvider.codec(0, 24).fieldOf("bare_trunk_height").forGetter(p -> p.trunkHeight),
						Codec.intRange(2, 8).fieldOf("tier_height").forGetter(p -> p.tierHeight)
				))
				.apply(instance, HangConiferousFoliagePlacer::new);});

	public static final FoliagePlacerType<HangConiferousFoliagePlacer> TYPE = new FoliagePlacerType<>(CODEC);

	private final IntProvider trunkHeight;
	private final int tierHeight;

	public HangConiferousFoliagePlacer(IntProvider radius, IntProvider offset, IntProvider trunkHeight, int tierHeight) {
		super(radius, offset);
		this.trunkHeight = trunkHeight;
		this.tierHeight = tierHeight;
	}

	@Override
	protected FoliagePlacerType<?> type() {
		return TYPE;
	}

	@Override
	protected void createFoliage(LevelSimulatedReader level, FoliageSetter setter, RandomSource random, TreeConfiguration config, int max, FoliageAttachment attachment, int foliageHeight, int foliageRadius, int offset) {
		BlockPos topPos = attachment.pos();

		int topY = offset;
		int bottomY = offset - foliageHeight;

		this.placeLeavesRow(level, setter, random, config, topPos, 0, topY + 1, attachment.doubleTrunk());
		this.placeLeavesRow(level, setter, random, config, topPos, 1, topY, attachment.doubleTrunk());

		for (int y = topY - 1; y >= bottomY; y--) {
			int depthFromCrown = (topY - 1) - y;
			int stepInTier = depthFromCrown % this.tierHeight;

			float progress = (float) stepInTier / (float) (this.tierHeight - 1);
			int currentRadius = Math.max(1, Math.round(1 + progress * (foliageRadius - 1)));

			boolean hollow = stepInTier > 0;
			this.placeDroopingLayer(level, setter, random, config, topPos, currentRadius, y, attachment.doubleTrunk(), hollow);
		}
	}

	private void placeDroopingLayer(LevelSimulatedReader level, FoliageSetter setter, RandomSource random, TreeConfiguration config, BlockPos centerPos, int radius, int dy, boolean doubleTrunk, boolean hollow) {
		int extra = doubleTrunk ? 1 : 0;
		BlockPos.MutableBlockPos mutablePos = new BlockPos.MutableBlockPos();

		for (int dx = -radius; dx <= radius + extra; dx++) {
			for (int dz = -radius; dz <= radius + extra; dz++) {
				int absX = doubleTrunk ? Math.min(Math.abs(dx), Math.abs(dx - 1)) : Math.abs(dx);
				int absZ = doubleTrunk ? Math.min(Math.abs(dz), Math.abs(dz - 1)) : Math.abs(dz);

				if (hollow && absX < radius && absZ < radius) {
					continue;
				}

				if (!this.shouldSkipLocationSigned(random, dx, dy, dz, radius, doubleTrunk)) {
					mutablePos.setWithOffset(centerPos, dx, dy, dz);
					tryPlaceLeaf(level, setter, random, config, mutablePos);
				}
			}
		}
	}

	@Override
	public int foliageHeight(RandomSource random, int h, TreeConfiguration config) {
		return Math.max(4, h - this.trunkHeight.sample(random));
	}

	@Override
	protected boolean shouldSkipLocation(RandomSource random, int dx, int dy, int dz, int range, boolean large) {
		return dx == range && dz == range && range > 1;
	}
}
