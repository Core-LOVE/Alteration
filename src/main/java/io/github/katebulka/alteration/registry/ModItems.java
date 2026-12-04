package io.github.katebulka.alteration.registry;

import com.google.common.base.Suppliers;
import io.github.katebulka.alteration.AlterationMod;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

import java.util.HashMap;
import java.util.function.Supplier;

public class ModItems {
	public static final HashMap<ResourceLocation, Supplier<Item>> MAP = new HashMap<>();

	public static Supplier<Item> registerSimple(String path, Item.Properties properties) {
		return register(path, () -> new Item(properties));
	}

	public static <T extends Item> Supplier<T> register(String path, Supplier<T> itemSupplier) {
		ResourceLocation id = AlterationMod.id(path);
		Supplier<T> memoized = Suppliers.memoize(itemSupplier::get);

		MAP.put(id, (Supplier<Item>) memoized);
		return memoized;
	}

	public static void registerBlockItem(String path, Supplier<? extends Block> block) {
		MAP.put(AlterationMod.id(path), () -> new BlockItem(block.get(), new Item.Properties()));
	}


	public static void initialize() {

	}
}
