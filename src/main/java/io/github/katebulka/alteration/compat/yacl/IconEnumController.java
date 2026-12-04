package io.github.katebulka.alteration.compat.yacl;

import dev.isxander.yacl3.api.Option;
import dev.isxander.yacl3.api.utils.Dimension;
import dev.isxander.yacl3.gui.AbstractWidget;
import dev.isxander.yacl3.gui.YACLScreen;
import dev.isxander.yacl3.gui.controllers.cycling.CyclingControllerElement;
import dev.isxander.yacl3.gui.controllers.cycling.EnumController;
import dev.isxander.yacl3.gui.utils.GuiUtils;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.util.function.Function;

public class IconEnumController<E extends Enum<E>> extends EnumController<E> {
	private final Function<E, IconInterface> iconProvider;

	public IconEnumController(Option<E> option, Class<E> enumClass, Function<E, IconInterface> iconProvider) {
		super(option, enumClass);
		this.iconProvider = iconProvider;
	}

	@Override
	public AbstractWidget provideWidget(YACLScreen screen, Dimension<Integer> widgetDimension) {
		return new IconEnumControllerElement(this, screen, widgetDimension);
	}

	private class IconEnumControllerElement extends CyclingControllerElement {
		private static final int ICON_SIZE = 16;
		private static final int ICON_GAP = 4;

		public IconEnumControllerElement(IconEnumController<E> control, YACLScreen screen, Dimension<Integer> dim) {
			super(control, screen, dim);
		}

		@Override
		public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
			IconInterface icon = iconProvider.apply(option().pendingValue());

			if (icon == null) {
				super.render(graphics, mouseX, mouseY, delta);
				return;
			}

			hovered = isMouseOver(mouseX, mouseY);

			int offset = ICON_SIZE + ICON_GAP;

			Component name = control.option().changed() ? modifiedOptionName : control.option().name();
			Component shortenedName = Component.literal(
					GuiUtils.shortenString(name.getString(), textRenderer, getDimension().width() - getControlWidth() - getXPadding() - 7 - offset, "...")
			).setStyle(name.getStyle());

			drawButtonRect(graphics, getDimension().x(), getDimension().y(), getDimension().xLimit(), getDimension().yLimit(), hovered || focused, isAvailable());

			int iconX = getDimension().x() + getXPadding();
			int iconY = getDimension().y() + (getDimension().height() - ICON_SIZE) / 2;

			icon.render(graphics, iconX, iconY, ICON_SIZE);

			graphics.drawString(textRenderer, shortenedName, iconX + offset, getTextY(), getValueColor(), true);

			drawValueText(graphics, mouseX, mouseY, delta);

			if (isHovered()) {
				drawHoveredControl(graphics, mouseX, mouseY, delta);
			}
		}
	}

}
