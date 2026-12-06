package io.github.katebulka.alteration.content.placer.foliage;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.foliageplacers.BlobFoliagePlacer;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacerType;

import static io.github.katebulka.alteration.content.placer.foliage.ModFoliagePlacer.*;

// https://modrinth.com/mod/regions-unexplored
public class FancyConiferousPlacer extends BlobFoliagePlacer {
	public static final MapCodec<FancyConiferousPlacer> CODEC = RecordCodecBuilder.mapCodec(instance -> {
		return blobParts(instance).and(instance.group(
				Codec.floatRange(0.0F, 1.0F).fieldOf("wide_tier_chance").forGetter(p -> p.wideChance),
				Codec.floatRange(0.0F, 1.0F).fieldOf("corner_skip_chance").forGetter(p -> p.cornerChance),
				Codec.intRange(0, 16).fieldOf("crown_height").forGetter(p -> p.crownHeight)
		)).apply(instance, FancyConiferousPlacer::new);});

	public static final FoliagePlacerType<FancyConiferousPlacer> TYPE = new FoliagePlacerType<>(CODEC);

	private final float wideChance;
	private final float cornerChance;
	private final int crownHeight;

	public FancyConiferousPlacer(IntProvider radius, IntProvider offset, int height, float wideChance, float cornerChance, int crownHeight) {
		super(radius, offset, height);

		this.wideChance = wideChance;
		this.cornerChance = cornerChance;
		this.crownHeight = crownHeight;
	}

	@Override
	protected FoliagePlacerType<?> type() {
		return TYPE;
	}

	@Override
	protected void createFoliage(LevelSimulatedReader level, FoliageSetter foliageSetter, RandomSource random, TreeConfiguration config, int treeHeight, FoliageAttachment foliageAttachment, int foliageHeight, int leafRadius, int offset) {
		Context context = new Context(level, foliageSetter, random, config.foliageProvider, foliageAttachment.pos(), offset);

		for (int y = crownHeight; y > 0; y--) {
			placeSquare(context, 0, y, false);
		}

		placeDiamond(context, Math.max(1, leafRadius), 0, false);

		boolean variant = random.nextBoolean();

		for (int i = 1; i <= foliageHeight; i++) {
			int y = -i;
			int currentRadius = Math.max(1, (int) Math.ceil((double) i / foliageHeight * leafRadius));

			if (i == foliageHeight) {
				placeDiamond(context, Math.max(1, currentRadius - 1), y, false);
			} else if (i == foliageHeight - 1 && random.nextFloat() < this.wideChance) {
				placeDiamond(context, currentRadius + 1, currentRadius + 2, y, false);
			} else if ((i % 2 == 0) == variant) {
				placeSquare(context, currentRadius, y, false);
			} else {
				placeDiamond(context, currentRadius, y, false);
			}
		}
	}

	@Override
	protected boolean shouldSkipLocation(RandomSource random, int dx, int y, int dz, int currentRadius, boolean doubleTrunk) {
		if (dx == currentRadius && dz == currentRadius && currentRadius != 0) {
			return random.nextFloat() < this.cornerChance;
		}

		return false;
	}
}
