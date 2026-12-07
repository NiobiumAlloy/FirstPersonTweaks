package io.github.niobiumalloy.firstpersontweaks.mixin;

import io.github.niobiumalloy.firstpersontweaks.config.Config;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.SwingAnimationType;
import net.minecraft.world.item.component.SwingAnimation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {

    @ModifyVariable(
            method = "swing(Lnet/minecraft/world/InteractionHand;Lnet/minecraft/world/item/component/SwingAnimation;Z)Z",
            at = @At("HEAD"),
            argsOnly = true
    )
    private SwingAnimation modifySwingAnimation(SwingAnimation original) {
        if (original == null
                || original.type() == SwingAnimationType.NONE
                || original.duration() <= 0) {
            return original;
        }

        if ((Object) this instanceof LocalPlayer) {
            Config config = Config.INSTANCE;
            if (config.customSwingSpeedEnabled && config.swingSpeedMultiplier > 0.0f) {
                int newDuration = Math.max(1, Math.round(original.duration() / config.swingSpeedMultiplier));
                return new SwingAnimation(original.type(), newDuration);
            }
        }
        return original;
    }
}