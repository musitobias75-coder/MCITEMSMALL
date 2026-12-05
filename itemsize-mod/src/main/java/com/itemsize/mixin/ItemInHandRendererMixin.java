package com.itemsize.mixin;

import com.itemsize.ItemSizeConfig;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemInHandRenderer.class)
public class ItemInHandRendererMixin {

    @Inject(method = "renderItem", at = @At("HEAD"))
    private void itemsize$pushScale(CallbackInfo ci,
                                    @Local(argsOnly = true) ItemStack stack,
                                    @Local(argsOnly = true) PoseStack poseStack) {
        poseStack.pushPose();
        float s = ItemSizeConfig.get(stack);
        if (s != 1.0f) poseStack.scale(s, s, s);
    }

    @Inject(method = "renderItem", at = @At("RETURN"))
    private void itemsize$popScale(CallbackInfo ci,
                                   @Local(argsOnly = true) PoseStack poseStack) {
        poseStack.popPose();
    }
}
