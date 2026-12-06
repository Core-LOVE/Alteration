package io.github.katebulka.alteration.content.placer.foliage;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacerType;

import static io.github.katebulka.alteration.content.placer.foliage.ModFoliagePlacer.*;

// https://modrinth.com/mod/regions-unexplored
public class FineConiferousFoliagePlacer extends FoliagePlacer {
	public static final MapCodec<FineConiferousFoliagePlacer> CODEC = RecordCodecBuilder.mapCodec(instance -> {
		return foliagePlacerParts(instance).and(
				instance.group(
						IntProvider.codec(1, 16).fieldOf("foliage_height").forGetter(placer -> placer.foliageHeight),
						Codec.floatRange(0.0F, 1.0F).optionalFieldOf("crown_tip_chance", 0.5F).forGetter(placer -> placer.chance)
				)
		).apply(instance, FineConiferousFoliagePlacer::new);
	});

	public static final FoliagePlacerType<FineConiferousFoliagePlacer> TYPE = new FoliagePlacerType<>(CODEC);

	protected final IntProvider foliageHeight;
	protected final float chance;

	public FineConiferousFoliagePlacer(IntProvider radius, IntProvider offset, IntProvider foliageHeight, float crownTipChance) {
		super(radius, offset);
		this.foliageHeight = foliageHeight;
		this.chance = crownTipChance;
	}

	@Override
	protected void createFoliage(LevelSimulatedReader level, FoliageSetter foliageSetter, RandomSource random, TreeConfiguration config, int treeHeight, FoliageAttachment foliageAttachment, int foliageHeight, int leafRadius, int offset) {
		BlockPos origin = foliageAttachment.pos();
		Context context = new Context(level, foliageSetter, random, config.foliageProvider, origin, offset);

		int max = leafRadius + foliageAttachment.radiusOffset();
		int top = foliageHeight - 2;

		placeSquare(context, 0, top, false);

		for (Direction direction : Direction.Plane.HORIZONTAL) {
			placeSingle(context, origin.above(top).relative(direction), this.chance);
		}

		if (foliageHeight >= 2) {
			placeDiamond(context, Math.max(1, max - 1), top - 1, false);
		}

		if (foliageHeight >= 3) {
			placeSquare(context, Math.max(1, max - 1), top - 2, false);
		}

		if (foliageHeight >= 4) {
			placeDiamond(context, max, top - 3, false);
		}

		for (int y = top - 4; y >= -1; y--) {
			int rad = Math.max(1, max - 1);

			if ((top - y) % 2 == 0) {
				placeSquare(context, rad, y, false);
			} else {
				placeDiamond(context, max, y, false);
			}
		}
	}

	@Override
	public int foliageHeight(RandomSource random, int h, TreeConfiguration config) {
		return this.foliageHeight.sample(random);
	}

	@Override
	protected boolean shouldSkipLocation(RandomSource random, int dx, int y, int dz, int currentRadius, boolean doubleTrunk) {
		return false;
	}

	@Override
	protected FoliagePlacerType<?> type() {
		return TYPE;
	}
}
