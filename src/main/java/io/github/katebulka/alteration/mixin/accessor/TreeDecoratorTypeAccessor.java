package io.github.katebulka.alteration.mixin.accessor;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecorator;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecoratorType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(TreeDecoratorType.class)
public interface TreeDecoratorTypeAccessor {
	@Invoker("<init>")
	static <P extends TreeDecorator> TreeDecoratorType<P> create(MapCodec<P> codec) {
		throw new UnsupportedOperationException();
	}
}
