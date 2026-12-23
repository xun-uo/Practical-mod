package com.example.hiddenframes;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * 客户端配置，保存在 config/hiddenframes.json。
 *
 * hideEntityCursor:
 *   true  = 隐藏的展示框在 F3+B 调试显示里也不显示实体碰撞箱/调试线（默认，和原版 Invisible 行为一致）
 *   false = 隐藏的展示框仍显示 F3+B 的实体调试线
 */
public final class HiddenFramesConfig {
    private static final Logger LOGGER = LoggerFactory.getLogger("hiddenframes");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("hiddenframes.json");

    private static Data data = new Data();

    private static final class Data {
        boolean hideEntityCursor = true;
    }

    private HiddenFramesConfig() {
    }

    public static void load() {
        try {
            if (Files.isRegularFile(FILE)) {
                Data loaded = GSON.fromJson(Files.readString(FILE, StandardCharsets.UTF_8), Data.class);
                if (loaded != null) {
                    data = loaded;
                }
            } else {
                save();
            }
        } catch (Exception e) {
            LOGGER.warn("无法读取配置 {}，使用默认值", FILE, e);
            data = new Data();
        }
    }

    public static boolean hideEntityCursor() {
        return data.hideEntityCursor;
    }

    /**
     * 切换“隐藏 F3 实体光标”选项并写回配置文件。
     *
     * @return 切换后的值
     */
    public static boolean toggleHideEntityCursor() {
        data.hideEntityCursor = !data.hideEntityCursor;
        save();
        return data.hideEntityCursor;
    }

    private static void save() {
        try {
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, GSON.toJson(data), StandardCharsets.UTF_8);
        } catch (Exception e) {
            LOGGER.warn("无法保存配置 {}", FILE, e);
        }
    }
}
