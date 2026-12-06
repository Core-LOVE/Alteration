package io.github.katebulka.alteration.registry.worldgen;

import com.google.common.base.Suppliers;
import com.mojang.serialization.MapCodec;
import io.github.katebulka.alteration.AlterationMod;
import io.github.katebulka.alteration.content.decorator.HangingVinesDecorator;
import io.github.katebulka.alteration.content.decorator.PlaceOnGroundDecorator;
import io.github.katebulka.alteration.mixin.accessor.TreeDecoratorTypeAccessor;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecorator;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecoratorType;

import java.util.HashMap;
import java.util.function.Supplier;

public class ModDecorators {
	public static final HashMap<ResourceLocation, Supplier<TreeDecoratorType<?>>> MAP = new HashMap<>();

	private static <T extends TreeDecorator> Supplier<TreeDecoratorType<T>> register(String name, MapCodec<T> codec) {
		ResourceLocation id = AlterationMod.id(name);

		Supplier<TreeDecoratorType<T>> supplier = Suppliers.memoize(() -> {
			TreeDecoratorType<T> type = TreeDecoratorTypeAccessor.create(codec);
//			Registry.register(BuiltInRegistries.TREE_DECORATOR_TYPE, id, type);

			return type;
		});

		MAP.put(id, (Supplier) supplier);
		return supplier;
	}

	public static final Supplier<TreeDecoratorType<PlaceOnGroundDecorator>> PLACE_ON_GROUND = register("place_on_ground", PlaceOnGroundDecorator.CODEC);
	public static final Supplier<TreeDecoratorType<HangingVinesDecorator>> HANGING_VINES = register("hanging_vines", HangingVinesDecorator.CODEC);

	public static void initialize() {

	}
}
