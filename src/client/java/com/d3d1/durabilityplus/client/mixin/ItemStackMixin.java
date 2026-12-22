package com.d3d1.durabilityplus.client.mixin;

import com.d3d1.durabilityplus.client.ModConfig;
import com.d3d1.durabilityplus.client.TooltipHandler;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Consumer;

@Mixin(ItemStack.class)
public class ItemStackMixin {

	@Inject(method = "addDetailsToTooltip", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/TooltipFlag;isAdvanced()Z"))
	 private void durabilityplus$buildCustomTooltip(Item.TooltipContext context, TooltipDisplay display, @Nullable Player player, TooltipFlag tooltipFlag, Consumer<Component> builder, CallbackInfo ci) {
		ItemStack self = (ItemStack) (Object) this;

		if (!self.isDamageableItem() || self.getMaxDamage() <= 0 || !display.shows(DataComponents.DAMAGE)) {
			return;
		}

		ModConfig config = ModConfig.get();

		if (config.isBlacklisted(self)) {
			return;
		}

		if (config.hideWhenFull && !self.isDamaged()) {
			return;
		}
		// name, enchants, etc. ^^

		if(!config.useVanillaSpacing){
			builder.accept(CommonComponents.EMPTY);
		}

		builder.accept(TooltipHandler.buildTooltip(self));

		if(tooltipFlag.isAdvanced() && !config.useVanillaSpacing){
			builder.accept(CommonComponents.EMPTY);
		}

		// item id, components vv
		}

	// suppress vanilla f3+h durability tooltips
	@ModifyExpressionValue(
			method = "addDetailsToTooltip",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;isDamaged()Z")
	)
	private boolean durabilityplus$suppressVanillaDurability(boolean original) {
		ModConfig config = ModConfig.get();
		// IDEA is lying, this is not always false
		//noinspection ConstantValue
        if (!config.suppressVanillaOnBlacklisted && config.isBlacklisted((ItemStack) (Object) this)) {
			return original;
		}
		return false;
	}

	// modify tooltip spacing of the "Unbreakable" text
	@WrapOperation(
			method = "addDetailsToTooltip",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/world/item/ItemStack;addUnitComponentToTooltip(Lnet/minecraft/core/component/DataComponentType;Lnet/minecraft/network/chat/Component;Lnet/minecraft/world/item/component/TooltipDisplay;Ljava/util/function/Consumer;)V"
			)
	)
	private void durabilityplus$spaceUnbreakableTooltip(
			ItemStack instance,
			DataComponentType<?> dataComponentType,
			Component component,
			TooltipDisplay display,
			Consumer<Component> builder,
			Operation<Void> original,
			@Local(argsOnly = true) TooltipFlag tooltipFlag
	) {
		ModConfig config = ModConfig.get();
		// technically this should be blacklist dependent
		// however, for simplicity and visual parity this is kept as is
		// so blacklisted items don't have a different spacing
		if (dataComponentType == DataComponents.UNBREAKABLE
				&& instance.has(DataComponents.UNBREAKABLE)
				&& display.shows(DataComponents.UNBREAKABLE)
				&& !config.useVanillaSpacingUnbreakable
		) {
			builder.accept(CommonComponents.EMPTY);
			original.call(instance, dataComponentType, component, display, builder);

			if (tooltipFlag.isAdvanced()
					&& !(instance.has(DataComponents.CAN_BREAK) && display.shows(DataComponents.CAN_BREAK))
					&& !(instance.has(DataComponents.CAN_PLACE_ON) && display.shows(DataComponents.CAN_PLACE_ON))) {
				builder.accept(CommonComponents.EMPTY);
			}
			return;
		}

		original.call(instance, dataComponentType, component, display, builder);
	}
}