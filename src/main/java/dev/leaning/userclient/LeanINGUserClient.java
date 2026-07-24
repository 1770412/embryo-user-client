package dev.leaning.userclient;

import dev.leaning.userclient.auth.AuthOverlayClient;
import dev.leaning.userclient.torus.TorusSeamConfig;
import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 棱凝 leaning 玩家客户端增强 —— 纯客户端模组（无服务端依赖）。
 *
 * 包含两件事：
 *  1) 登录 UI 覆盖层：进服后自动弹出密码框，记住密码 / 自动登录，避免手敲 /login。
 *  2) 环世界(Torus)接缝渲染基础版：计算靠近世界边界时需要的"复制原点坐标"副本偏移。
 *
 * 服务端菜单（钟右键 / 箱子菜单 / 商店）是单一事实来源，本模组不重复实现任何菜单/HUD。
 */
public class LeanINGUserClient implements ClientModInitializer {
    public static final String MOD_ID = "leaning-user-client";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitializeClient() {
        LOGGER.info("[棱凝] 玩家客户端增强已加载");
        AuthOverlayClient.init();
        TorusSeamConfig.load();
    }
}
