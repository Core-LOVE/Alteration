package io.github.katebulka.alteration.mixin.client;

import com.mojang.blaze3d.systems.RenderSystem;
import io.github.katebulka.alteration.AlterationMod;
import io.github.katebulka.alteration.ModConfig;
import io.github.katebulka.alteration.ModHelper;
import io.github.katebulka.alteration.compat.RaisedCompat;
import io.github.katebulka.alteration.registry.ModSoundEvents;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Arrays;

// https://modrinth.com/resourcepack/aseprite-fonts
// https://modrinth.com/mod/showkeybinds
@Mixin(
		value = Gui.class
)
public class GuiMixin {
	@Unique
	private static final ResourceLocation alteration$air_empty = ResourceLocation.withDefaultNamespace("hud/air_empty");

	@Shadow
	public int rightHeight;

	@Shadow
	@Final
	private static ResourceLocation AIR_SPRITE;

	@Shadow
	@Final
	private static ResourceLocation AIR_BURSTING_SPRITE;

	@Shadow
	@Final
	private Minecraft minecraft;

	@Unique
	private int alteration$lastBubblePopSoundPlayed;

	@Unique
	private int alteration$prevHealth = -1;

	@Shadow
	private int lastHealth;

	@Shadow
	private long healthBlinkTime;

	@Shadow
	private int tickCount;

	@Shadow
	private Player getCameraPlayer() {
		throw new AssertionError();
	}

	@Unique
	private int alteration$lastHealSoundTick = -1000;

	@Inject(method = "renderHealthLevel", at = @At("HEAD"))
	private void alteration$renderHealthLevel(GuiGraphics guiGraphics, CallbackInfo ci) {
		if (!ModConfig.INSTANCE.playHealSound) {
			return;
		}

		Player player = this.getCameraPlayer();

		if (player == null || this.minecraft.level == null) return;

		int hp = Mth.ceil(player.getHealth());

		if (alteration$prevHealth != -1 && hp > alteration$prevHealth && player.invulnerableTime > 0 && this.tickCount - alteration$lastHealSoundTick > 4) {
			alteration$playHealSound(player);
		}

		alteration$prevHealth = hp;
	}


	@Inject(method = "renderAirLevel", at = @At("HEAD"), cancellable = true)
	private void alteration$renderAirBubbles(GuiGraphics g, CallbackInfo ci) {
		if (!ModConfig.INSTANCE.renderEmptyBubbles && !ModConfig.INSTANCE.playUiBubblePop && !ModConfig.INSTANCE.playUiBubblePopOutside) {
			return;
		}

		Player player = this.getCameraPlayer();

		if (player == null) {
			return;
		}

		int i1 = g.guiWidth() / 2 + 91;
		this.minecraft.getProfiler().push("air");
		int i3 = player.getMaxAirSupply();
		int j3 = Math.min(player.getAirSupply(), i3);

		if (player.isEyeInFluid(FluidTags.WATER) || j3 < i3) {
			int j2 = g.guiHeight() - this.rightHeight;
			int l3 = Mth.ceil((double)(j3 - 2) * 10.0F / i3);
			int i4 = Mth.ceil((double)j3 * 10.0F / i3) - l3;

			RenderSystem.enableBlend();

			g.pose().pushPose();

			if (ModHelper.isModLoaded("raised")) {
				RaisedCompat.translate(g, "oxygen_bar");
			}

			for (int j4 = 0; j4 < 10; ++j4) {
				int x = i1 - j4 * 8 - 9;

				if (j4 < l3) {
					g.blitSprite(AIR_SPRITE, x, j2, 9, 9);
				} else if (j4 < l3 + i4) {
					alteration$playAirBubblePoppedSound(j4, player, j3);
					g.blitSprite(AIR_BURSTING_SPRITE, x, j2, 9, 9);
				} else {
					if (ModConfig.INSTANCE.renderEmptyBubbles) {
						g.blitSprite(alteration$air_empty, x, j2, 9, 9);
					}
				}
			}

			RenderSystem.disableBlend();

			g.pose().popPose();

			this.rightHeight += 10;
		}

		this.minecraft.getProfiler().pop();
		ci.cancel();
	}

	@Shadow
	public Font getFont() {
		throw new AssertionError();
	};

	@Unique
	private void alteration$playAirBubblePoppedSound(int i, Player player, int j) {
		if (!ModConfig.INSTANCE.playUiBubblePop) return;

		if (!player.isEyeInFluid(FluidTags.WATER) && !ModConfig.INSTANCE.playUiBubblePopOutside) return;

		if (this.alteration$lastBubblePopSoundPlayed != i) {
			float f = 0.5F + 0.1F * Math.max(0, j - 3 + 1);
			float g = 1.0F + 0.1F * Math.max(0, j - 5 + 1);

			Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(ModSoundEvents.BUBBLE_POP.get(), f, g));

			this.alteration$lastBubblePopSoundPlayed = i;
		}
	}

	@Unique
	private void alteration$playHealSound(Player player) {
		Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(ModSoundEvents.HP_HEAL.get(), 1.0F, 1.0F));
		alteration$lastHealSoundTick = this.tickCount;
	}

	@Unique
	private static final ResourceLocation alteration$hotbarFont = AlterationMod.id("hotbar");

	@Unique
	private final float[] alteration$slotScales = new float[9];

	@Unique
	private boolean alteration$scalesInitialized = false;

	@Unique
	private void alteration$renderHotbarNumber(GuiGraphics gui, DeltaTracker delta, CallbackInfo ci, boolean behind) {
		if (!ModConfig.INSTANCE.hotbarNumbers) return;

		if (!alteration$scalesInitialized) {
			Arrays.fill(alteration$slotScales, ModConfig.INSTANCE.hotbarNumberScale);
			alteration$scalesInitialized = true;
		}

		Player player = this.getCameraPlayer();

		if (player == null) {
			return;
		}

		int x = gui.guiWidth() / 2;
		int selected = player.getInventory().selected;
		Font font = this.getFont();

		if (!behind) {
			gui.pose().pushPose();
			gui.pose().translate(0.0F, 0.0F, 200.0F);
		}

		for (int i = 0; i < 9; i++) {
			boolean is_select = (i == selected);

			if (!player.getInventory().items.get(i).isEmpty() && ModConfig.INSTANCE.hotbarNumberWhenNoItem) {
				if (!(is_select && ModConfig.INSTANCE.hotbarNumberSelectedOverride)) {
					continue;
				}
			}

			int slotX = x - 90 + i * 20 + 2;
			int slotY = gui.guiHeight() - 16 - 3;

			slotX = slotX + ModConfig.INSTANCE.hotbarNumberOffsetX;
			slotY = slotY + ModConfig.INSTANCE.hotbarNumberOffsetY;

			int color = is_select ? ModConfig.INSTANCE.hotbarNumberColorSelected.getRGB() : ModConfig.INSTANCE.hotbarNumberColor.getRGB();

			String index = String.valueOf(i + 1);

			if (ModConfig.INSTANCE.hotbarNumberHotkeys) {
				index = this.minecraft.options.keyHotbarSlots[i].getTranslatedKeyMessage().getString();
			}

			float speed = ModConfig.INSTANCE.hotbarNumberEasing;
			float step = 1.0F - (float) Math.pow(1.0F - speed, delta.getRealtimeDeltaTicks());

			if ((is_select && ModConfig.INSTANCE.hotbarNumberColorSelected.getAlpha() != 0) || (!is_select && ModConfig.INSTANCE.hotbarNumberColor.getAlpha() != 0)) {
				Component text = Component.literal(index).withStyle(style -> {
					return style.withFont(alteration$hotbarFont);
				});

				float targetScale = is_select ? ModConfig.INSTANCE.hotbarNumberScaleSelected : ModConfig.INSTANCE.hotbarNumberScale;
				alteration$slotScales[i] = Mth.lerp(step, alteration$slotScales[i], targetScale);

				float scale = alteration$slotScales[i];

				if (!is_select) {
					scale = ModConfig.INSTANCE.hotbarNumberScale;
				}

				float ax = Mth.clamp(ModConfig.INSTANCE.hotbarNumberAlignX, 0.0F, 1.0F);
				float ay = Mth.clamp(ModConfig.INSTANCE.hotbarNumberAlignY, 0.0F, 1.0F);

				float dx = -(16 * ax);
				float dy = -(16 * ay);

				gui.pose().pushPose();
				gui.pose().translate(slotX + dx, slotY + dy, 0);
				gui.pose().scale(scale, scale, 1.0F);
				gui.pose().translate(-dx, -dy, 0);
				gui.drawString(font, text, 0, 0, color, ModConfig.INSTANCE.hotbarNumberShadow);
				gui.pose().popPose();
			}
		}

		if (!behind) {
			gui.pose().popPose();
		}
	}

	@Inject(method = "renderItemHotbar", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/systems/RenderSystem;disableBlend()V", ordinal = 0))
	private void alteration$renderItemHotbarInvoke(GuiGraphics gui, DeltaTracker delta, CallbackInfo ci) {
		if (ModConfig.INSTANCE.hotbarNumberBehind) {
			alteration$renderHotbarNumber(gui, delta, ci, true);
		}
	}

	@Inject(method = "renderItemHotbar", at = @At(value = "TAIL"))
	private void alteration$renderItemHotbar(GuiGraphics gui, DeltaTracker delta, CallbackInfo ci) {
		if (!ModConfig.INSTANCE.hotbarNumberBehind) {
			alteration$renderHotbarNumber(gui, delta, ci, false);
		}
	}
}
