package io.github.katebulka.alteration.registry;

import com.google.common.base.Suppliers;
import io.github.katebulka.alteration.AlterationMod;
import io.github.katebulka.alteration.ModConfig;
import io.github.katebulka.alteration.content.block.RedstoneSandBlock;
import io.github.katebulka.alteration.content.block.SupportBlock;
import io.github.katebulka.alteration.other.IRegisterable;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.HashMap;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

public class ModBlocks {
	public static final HashMap<ResourceLocation, Supplier<Block>> MAP = new HashMap<>();

	private static Supplier<Block> registerSimple(String path, BlockBehaviour.Properties properties) {
		return ModBlocks.<Block>register(path, () -> new Block(properties));
	}

	private static <T extends Block> Supplier<T> register(String path, Supplier<T> blockSupplier) {
		return register(path, () -> true, blockSupplier);
	}

	private static <T extends Block> Supplier<T> register(String path, BooleanSupplier enabled, Supplier<T> blockSupplier) {
		ResourceLocation id = AlterationMod.id(path);
		Supplier<T> memoized = Suppliers.memoize(blockSupplier::get);

		if (!enabled.getAsBoolean()) {
			return memoized;
		}

		ModItems.registerBlockItem(path, memoized);
		MAP.put(id, (Supplier<Block>) memoized);
		return memoized;
	}

	public static final Supplier<Block> SUPPORT_BLOCK = register("support",
			() -> ModConfig.INSTANCE.supportBlock != ModConfig.Registration.DISABLED,
			() -> new SupportBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.SCAFFOLDING).noOcclusion().sound(SoundType.LADDER))
	);

	public static final Supplier<Block> REDSTONE_DUST_BLOCK = register("redstone_sand",
			() -> ModConfig.INSTANCE.redstoneDustBlock != ModConfig.Registration.DISABLED,
			() -> new RedstoneSandBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.SAND))
	);

	public static void initialize() {

	}
}
