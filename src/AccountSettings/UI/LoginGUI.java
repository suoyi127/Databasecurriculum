package AccountSettings.UI;

import AccountSettings.DatabaseTools.UserDatabase;
import GameInformation.*;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

public class LoginGUI extends JFrame {
    private JTextField accountField;
    private JPasswordField passwordField;
    private LoginRegisterChoiceGUI parentFrame; // 父窗口（选择界面）

    public LoginGUI(LoginRegisterChoiceGUI parent) {
        this.parentFrame = parent;
        initLoginUI();
    }

    // 初始化登录界面（优化布局和视觉效果）
    private void initLoginUI() {
        setTitle("账号登录");
        setSize(450, 350);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        // 主面板设置
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        // 标题面板
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JLabel titleLabel = new JLabel("账号登录");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 20));
        titleLabel.setForeground(new Color(50, 100, 180));
        titlePanel.add(titleLabel);
        mainPanel.add(titlePanel, BorderLayout.NORTH);

        // 表单面板（使用网格袋布局精准控制）
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(12, 0, 12, 0); // 增加组件间距
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // 账号输入区域
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 1;
        gbc.weightx = 0; // 标签不拉伸
        JLabel accountLabel = new JLabel("账号名：");
        accountLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        formPanel.add(accountLabel, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1; // 输入框拉伸
        accountField = new JTextField(25);
        accountField.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        accountField.setBorder(BorderFactory.createCompoundBorder(
                accountField.getBorder(),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)
        ));
        formPanel.add(accountField, gbc);

        // 密码输入区域
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        JLabel passwordLabel = new JLabel("密    码：");
        passwordLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        formPanel.add(passwordLabel, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        passwordField = new JPasswordField(25);
        passwordField.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        passwordField.setBorder(BorderFactory.createCompoundBorder(
                passwordField.getBorder(),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)
        ));
        formPanel.add(passwordField, gbc);

        mainPanel.add(formPanel, BorderLayout.CENTER);

        // 按钮面板
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 40, 20));
        // 登录按钮样式优化
        JButton loginBtn = new JButton("登录");
        loginBtn.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        loginBtn.setPreferredSize(new Dimension(90, 30));

        // 返回按钮样式优化
        JButton backBtn = new JButton("返回");
        backBtn.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        backBtn.setPreferredSize(new Dimension(90, 30));

        // 登录按钮事件
        loginBtn.addActionListener(this::doLogin);
        // 返回按钮事件
        backBtn.addActionListener(e -> {
            parentFrame.setVisible(true);
            this.dispose(); // 关闭当前登录界面
        });

        btnPanel.add(loginBtn);
        btnPanel.add(backBtn);
        mainPanel.add(btnPanel, BorderLayout.SOUTH);

        add(mainPanel);
        setVisible(true);
    }

    // 登录逻辑（保持原有逻辑不变）
    private void doLogin(ActionEvent e) {
        // 获取输入的账号和密码
        String account = accountField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();

        // 非空校验
        if (account.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "账号/密码不能为空！", "输入错误", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // 从数据库查询用户
        UserInfo user = UserDatabase.queryUser(account);
        if (user == null) {
            JOptionPane.showMessageDialog(this, "账号不存在！", "登录失败", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // 密码验证
        String encryptPwd = md5Encrypt(password);
        if (!user.getPasswordHash().equals(encryptPwd)) {
            JOptionPane.showMessageDialog(this, "密码错误！", "登录失败", JOptionPane.ERROR_MESSAGE);
            return;
        }
        GameUserAsset gameUserAsset = UserDatabase.setAsset(account);
        // 登录成功
        JOptionPane.showMessageDialog(this, "登录成功！", "提示", JOptionPane.INFORMATION_MESSAGE);
        new UserInfoGUI(user, gameUserAsset,parentFrame);
        this.dispose();
    }

    // MD5加密（保持原有逻辑不变）
    private String md5Encrypt(String password) {
        try {
            java.security.MessageDigest md = java.security.MessageDigest.getInstance("MD5");
            byte[] array = md.digest(password.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : array) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "密码加密失败！", "错误", JOptionPane.ERROR_MESSAGE);
            return password;
        }
    }
}