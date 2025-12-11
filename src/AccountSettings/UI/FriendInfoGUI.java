package AccountSettings.UI;

import GameInformation.GameUserAsset;
import GameInformation.UserInfo;
import GamePackage.SetCurrencyA;
import GamePackage.TestGame;

import javax.swing.*;
import java.awt.*;
import java.text.SimpleDateFormat;

/**
 * 登录成功后展示用户信息的界面
 * 包含账号名、注册时间、账号状态、最后登录时间等核心信息
 */
public class FriendInfoGUI extends JFrame {
    // 父窗口（登录注册选择界面），用于返回操作
    private FriendListGUI parentFrame;
    // 时间格式化工具，统一时间显示格式
    private final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
    // 颜色常量定义
    private static final Color PANEL_BACKGROUND = new Color(245, 245, 245);
    private static final Color TITLE_COLOR = new Color(50, 100, 180);
    private static final Color LABEL_COLOR = new Color(60, 60, 60);
    private static final Color VALUE_COLOR = new Color(30, 30, 30);
    private static final Color BUTTON_BACKGROUND = new Color(70, 130, 180);
    private static final Color BUTTON_FOREGROUND = Color.WHITE;
    private static final Color SEPARATOR_COLOR = new Color(200, 200, 200);

    // 构造方法：接收查询成功的用户对象 + 父窗口引用
    public FriendInfoGUI(UserInfo loginUser, GameUserAsset gameUserAsset, FriendListGUI parent) {
        this.parentFrame = parent;
        // 初始化界面
        initUserInfoUI(loginUser, gameUserAsset);
    }

    // 初始化用户信息界面
    public void initUserInfoUI(UserInfo user, GameUserAsset gameUserAsset) {
        // 窗口基础配置
        setTitle("游戏账号 - 好友信息");
        setSize(650, 600); // 适当增加高度容纳分隔线
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // 窗口居中
        setResizable(false); // 禁止调整窗口大小

        // 1. 创建主面板，使用网格袋布局（精准控制组件位置）
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(PANEL_BACKGROUND);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 20, 8, 20); // 优化组件间距
        gbc.anchor = GridBagConstraints.WEST; // 组件左对齐

        // 2. 组装用户信息展示内容
        // 标题（居中）
        JLabel titleLabel = new JLabel("账号信息详情", JLabel.CENTER);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 22));
        titleLabel.setForeground(TITLE_COLOR);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2; // 跨两列
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(15, 10, 20, 10); // 标题上下间距加大
        mainPanel.add(titleLabel, gbc);
        gbc.insets = new Insets(8, 20, 8, 20); // 恢复默认间距

        // 添加分隔线
        JSeparator titleSeparator = new JSeparator(SwingConstants.HORIZONTAL);
        titleSeparator.setForeground(SEPARATOR_COLOR);
        gbc.gridy = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 15, 15, 15);
        mainPanel.add(titleSeparator, gbc);
        gbc.fill = GridBagConstraints.NONE; // 恢复默认不填充
        gbc.insets = new Insets(8, 20, 8, 20); // 恢复默认间距

        // 重置网格属性（后续组件左对齐）
        gbc.anchor = GridBagConstraints.WEST;
        gbc.gridwidth = 1;

        // 账号信息区域
        // 账号名
        addInfoItem(mainPanel, gbc, 2, "账号名：", user.getAccountName());
        // 账号状态（1=正常，其他=异常）
        String statusText = user.getAccountStatus() == 1 ? "正常（可登录）" : "异常（请联系客服）";
        addInfoItem(mainPanel, gbc, 3, "账号状态：", statusText);

        // 添加分隔线区分不同类别信息
        addSeparator(mainPanel, gbc, 4);

        // 时间信息区域
        // 注册时间
        String registerTime = sdf.format(user.getRegisterTime());
        addInfoItem(mainPanel, gbc, 5, "注册时间：", registerTime);
        // 最后登录时间（注册后未登录则显示"首次登录"）
        String lastLoginTime = user.getLastLoginTime() == null ? "首次登录" : sdf.format(user.getLastLoginTime());
        addInfoItem(mainPanel, gbc, 6, "最后登录：", lastLoginTime);

        // 添加分隔线区分不同类别信息
        addSeparator(mainPanel, gbc, 7);

        // 资产信息区域
        long currencyA = gameUserAsset.getCurrencyANum(); // 空值默认0
        addInfoItem(mainPanel, gbc, 8, "货币A：", String.valueOf(currencyA));

        // 货币B数量展示
        long currencyB = gameUserAsset.getProcessBNum(); // 空值默认0
        addInfoItem(mainPanel, gbc, 9, "货币B：", String.valueOf(currencyB));

        // 添加分隔线区分信息与按钮
        addSeparator(mainPanel, gbc, 10);

        // 按钮区域
        gbc.gridx = 0;
        gbc.gridy = 11;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(15, 10, 15, 10); // 按钮上下间距加大

        JButton backBtn = new JButton("返回好友列表");
        backBtn.setFont(new Font("微软雅黑", Font.PLAIN, 15));
        backBtn.setBackground(BUTTON_BACKGROUND);
        backBtn.setForeground(BUTTON_FOREGROUND);
        backBtn.setPreferredSize(new Dimension(160, 35)); // 按钮固定大小
        backBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)); // 鼠标悬停变手型
        // 按钮点击事件：返回选择界面，关闭当前信息界面
        backBtn.addActionListener(e -> {
            parentFrame.setVisible(true); // 显示父窗口
            this.dispose(); // 销毁当前窗口
        });
        mainPanel.add(backBtn, gbc);

        // 4. 将主面板添加到窗口，添加边框
        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10)); // 外边框
        contentPanel.add(mainPanel);
        add(contentPanel);

        // 显示窗口
        setVisible(true);
    }

    // 辅助方法：添加分隔线
    private void addSeparator(JPanel panel, GridBagConstraints gbc, int row) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 15, 5, 15);

        JSeparator separator = new JSeparator(SwingConstants.HORIZONTAL);
        separator.setForeground(SEPARATOR_COLOR);
        panel.add(separator, gbc);

        // 重置约束
        gbc.fill = GridBagConstraints.NONE;
        gbc.gridwidth = 1;
        gbc.insets = new Insets(8, 20, 8, 20);
    }

    // 辅助方法：添加一行信息（标签+值）
    private void addInfoItem(JPanel panel, GridBagConstraints gbc, int row, String labelText, String valueText) {
        // 信息标签（加粗）
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("微软雅黑", Font.BOLD, 15));
        label.setForeground(LABEL_COLOR);
        gbc.gridx = 0;
        gbc.gridy = row;
        panel.add(label, gbc);

        // 信息值
        JLabel value = new JLabel(valueText);
        value.setFont(new Font("微软雅黑", Font.PLAIN, 15));
        value.setForeground(VALUE_COLOR);
        gbc.gridx = 1;
        gbc.gridy = row;
        panel.add(value, gbc);
    }
}