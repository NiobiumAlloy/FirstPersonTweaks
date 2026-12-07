package io.github.niobiumalloy.firstpersontweaks.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.niobiumalloy.firstpersontweaks.config.Config;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FirstPersonHandsAndItemsRenderer.class)
public abstract class ItemInHandRendererMixin {

    @Inject(
            method = "submitArmWithItem",
            at = @At("HEAD"),
            cancellable = true
    )
    private void hideEmptyHand(
            PlayerRenderState playerRenderState,
            FirstPersonHandsAndItemsRenderState handsRenderState,
            float partialTicks,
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
        if (Config.INSTANCE.hideEmptyHandEnabled
                && hand == InteractionHand.MAIN_HAND
                && itemStack.isEmpty()) {
            ci.cancel();
        }
    }

    @Inject(
            method = "submitArmWithItem",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/mojang/blaze3d/vertex/PoseStack;pushPose()V",
                    ordinal = 0,
                    shift = At.Shift.AFTER
            )
    )
    private void applyHandOffset(
            PlayerRenderState playerRenderState,
            FirstPersonHandsAndItemsRenderState handsRenderState,
            float partialTicks,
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
        Config config = Config.INSTANCE;
        if (!config.customHandOffsetEnabled) {
            return;
        }

        float offsetX = config.handOffsetX;
        float offsetY = config.handOffsetY;
        float offsetZ = config.handOffsetZ;

        HumanoidArm mainArm = Minecraft.getInstance().player != null
                ? Minecraft.getInstance().player.getMainArm()
                : HumanoidArm.RIGHT;
        HumanoidArm arm = (hand == InteractionHand.MAIN_HAND) ? mainArm : mainArm.getOpposite();

        if (arm == HumanoidArm.LEFT) {
            offsetX = -offsetX;
        }

        poseStack.translate(offsetX, offsetY, offsetZ);
    }
}