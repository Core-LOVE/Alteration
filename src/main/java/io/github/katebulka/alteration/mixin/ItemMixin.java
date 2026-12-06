package io.github.katebulka.alteration.mixin;

import io.github.katebulka.alteration.ModConfig;
import io.github.katebulka.alteration.mixin.accessor.UseOnContextAccessor;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Tuple;
import net.minecraft.world.InteractionResult;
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
		value = Item.class
)
public abstract class ItemMixin {
	@Inject(method = "useOn", at = @At("HEAD"), cancellable = true)
	public void onUseOn(UseOnContext context, CallbackInfoReturnable<InteractionResult> cir) {
		if (!ModConfig.INSTANCE.bundlesJumble) return;

		ItemStack stack = context.getItemInHand();

		if (!(stack.getItem() instanceof BundleItem)) return;

		Player player = context.getPlayer();

		if (player == null || (player.isShiftKeyDown() && ModConfig.INSTANCE.bundlesShiftDropItems)) return;

		BundleContents contents = stack.get(DataComponents.BUNDLE_CONTENTS);

		if (contents == null || contents.isEmpty()) return;

		Level level = context.getLevel();
		List<Integer> indexes = alteration$containedBlockIndexes(contents);

		while (!indexes.isEmpty()) {
			RandomSource random = level.random.fork();

			int idx = random.nextInt(indexes.size());
			int index = indexes.get(idx);

			ItemStack contentStack = contents.getItemUnsafe(index);

			if (!(contentStack.getItem() instanceof BlockItem blockItem)) {
				indexes.remove(idx);
				continue;
			}

			UseOnContextAccessor ca = (UseOnContextAccessor) context;
			UseOnContext ctx = new UseOnContext(level, player, context.getHand(), contentStack.copy(), ca.alteration$getHitResult());

			InteractionResult result = blockItem.useOn(ctx);

			if (result.consumesAction()) {
				if (!level.isClientSide && !player.isCreative()) alteration$removeItem(player, stack, index);

				cir.setReturnValue(result);
				return;
			}

			indexes.remove(idx);
		}
	}

	@Unique
	private List<Integer> alteration$containedBlockIndexes(BundleContents contents) {
		List<Integer> indexes = new ArrayList<>();
		int size = contents.size();

		for (int i = 0; i < size; i++) {
			if (contents.getItemUnsafe(i).getItem() instanceof BlockItem) indexes.add(i);
		}

		return indexes;
	}

	@Unique
	private void alteration$removeItem(Player player, ItemStack stack, int index) {
		BundleContents contents = stack.get(DataComponents.BUNDLE_CONTENTS);
		if (contents == null || contents.isEmpty()) return;

		List<ItemStack> stacks = new ArrayList<>();

		for (ItemStack s : contents.items()) {
			stacks.add(s.copy());
		}

		ItemStack target = stacks.get(index);
		ItemStack removed = target.copy();
		target.shrink(1);

		BundleContents updated;

		if (target.isEmpty()) {
			stacks.remove(index);
			updated = new BundleContents(stacks);

			Tuple<BundleContents, Boolean> refill = alteration$tryRefillItemStack(player, removed, updated);
			updated = refill.getA();

			if (!ModConfig.INSTANCE.bundlesAutomaticRefill || !refill.getB()) {
//				player.displayClientMessage(Component.translatable("text.bundle_jumble.bundle.out_of_item", Component.translatable(removed.getDescriptionId())), true);
			}
		} else {
			updated = new BundleContents(stacks);
		}

		stack.set(DataComponents.BUNDLE_CONTENTS, updated);
	}

	@Unique
	private Tuple<BundleContents, Boolean> alteration$tryRefillItemStack(Player player, ItemStack wanted, BundleContents contents) {
		Inventory inventory = player.getInventory();
		int start = ModConfig.INSTANCE.bundlesRefillSearchesHotbar ? 0 : 9;

		for (int i = start; i < 36; i++) {
			ItemStack slotStack = inventory.getItem(i);

			if (slotStack.isEmpty() || !ItemStack.isSameItemSameComponents(slotStack, wanted)) {
				continue;
			}

			ItemStack copy = slotStack.copy();
			BundleContents.Mutable mutable = new BundleContents.Mutable(contents);
			int added = mutable.tryInsert(copy);

			if (added > 0) {
				inventory.removeItem(i, added);
				return new Tuple<>(mutable.toImmutable(), true);
			}
		}

		return new Tuple<>(contents, false);
	}
}
