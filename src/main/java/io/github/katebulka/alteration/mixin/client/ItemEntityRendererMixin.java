package io.github.katebulka.alteration.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import io.github.katebulka.alteration.ModConfig;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemEntityRenderer;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Quaternionf;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// https://modrinth.com/mod/retroitems
@Mixin(
		value = ItemEntityRenderer.class
)
public abstract class ItemEntityRendererMixin extends EntityRenderer<ItemEntity> {
	@Final
	@Shadow
	private ItemRenderer itemRenderer;

	@Unique
	private static final Quaternionf alteration$flip_quat = Axis.YP.rotation(Mth.PI);

	@Unique
	private static boolean alteration$isList(ItemStack itemStack) {
		String id = BuiltInRegistries.ITEM.getKey(itemStack.getItem()).toString();

		for (String entry : ModConfig.INSTANCE.flatItemList) {
			if (entry.startsWith("#")) {
				ResourceLocation tagLocation = ResourceLocation.tryParse(entry.substring(1));

				if (tagLocation != null) {
					TagKey<Item> tagKey = TagKey.create(Registries.ITEM, tagLocation);
					if (itemStack.is(tagKey)) return true;
				}
			} else if (entry.equals(id)) {
				return true;
			}
		}

		return false;
	}

	@Unique
	private static boolean alteration$isFlat(ItemStack itemStack, boolean isGui3d) {
		if (isGui3d && !ModConfig.INSTANCE.blockItemsFlat) {
			return false;
		}

		boolean isInList = alteration$isList(itemStack);

		if (ModConfig.INSTANCE.flatItemListMode == ModConfig.BlackWhiteList.BLACKLIST) {
			return !isInList;
		} else if (ModConfig.INSTANCE.flatItemListMode == ModConfig.BlackWhiteList.WHITELIST) {
			return isInList;
		}

		return true;
	}

	protected ItemEntityRendererMixin(EntityRendererProvider.Context context) {
		super(context);
	}

	@Inject(method = "render(Lnet/minecraft/world/entity/item/ItemEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V", at = @At("HEAD"))
	private void alteration$renderShadow(ItemEntity itemEntity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, CallbackInfo ci) {
		if (!ModConfig.INSTANCE.itemShadows) {
			this.shadowRadius = 0.0F;
		}
	}

	@WrapOperation(method = "render(Lnet/minecraft/world/entity/item/ItemEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;mulPose(Lorg/joml/Quaternionf;)V"))
	private void alteration$renderRotation(PoseStack poseStack, Quaternionf originalSpin, Operation<Void> original, @Local BakedModel model, @Local ItemStack itemStack) {
		boolean flat = alteration$isFlat(itemStack, model.isGui3d());
		boolean rotate = !flat || ModConfig.INSTANCE.rotatingItems;

		if (rotate) {
			original.call(poseStack, originalSpin);
		} else {
			original.call(poseStack, this.entityRenderDispatcher.cameraOrientation());

			if (!ModConfig.INSTANCE.classicDraw) {
				poseStack.mulPose(alteration$flip_quat);
			}
		}
	}

	@WrapOperation(method = "render(Lnet/minecraft/world/entity/item/ItemEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
			at = @At(
				value = "INVOKE",
				target = "Lnet/minecraft/client/renderer/entity/ItemEntityRenderer;renderMultipleFromCount(Lnet/minecraft/client/renderer/entity/ItemRenderer;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/world/item/ItemStack;Lnet/minecraft/client/resources/model/BakedModel;ZLnet/minecraft/util/RandomSource;)V")
	)
	private void alteration$renderItem(ItemRenderer itemRenderer, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, ItemStack itemStack, BakedModel model, boolean isGui3d, RandomSource random, Operation<Void> original) {
		boolean flat = alteration$isFlat(itemStack, isGui3d);

		if (!flat) {
			original.call(itemRenderer, poseStack, bufferSource, packedLight, itemStack, model, isGui3d, random);
			return;
		}

		if (!ModConfig.INSTANCE.classicDraw) {
			itemRenderer.render(itemStack, ItemDisplayContext.GROUND, false, poseStack, bufferSource, packedLight, OverlayTexture.NO_OVERLAY, model);
			return;
		}

		TextureAtlasSprite sprite = model.getParticleIcon();

		float minU = sprite.getU0();
		float minV = sprite.getV0();
		float maxU = sprite.getU1();
		float maxV = sprite.getV1();

		VertexConsumer consumer = ItemRenderer.getArmorFoilBuffer(bufferSource, Sheets.cutoutBlockSheet(), itemStack.hasFoil());
		PoseStack.Pose pose = poseStack.last();

		alteration$drawItemVertex(pose, consumer, 0.25F, -0.125F, minU, maxV, packedLight);
		alteration$drawItemVertex(pose, consumer, -0.25F, -0.125F, maxU, maxV, packedLight);
		alteration$drawItemVertex(pose, consumer, -0.25F, 0.375F, maxU, minV, packedLight);
		alteration$drawItemVertex(pose, consumer, 0.25F, 0.375F, minU, minV, packedLight);

		if (ModConfig.INSTANCE.rotatingItems) {
			alteration$drawItemVertex(pose, consumer, -0.25F, -0.125F, maxU, maxV, packedLight);
			alteration$drawItemVertex(pose, consumer, 0.25F, -0.125F, minU, maxV, packedLight);
			alteration$drawItemVertex(pose, consumer, 0.25F, 0.375F, minU, minV, packedLight);
			alteration$drawItemVertex(pose, consumer, -0.25F, 0.375F, maxU, minV, packedLight);
		}
	}

	@ModifyVariable(method = "render(Lnet/minecraft/world/entity/item/ItemEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
			at = @At("STORE"), ordinal = 3)
	private float alteration$modifyBobOffs(float original, ItemEntity entity, float yaw, float tick) {
		if (!ModConfig.INSTANCE.retroBobbing) return original;

		float j = Mth.sin((entity.getAge() + tick) / 6.0F + entity.bobOffs) * 0.1F + 0.1F;
		return (float) (Math.round(j * 24) * 0.015);
	}

	@Unique
	private static void alteration$drawItemVertex(PoseStack.Pose pose, VertexConsumer vertices, float x, float y, float u, float v, int light) {
		vertices.addVertex(pose, x, y, 0.0F)
				.setColor(255, 255, 255, 255)
				.setUv(u, v)
				.setOverlay(OverlayTexture.NO_OVERLAY)
				.setLight(light)
				.setNormal(pose, 0.0F, 1.0F, 0.0F);
	}
}
