package com.aetherteam.aether.mixin.mixins.common;

import com.aetherteam.aether.AetherConfig;
import com.aetherteam.aether.AetherTags;
import com.aetherteam.aether.event.hooks.DimensionHooks;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BucketItem.class)
public class BucketItemMixin {
    // Players and dispensers share this placement call. Let the bucket handle sound and the empty container.
    @WrapOperation(method = "emptyContents(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/phys/BlockHitResult;Lnet/minecraft/world/item/ItemStack;)Z",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Z"))
    private boolean tryPlacePortal(Level level, BlockPos pos, BlockState state, int flags, Operation<Boolean> original) {
        Item bucket = (Item) (Object) this;
        if (level instanceof ServerLevel serverLevel && state.is(Blocks.WATER)
                && BuiltInRegistries.ITEM.wrapAsHolder(bucket).is(AetherTags.Items.WATER_BUCKET_CRAFTING)
                && !AetherConfig.SERVER.disable_aether_portal.get() && DimensionHooks.tryCreatePortal(serverLevel, pos)) {
            return true;
        }
        return original.call(level, pos, state, flags);
    }
}
