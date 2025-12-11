package AccountSettings.UI;

import AccountSettings.DatabaseTools.DBUtil;
import AccountSettings.DatabaseTools.UserDatabase;
import GameInformation.FriendList;
import GameInformation.GameUserAsset;
import GameInformation.UserInfo;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 好友列表GUI（仅显示好友标识，预留查看详情逻辑）
 */
public class FriendListGUI extends JFrame {
    private static final String DB_URL = "jdbc:mysql://localhost:3306/zhanghao?useSSL=false&serverTimezone=UTC";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "wyqzs349699";

    // 界面颜色配置
    private static final Color COLOR_BACKGROUND = new Color(245, 245, 245);
    private static final Color COLOR_HEADER = new Color(70, 130, 180);
    private static final Color COLOR_ITEM_NORMAL = new Color(255, 255, 255);
    private static final Color COLOR_ITEM_HOVER = new Color(230, 240, 255);
    private static final Color COLOR_BUTTON = new Color(70, 130, 180);
    private static final Color COLOR_BUTTON_TEXT = Color.WHITE;
    private static final Color COLOR_TEXT_MAIN = new Color(50, 50, 50);
    private static final Color COLOR_BORDER = new Color(200, 200, 200);

    // 字体配置
    private static final Font FONT_TITLE = new Font("微软雅黑", Font.BOLD, 16);
    private static final Font FONT_BUTTON = new Font("微软雅黑", Font.PLAIN, 14);
    private static final Font FONT_ITEM = new Font("微软雅黑", Font.PLAIN, 14);
    private static final Font FONT_ITEM_DETAIL = new Font("微软雅黑", Font.PLAIN, 12);

    private JPanel contentPane;
    private JPanel friendListPanel;  // 好友列表容器
    private JFrame parentFrame;      // 父窗口引用
    private String account;
    private JPanel headerPanel;      // 头部面板（标题+返回按钮）

    // 右键菜单
    private JPopupMenu popupMenu;
    private FriendList selectedFriendRelation;  // 当前选中的好友关系
    private String friendAccount;

    /**
     * 构造方法
     * @param parentFrame 父窗口（返回时销毁）
     */
    public FriendListGUI(JFrame parentFrame, String account) {
        this.parentFrame = parentFrame;
        this.account = account;

        // 窗口基础设置
        setTitle("好友列表");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setBounds(100, 100, 600, 500);
        setLocationRelativeTo(null); // 居中显示

        // 主面板
        contentPane = new JPanel();
        contentPane.setBorder(new EmptyBorder(10, 10, 10, 10));
        contentPane.setLayout(new BorderLayout(10, 10));
        contentPane.setBackground(COLOR_BACKGROUND);
        setContentPane(contentPane);

        // 头部面板（标题+返回按钮）
        initHeaderPanel();
        contentPane.add(headerPanel, BorderLayout.NORTH);

        // 好友列表区域标题和按钮区
        JPanel listTitlePanel = new JPanel();
        listTitlePanel.setLayout(new BorderLayout());
        listTitlePanel.setBackground(COLOR_BACKGROUND);
        listTitlePanel.setPreferredSize(new Dimension(0, 30));

        JLabel listTitleLabel = new JLabel("我的好友");
        listTitleLabel.setFont(FONT_TITLE);
        listTitleLabel.setForeground(COLOR_TEXT_MAIN);
        listTitlePanel.add(listTitleLabel, BorderLayout.WEST);

        // 右侧按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBackground(COLOR_BACKGROUND);

        // 添加好友按钮
        JButton addFriendButton = new JButton("添加好友");
        addFriendButton.setFont(FONT_BUTTON);
        addFriendButton.setBackground(COLOR_BUTTON);
        addFriendButton.setForeground(COLOR_BUTTON_TEXT);
        addFriendButton.setFocusPainted(false);
        addFriendButton.setBorderPainted(false);
        addFriendButton.setPreferredSize(new Dimension(100, 30));
        addFriendButton.addActionListener(e -> {
            String friendAccount = JOptionPane.showInputDialog(this, "请输入好友账号:", "添加好友", JOptionPane.PLAIN_MESSAGE);
            if (friendAccount != null && !friendAccount.trim().isEmpty()) {
                if (addFriend(account, friendAccount)) {
                    JOptionPane.showMessageDialog(this, "添加好友请求已发送！");
                    // 刷新好友列表
                    friendListPanel.removeAll();
                    loadFriendRelationData();
                    friendListPanel.revalidate();
                    friendListPanel.repaint();
                }
            }
        });

        // 返回按钮（在列表区域新增的返回按钮）
        JButton backButton = new JButton("返回");
        backButton.setFont(FONT_BUTTON);
        backButton.setBackground(COLOR_BUTTON);
        backButton.setForeground(COLOR_BUTTON_TEXT);
        backButton.setFocusPainted(false);
        backButton.setBorderPainted(false);
        backButton.setPreferredSize(new Dimension(80, 30));
        backButton.addActionListener(e -> {
            if (parentFrame != null) {
                parentFrame.setVisible(true);
            }
            dispose();
        });

        buttonPanel.add(addFriendButton);
        buttonPanel.add(Box.createHorizontalStrut(10)); // 按钮间距
        buttonPanel.add(backButton);
        listTitlePanel.add(buttonPanel, BorderLayout.EAST);

        contentPane.add(listTitlePanel, BorderLayout.NORTH);

        // 好友列表面板（垂直布局）
        friendListPanel = new JPanel();
        friendListPanel.setLayout(new BoxLayout(friendListPanel, BoxLayout.Y_AXIS));
        friendListPanel.setBackground(COLOR_BACKGROUND);
        JScrollPane scrollPane = new JScrollPane(friendListPanel);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setBorder(BorderFactory.createLineBorder(COLOR_BORDER));
        contentPane.add(scrollPane, BorderLayout.CENTER);

        // 初始化右键菜单
        initPopupMenu();

        // 加载当前用户的好友关系数据
        loadFriendRelationData();
    }

    /**
     * 初始化头部面板
     */
    private void initHeaderPanel() {
        headerPanel = new JPanel();
        headerPanel.setLayout(new BorderLayout());
        headerPanel.setBackground(COLOR_HEADER);
        headerPanel.setPreferredSize(new Dimension(0, 50));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        // 返回按钮（头部原有返回按钮）
        JButton btnBack = new JButton("返回");
        btnBack.setFont(FONT_BUTTON);
        btnBack.setBackground(COLOR_BUTTON);
        btnBack.setForeground(COLOR_BUTTON_TEXT);
        btnBack.setFocusPainted(false);
        btnBack.setBorderPainted(false);
        btnBack.setPreferredSize(new Dimension(80, 35));
        btnBack.addActionListener(e -> {
            if (parentFrame != null) {
                parentFrame.setVisible(true);
            }
            dispose();
        });

        // 标题
        JLabel titleLabel = new JLabel("好友管理");
        titleLabel.setFont(FONT_TITLE);
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);

        headerPanel.add(btnBack, BorderLayout.WEST);
        headerPanel.add(titleLabel, BorderLayout.CENTER);
    }

    /**
     * 添加好友的数据库操作
     */
    private boolean addFriend(String currentUser, String friendUser) {
        // 检查好友账号是否存在
        if (!isUserExists(friendUser)) {
            JOptionPane.showMessageDialog(this, "好友账号不存在！", "错误", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        // 检查是否已经是好友
        if (isAlreadyFriend(currentUser, friendUser)) {
            JOptionPane.showMessageDialog(this, "该用户已是您的好友！", "提示", JOptionPane.INFORMATION_MESSAGE);
            return false;
        }

        // 插入好友关系（双向）
        String sql = "INSERT INTO frienf_list (user_name, friend_user_name) VALUES (?, ?)";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            // 当前用户添加好友
            stmt.setString(1, currentUser);
            stmt.setString(2, friendUser);
            stmt.executeUpdate();

            // 好友添加当前用户（双向好友）
            stmt.setString(1, friendUser);
            stmt.setString(2, currentUser);
            stmt.executeUpdate();

            return true;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "添加好友失败：" + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
            return false;
        }
    }

    /**
     * 检查用户是否存在
     */
    private boolean isUserExists(String username) {
        String sql = "SELECT COUNT(*) FROM game_account WHERE account_name = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * 检查是否已经是好友
     */
    private boolean isAlreadyFriend(String user1, String user2) {
        String sql = "SELECT COUNT(*) FROM frienf_list WHERE user_name = ? AND friend_user_name = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, user1);
            stmt.setString(2, user2);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * 初始化右键菜单（预留查看逻辑 + 删除好友关系）
     */



    private void initPopupMenu() {
        popupMenu = new JPopupMenu();
        popupMenu.setFont(FONT_ITEM);

//        String sql = "SELECT friend_user_name ,user_name " +
//                "FROM frienf_list " +
//                "WHERE user_name = ?";
//
//        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
//             PreparedStatement stmt = conn.prepareStatement(sql)) {
//
//            stmt.setString(1, account); // 查询当前用户的好友
//            ResultSet rs = stmt.executeQuery();
//
//            while (rs.next()) {
//                friendAccount = rs.getString("friend_user_name");
//            }
//        } catch (SQLException e) {
//            e.printStackTrace();
//        }

        // 查看好友信息菜单项（预留逻辑）
        JMenuItem viewItem = new JMenuItem("查看好友信息");
        viewItem.setFont(FONT_ITEM);
        // 修改initPopupMenu()方法中查看好友信息的逻辑

     viewItem.addActionListener(e -> {
            if (selectedFriendRelation != null) {
                // 直接使用选中的好友关系中的好友账号
                String friendAccount = selectedFriendRelation.getFriendUserName();
                GameUserAsset gameUserAsset = UserDatabase.setAsset(friendAccount);
                UserInfo user = UserDatabase.queryUser(friendAccount);
                new FriendInfoGUI(user, gameUserAsset, this);
                this.setVisible(false);
            }
        });

        // 删除好友菜单项（删除好友关系）
        JMenuItem deleteItem = new JMenuItem("删除好友");
        deleteItem.setFont(FONT_ITEM);
        deleteItem.addActionListener(e -> {
            if (selectedFriendRelation != null) {
                int confirm = JOptionPane.showConfirmDialog(this,
                        "确定要删除好友【" + selectedFriendRelation.getFriendUserName() + "】吗？",
                        "删除确认",
                        JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    deleteFriendRelation(selectedFriendRelation.getUsername(), selectedFriendRelation.getFriendUserName());
                    // 重新加载列表
                    friendListPanel.removeAll();
                    loadFriendRelationData();
                    friendListPanel.revalidate();
                    friendListPanel.repaint();
                }
            }
        });

        popupMenu.add(viewItem);
        popupMenu.add(new JSeparator()); // 分隔线
        popupMenu.add(deleteItem);
    }

    /**
     * 加载当前用户的好友关系数据
     */
    private void loadFriendRelationData() {
        List<FriendList> friendRelationList = new ArrayList<>();
        // 查询当前用户的好友关系（关联users表获取好友用户名）
        String sql = "SELECT friend_user_name ,user_name " +
                "FROM frienf_list " +
                "WHERE user_name = ?";

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, account); // 查询当前用户的好友
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                FriendList relation = new FriendList(
                        rs.getString("user_name"),
                        rs.getString("friend_user_name")
                );
                friendRelationList.add(relation);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "加载好友列表失败：" + e.getMessage(),
                    "错误",
                    JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }

        // 渲染好友列表（仅显示好友标识，不展示详情）
        for (FriendList relation : friendRelationList) {
            JPanel friendItemPanel = createFriendItemPanel(relation);
            friendListPanel.add(friendItemPanel);
            friendListPanel.add(Box.createVerticalStrut(10)); // 增加项间距
        }

        // 添加空面板填充底部空间
        JPanel emptyPanel = new JPanel();
        emptyPanel.setBackground(COLOR_BACKGROUND);
        friendListPanel.add(emptyPanel);
    }

    /**
     * 创建单个好友项面板（仅显示好友用户名+备注）
     */
    private JPanel createFriendItemPanel(FriendList relation) {
        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout(10, 0));
        panel.setBorder(BorderFactory.createLineBorder(COLOR_BORDER));
        panel.setBackground(COLOR_ITEM_NORMAL);
        panel.setPreferredSize(new Dimension(0, 60)); // 增加高度
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));

        // 鼠标悬停效果
        panel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                panel.setBackground(COLOR_ITEM_HOVER);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                panel.setBackground(COLOR_ITEM_NORMAL);
            }
        });

        // 好友信息区域
        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setOpaque(false);
        infoPanel.setBorder(new EmptyBorder(10, 15, 10, 10));

        // 好友用户名
        JLabel lblFriendName = new JLabel("好友：" + relation.getFriendUserName());
        lblFriendName.setFont(FONT_ITEM);
        lblFriendName.setForeground(COLOR_TEXT_MAIN);

        // 辅助信息（预留）
        JLabel lblFriendInfo = new JLabel("在线"); // 示例：可显示在线状态等
        lblFriendInfo.setFont(FONT_ITEM_DETAIL);
        lblFriendInfo.setForeground(new Color(100, 100, 100));

        infoPanel.add(lblFriendName);
        infoPanel.add(Box.createVerticalStrut(5)); // 文字间距
        infoPanel.add(lblFriendInfo);

        // 操作按钮
        JButton btnOperate = new JButton("操作");
        btnOperate.setFont(FONT_BUTTON);
        btnOperate.setBackground(COLOR_BUTTON);
        btnOperate.setForeground(COLOR_BUTTON_TEXT);
        btnOperate.setFocusPainted(false);
        btnOperate.setBorderPainted(false);
        btnOperate.setPreferredSize(new Dimension(90, 40));
        btnOperate.setMargin(new Insets(2, 5, 2, 5));

        // 鼠标事件：点击/悬停显示菜单
        btnOperate.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                selectedFriendRelation = relation;
                popupMenu.show(btnOperate, e.getX(), e.getY());
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                // 光标停留时显示菜单
                selectedFriendRelation = relation;
                popupMenu.show(btnOperate, e.getX(), e.getY());
            }
        });

        panel.add(infoPanel, BorderLayout.CENTER);
        panel.add(btnOperate, BorderLayout.EAST);

        return panel;
    }

    /**
     * 删除好友关系（双向删除）
     */
    private void deleteFriendRelation(String userName, String friendUserName) {
        String sql = "DELETE FROM frienf_list WHERE user_name = ? AND friend_user_name = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            // 删除当前用户的好友记录
            stmt.setString(1, userName);
            stmt.setString(2, friendUserName);
            stmt.executeUpdate();

            // 删除好友的当前用户记录（双向删除）
            stmt.setString(1, friendUserName);
            stmt.setString(2, userName);
            stmt.executeUpdate();

            JOptionPane.showMessageDialog(this,
                    "好友关系删除成功！",
                    "提示",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "删除好友关系失败：" + e.getMessage(),
                    "错误",
                    JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    /**
     * 测试入口（模拟父窗口）
     */
    public static void main(String[] args) {
        // 模拟父窗口
        JFrame parentFrame = new JFrame("父窗口");
        parentFrame.setBounds(100, 100, 400, 300);
        parentFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        parentFrame.setVisible(true);

        // 启动好友列表窗口
        SwingUtilities.invokeLater(() -> {
            try {
                FriendListGUI frame = new FriendListGUI(parentFrame, "test1");
                frame.setVisible(true);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }
}