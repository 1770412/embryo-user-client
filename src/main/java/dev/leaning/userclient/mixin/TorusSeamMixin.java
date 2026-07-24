package dev.leaning.userclient.mixin;

import dev.leaning.userclient.LeanINGUserClient;
import dev.leaning.userclient.torus.TorusSeamConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 环世界(Torus)接缝渲染 —— 基础版（第一版）。
 *
 * 设计（见项目 README "接缝渲染" 章节）：玩家在 |x| 或 |z| 接近 RADIUS 时，对面 ±PERIOD 处
 * 应当再渲染一份世界副本，使环绕时地形连续、无缝。本模组"复制原点坐标"完成该渲染，
 * 与 Voxy 内部无关（Voxy 只负责把体素画出来）。
 *
 * 本第一版做两件确定可靠的事：
 *   1) 每帧捕获相机世界坐标（HEAD 注入，经 gameRenderer.getCamera()，稳定可编译）。
 *   2) RETURN 处计算"当前需要哪些副本偏移"，并写入静态变量供调试 / 后续实现使用。
 *
 * 真正的"再提交一份偏移 ±PERIOD 的区块绘制"依赖 WorldRenderer 内部 chunk 渲染入口，
 * 版本敏感且需要真实客户端 + Voxy 加载后迭代确定注入点与渲染方式，故暂留 TODO。
 * 待你在本机跑起来确认 Voxy 行为后，我们再补上副本绘制（不会破坏现有逻辑）。
 */
@Mixin(WorldRenderer.class)
public class TorusSeamMixin {

    private static double camX = 0.0;
    private static double camZ = 0.0;
    private static boolean needPX = false; // 靠近 +X 边界：需渲染 x-PERIOD 副本
    private static boolean needNX = false;
    private static boolean needPZ = false;
    private static boolean needNZ = false;

    @Inject(method = "render", at = @At("HEAD"))
    private void captureCamera(CallbackInfo ci) {
        if (!TorusSeamConfig.get().enabled) return;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null || client.gameRenderer == null) return;
        Camera cam = client.gameRenderer.getCamera();
        if (cam == null) return;
        Vec3d pos = cam.getPos();
        camX = pos.x;
        camZ = pos.z;
    }

    @Inject(method = "render", at = @At("RETURN"))
    private void computeSeamOffsets(CallbackInfo ci) {
        if (!TorusSeamConfig.get().enabled) return;
        double r = TorusSeamConfig.RADIUS;
        double m = TorusSeamConfig.MARGIN;
        needPX = camX > r - m;
        needNX = camX < -r + m;
        needPZ = camZ > r - m;
        needNZ = camZ < -r + m;

        // TODO(接缝渲染): 当上述任一标志为 true 时，对靠近边界的已构建区块，
        // 以平移 ±PERIOD 的视图矩阵再提交一份绘制（不递归调用 render，避免无限递归）。
        // 需要确定 1.21.6 WorldRenderer 内 chunk 渲染入口的注入点后实现。
        // 当前仅计算并缓存偏移需求，便于调试与后续实现。
        if (needPX || needNX || needPZ || needNZ) {
            LeanINGUserClient.LOGGER.debug(
                    "[棱凝][seam] x={} z={} offsets=({},{},{},{})",
                    (int) camX, (int) camZ, needPX, needNX, needPZ, needNZ);
        }
    }

    /** 供后续渲染实现读取当前帧需要的副本偏移 */
    public static boolean[] neededOffsets() {
        return new boolean[]{needPX, needNX, needPZ, needNZ};
    }
}
