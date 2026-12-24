package net.jahus.totemstack.mixin;

import net.jahus.totemstack.TotemComponents;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * A client without the mod clamps a synced stack in SimpleContainer.setItem
 * down to 1 when the patch has no max_stack_size. The sync codec omits that
 * component when it equals the server prototype. Stamp it onto the patch that
 * is written, and onto getComponentsPatch so the click hash matches what that
 * client stored. An explicit value is left unchanged.
 */
@Mixin(ItemStack.class)
public abstract class ItemStackSyncMixin {
	@Shadow
	@Final
	@Mutable
	private static StreamCodec<RegistryFriendlyByteBuf, ItemStack> OPTIONAL_STREAM_CODEC;

	@Inject(
		method = "<clinit>",
		at = @At(
			value = "FIELD",
			target = "Lnet/minecraft/world/item/ItemStack;OPTIONAL_STREAM_CODEC:Lnet/minecraft/network/codec/StreamCodec;",
			opcode = 179, // PUTSTATIC
			shift = At.Shift.AFTER
		)
	)
	private static void totemStack$stampSyncCodec(CallbackInfo ci) {
		StreamCodec<RegistryFriendlyByteBuf, ItemStack> delegate = OPTIONAL_STREAM_CODEC;
		OPTIONAL_STREAM_CODEC = new StreamCodec<>() {
			@Override
			public ItemStack decode(RegistryFriendlyByteBuf input) {
				return delegate.decode(input);
			}

			@Override
			public void encode(RegistryFriendlyByteBuf output, ItemStack itemStack) {
				if (itemStack.isEmpty()) {
					output.writeVarInt(0);
					return;
				}
				output.writeVarInt(itemStack.getCount());
				Item.STREAM_CODEC.encode(output, itemStack.typeHolder());
				DataComponentPatch.STREAM_CODEC.encode(output, itemStack.getComponentsPatch());
			}
		};
	}

	@Inject(method = "getComponentsPatch", at = @At("RETURN"), cancellable = true)
	private void totemStack$stampComponentsPatch(CallbackInfoReturnable<DataComponentPatch> cir) {
		ItemStack self = (ItemStack) (Object) this;
		DataComponentPatch stamped = totemStack$stamp(self, cir.getReturnValue());
		if (stamped != cir.getReturnValue()) {
			cir.setReturnValue(stamped);
		}
	}

	private static DataComponentPatch totemStack$stamp(ItemStack stack, DataComponentPatch patch) {
		if (stack.isEmpty() || !totemStack$isTarget(stack)) {
			return patch;
		}
		if (patch.get(DataComponentMap.EMPTY, DataComponents.MAX_STACK_SIZE) != null) {
			return patch;
		}
		DataComponentPatch.SplitResult split = patch.split();
		DataComponentPatch.Builder builder = DataComponentPatch.builder()
				.set(split.added())
				.set(DataComponents.MAX_STACK_SIZE, TotemComponents.TOTEM_MAX_STACK_SIZE);
		for (DataComponentType<?> removed : split.removed()) {
			builder.remove(removed);
		}
		return builder.build();
	}

	private static boolean totemStack$isTarget(ItemStack stack) {
		return stack.is(Items.TOTEM_OF_UNDYING);
	}
}
