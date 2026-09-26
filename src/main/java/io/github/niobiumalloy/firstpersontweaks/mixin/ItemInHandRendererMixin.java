package io.github.niobiumalloy.firstpersontweaks.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.niobiumalloy.firstpersontweaks.config.Config;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemInHandRenderer.class)
public abstract class ItemInHandRendererMixin {

    @Inject(
            method = "renderArmWithItem",
            at = @At("HEAD"),
            cancellable = true
    )
    private void hideEmptyHand(
            AbstractClientPlayer player,
            float frameInterp,
            float xRot,
            InteractionHand hand,
            float attack,
            ItemStack itemStack,
            float inverseArmHeight,
            PoseStack poseStack,
            SubmitNodeCollector submitNodeCollector,
            int lightCoords,
            CallbackInfo ci
    ) {
        if (Config.INSTANCE.hideEmptyHandEnabled && itemStack.isEmpty()) {
            ci.cancel(); // Skips rendering the hand entirely if holding nothing
        }
    }

    @Inject(
            method = "renderArmWithItem",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/mojang/blaze3d/vertex/PoseStack;pushPose()V",
                    shift = At.Shift.AFTER
            )
    )
    private void applyHandOffset(
            AbstractClientPlayer player,
            float frameInterp,
            float xRot,
            InteractionHand hand,
            float attack,
            ItemStack itemStack,
            float inverseArmHeight,
            PoseStack poseStack,
            SubmitNodeCollector submitNodeCollector,
            int lightCoords,
            CallbackInfo ci
    ) {
        if (Config.INSTANCE.customHandOffsetEnabled) {
            float offsetX = Config.INSTANCE.handOffsetX;
            float offsetY = Config.INSTANCE.handOffsetY;
            float offsetZ = Config.INSTANCE.handOffsetZ;

            boolean isMainHand = (hand == InteractionHand.MAIN_HAND);
            HumanoidArm arm = isMainHand ? player.getMainArm() : player.getMainArm().getOpposite();

            // Invert the X shift for the left arm so offset acts symmetrically towards edges
            if (arm == HumanoidArm.LEFT) {
                offsetX = -offsetX;
            }

            poseStack.translate(offsetX, offsetY, offsetZ);
        }
    }
}