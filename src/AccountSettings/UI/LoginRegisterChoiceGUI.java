package AccountSettings.UI;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

// 登录注册选择主界面
public class LoginRegisterChoiceGUI extends JFrame {
    // 按钮样式常量
    private static final Color LOGIN_BG = new Color(52, 152, 219);       // 登录按钮-亮蓝色
    private static final Color LOGIN_HOVER = new Color(41, 128, 185); // 登录按钮-深蓝光晕
    private static final Color REGISTER_BG = new Color(46, 204, 113); // 注册按钮-亮绿色
    private static final Color REGISTER_HOVER = new Color(39, 174, 96); // 注册按钮-深绿光晕
    private static final Color BTN_TEXT = Color.WHITE;                  // 按钮文字-白色
    private static final int BTN_WIDTH = 180;                           // 按钮宽度
    private static final int BTN_HEIGHT = 60;                           // 按钮高度

    public LoginRegisterChoiceGUI() {
        // 窗口基础配置
        setTitle("游戏账号管理系统");
        setSize(707, 1000);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // 窗口居中
        setResizable(false); // 禁止调整窗口大小

        // 创建自定义背景面板（用于图片缩放）
        BackgroundPanel backgroundPanel = new BackgroundPanel("src/source/background.jpg");
        backgroundPanel.setLayout(new BorderLayout()); // 使用边界布局

        // 主面板布局
        JPanel mainPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 50, 100));
        mainPanel.setOpaque(false); // 设置面板透明，避免遮挡背景
        mainPanel.setBorder(BorderFactory.createEmptyBorder(475, 100, 475, 100));

        // 登录按钮 - 优化样式
        JButton loginBtn = createStyledButton("账号登录", LOGIN_BG, LOGIN_HOVER);
        loginBtn.addActionListener(e -> {
            new LoginGUI(this); // 打开登录界面
            this.setVisible(false); // 隐藏当前选择界面
        });

        // 注册按钮 - 优化样式
        JButton registerBtn = createStyledButton("账号注册", REGISTER_BG, REGISTER_HOVER);
        registerBtn.addActionListener(e -> {
            new RegisterGUI(this); // 打开注册界面
            this.setVisible(false); // 隐藏当前选择界面
        });

        // 添加按钮到面板
        mainPanel.add(loginBtn);
        mainPanel.add(registerBtn);

        // 将主面板添加到背景面板中央
        backgroundPanel.add(mainPanel, BorderLayout.CENTER);

        // 设置背景面板为内容面板
        setContentPane(backgroundPanel);

        // 显示窗口
        setVisible(true);
    }

    /**
     * 创建样式统一的按钮
     * @param text 按钮文字
     * @param bgColor 按钮背景色
     * @param hoverColor 鼠标悬停颜色
     * @return 样式化按钮
     */
    private JButton createStyledButton(String text, Color bgColor, Color hoverColor) {
        JButton button = new JButton(text);

        // 基础样式
        button.setFont(new Font("微软雅黑", Font.BOLD, 18));
        button.setPreferredSize(new Dimension(BTN_WIDTH, BTN_HEIGHT));
        button.setBackground(bgColor);
        button.setForeground(BTN_TEXT);

        // 边框美化
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(255, 255, 255, 80), 1),
                BorderFactory.createEmptyBorder(10, 20, 10, 20)
        ));
        button.setFocusPainted(false); // 取消焦点边框
        button.setCursor(new Cursor(Cursor.HAND_CURSOR)); // 手型光标

        // 鼠标悬停效果
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(hoverColor);
                button.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(255, 255, 255, 150), 1),
                        BorderFactory.createEmptyBorder(10, 20, 10, 20)
                ));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(bgColor);
                button.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(255, 255, 255, 80), 1),
                        BorderFactory.createEmptyBorder(10, 20, 10, 20)
                ));
            }
        });

        return button;
    }

    // 自定义背景面板，用于图片缩放适配
    class BackgroundPanel extends JPanel {
        private Image backgroundImage;

        public BackgroundPanel(String imagePath) {
            // 加载背景图片
            ImageIcon icon = new ImageIcon(imagePath);
            backgroundImage = icon.getImage();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (backgroundImage != null) {
                // 绘制缩放后的图片，使其充满整个面板
                g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
            }
        }
    }
}