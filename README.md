# 隐藏展示框（Hidden Frames）

Minecraft **26.3** / Fabric Loader **0.20.1** / Java 25 / 需要 **Fabric API**

## 图标

`src\main\resources\assets\hiddenframes\icon.png`（128×128 像素风：幽灵框 + 悬浮钻石）

## 功能

准星瞄准**有物品**的展示框，按住 **Shift（左 Shift）+ 右键**：

- 第一次：隐藏展示框（框体不可见，里面的物品照常显示，看起来悬浮在空中）
- 再对同一个展示框 Shift + 右键：重新显示展示框
- 隐藏中的展示框被取走物品（左键打掉物品）后会自动恢复显示，不会留下空隐形框
- 空展示框、Fixed 展示框不受影响；隐藏状态保存在实体 NBT（`Invisible`）里，重进存档仍在，并同步给所有玩家
- 碰撞箱、红石输出、旋转、破坏掉落、交互判定全部保持原版

## F3 实体光标（F3+B 的调试线）

26.3 原版 F3+B 会跳过所有 `Invisible` 实体，所以默认情况下隐藏的展示框在 F3+B 里也看不到调试线。

- 配置项 `hideEntityCursor`（`config/hiddenframes.json`），**默认 `true`** = 隐藏展示框的 F3 实体光标
- 改成 `false` 后，隐藏的展示框仍会显示 F3+B 的碰撞箱/调试线
- 快捷切换：默认 **右 Alt 单键**，直接按就切换。
  在游戏「选项 → 控制 → 按键绑定 → 隐藏展示框」里可以改绑任意键，改完直接按新键即可。

## 原理

26.3 原版 `ItemFrame` 本身就有 `Invisible` 状态：

- `ItemFrameRenderer.extractRenderState` 在该状态下清空 `frameModel`，但照常渲染 `item`
- 实体同步数据 + `ItemFrame` 的读写存档已经处理好了 `Invisible`

mod 的 mixin：

- `ItemFrameMixin`：拦截 `ItemFrame.interact` 的 Shift + 右键 + 有物品 → 切换 `setInvisible`；并在 `setItem` 后检查物品被取空时自动恢复显示
- `EntityHitboxDebugRendererMixin`：配置允许时让隐藏的展示框继续参与 F3+B 调试线渲染
- `HiddenFramesClient`：注册按键绑定（Fabric API）、读取/保存 `config/hiddenframes.json`

## 构建

需要 JDK 25 和 Gradle 9.9.4（首次运行 `gradlew` 会自动下载 Gradle；国内网络下载慢的话，可以把
`gradle/wrapper/gradle-wrapper.properties` 里的 `distributionUrl` 换成镜像地址）。

```bat
gradlew.bat build
```

产物：`build\libs\【隐藏展示框】 hiddenframes-1.1.2+26.3.jar`（命名规则：`【中文名】 <modid>-<mod版本>+<适配MC版本>.jar`）

装到游戏：把 jar 复制到对应版本目录的 `mods\` 文件夹里
（多个同 id 的 mod 不能同时放，换版本时把旧的拿掉）。

开发时可以直接启动测试客户端：

```bat
gradlew.bat runClient
```

## 限制

多人联机时服务端也要装这个 mod（或把 jar 放进服务器 mods）；
只装客户端连原版服务端不会生效（服务端仍按原版逻辑旋转物品）。
F3 实体光标开关是纯客户端配置，服务端不需要。

## 源码入口

- `src\main\java\com\example\hiddenframes\mixin\ItemFrameMixin.java` — 隐藏/显示切换 + 取空自动恢复
- `src\main\java\com\example\hiddenframes\mixin\client\EntityHitboxDebugRendererMixin.java` — F3+B 调试线
- `src\main\java\com\example\hiddenframes\client\HiddenFramesClient.java` — 按键绑定
- `src\main\java\com\example\hiddenframes\HiddenFramesConfig.java` — 配置文件
- `src\main\resources\fabric.mod.json`、`hiddenframes.mixins.json`、`hiddenframes.client.mixins.json`
