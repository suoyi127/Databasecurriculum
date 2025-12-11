package AccountSettings.UI;

import AccountSettings.DatabaseTools.UserDatabase;
import GameInformation.UserInfo;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.security.MessageDigest;

/**
 * 修改密码界面
 * 保持与用户信息界面一致的设计风格和交互逻辑
 */
public class ChangePasswordGUI extends JFrame {
    // 父窗口引用
    private UserInfoGUI parentFrame;
    // 当前账号名
    private String accountName;

    // 颜色定义（与UserInfoGUI保持一致）
    private static final Color COLOR_TITLE_BG = new Color(60, 130, 240);
    private static final Color COLOR_PANEL_BG = new Color(245, 245, 245);
    private static final Color COLOR_LABEL_BG = new Color(230, 240, 250);
    private static final Color COLOR_BUTTON_BACK = new Color(220, 220, 220);
    private static final Color COLOR_BUTTON_CONFIRM = new Color(100, 200, 100);
    private static final Color COLOR_BUTTON_PASSWORD = new Color(255, 165, 0);

    // 输入框组件
    private JPasswordField oldPwdField;
    private JPasswordField newPwdField;
    private JPasswordField confirmPwdField;

    public ChangePasswordGUI(UserInfoGUI parent, String account) {
        this.parentFrame = parent;
        this.accountName = account;
        initUI();
    }

    private void initUI() {
        // 窗口基础配置
        setTitle("修改密码");
        setSize(600, 450);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        // 主面板使用边界布局
        JPanel mainContainer = new JPanel(new BorderLayout());
        mainContainer.setBackground(COLOR_PANEL_BG);

        // 1. 标题区域
        JPanel titlePanel = new JPanel();
        titlePanel.setBackground(COLOR_TITLE_BG);
        titlePanel.setPreferredSize(new Dimension(0, 80));
        JLabel titleLabel = new JLabel("账号密码修改", JLabel.CENTER);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        titlePanel.add(titleLabel);
        mainContainer.add(titlePanel, BorderLayout.NORTH);

        // 2. 输入区域（网格袋布局）
        JPanel inputPanel = new JPanel(new GridBagLayout());
        inputPanel.setBackground(COLOR_PANEL_BG);
        // 调整边距，避免内容过挤
        inputPanel.setBorder(BorderFactory.createEmptyBorder(30, 50, 20, 50));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 5, 15, 5);  // 减小行间距，增加左右空间
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;  // 允许组件水平填充
        gbc.weightx = 1.0;  // 允许水平方向扩展

        // 显示当前修改的账号
        addAccountInfoRow(inputPanel, gbc, 0);

        // 旧密码输入
        oldPwdField = addPasswordRow(inputPanel, gbc, 1, "旧密码：");

        // 新密码输入
        newPwdField = addPasswordRow(inputPanel, gbc, 2, "新密码：");

        // 确认新密码输入
        confirmPwdField = addPasswordRow(inputPanel, gbc, 3, "确认密码：");

        mainContainer.add(inputPanel, BorderLayout.CENTER);

        // 3. 按钮区域
        JPanel btnPanel = new JPanel();
        btnPanel.setBackground(COLOR_PANEL_BG);
        btnPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 30, 0));
        btnPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 60, 15));

        // 返回按钮
        JButton backBtn = createButton("返回", COLOR_BUTTON_BACK, 120, 40);
        backBtn.addActionListener(e -> {
            parentFrame.setVisible(true);
            dispose();
        });

        // 确认修改按钮
        JButton confirmBtn = createButton("确认修改", COLOR_BUTTON_CONFIRM, 140, 40);
        confirmBtn.addActionListener(new ConfirmListener());

        btnPanel.add(backBtn);
        btnPanel.add(confirmBtn);
        mainContainer.add(btnPanel, BorderLayout.SOUTH);

        add(mainContainer);
        setVisible(true);
    }

    // 添加账号信息提示行
    private void addAccountInfoRow(JPanel panel, GridBagConstraints gbc, int row) {
        JPanel rowPanel = new JPanel(new BorderLayout(10, 0));  // 使用BorderLayout更合理
        rowPanel.setBackground(COLOR_LABEL_BG);
        rowPanel.setPreferredSize(new Dimension(0, 40));  // 自适应宽度，固定高度
        rowPanel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));  // 调整内边距

        JLabel label = new JLabel("当前账号：");
        label.setFont(new Font("微软雅黑", Font.BOLD, 16));
        label.setPreferredSize(new Dimension(100, 30));  // 固定标签宽度

        JLabel accountLabel = new JLabel(accountName);
        accountLabel.setFont(new Font("微软雅黑", Font.PLAIN, 16));
        accountLabel.setForeground(new Color(100, 100, 100));
        accountLabel.setPreferredSize(new Dimension(0, 30));  // 自适应宽度，固定高度

        rowPanel.add(label, BorderLayout.WEST);
        rowPanel.add(accountLabel, BorderLayout.CENTER);

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 2;
        panel.add(rowPanel, gbc);
    }

    // 添加密码输入行
    private JPasswordField addPasswordRow(JPanel panel, GridBagConstraints gbc, int row, String labelText) {
        // 行容器使用BorderLayout避免组件挤压
        JPanel rowPanel = new JPanel(new BorderLayout(10, 0));
        rowPanel.setBackground(COLOR_LABEL_BG);
        rowPanel.setPreferredSize(new Dimension(0, 40));  // 自适应宽度，固定高度
        rowPanel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));  // 调整内边距

        // 标签
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("微软雅黑", Font.BOLD, 16));
        label.setPreferredSize(new Dimension(100, 30));  // 固定标签宽度

        // 密码框
        JPasswordField pwdField = new JPasswordField();
        pwdField.setFont(new Font("微软雅黑", Font.PLAIN, 16));
        pwdField.setPreferredSize(new Dimension(0, 30));  // 自适应宽度，固定高度
        pwdField.setEchoChar('•');
        // 增加输入框边框，明确边界
        pwdField.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1));

        rowPanel.add(label, BorderLayout.WEST);
        rowPanel.add(pwdField, BorderLayout.CENTER);

        // 添加到面板
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 2;
        panel.add(rowPanel, gbc);

        return pwdField;
    }

    // 创建带样式的按钮（与UserInfoGUI保持一致）
    private JButton createButton(String text, Color bgColor, int width, int height) {
        JButton button = new JButton(text);
        button.setFont(new Font("微软雅黑", Font.PLAIN, 16));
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

    // 确认修改监听器（逻辑保持不变）
    private class ConfirmListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String oldPwd = new String(oldPwdField.getPassword());
            String newPwd = new String(newPwdField.getPassword());
            String confirmPwd = new String(confirmPwdField.getPassword());

            // 输入验证
            if (oldPwd.isEmpty() || newPwd.isEmpty() || confirmPwd.isEmpty()) {
                JOptionPane.showMessageDialog(ChangePasswordGUI.this,
                        "请填写所有密码字段", "输入错误", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (!newPwd.equals(confirmPwd)) {
                JOptionPane.showMessageDialog(ChangePasswordGUI.this,
                        "两次输入的新密码不一致", "验证失败", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (newPwd.length() < 6) {
                JOptionPane.showMessageDialog(ChangePasswordGUI.this,
                        "密码长度不能少于6位", "密码规则", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // 验证旧密码并更新新密码（使用MD5加密）
            boolean updateSuccess = verifyAndUpdatePassword(oldPwd, newPwd);

            if (updateSuccess) {
                JOptionPane.showMessageDialog(ChangePasswordGUI.this,
                        "密码修改成功，请重新登录", "成功", JOptionPane.INFORMATION_MESSAGE);
                // 返回登录界面
                parentFrame.dispose(); // 关闭用户信息界面
                dispose(); // 关闭当前界面
                new LoginRegisterChoiceGUI().setVisible(true); // 显示登录选择界面
            } else {
                JOptionPane.showMessageDialog(ChangePasswordGUI.this,
                        "旧密码验证失败，请重新输入", "验证失败", JOptionPane.ERROR_MESSAGE);
            }
        }

        // 验证旧密码并更新新密码（使用MD5加密实现）
        private boolean verifyAndUpdatePassword(String oldPwd, String newPwd) {
            try {
                // 1. 对输入的旧密码进行MD5加密
                String encryptedOldPwd = md5Encrypt(oldPwd);
                // 2. 获取存储的加密密码
                String storedPwd = UserDatabase.queryUser(accountName).getPasswordHash();

                // 3. 验证旧密码是否正确
                if (encryptedOldPwd.equals(storedPwd)) {
                    // 4. 对新密码进行MD5加密并更新
                    String encryptedNewPwd = md5Encrypt(newPwd);

                    return UserDatabase.updatePasswordHash(accountName, encryptedNewPwd);
                }
                return false;
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(ChangePasswordGUI.this,
                        "密码处理失败: " + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
                return false;
            }
        }

        // MD5加密实现（作为核心加密方法使用）
        private String md5Encrypt(String password) {
            try {
                MessageDigest md = MessageDigest.getInstance("MD5");
                byte[] array = md.digest(password.getBytes());
                StringBuilder sb = new StringBuilder();
                for (byte b : array) {
                    sb.append(String.format("%02x", b));
                }
                return sb.toString();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(ChangePasswordGUI.this, "密码加密失败！", "错误", JOptionPane.ERROR_MESSAGE);
                throw new RuntimeException("MD5加密失败", ex);
            }
        }
    }
}