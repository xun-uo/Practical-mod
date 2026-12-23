package com.example.hiddenframes.mixin.client;

import com.example.hiddenframes.HiddenFramesConfig;
import net.minecraft.client.renderer.debug.EntityHitboxDebugRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ItemFrame;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 26.3 原版 F3+B 的实体调试线会跳过所有 isInvisible() 的实体，
 * 而隐藏展示框用的正是原版 Invisible 状态，所以隐藏后的展示框在 F3+B 里会消失。
 *
 * 配置里把「隐藏 F3 实体光标」关掉时，让隐藏的展示框仍然显示调试线。
 */
@Mixin(EntityHitboxDebugRenderer.class)
public abstract class EntityHitboxDebugRendererMixin {
    @Redirect(
            method = "emitGizmos",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;isInvisible()Z")
    )
    private boolean hiddenframes$showDebugLinesForHiddenFrame(Entity entity) {
        if (!HiddenFramesConfig.hideEntityCursor() && entity instanceof ItemFrame) {
            return false;
        }
        return entity.isInvisible();
    }
}
