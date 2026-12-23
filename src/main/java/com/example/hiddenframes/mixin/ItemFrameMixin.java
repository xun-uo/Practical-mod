package com.example.hiddenframes.mixin;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 准星瞄准有物品的展示框时，按住 Shift（左 Shift）右键切换展示框的隐藏状态。
 *
 * Minecraft 26.3 原版已有 ItemFrame 的 Invisible 状态（NBT: Invisible）：
 * 隐藏时只清掉展示框模型，框里的物品照常渲染，碰撞箱、红石输出、交互、破坏掉落都不变。
 * 这里只负责把 Invisible 开关接上 Shift + 右键，其余全部交给原版。
 */
@Mixin(ItemFrame.class)
public abstract class ItemFrameMixin {
    /** 原版固定展示框（Fixed:1b）拒绝一切交互，这里也保持这个行为。 */
    @Shadow
    private boolean fixed;

    @Inject(method = "interact", at = @At("HEAD"), cancellable = true)
    private void hiddenframes$toggleInvisibility(Player player, InteractionHand hand, Vec3 hitPos, CallbackInfoReturnable<InteractionResult> cir) {
        if (this.fixed) {
            return;
        }

        ItemFrame self = (ItemFrame) (Object) this;

        // 只处理：玩家按住 Shift 且展示框里已经有物品
        if (!player.isShiftKeyDown() || self.getItem().isEmpty()) {
            return;
        }

        // 只在服务端改状态；Invisible 是实体同步数据，改完会自动同步给客户端并写进存档
        if (!self.level().isClientSide()) {
            self.setInvisible(!self.isInvisible());
        }

        // 吃掉这次交互：既不旋转物品，也不吞掉手里的物品
        cir.setReturnValue(InteractionResult.SUCCESS);
    }

    /**
     * 隐藏中的展示框被取走物品后（包括左键打掉物品），自动恢复显示，
     * 避免留下一个空的、点不到也切不回来的隐形展示框。
     */
    @Inject(method = "setItem(Lnet/minecraft/world/item/ItemStack;Z)V", at = @At("TAIL"))
    private void hiddenframes$showWhenItemRemoved(ItemStack stack, boolean updateNeighbours, CallbackInfo ci) {
        ItemFrame self = (ItemFrame) (Object) this;
        if (self.getItem().isEmpty() && self.isInvisible() && !self.level().isClientSide()) {
            self.setInvisible(false);
        }
    }
}
