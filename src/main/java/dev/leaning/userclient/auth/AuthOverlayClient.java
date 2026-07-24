package dev.leaning.userclient.auth;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.text.Text;

/**
 * 登录覆盖层逻辑：监听服务端鉴权相关系统消息，驱动覆盖层开关与自动登录。
 *
 * 服务端 pumpkin mechanics/auth.rs 发出的消息（精确字符串，勿随意改动匹配）：
 *  - "[棱凝] 请使用 /login <密码> 登录后开始游戏。"        -> 已注册，提示登录
 *  - "[棱凝] 首次进入，请使用 /register <密码> <密码> 注册账号。" -> 未注册，提示注册
 *  - "[棱凝] 注册成功，已自动登录。欢迎来到棱凝！"          -> 注册并自动登录成功
 *  - "[棱凝] 登录成功，欢迎回来！"                          -> 登录成功
 *  - "密码错误。"                                          -> 登录失败
 *  - "已登出，移动已冻结，使用 /login <密码> 重新登录。"     -> 已登出
 */
public final class AuthOverlayClient {

    private static boolean loggedIn = false;
    private static boolean awaitingAuth = false;

    public static void init() {
        // 服务端系统消息以 game message 形式下发（send_system_message）
        ClientReceiveMessageEvents.GAME.register((text, overlay) -> handle(text.getString()));
        // 部分版本/配置下也可能走 chat 通道，一并监听以免漏掉
        ClientReceiveMessageEvents.CHAT.register((text, messageType, sender, decoration, instant) -> handle(text.getString()));

        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
            loggedIn = false;
            awaitingAuth = true;
            client.execute(() -> {
                AuthConfig cfg = AuthConfig.load();
                // 自动登录由下方"请使用 /login"消息触发，这里仅在不自动登录时弹窗
                if (!cfg.autoLogin || cfg.savedPassword.isEmpty()) {
                    openOverlay(client, false);
                }
            });
        });
    }

    private static void handle(String s) {
        if (s.contains("登录成功") || s.contains("注册成功")) {
            loggedIn = true;
            awaitingAuth = false;
            closeOverlay();
        } else if (s.contains("密码错误")) {
            AuthOverlay.setError("密码错误，请重试");
        } else if (s.contains("已登出")) {
            loggedIn = false;
            awaitingAuth = true;
            MinecraftClient client = MinecraftClient.getInstance();
            if (client != null) openOverlay(client, false);
        } else if (s.contains("请使用 /login")) {
            awaitingAuth = true;
            if (!loggedIn) {
                AuthConfig cfg = AuthConfig.load();
                if (cfg.autoLogin && !cfg.savedPassword.isEmpty()) {
                    sendLogin(cfg.savedPassword); // 服务端已处理完 join，此时发送可靠
                } else {
                    openOverlay(MinecraftClient.getInstance(), false);
                }
            }
        } else if (s.contains("请使用 /register")) {
            awaitingAuth = true;
            if (!loggedIn) openOverlay(MinecraftClient.getInstance(), true);
        }
    }

    public static void openOverlay(MinecraftClient client, boolean registerMode) {
        if (client == null || client.player == null) return;
        if (client.currentScreen instanceof AuthOverlay) return;
        AuthConfig cfg = AuthConfig.load();
        client.setScreen(new AuthOverlay(registerMode, cfg.autoLogin && cfg.rememberPassword));
    }

    public static void closeOverlay() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client != null && client.currentScreen instanceof AuthOverlay) {
            client.setScreen(null);
        }
    }

    public static boolean isLoggedIn() {
        return loggedIn;
    }

    public static boolean isAwaitingAuth() {
        return awaitingAuth;
    }

    /** 通过命令通道发送 /login <pw>（命令走独立通道，不受冻结门禁拦截） */
    public static void sendLogin(String pw) {
        ClientPlayNetworkHandler nh = MinecraftClient.getInstance().getNetworkHandler();
        if (nh != null) nh.sendChatCommand("login " + pw);
    }

    /** 通过命令通道发送 /register <pw> <pw> */
    public static void sendRegister(String pw) {
        ClientPlayNetworkHandler nh = MinecraftClient.getInstance().getNetworkHandler();
        if (nh != null) nh.sendChatCommand("register " + pw + " " + pw);
    }
}
