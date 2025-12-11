package AccountSettings.DatabaseTools;

import GameInformation.GameUserAsset;
import GameInformation.UserInfo;
import java.sql.*;
import javax.swing.JOptionPane;

// 数据库查询工具类（封装用户查询逻辑）
public class UserDatabase {
    // 数据库连接配置（需替换为自己的数据库信息）
    private static final String DB_URL = "jdbc:mysql://localhost:3306/zhanghao?useSSL=false&serverTimezone=UTC";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "wyqzs349699";

    // 根据账号名查询用户
    public static GameUserAsset setAsset (String account) {
        String sql = "SELECT account_id, currency_a_num, process_b_num, account_level,update_time FROM game_user_asset WHERE account_id = ?";
        /*"INSERT INTO game_user_asset (" +
                "account_id, currency_a_num, process_b_num, account_level,update_time" +
                ") VALUES (?, ?, ?, ?, ?)";
*/
        GameUserAsset gameAsset = null;

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, account);
            ResultSet rs = pstmt.executeQuery();

            // 解析结果集
            if (rs.next()) {
                gameAsset = new GameUserAsset(
                        rs.getString("account_id"),
                        rs.getInt("currency_a_num"),
                        rs.getInt("process_b_num"),
                        rs.getInt("account_level"),
                        rs.getTimestamp("update_time")
                );
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "数据库查询失败：" + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
        return gameAsset;
    }

    public static UserInfo queryUser(String account) {
        String sql = "SELECT account_name, password_hash, account_status, register_time, last_login_time FROM game_account WHERE account_name = ?";
        UserInfo user = null;

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, account);
            ResultSet rs = pstmt.executeQuery();

            // 解析结果集
            if (rs.next()) {
                user = new UserInfo(
                        rs.getString("account_name"),
                        rs.getString("password_hash"),
                        rs.getInt("account_status"),
                        rs.getTimestamp("register_time"),
                        rs.getTimestamp("last_login_time")
                );
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "数据库查询失败：" + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
        return user;
    }

    // 修改用户密码哈希
    public static boolean updatePasswordHash(String account, String newPasswordHash) {
        String sql = "UPDATE game_account SET password_hash = ?, last_login_time = CURRENT_TIMESTAMP WHERE account_name = ?";
        int rowsAffected = 0;

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, newPasswordHash);
            pstmt.setString(2, account);
            rowsAffected = pstmt.executeUpdate();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "密码更新失败：" + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }

        // 返回是否成功更新了记录
        return rowsAffected > 0;
    }

    //查询资产列表
    String assectSql = "SELECT * FROM game_user_asset WHERE account_name = ?";
}