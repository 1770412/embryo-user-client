package dev.leaning.userclient.auth;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.CheckboxWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

/**
 * 登录 / 注册覆盖层。进服被冻结时自动弹出，免去手敲命令。
 * Esc 可关闭（之后服务端再次提示时会重新弹出，或打 /login 手动解封）。
 */
public class AuthOverlay extends Screen {

    private final boolean registerMode;
    private final boolean autoLoginDefault;

    private TextFieldWidget usernameField;
    private TextFieldWidget passwordField;
    private TextFieldWidget confirmField;
    private CheckboxWidget rememberBox;
    private CheckboxWidget autoLoginBox;
    private Text statusText = Text.empty();

    public AuthOverlay(boolean registerMode, boolean autoLoginDefault) {
        super(Text.literal(registerMode ? "棱凝 · 注册账号" : "棱凝 · 登录"));
        this.registerMode = registerMode;
        this.autoLoginDefault = autoLoginDefault;
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        int w = 200;
        int y = this.height / 2 - 60;

        String uname = MinecraftClient.getInstance().getSession().getUsername();
        usernameField = new TextFieldWidget(textRenderer, cx - w / 2, y, w, 20, Text.literal("用户名"));
        usernameField.setText(uname);
        usernameField.setEditable(false);
        addDrawableChild(usernameField);

        passwordField = new TextFieldWidget(textRenderer, cx - w / 2, y + 28, w, 20, Text.literal("密码"));
        passwordField.setRenderTextProvider((text, i) -> Text.literal("*".repeat(text.length())).asOrderedText());
        addDrawableChild(passwordField);

        confirmField = new TextFieldWidget(textRenderer, cx - w / 2, y + 56, w, 20, Text.literal("确认密码"));
        confirmField.setRenderTextProvider((text, i) -> Text.literal("*".repeat(text.length())).asOrderedText());
        confirmField.visible = registerMode;
        addDrawableChild(confirmField);

        rememberBox = CheckboxWidget.builder(Text.literal("记住密码（仅本机）"), textRenderer)
                .pos(cx - w / 2, y + 84).build();
        addDrawableChild(rememberBox);

        autoLoginBox = CheckboxWidget.builder(Text.literal("自动登录"), textRenderer)
                .pos(cx - w / 2 + 116, y + 84).checked(autoLoginDefault).build();
        addDrawableChild(autoLoginBox);

        ButtonWidget action = ButtonWidget.builder(Text.literal(registerMode ? "注册" : "登录"), b -> submit())
                .width(w).position(cx - w / 2, y + 110).build();
        addDrawableChild(action);
    }

    private void submit() {
        String pw = passwordField.getText();
        AuthConfig cfg = AuthConfig.load();
        cfg.username = usernameField.getText();
        cfg.rememberPassword = rememberBox.isChecked();
        cfg.autoLogin = autoLoginBox.isChecked();
        cfg.savedPassword = rememberBox.isChecked() ? pw : "";
        cfg.save();

        if (registerMode) {
            if (!pw.equals(confirmField.getText())) { setError("两次密码不一致"); return; }
            if (pw.length() < 4) { setError("密码至少 4 位"); return; }
            AuthOverlayClient.sendRegister(pw);
        } else {
            if (pw.isEmpty()) { setError("请输入密码"); return; }
            AuthOverlayClient.sendLogin(pw);
        }
    }

    public static void setError(String msg) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client != null && client.currentScreen instanceof AuthOverlay a) {
            a.statusText = Text.literal(msg);
        }
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fill(0, 0, this.width, this.height, 0x80000000); // 半透明压暗
        super.render(ctx, mouseX, mouseY, delta);
        int cx = this.width / 2;
        ctx.drawCenteredTextWithShadow(textRenderer, title, cx, this.height / 2 - 80, 0xFFD479);
        if (!statusText.getString().isEmpty()) {
            ctx.drawCenteredTextWithShadow(textRenderer, statusText, cx, this.height / 2 + 64, 0xFF6B6B);
        }
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_ENTER && passwordField.isFocused()) {
            submit();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }
}
