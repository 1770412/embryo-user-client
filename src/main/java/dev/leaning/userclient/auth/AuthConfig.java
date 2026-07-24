package dev.leaning.userclient.auth;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dev.leaning.userclient.LeanINGUserClient;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;

/**
 * 登录覆盖层本地配置（仅存于玩家本机）。
 * 警告：savedPassword 以明文存于配置目录，仅本机使用，请勿在公共电脑勾选"记住密码"。
 */
public class AuthConfig {
    public String username = "";
    public boolean rememberPassword = false;
    public boolean autoLogin = false;
    public String savedPassword = "";

    private static final Path PATH = FabricLoader.getInstance()
            .getConfigDir().resolve("leaning-auth-client.json");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public static AuthConfig load() {
        try {
            if (Files.exists(PATH)) {
                AuthConfig c = GSON.fromJson(Files.readString(PATH), AuthConfig.class);
                if (c != null) return c;
            }
        } catch (Exception e) {
            LeanINGUserClient.LOGGER.warn("[棱凝] 读取登录配置失败，使用默认：{}", e.getMessage());
        }
        return new AuthConfig();
    }

    public void save() {
        try {
            Files.writeString(PATH, GSON.toJson(this));
        } catch (Exception e) {
            LeanINGUserClient.LOGGER.warn("[棱凝] 保存登录配置失败：{}", e.getMessage());
        }
    }
}
