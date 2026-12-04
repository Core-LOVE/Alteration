package io.github.katebulka.alteration.compat.yacl;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

public sealed interface IconInterface permits IconInterface.Texture, IconInterface.Stack {
	void render(GuiGraphics graphics, int x, int y, int size);

	static IconInterface of(ResourceLocation texture) {
		return texture == null ? null : new Texture(texture);
	}

	static IconInterface of(ItemLike item) {
		return item == null ? null : of(new ItemStack(item));
	}

	static IconInterface of(ItemStack stack) {
		return (stack == null || stack.isEmpty()) ? null : new Stack(stack);
	}

	record Texture(ResourceLocation id) implements IconInterface {
		@Override
		public void render(GuiGraphics graphics, int x, int y, int size) {
			graphics.blit(id, x, y, 0, 0, size, size, size, size);
		}
	}

	record Stack(ItemStack stack) implements IconInterface {
		@Override
		public void render(GuiGraphics graphics, int x, int y, int size) {
			float scale = size / 16.0f;
			graphics.pose().pushPose();
			graphics.pose().translate(x, y, 0);
			graphics.pose().scale(scale, scale, 1.0f);
			graphics.renderItem(stack, 0, 0);
			graphics.pose().popPose();
		}
	}
}
