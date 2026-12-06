package io.github.katebulka.alteration.content.decorator;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CaveVinesBlock;
import net.minecraft.world.level.block.CaveVinesPlantBlock;
import net.minecraft.world.level.block.TwistingVinesPlantBlock;
import net.minecraft.world.level.block.WeepingVinesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecorator;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecoratorType;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

// https://modrinth.com/mod/regions-unexplored
public class HangingVinesDecorator extends TreeDecorator {
	public static final MapCodec<HangingVinesDecorator> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
			BlockStateProvider.CODEC.fieldOf("block_provider").forGetter(HangingVinesDecorator::plantProvider),
			BlockStateProvider.CODEC.optionalFieldOf("tip_provider").forGetter(d -> Optional.ofNullable(d.tipProvider)),
			Codec.floatRange(0, 1).fieldOf("probability").forGetter(HangingVinesDecorator::probability),
			Codec.floatRange(0, 1).optionalFieldOf("extension_chance", 0.4f).forGetter(HangingVinesDecorator::chance),
			Codec.intRange(1, 64).optionalFieldOf("max_length", 16).forGetter(HangingVinesDecorator::length)
	).apply(i, (body, tip, prob, ext, len) -> new HangingVinesDecorator(body, tip.orElse(null), prob, ext, len)));

	public static final TreeDecoratorType<HangingVinesDecorator> TYPE = new TreeDecoratorType<>(CODEC);

	private final BlockStateProvider plantProvider;

	@Nullable
	private final BlockStateProvider tipProvider;
	private final float probability;
	private final float chance;
	private final int length;

	public HangingVinesDecorator(Block block, float probability) {
		this(BlockStateProvider.simple(block), null, probability, 0.4f, 16);
	}

	public HangingVinesDecorator(Block bodyBlock, Block tipBlock, float probability) {
		this(BlockStateProvider.simple(bodyBlock), BlockStateProvider.simple(tipBlock), probability, 0.4f, 16);
	}

	public HangingVinesDecorator(BlockStateProvider plantProvider, @Nullable BlockStateProvider tipProvider, float probability) {
		this(plantProvider, tipProvider, probability, 0.4f, 16);
	}

	public HangingVinesDecorator(BlockStateProvider plantProvider, @Nullable BlockStateProvider tipProvider, float probability, float chance, int length) {
		this.plantProvider = plantProvider;
		this.tipProvider = tipProvider;
		this.probability = probability;
		this.chance = chance;
		this.length = length;
	}

	public BlockStateProvider plantProvider() {
		return plantProvider;
	}

	@Nullable
	public BlockStateProvider tipProvider() {
		return tipProvider;
	}

	public float probability() {
		return probability;
	}

	public float chance() {
		return chance;
	}

	public int length() {
		return length;
	}

	@Override
	public void place(Context context) {
		BlockStateProvider activeTipProvider = this.tipProvider != null ? this.tipProvider : this.plantProvider;

		for (BlockPos leafPos : context.leaves()) {
			if (this.probability > context.random().nextFloat()) {
				BlockPos pos = leafPos.below();
				int currentLength = 0;

				if (context.isAir(pos)) {
					while (currentLength < this.length - 1 && context.isAir(pos.below()) && context.random().nextFloat() > this.chance) {
						context.setBlock(pos, this.plantProvider.getState(context.random(), pos));
						pos = pos.below();
						currentLength++;
					}

					context.setBlock(pos, activeTipProvider.getState(context.random(), pos));
				}
			}
		}
	}

	@Override
	protected TreeDecoratorType<?> type() {
		return TYPE;
	}
}
