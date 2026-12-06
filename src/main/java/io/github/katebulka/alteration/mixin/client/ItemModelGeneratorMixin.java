package io.github.katebulka.alteration.mixin.client;

import com.google.common.collect.Lists;
import io.github.katebulka.alteration.ModConfig;
import net.minecraft.client.renderer.block.model.BlockElement;
import net.minecraft.client.renderer.block.model.BlockElementFace;
import net.minecraft.client.renderer.block.model.BlockFaceUV;
import net.minecraft.client.renderer.block.model.ItemModelGenerator;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import com.google.common.collect.Maps;

import java.util.List;
import java.util.Map;

// https://modrinth.com/mod/retroitems
@Mixin(
		value = ItemModelGenerator.class
)
public abstract class ItemModelGeneratorMixin {
	@Inject(method = "processFrames(ILjava/lang/String;Lnet/minecraft/client/renderer/texture/SpriteContents;)Ljava/util/List;",
			at = @At("HEAD"), cancellable = true)
	private void alteration$processFrames(int layerIndex, String key, SpriteContents spriteContents, CallbackInfoReturnable<List<BlockElement>> cir) {
		if (!ModConfig.INSTANCE.flatHeldItems) return;

		Map<Direction, BlockElementFace> map = Maps.newHashMap();
		map.put(Direction.SOUTH, new BlockElementFace(null, layerIndex, key, new BlockFaceUV(new float[]{0.0F, 0.0F, 16.0F, 16.0F}, 0)));
		map.put(Direction.NORTH, new BlockElementFace(null, layerIndex, key, new BlockFaceUV(new float[]{16.0F, 0.0F, 0.0F, 16.0F}, 0)));

		List<BlockElement> list = Lists.newArrayList();
		list.add(new BlockElement(new Vector3f(0.0F, 0.0F, 7.99F), new Vector3f(16.0F, 16.0F, 8.01F), map, null, false));

		cir.setReturnValue(list);
	}
}
