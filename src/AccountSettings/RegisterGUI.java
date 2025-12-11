/*package AccountSettings;

import GameInformation.UserInfo;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.Date;

public class RegisterGUI extends JFrame {
    // 输入组件
    private JTextField accountField;
    private JPasswordField passwordField;
    private JPasswordField confirmPasswordField;

    public RegisterGUI() {
        // 窗口基本设置
        setTitle("游戏账号注册");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // 居中显示

        // 创建主面板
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

        // 注册按钮
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.CENTER;
        JButton registerBtn = new JButton("注册");
        registerBtn.addActionListener(this::registerAction);
        panel.add(registerBtn, gbc);

        add(panel);
        setVisible(true);
    }

    // 注册按钮点击事件
    private void registerAction(ActionEvent e) {
        String account = accountField.getText().trim();
        String password = new String(passwordField.getPassword());
        String confirmPwd = new String(confirmPasswordField.getPassword());

        // 简单验证
        if (account.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "账号和密码不能为空", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (!password.equals(confirmPwd)) {
            JOptionPane.showMessageDialog(this, "两次密码输入不一致", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // 创建用户对象
        UserInfo newUser = new UserInfo(
                account,
                md5Encrypt(password), // 密码加密
                1, // 正常状态
                new Date(),
                null
        );

        // 保存到数据库
        CreateNewAccount.insertUserToDatabase(newUser);
        JOptionPane.showMessageDialog(this, "注册成功！", "提示", JOptionPane.INFORMATION_MESSAGE);
        clearFields();
    }

    // 清空输入框
    private void clearFields() {
        accountField.setText("");
        passwordField.setText("");
        confirmPasswordField.setText("");
    }

    // MD5加密（简单实现）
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

    public static void main(String[] args) {
        // 确保在EDT线程中运行
        SwingUtilities.invokeLater(RegisterGUI::new);
    }
}*/