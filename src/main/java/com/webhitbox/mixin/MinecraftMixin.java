package com.webhitbox.mixin;

import com.webhitbox.WebHitboxConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Runs only when the use key triggers. If a selected block is held and an entity is
 * in the crosshair, the block behind the entity becomes the target for this
 * one use, then the original target is restored.
 */
@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
    @Shadow public LocalPlayer player;
    @Shadow public HitResult hitResult;

    @Unique private HitResult webhitbox$original;

    @Inject(method = "startUseItem", at = @At("HEAD"))
    private void webhitbox$retarget(CallbackInfo ci) {
        webhitbox$original = null;
        if (!WebHitboxConfig.isEnabled() || player == null || hitResult == null) return;
        if (hitResult.getType() != HitResult.Type.ENTITY) return;

        boolean mainHand = webhitbox$isSelected(player.getMainHandItem());
        boolean offHand = player.getMainHandItem().isEmpty() && webhitbox$isSelected(player.getOffhandItem());
        if (!mainHand && !offHand) return;

        // Same reach as vanilla block targeting; ignores entities.
        HitResult block = player.pick(player.blockInteractionRange(), 1.0F, false);
        if (block.getType() == HitResult.Type.BLOCK) {
            webhitbox$original = hitResult;
            hitResult = block;
        }
    }

    @Unique
    private static boolean webhitbox$isSelected(ItemStack stack) {
        return stack.getItem() instanceof BlockItem item
                && WebHitboxConfig.isSelected(BuiltInRegistries.BLOCK.getKey(item.getBlock()).toString());
    }

    @Inject(method = "startUseItem", at = @At("RETURN"))
    private void webhitbox$restore(CallbackInfo ci) {
        if (webhitbox$original != null) {
            hitResult = webhitbox$original;
            webhitbox$original = null;
        }
    }
}
