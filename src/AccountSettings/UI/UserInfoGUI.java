package AccountSettings.UI;

import AccountSettings.DatabaseTools.UserDatabase;
import GameInformation.GameUserAsset;
import GameInformation.UserInfo;
import GamePackage.SetCurrencyA;
import GamePackage.TestGame;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.SimpleDateFormat;

/**
 * 登录成功后展示用户信息的界面
 * 包含账号名、注册时间、账号状态、最后登录时间等核心信息
 */
public class UserInfoGUI extends JFrame {
    // 父窗口（登录注册选择界面），用于返回操作
    private LoginRegisterChoiceGUI parentFrame;
    // 时间格式化工具，统一时间显示格式
    private final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
    // 颜色定义
    private static final Color COLOR_TITLE_BG = new Color(60, 130, 240);
    private static final Color COLOR_PANEL_BG = new Color(245, 245, 245);
    private static final Color COLOR_LABEL_BG = new Color(230, 240, 250);
    private static final Color COLOR_BUTTON_BACK = new Color(220, 220, 220);
    private static final Color COLOR_BUTTON_GAME = new Color(100, 200, 100);
    private static final Color COLOR_BUTTON_FRIEND = new Color(100, 180, 250);
    private static final Color COLOR_BUTTON_PASSWORD = new Color(255, 165, 0); // 橙色用于修改密码按钮

    // 保存用户信息和资产对象（用于刷新数据）
    private UserInfo loginUser;
    private GameUserAsset gameUserAsset;

    // 构造方法：接收登录成功的用户对象 + 父窗口引用
    public UserInfoGUI(UserInfo loginUser, GameUserAsset gameUserAsset, LoginRegisterChoiceGUI parent) {
        this.loginUser = loginUser;
        this.gameUserAsset = gameUserAsset;
        this.parentFrame = parent;
        // 初始化界面
        initUserInfoUI(loginUser, gameUserAsset);
    }

    // 初始化用户信息界面
    public void initUserInfoUI(UserInfo user, GameUserAsset gameUserAsset) {
        // 窗口基础配置
        setTitle("游戏账号 - 个人信息中心");
        setSize(650, 600); // 适当增加高度容纳更清晰的布局
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        // 主面板使用边界布局，便于分区管理
        JPanel mainContainer = new JPanel(new BorderLayout());
        mainContainer.setBackground(COLOR_PANEL_BG);

        // 1. 标题区域
        JPanel titlePanel = new JPanel();
        titlePanel.setBackground(COLOR_TITLE_BG);
        titlePanel.setPreferredSize(new Dimension(0, 60)); // 固定高度
        JLabel titleLabel = new JLabel("账号信息详情", JLabel.CENTER);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 22));
        titleLabel.setForeground(Color.WHITE);
        titlePanel.add(titleLabel);
        mainContainer.add(titlePanel, BorderLayout.NORTH);

        // 2. 信息展示区域（使用网格袋布局精准控制）
        JPanel infoPanel = new JPanel(new GridBagLayout());
        infoPanel.setBackground(COLOR_PANEL_BG);
        infoPanel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40)); // 外间距
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 10, 8, 10); // 组件间距
        gbc.anchor = GridBagConstraints.WEST;

        // 添加信息项，使用带背景的面板包裹每个信息行
        addInfoRow(infoPanel, gbc, 0, "账号名：", user.getAccountName());
        addInfoRow(infoPanel, gbc, 1, "账号状态：",
                user.getAccountStatus() == 1 ? "正常（可登录）" : "异常（请联系客服）");
        addInfoRow(infoPanel, gbc, 2, "注册时间：", sdf.format(user.getRegisterTime()));
        addInfoRow(infoPanel, gbc, 3, "最后登录：",
                user.getLastLoginTime() == null ? "首次登录" : sdf.format(user.getLastLoginTime()));

        // 添加分隔线
        addSeparator(infoPanel, gbc, 4);

        addInfoRow(infoPanel, gbc, 5, "最高分数：", String.valueOf(gameUserAsset.getCurrencyANum()));
        addInfoRow(infoPanel, gbc, 6, "金币：", String.valueOf(gameUserAsset.getProcessBNum()));
        addInfoRow(infoPanel, gbc, 7, "账号等级：", String.valueOf(gameUserAsset.getAccountLevel()));

        // 添加分隔线
        addSeparator(infoPanel, gbc, 8);

        mainContainer.add(new JScrollPane(infoPanel), BorderLayout.CENTER); // 支持滚动

        // 3. 按钮区域
        JPanel btnPanel = new JPanel();
        btnPanel.setBackground(COLOR_PANEL_BG);
        btnPanel.setBorder(BorderFactory.createEmptyBorder(15, 0, 15, 0));
        btnPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 20, 10)); // 按钮间距20px

        // 返回按钮
        JButton backBtn = createButton("返回登录选择界面", COLOR_BUTTON_BACK, 140, 35);
        backBtn.addActionListener(e -> {
            parentFrame.setVisible(true);
            this.dispose();
        });

        // 好友列表按钮
        JButton friendBtn = createButton("好友列表", COLOR_BUTTON_FRIEND, 100, 35);
        friendBtn.addActionListener(e -> {
            FriendListGUI frame = new FriendListGUI(this, user.getAccountName());
            frame.setVisible(true);
            this.dispose();
        });

        // 修改密码按钮
        JButton changePwdBtn = createButton("修改密码", COLOR_BUTTON_PASSWORD, 100, 35);
        changePwdBtn.addActionListener(e -> {
            // 打开修改密码界面，这里假设存在ChangePasswordGUI类
            ChangePasswordGUI frame = new ChangePasswordGUI(this, user.getAccountName());
            frame.setVisible(true);
            this.dispose();
        });

        // 开始游戏按钮
        JButton startBtn = createButton("开始游戏", COLOR_BUTTON_GAME, 100, 35);
        startBtn.addActionListener(e -> {
            TestGame game = new TestGame(this);
            int scr = game.startGame();
            int bNum;
            int level;
            if (scr <= gameUserAsset.getCurrencyANum()) {
                scr = gameUserAsset.getCurrencyANum();
            }
            SetCurrencyA.setA(gameUserAsset.getUserId(), scr);
            bNum = gameUserAsset.getProcessBNum() + 10;
            level = gameUserAsset.getAccountLevel() + 1;
            SetCurrencyA.setCurrencyA(gameUserAsset.getUserId(), scr, bNum, level);

            // 刷新数据：重新获取最新的用户资产信息
            refreshUserData();
        });

        btnPanel.add(backBtn);
        btnPanel.add(friendBtn);
        btnPanel.add(changePwdBtn); // 添加修改密码按钮到面板
        btnPanel.add(startBtn);
        mainContainer.add(btnPanel, BorderLayout.SOUTH);

        // 添加主容器到窗口
        add(mainContainer);
        setVisible(true);
    }

    // 刷新用户数据的方法
    private void refreshUserData() {
        // 1. 从数据源重新获取最新的用户资产信息（这里需要根据实际业务逻辑实现）
        // 示例：假设SetCurrencyA有获取最新资产的方法
        GameUserAsset newAsset = UserDatabase.setAsset(gameUserAsset.getUserId());
        if (newAsset != null) {
            this.gameUserAsset = newAsset;
        }

        // 2. 重新初始化界面以更新显示
        getContentPane().removeAll(); // 清除现有内容
        initUserInfoUI(loginUser, gameUserAsset); // 重新加载界面
        revalidate(); // 刷新布局
        repaint(); // 重绘界面
    }

    // 创建带样式的按钮
    private JButton createButton(String text, Color bgColor, int width, int height) {
        JButton button = new JButton(text);
        button.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        button.setBackground(bgColor);
        button.setForeground(Color.BLACK);
        button.setPreferredSize(new Dimension(width, height));
        button.setBorder(BorderFactory.createRaisedBevelBorder());
        // 鼠标悬停效果
        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent evt) {
                button.setBorder(BorderFactory.createLoweredBevelBorder());
            }
            public void mouseExited(MouseEvent evt) {
                button.setBorder(BorderFactory.createRaisedBevelBorder());
            }
        });
        return button;
    }

    // 添加带背景的信息行
    private void addInfoRow(JPanel panel, GridBagConstraints gbc, int row, String labelText, String valueText) {
        // 创建行容器，使用FlowLayout左对齐
        JPanel rowPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        rowPanel.setBackground(COLOR_LABEL_BG);
        rowPanel.setPreferredSize(new Dimension(500, 35)); // 固定行高
        rowPanel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        // 信息标签
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("微软雅黑", Font.BOLD, 14));
        label.setPreferredSize(new Dimension(120, 25)); // 固定标签宽度

        // 信息值
        JLabel value = new JLabel(valueText);
        value.setFont(new Font("微软雅黑", Font.PLAIN, 14));

        rowPanel.add(label);
        rowPanel.add(value);

        // 添加到主面板
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL; // 水平填充
        panel.add(rowPanel, gbc);
    }

    // 添加分隔线
    private void addSeparator(JPanel panel, GridBagConstraints gbc, int row) {
        JSeparator separator = new JSeparator(SwingConstants.HORIZONTAL);
        separator.setPreferredSize(new Dimension(500, 2));
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(15, 10, 15, 10); // 分隔线上下间距更大
        panel.add(separator, gbc);
        // 重置间距
        gbc.insets = new Insets(8, 10, 8, 10);
    }
}