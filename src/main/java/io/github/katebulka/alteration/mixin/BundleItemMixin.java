package io.github.katebulka.alteration.mixin;

import io.github.katebulka.alteration.ModConfig;
import io.github.katebulka.alteration.mixin.accessor.UseOnContextAccessor;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Tuple;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BundleItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;

// https://modrinth.com/mod/bundle-jumble
@Mixin(
		value = BundleItem.class
)
public abstract class BundleItemMixin extends Item {
	public BundleItemMixin(Properties p_41383_) {
		super(p_41383_);
	}

	@Inject(method = "use", at = @At("HEAD"), cancellable = true)
	private void alteration$use(Level level, Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResultHolder<ItemStack>> cr) {
		if (!ModConfig.INSTANCE.bundlesJumble) return;

		if (!ModConfig.INSTANCE.bundlesShiftDropItems || !player.isShiftKeyDown()) {
			cr.setReturnValue(InteractionResultHolder.fail(player.getItemInHand(hand)));
		}
	}
}
