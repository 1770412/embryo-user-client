package dev.leaning.userclient.torus;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dev.leaning.userclient.LeanINGUserClient;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;

/**
 * 环世界(Torus)接缝渲染配置。参数必须与服务端 pumpkin src/mechanics/world_wrap.rs 一致：
 *   WORLD_RADIUS = 5000  -> 主世界半径（边界在 |x| 或 |z| = 5000）
 *   PERIOD       = 10000 -> 环绕周期（= 2 * RADIUS），副本偏移量
 *   MARGIN       = 64    -> 距边界多近开始渲染对面副本（避免突变）
 */
public class TorusSeamConfig {
    public static final double RADIUS = 5000.0;
    public static final double PERIOD = 10000.0;
    public static final double MARGIN = 64.0;

    public boolean enabled = true;

    private static final Path PATH = FabricLoader.getInstance()
            .getConfigDir().resolve("leaning-torus.json");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static TorusSeamConfig instance = new TorusSeamConfig();

    public static TorusSeamConfig get() {
        return instance;
    }

    public static void load() {
        try {
            if (Files.exists(PATH)) {
                TorusSeamConfig c = GSON.fromJson(Files.readString(PATH), TorusSeamConfig.class);
                if (c != null) instance = c;
            }
        } catch (Exception e) {
            LeanINGUserClient.LOGGER.warn("[棱凝] 读取环世界配置失败，使用默认：{}", e.getMessage());
        }
    }
}
