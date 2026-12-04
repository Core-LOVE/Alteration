package io.github.katebulka.alteration.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.katebulka.alteration.registry.tags.ModBiomeTags;
import net.minecraft.client.gui.screens.CreateBuffetWorldScreen;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.world.level.biome.Biome;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.stream.Stream;

@Mixin(
		targets = "net.minecraft.client.gui.screens.CreateBuffetWorldScreen$BiomeList"
)
public abstract class BiomeListMixin {
//	@WrapOperation(method = "<init>", at = @At(
//					value = "INVOKE",
//					target = "Lnet/minecraft/core/Registry;holders()Ljava/util/stream/Stream;"
//			))
//	private Stream<Holder.Reference<Biome>> alteration$biomes(Registry<Biome> instance, Operation<Stream<Holder.Reference<Biome>>> original) {
//		return original.call(instance).filter(holder -> !holder.is(ModBiomeTags.BUFFER_HIDDEN));
//	}
}
