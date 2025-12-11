package AccountSettings.DatabaseTools;

import java.sql.*;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * 数据库工具类 - 适配用户-好友关系表
 */
public class DBUtil {
    // SQLite 数据库路径
    private static final String DB_URL = "jdbc:mysql://localhost:3306/zhanghao?useSSL=false&serverTimezone=UTC";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "wyqzs349699";

    // 初始化数据库（创建用户表 + 好友关系表）

    /**
     * 获取数据库连接
     */
    Connection conn;

    {
        try {
            conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }


    /**
     * 关闭数据库资源
     */
    public static void close(Connection conn, PreparedStatement stmt, ResultSet rs) {
        try {
            if (rs != null) rs.close();
            if (stmt != null) stmt.close();
            if (conn != null) conn.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /**
     * 插入测试数据（用户 + 好友关系）
     */
    private static void insertTestData(String name,String friendName) {
        // 检查是否已有测试用户
        String checkUserSql = "SELECT COUNT(*) FROM game_account WHERE account_name IN ('user1', 'user2', 'user3', 'user4')";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement checkStmt = conn.prepareStatement(checkUserSql);
             ResultSet rs = checkStmt.executeQuery()) {

            if (rs.getInt(1) == 0) {
                // 插入好友关系（user1的好友：user2、user3）
                String insertRelationSql = "INSERT INTO frienf_list (user_name, friend_user_name) VALUES (?, ?)";
                try (PreparedStatement relationStmt = conn.prepareStatement(insertRelationSql)) {
                    // user1(1) 的好友 user2(2)
                    relationStmt.setString(1, name);
                    relationStmt.setString(2, friendName);
                    relationStmt.executeUpdate();

                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}