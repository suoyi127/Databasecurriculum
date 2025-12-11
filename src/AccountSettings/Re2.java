package AccountSettings;

import AccountSettings.UI.CreateNewAccount;
import GameInformation.UserInfo;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.Date;

// 主界面：登录注册选择界面
class LoginRegisterChoiceGUI extends JFrame {
    public LoginRegisterChoiceGUI() {
        setTitle("账号操作选择");
        setSize(300, 200);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(2, 1, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(30, 50, 30, 50));

        JButton loginBtn = new JButton("登录");
        JButton registerBtn = new JButton("注册");

        loginBtn.addActionListener(e -> {
            new LoginGUI(this);
            setVisible(false);
        });

        registerBtn.addActionListener(e -> {
            new Re2(this);
            setVisible(false);
        });

        panel.add(loginBtn);
        panel.add(registerBtn);
        add(panel);
        setVisible(true);
    }
}

// 登录界面
class LoginGUI extends JFrame {
    private JTextField accountField;
    private JPasswordField passwordField;
    private LoginRegisterChoiceGUI parentFrame;

    public LoginGUI(LoginRegisterChoiceGUI parent) {
        this.parentFrame = parent;
        initUI();
    }

    private void initUI() {
        setTitle("账号登录");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        // 账号输入
        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(new JLabel("账号名:"), gbc);

        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        accountField = new JTextField(20);
        panel.add(accountField, gbc);

        // 密码输入
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.fill = GridBagConstraints.NONE;
        panel.add(new JLabel("密码:"), gbc);

        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        passwordField = new JPasswordField(20);
        panel.add(passwordField, gbc);

        // 按钮区域
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        JButton loginBtn = new JButton("登录");
        JButton backBtn = new JButton("返回");

        loginBtn.addActionListener(this::loginAction);
        backBtn.addActionListener(e -> {
            parentFrame.setVisible(true);
            dispose();
        });

        btnPanel.add(loginBtn);
        btnPanel.add(backBtn);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.CENTER;
        panel.add(btnPanel, gbc);

        add(panel);
        setVisible(true);
    }

    private void loginAction(ActionEvent e) {
        String account = accountField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (account.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "账号和密码不能为空", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // 验证账号密码（实际应用中需要从数据库查询）
        UserInfo user = UserDatabase.queryUser(account);
        if (user == null) {
            JOptionPane.showMessageDialog(this, "账号不存在", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (!user.getPasswordHash().equals(md5Encrypt(password))) {
            JOptionPane.showMessageDialog(this, "密码错误", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // 登录成功，显示用户信息
        new UserInfoGUI(user, parentFrame);
        dispose();
    }

    // MD5加密（与注册保持一致）
    private String md5Encrypt(String password) {
        try {
            java.security.MessageDigest md = java.security.MessageDigest.getInstance("MD5");
            byte[] array = md.digest(password.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : array) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            return password;
        }
    }
}

// 注册界面（修改版）
public class Re2 extends JFrame {
    private JTextField accountField;
    private JPasswordField passwordField;
    private JPasswordField confirmPasswordField;
    private LoginRegisterChoiceGUI parentFrame;

    public Re2(LoginRegisterChoiceGUI parent) {
        this.parentFrame = parent;
        initUI();
    }

    private void initUI() {
        setTitle("游戏账号注册");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        // 账号输入
        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(new JLabel("账号名:"), gbc);

        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        accountField = new JTextField(20);
        panel.add(accountField, gbc);

        // 密码输入
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.fill = GridBagConstraints.NONE;
        panel.add(new JLabel("密码:"), gbc);

        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        passwordField = new JPasswordField(20);
        panel.add(passwordField, gbc);

        // 确认密码
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.fill = GridBagConstraints.NONE;
        panel.add(new JLabel("确认密码:"), gbc);

        gbc.gridx = 1;
        gbc.gridy = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        confirmPasswordField = new JPasswordField(20);
        panel.add(confirmPasswordField, gbc);

        // 按钮区域
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        JButton registerBtn = new JButton("注册");
        JButton backBtn = new JButton("返回");

        registerBtn.addActionListener(this::registerAction);
        backBtn.addActionListener(e -> {
            parentFrame.setVisible(true);
            dispose();
        });

        btnPanel.add(registerBtn);
        btnPanel.add(backBtn);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.CENTER;
        panel.add(btnPanel, gbc);

        add(panel);
        setVisible(true);
    }

    private void registerAction(ActionEvent e) {
        String account = accountField.getText().trim();
        String password = new String(passwordField.getPassword());
        String confirmPwd = new String(confirmPasswordField.getPassword());

        // 验证
        if (account.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "账号和密码不能为空", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (!password.equals(confirmPwd)) {
            JOptionPane.showMessageDialog(this, "两次密码输入不一致", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // 检查账号是否已存在
        if (UserDatabase.queryUser(account) != null) {
            JOptionPane.showMessageDialog(this, "账号已存在", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // 创建用户对象
        UserInfo newUser = new UserInfo(
                account,
                md5Encrypt(password),
                1,
                new Date(),
                null
        );

        // 保存到数据库
        CreateNewAccount.insertUserToDatabase(newUser);
        JOptionPane.showMessageDialog(this, "注册成功！", "提示", JOptionPane.INFORMATION_MESSAGE);

        // 返回登录注册选择界面
        parentFrame.setVisible(true);
        dispose();
    }

    private void clearFields() {
        accountField.setText("");
        passwordField.setText("");
        confirmPasswordField.setText("");
    }

    private String md5Encrypt(String password) {
        try {
            java.security.MessageDigest md = java.security.MessageDigest.getInstance("MD5");
            byte[] array = md.digest(password.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : array) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            return password;
        }
    }
}

// 用户信息展示界面
class UserInfoGUI extends JFrame {
    public UserInfoGUI(UserInfo user, LoginRegisterChoiceGUI parentFrame) {
        setTitle("账号信息");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;

        // 展示用户信息
        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(new JLabel("账号名:"), gbc);
        gbc.gridx = 1;
        gbc.gridy = 0;
        panel.add(new JLabel(user.getAccountName()), gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(new JLabel("注册时间:"), gbc);
        gbc.gridx = 1;
        gbc.gridy = 1;
        panel.add(new JLabel(user.getRegisterTime().toString()), gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(new JLabel("账号状态:"), gbc);
        gbc.gridx = 1;
        gbc.gridy = 2;
        panel.add(new JLabel(user.getAccountStatus() == 1 ? "正常" : "异常"), gbc);

        // 返回按钮
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        JButton backBtn = new JButton("返回登录");
        backBtn.addActionListener(e -> {
            parentFrame.setVisible(true);
            dispose();
        });
        panel.add(backBtn, gbc);

        add(panel);
        setVisible(true);
    }
}

// 数据库操作工具类（模拟）
class UserDatabase {
    // 模拟查询用户
    public static UserInfo queryUser(String account) {
        // 实际应用中这里应该是数据库查询操作
        return CreateNewAccount.getUserFromDatabase(account);
    }
}

// 主程序入口
class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(LoginRegisterChoiceGUI::new);
    }
}