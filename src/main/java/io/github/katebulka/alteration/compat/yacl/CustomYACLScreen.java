package io.github.katebulka.alteration.compat.yacl;

import dev.isxander.yacl3.api.YetAnotherConfigLib;
import dev.isxander.yacl3.gui.YACLScreen;
import io.github.katebulka.alteration.AlterationMod;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.resources.ResourceLocation;

public class CustomYACLScreen extends YACLScreen {
//	private final ResourceLocation texture;
	private final int size;
	private final float sx;
	private final float sy;

	public CustomYACLScreen(YetAnotherConfigLib config, Screen parent) {
		super(config, parent);
//		texture = ResourceLocation.withDefaultNamespace("textures/gui/");
		size = 127;
		sx = -7;
		sy = -7;
	}

//	@Override
//	public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
//		double t = Util.getMillis() / 1000.0;
//
//		float uOffset = (float) ((t * sx) % size);
//		float vOffset = (float) ((t * sy) % size);
//
//		graphics.blit(
//				texture,
//				0, 0,
//				uOffset, vOffset,
//				this.width, this.height,
//				size, size
//		);
//	}
}
