package com.aetherteam.aether.mixin.mixins.common.accessor;

import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(LivingEntity.class)
public interface LivingEntityAccessor {
    @Accessor("lastHurtByPlayerTime")
    int aether$getLastHurtByPlayerTime();

    @Invoker
    void callUpdateEffectVisibility();
}
