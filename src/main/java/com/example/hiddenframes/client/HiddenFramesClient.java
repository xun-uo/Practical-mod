package com.example.hiddenframes.client;

import com.example.hiddenframes.HiddenFramesConfig;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/**
 * 客户端初始化：
 * - 读取配置 config/hiddenframes.json
 * - 注册按键绑定（可在游戏「按键绑定」里改键）
 * - 默认快捷键是右边 Alt 单键，直接按就切换 F3 实体光标是否隐藏
 */
public class HiddenFramesClient implements ClientModInitializer {
    private static final KeyMapping.Category CATEGORY =
            KeyMapping.Category.register(Identifier.fromNamespaceAndPath("hiddenframes", "main"));

    private static KeyMapping toggleCursorKey;

    @Override
    public void onInitializeClient() {
        HiddenFramesConfig.load();

        toggleCursorKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.hiddenframes.toggle_entity_cursor",
                InputConstants.KEY_RALT,
                CATEGORY
        ));

        ClientTickEvents.END_CLIENT_TICK.register(this::onEndTick);
    }

    private void onEndTick(Minecraft client) {
        while (toggleCursorKey.consumeClick()) {
            boolean hidden = HiddenFramesConfig.toggleHideEntityCursor();
            if (client.player != null) {
                client.player.sendOverlayMessage(Component.translatable(
                        hidden
                                ? "message.hiddenframes.cursor_hidden"
                                : "message.hiddenframes.cursor_shown"
                ));
            }
        }
    }
}
