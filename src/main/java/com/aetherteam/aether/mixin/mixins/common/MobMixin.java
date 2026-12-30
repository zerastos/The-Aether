package com.aetherteam.aether.mixin.mixins.common;

import com.aetherteam.aether.attachment.AetherDataAttachments;
import com.aetherteam.aether.event.hooks.EntityHooks;
import com.aetherteam.aether.mixin.AetherMixinHooks;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import io.wispforest.accessories.api.slot.SlotReference;
import io.wispforest.accessories.api.slot.SlotTypeReference;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Mob.class)
public class MobMixin {
    /**
     * Allows {@link Mob}s to accept accessories from {@link net.minecraft.world.entity.EntitySelector.MobCanWearArmorEntitySelector}.
     *
     * @param original Whether an item could have been taken before.
     * @param stack The {@link ItemStack}.
     * @return Whether this {@link Mob} can take from an accessory otherwise whether it could have before.
     */
    @ModifyReturnValue(at = @At(value = "RETURN"), method = "canTakeItem(Lnet/minecraft/world/item/ItemStack;)Z")
    private boolean canTakeItem(boolean original, @Local(ordinal = 0, argsOnly = true) ItemStack stack) {
        Mob mob = (Mob) (Object) this;
        if (EntityHooks.canMobSpawnWithAccessories(mob)) {
            SlotTypeReference identifier = AetherMixinHooks.getIdentifierForItem(mob, stack);
            if (identifier != null && SlotReference.of(mob, identifier.slotName(), 0).isValid()) {
                ItemStack accessory = AetherMixinHooks.getItemByIdentifier(mob, identifier);
                if (accessory.isEmpty()) return true;
            }
        }
        return original;
    }

    /**
     * Handles equipping accessories for {@link Mob}s.
     *
     * @param stack The {@link ItemStack} provided to the target method.
     * @param cir The callback used to return the equipped stack on success.
     */
    @Inject(at = @At(value = "HEAD"), method = "equipItemIfPossible(Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/world/item/ItemStack;", cancellable = true)
    private void equipItemIfPossible(ItemStack stack, CallbackInfoReturnable<ItemStack> cir) {
        Mob mob = (Mob) (Object) this;
        var data = mob.getData(AetherDataAttachments.MOB_ACCESSORY);
        SlotTypeReference identifier = AetherMixinHooks.getIdentifierForItem(mob, stack);
        if (identifier == null) return;

        SlotReference slot = SlotReference.of(mob, identifier.slotName(), 0);
        if (slot.isValid()) {
            ItemStack accessory = slot.getStack();
            if (accessory == null) return;
            boolean flag = AetherMixinHooks.canReplaceCurrentAccessory(mob, stack, accessory);
            if (flag && mob.canHoldItem(stack)) {
                if (!slot.setStack(stack)) return;
                double dropChance = data.getEquipmentDropChance(identifier);
                if (!accessory.isEmpty() && Math.max(mob.getRandom().nextFloat() - 0.1F, 0.0F) < dropChance) {
                    mob.spawnAtLocation(accessory);
                }
                data.setGuaranteedDrop(identifier);
                mob.setPersistenceRequired();
                cir.setReturnValue(stack);
            }
        }
    }
}
