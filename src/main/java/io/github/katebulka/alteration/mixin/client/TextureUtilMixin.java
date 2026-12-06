package io.github.katebulka.alteration.mixin.client;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.TextureUtil;
import io.github.katebulka.alteration.ModConfig;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL14;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

// https://modrinth.com/mod/textweaks
@Mixin(
		value = TextureUtil.class
)
public abstract class TextureUtilMixin {
	@Redirect(method = "prepareImage(Lcom/mojang/blaze3d/platform/NativeImage$InternalGlFormat;IIII)V", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/platform/GlStateManager;_texParameter(IIF)V"))
	private static void alteration$prepareImage(int target, int pname, float param) {
		if (ModConfig.INSTANCE.lodBias != 0.0f && target == GL11.GL_TEXTURE_2D && pname == GL14.GL_TEXTURE_LOD_BIAS) {
			GlStateManager._texParameter(target, pname, ModConfig.INSTANCE.lodBias);
		} else {
			GlStateManager._texParameter(target, pname, param);
		}
	}
}
