package AccountSettings.UI;

import AccountSettings.DatabaseTools.UserDatabase;
import GameInformation.GameUserAsset;
import GameInformation.UserInfo;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.Date;

// 账号注册界面
public class RegisterGUI extends JFrame {
    private JTextField accountField;       // 账号输入框
    private JPasswordField passwordField;  // 密码输入框
    private JPasswordField confirmPwdField;// 确认密码输入框
    private LoginRegisterChoiceGUI parentFrame; // 父窗口（登录注册选择界面）

    // 构造方法：接收父窗口引用
    public RegisterGUI(LoginRegisterChoiceGUI parent) {
        this.parentFrame = parent;
        initRegisterUI(); // 初始化注册界面
    }

    // 初始化注册界面UI（与登录界面风格统一）
    private void initRegisterUI() {
        // 窗口基础配置
        setTitle("账号注册");
        setSize(450, 380);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // 窗口居中
        setResizable(false); // 禁止调整大小

        // 主面板设置（与登录界面一致的BorderLayout）
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        // 标题面板（统一标题样式）
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JLabel titleLabel = new JLabel("账号注册");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 20));
        titleLabel.setForeground(new Color(50, 100, 180));
        titlePanel.add(titleLabel);
        mainPanel.add(titlePanel, BorderLayout.NORTH);

        // 表单面板（使用网格袋布局精准控制，与登录界面风格统一）
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(12, 0, 12, 0); // 与登录界面相同的组件间距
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

        // 确认密码输入区域
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 0;
        JLabel confirmLabel = new JLabel("确认密码：");
        confirmLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        formPanel.add(confirmLabel, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        confirmPwdField = new JPasswordField(25);
        confirmPwdField.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        confirmPwdField.setBorder(BorderFactory.createCompoundBorder(
                confirmPwdField.getBorder(),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)
        ));
        formPanel.add(confirmPwdField, gbc);

        mainPanel.add(formPanel, BorderLayout.CENTER);

        // 按钮面板（与登录界面样式统一）
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 40, 20));

        // 注册按钮样式优化
        JButton registerBtn = new JButton("注册");
        registerBtn.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        registerBtn.setPreferredSize(new Dimension(90, 30));

        // 返回按钮样式优化
        JButton backBtn = new JButton("返回");
        backBtn.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        backBtn.setPreferredSize(new Dimension(90, 30));

        // 注册按钮事件（逻辑不变）
        registerBtn.addActionListener(this::doRegister);
        // 返回按钮事件（逻辑不变）
        backBtn.addActionListener(e -> {
            parentFrame.setVisible(true);
            this.dispose(); // 关闭当前注册界面
        });

        btnPanel.add(registerBtn);
        btnPanel.add(backBtn);
        mainPanel.add(btnPanel, BorderLayout.SOUTH);

        add(mainPanel);
        setVisible(true);
    }

    // 注册核心逻辑（完全未修改）
    private void doRegister(ActionEvent e) {
        // 1. 获取输入内容
        String account = accountField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();
        String confirmPwd = new String(confirmPwdField.getPassword()).trim();

        // 2. 输入校验
        // 非空校验
        if (account.isEmpty() || password.isEmpty() || confirmPwd.isEmpty()) {
            JOptionPane.showMessageDialog(this, "账号/密码/确认密码不能为空！", "输入错误", JOptionPane.ERROR_MESSAGE);
            return;
        }
        // 密码长度校验（至少6位）
        if (password.length() < 6) {
            JOptionPane.showMessageDialog(this, "密码长度不能少于6位！", "输入错误", JOptionPane.ERROR_MESSAGE);
            return;
        }
        // 密码一致性校验
        if (!password.equals(confirmPwd)) {
            JOptionPane.showMessageDialog(this, "两次输入的密码不一致！", "输入错误", JOptionPane.ERROR_MESSAGE);
            return;
        }
        // 账号唯一性校验（查询数据库）
        if (UserDatabase.queryUser(account) != null) {
            JOptionPane.showMessageDialog(this, "该账号已存在！", "注册失败", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // 3. 密码加密（MD5）
        String encryptPwd = md5Encrypt(password);

        // 4. 创建用户对象
        UserInfo newUser = new UserInfo(
                account,
                encryptPwd,
                1, // 账号状态：1=正常
                new Date(), // 注册时间
                null        // 最后登录时间：注册时为空
        );


        GameUserAsset gameUserAsset = new GameUserAsset();
        gameUserAsset.setUserId(account);
        // 5. 插入数据库
        boolean isSuccess = CreateNewAccount.insertUserToDatabase(newUser)&&CreateNewAccount.setAsset(gameUserAsset);
        if (isSuccess) {
            JOptionPane.showMessageDialog(this, "注册成功！", "提示", JOptionPane.INFORMATION_MESSAGE);
            // 注册成功后返回登录注册选择界面
            parentFrame.setVisible(true);
            this.dispose(); // 关闭注册界面
        } else {
            JOptionPane.showMessageDialog(this, "注册失败！", "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    // MD5加密方法（完全未修改）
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