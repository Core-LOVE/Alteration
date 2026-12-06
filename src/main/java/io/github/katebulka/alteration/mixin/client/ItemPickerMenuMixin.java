package io.github.katebulka.alteration.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.katebulka.alteration.ModConfig;
import io.github.katebulka.alteration.ModHelper;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(
		targets = "net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen$ItemPickerMenu"
)
public abstract class ItemPickerMenuMixin extends AbstractContainerMenu {
	protected ItemPickerMenuMixin(@Nullable MenuType<?> menuType, int i) {
		super(menuType, i);
	}

	@ModifyConstant(method = {"<init>", "calculateRowCount", "scrollTo"}, constant = @Constant(intValue = 5))
	private int alteration$getRows(int original) {
		return ModConfig.INSTANCE.creativeInventoryRows;
	}

	@ModifyConstant(method = "canScroll", constant = @Constant(intValue = 45))
	private int alteration$getScrollRows(int original) {
		return ModConfig.INSTANCE.creativeInventoryRows * 9;
	}

	@ModifyArg(method = "<init>", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/inventory/Slot;<init>(Lnet/minecraft/world/Container;III)V"), index = 3)
	private int alteration$hotbarPos(int y) {
		return y + ModHelper.getCreativeHeight();
	}
}
