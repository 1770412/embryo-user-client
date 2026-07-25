package leaning.launcher;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.URI;
import java.nio.file.*;
import java.util.Properties;
import java.util.stream.Stream;

/**
 * 棱凝 leaning 启动器
 * - 跨平台 (Windows / Linux)，打包为原生可执行文件，内置 JRE，零依赖。
 * - 引擎: Prism Launcher 便携版 (离线模式，免微软账号)。
 * - 流程: 首次确保实例存在 -> 启动 Prism 直接离线进服。
 */
public class Main {

    // 路径
    static File appDir;        // <镜像>/app  (只读，内嵌 prism/ + mrpack)
    static File userData;      // 用户可写目录
    static File prismExe;
    static File mrpack;
    static File dataDir;       // prism -d
    static File instanceDir;

    // UI
    static JTextField userField, serverField;
    static JTextArea logArea;
    static JButton playBtn, openBtn;
    static JProgressBar bar;

    static final String INSTANCE_ID = "leaning-user-client";
    static final String CONFIG_FILE = "launcher.properties";

    public static void main(String[] args) {
        computePaths();
        SwingUtilities.invokeLater(Main::buildUI);
    }

    static void computePaths() {
        try {
            URI loc = Main.class.getProtectionDomain().getCodeSource().getLocation().toURI();
            appDir = new File(loc).getParentFile(); // <image>/app
            if (!new File(appDir, "prism").exists() && new File("prism").exists()) {
                appDir = new File("."); // 开发期兜底
            }
        } catch (Exception e) {
            appDir = new File(".");
        }
        String os = System.getProperty("os.name").toLowerCase();
        userData = new File(System.getProperty("user.home"),
                os.contains("win") ? "AppData/Roaming/leaning-launcher" : ".leaning-launcher");
        userData.mkdirs();
        dataDir = new File(userData, "prism-data");
        instanceDir = new File(dataDir, "instances/" + INSTANCE_ID);
        File prismDir = new File(appDir, "prism");
        if (os.contains("win")) prismExe = new File(prismDir, "prismlauncher.exe");
        else prismExe = new File(prismDir, "prismlauncher");
        mrpack = new File(appDir, "leaning-user-client-v1.0.0.mrpack");
    }

    // ---------- UI ----------
    static void buildUI() {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {}
        JFrame f = new JFrame("棱凝 leaning · 启动器");
        f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        f.setSize(460, 360);
        f.setLocationRelativeTo(null);
        f.setResizable(false);

        // 暗色 premium 主题
        Color bg = new Color(0x0e, 0x12, 0x16);
        Color panel = new Color(0x16, 0x1c, 0x22);
        Color accent = new Color(0x2d, 0xe0, 0xc8);   // teal
        Color amber = new Color(0xff, 0xb7, 0x4a);
        Color fg = new Color(0xe6, 0xed, 0xf2);
        Color muted = new Color(0x8a, 0x97, 0xa3);

        JPanel root = new JPanel(new BorderLayout(0, 0));
        root.setBackground(bg);
        root.setBorder(new EmptyBorder(18, 18, 18, 18));

        // 标题
        JLabel title = new JLabel("棱凝 leaning");
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        title.setForeground(accent);
        JLabel sub = new JLabel("跨平台启动器 · 离线进服");
        sub.setFont(new Font("SansSerif", Font.PLAIN, 12));
        sub.setForeground(muted);
        JPanel head = new JPanel(new BorderLayout());
        head.setBackground(bg);
        head.add(title, BorderLayout.NORTH);
        head.add(sub, BorderLayout.SOUTH);
        root.add(head, BorderLayout.NORTH);

        // 表单
        JPanel form = new JPanel(new GridLayout(2, 2, 10, 10));
        form.setBackground(bg);
        form.setBorder(new EmptyBorder(16, 0, 8, 0));
        form.add(label("玩家名", muted, fg));
        userField = field("Player", fg, panel);
        form.add(userField);
        form.add(label("服务器地址", muted, fg));
        serverField = field("localhost:25565", fg, panel);
        form.add(serverField);
        root.add(form, BorderLayout.CENTER);

        // 按钮 + 进度
        playBtn = new JButton("启动游戏");
        styleBtn(playBtn, accent, Color.BLACK);
        openBtn = new JButton("仅打开 Prism");
        styleBtn(openBtn, panel, fg);
        JPanel btns = new JPanel(new GridLayout(1, 2, 10, 0));
        btns.setBackground(bg);
        btns.add(playBtn);
        btns.add(openBtn);

        bar = new JProgressBar();
        bar.setIndeterminate(false);
        bar.setStringPainted(false);
        bar.setBackground(panel);
        bar.setForeground(accent);

        // 日志
        logArea = new JTextArea(6, 40);
        logArea.setEditable(false);
        logArea.setBackground(panel);
        logArea.setForeground(fg);
        logArea.setFont(new Font("Monospaced", Font.PLAIN, 11));
        JScrollPane sp = new JScrollPane(logArea);
        sp.setBorder(new EmptyBorder(8, 0, 0, 0));

        JPanel bottom = new JPanel(new BorderLayout(0, 8));
        bottom.setBackground(bg);
        bottom.add(btns, BorderLayout.NORTH);
        bottom.add(bar, BorderLayout.CENTER);
        bottom.add(sp, BorderLayout.SOUTH);
        root.add(bottom, BorderLayout.SOUTH);

        f.setContentPane(root);
        f.setVisible(true);

        loadConfig();
        playBtn.addActionListener(e -> onPlay());
        openBtn.addActionListener(e -> onOpen());
        log("就绪。点击「启动游戏」开始（首次会下载游戏资源）。");
    }

    static JLabel label(String t, Color fg, Color bg) {
        JLabel l = new JLabel(t);
        l.setForeground(fg);
        l.setFont(new Font("SansSerif", Font.PLAIN, 12));
        return l;
    }

    static JTextField field(String ph, Color fg, Color bg) {
        JTextField tf = new JTextField(ph);
        tf.setForeground(fg);
        tf.setBackground(bg);
        tf.setCaretColor(fg);
        tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0x2a, 0x33, 0x3b)),
                new EmptyBorder(6, 8, 6, 8)));
        return tf;
    }

    static void styleBtn(JButton b, Color bg, Color fg) {
        b.setBackground(bg);
        b.setForeground(fg);
        b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(10, 14, 10, 14));
        b.setFont(new Font("SansSerif", Font.BOLD, 13));
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    // ---------- 逻辑 ----------
    static void onPlay() {
        String user = userField.getText().trim();
        String server = serverField.getText().trim();
        if (user.isEmpty()) { log("玩家名不能为空"); return; }
        if (server.isEmpty()) { log("服务器地址不能为空"); return; }
        saveConfig(user, server);
        playBtn.setEnabled(false);
        log("正在准备实例…");
        bar.setIndeterminate(true);
        new SwingWorker<Void, String>() {
            @Override protected Void doInBackground() {
                try {
                    ensureInstance();
                    publish("实例就绪，启动 Prism…");
                    launch(user, server);
                } catch (Exception ex) {
                    publish("错误: " + ex.getMessage());
                }
                return null;
            }
            @Override protected void process(java.util.List<String> chunks) {
                for (String s : chunks) log(s);
            }
            @Override protected void done() {
                bar.setIndeterminate(false);
                playBtn.setEnabled(true);
            }
        }.execute();
    }

    static void onOpen() {
        saveConfig(userField.getText().trim(), serverField.getText().trim());
        try {
            ensureInstance();
            new ProcessBuilder(prismExe.getAbsolutePath(), "-d", dataDir.getAbsolutePath())
                    .directory(userData).start();
            log("已打开 Prism 启动器窗口。");
        } catch (Exception ex) {
            log("打开失败: " + ex.getMessage());
        }
    }

    static void ensureInstance() throws IOException {
        if (!prismExe.exists()) {
            throw new IOException("未找到 Prism 引擎: " + prismExe);
        }
        if (instanceDir.exists()) return;
        log("首次设置: 解包实例…");
        instanceDir.mkdirs();
        if (!mrpack.exists()) throw new IOException("未找到安装包: " + mrpack);
        // 解压 mrpack 顶层内容到实例目录
        try (FileSystem fs = FileSystems.newFileSystem(mrpack.toPath(), (ClassLoader) null)) {
            Path root = fs.getPath("/");
            try (Stream<Path> walk = Files.walk(root)) {
                for (Path p : (Iterable<Path>) walk::iterator) {
                    if (Files.isDirectory(p)) continue;
                    String name = p.toString().replace('\\', '/');
                    if (name.startsWith("/")) name = name.substring(1);
                    if (name.isEmpty()) continue;
                    File out = new File(instanceDir, name);
                    out.getParentFile().mkdirs();
                    Files.copy(p, out.toPath(), StandardCopyOption.REPLACE_EXISTING);
                }
            }
        }
        // 写 instance.cfg
        File cfg = new File(instanceDir, "instance.cfg");
        String c = "[General]\n" +
                "name=" + INSTANCE_ID + "\n" +
                "InstanceType=OneSix\n" +
                "IntendedVersion=1.21.6\n" +
                "MinecraftVersion=1.21.6\n";
        Files.writeString(cfg.toPath(), c);
        log("实例已创建: " + instanceDir.getAbsolutePath());
    }

    static void launch(String user, String server) throws IOException {
        ProcessBuilder pb = new ProcessBuilder(
                prismExe.getAbsolutePath(),
                "-d", dataDir.getAbsolutePath(),
                "-l", INSTANCE_ID,
                "-o", user,
                "-s", server);
        pb.directory(userData);
        pb.redirectErrorStream(true);
        final Process p = pb.start();
        log("已启动！等待游戏窗口出现…（首次会下载 MC 与模组，请耐心）");
        // 异步读取输出，避免阻塞
        new Thread(() -> {
            try (BufferedReader r = new BufferedReader(new InputStreamReader(p.getInputStream()))) {
                String line;
                int n = 0;
                while ((line = r.readLine()) != null && n < 40) {
                    final String l = line;
                    SwingUtilities.invokeLater(() -> log(l));
                    n++;
                }
            } catch (IOException ignored) {}
        }).start();
    }

    // ---------- 配置持久化 ----------
    static void loadConfig() {
        File cf = new File(userData, CONFIG_FILE);
        if (!cf.exists()) return;
        try {
            Properties p = new Properties();
            try (InputStream in = new FileInputStream(cf)) { p.load(in); }
            if (p.getProperty("user") != null) userField.setText(p.getProperty("user"));
            if (p.getProperty("server") != null) serverField.setText(p.getProperty("server"));
        } catch (IOException ignored) {}
    }

    static void saveConfig(String user, String server) {
        File cf = new File(userData, CONFIG_FILE);
        try {
            Properties p = new Properties();
            p.setProperty("user", user);
            p.setProperty("server", server);
            try (OutputStream out = new FileOutputStream(cf)) { p.store(out, "leaning-launcher"); }
        } catch (IOException ignored) {}
    }

    static void log(String s) {
        if (logArea != null) {
            logArea.append(s + "\n");
            logArea.setCaretPosition(logArea.getDocument().getLength());
        }
    }
}
