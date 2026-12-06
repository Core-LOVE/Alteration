package io.github.katebulka.alteration.content.placer.trunk;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacerType;

import com.mojang.datafixers.Products;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;

import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer.FoliageAttachment;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacer;

import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.List;
import java.util.function.BiConsumer;

// https://modrinth.com/mod/regions-unexplored
public abstract class ModTrunkPlacer extends TrunkPlacer {
	protected final IntProvider height;

	public ModTrunkPlacer(IntProvider height) {
		super(0, 0, 0);
		this.height = height;
	}

	protected static <P extends ModTrunkPlacer> Products.P1<RecordCodecBuilder.Mu<P>, IntProvider> heightField(RecordCodecBuilder.Instance<P> instance) {
		return instance.group(IntProvider.POSITIVE_CODEC.fieldOf("height").forGetter(placer -> placer.height));
	}

	public static void placeDirtBelow(LevelSimulatedReader level, BiConsumer<BlockPos, BlockState> trunkSetter, BlockPos pos) {
		BlockPos below = pos.below();
		trunkSetter.accept(below, Blocks.DIRT.defaultBlockState());
	}

	public int getTreeHeight(RandomSource random) {
		return this.height.sample(random);
	}

	public static FoliageAttachment attachment(BlockPos pos) {
		return new FoliageAttachment(pos, 0, false);
	}

	public static Function<BlockState, BlockState> setAxis(Direction direction) {
		return state -> state.trySetValue(RotatedPillarBlock.AXIS, direction.getAxis());
	}
}
