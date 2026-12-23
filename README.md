# 隐藏展示框（Hidden Frames）

Minecraft **26.3** / Fabric Loader **0.20.1** / Java 25 / 需要 **Fabric API**


## 功能

准星瞄准**有物品**的展示框，按住 **Shift（左 Shift）+ 右键**：

- 第一次：隐藏展示框（框体不可见，里面的物品照常显示，看起来悬浮在空中）
- 再对同一个展示框 Shift + 右键：重新显示展示框
- 隐藏中的展示框被取走物品（左键打掉物品）后会自动恢复显示，不会留下空隐形框
- 空展示框、Fixed 展示框不受影响；隐藏状态保存在实体 NBT（`Invisible`）里，重进存档仍在，并同步给所有玩家
- 碰撞箱、红石输出、旋转、破坏掉落、交互判定全部保持原版

## 食用指南
-对着有物品填充的展示框或荧光展示框蹲下（注意是左shift！！！）右键，你的展示框就被隐藏了喵~，重复一次又出现了喵~
-按下右alt可以切换是否显示已经隐藏的展示框的实体箭头（就是F3+B的那根蓝色箭头和白色框框喵~）
-可以在按键绑定里面改的喵
- 配置项 `hideEntityCursor`（`config/hiddenframes.json`），**默认 `true`** = 隐藏展示框的 F3 实体光标
- 改成 `false` 后，隐藏的展示框仍会显示 F3+B 的碰撞箱/调试线

## 原理
26.3 原版 `ItemFrame` 本身就有 `Invisible` 状态：
- `ItemFrameRenderer.extractRenderState` 在该状态下清空 `frameModel`，但照常渲染 `item`
- 实体同步数据 + `ItemFrame` 的读写存档已经处理好了 `Invisible`
mod 的 mixin：
- `ItemFrameMixin`：拦截 `ItemFrame.interact` 的 Shift + 右键 + 有物品 → 切换 `setInvisible`；并在 `setItem` 后检查物品被取空时自动恢复显示
- `EntityHitboxDebugRendererMixin`：配置允许时让隐藏的展示框继续参与 F3+B 调试线渲染
- `HiddenFramesClient`：注册按键绑定（Fabric API）、读取/保存 `config/hiddenframes.json`
- 

## 注意事项
-仅在Java25 26.3 fabric版本测试
-多人联机未测试

## 喵~~
-发现bug随时可以告诉我喵~
-想要其他版本的适配也可以告诉我喵~
-想要更多的mod可以告诉我喵~

## 源码入口

- `src\main\java\com\example\hiddenframes\mixin\ItemFrameMixin.java` — 隐藏/显示切换 + 取空自动恢复
- `src\main\java\com\example\hiddenframes\mixin\client\EntityHitboxDebugRendererMixin.java` — F3+B 调试线
- `src\main\java\com\example\hiddenframes\client\HiddenFramesClient.java` — 按键绑定
- `src\main\java\com\example\hiddenframes\HiddenFramesConfig.java` — 配置文件
- `src\main\resources\fabric.mod.json`、`hiddenframes.mixins.json`、`hiddenframes.client.mixins.json`
