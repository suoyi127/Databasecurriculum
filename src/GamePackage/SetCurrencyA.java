package GamePackage;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/**
 * 创建游戏账号的工具类：初始化UserInfo对象 + 导入数据库
 */
public class SetCurrencyA {
    // -------------------------- 1. 配置数据库连接参数 --------------------------
    // 数据库URL（替换为你的数据库名，如game_db；端口默认3306）
    private static final String DB_URL = "jdbc:mysql://localhost:3306/zhanghao?useSSL=false&serverTimezone=UTC";
    // MySQL用户名（默认常为root，替换为你的实际用户名）
    private static final String DB_USER = "root";
    // MySQL密码（替换为你的数据库密码，若没密码则留空""）
    private static final String DB_PASSWORD = "wyqzs349699";
    String account;
    int score;
    public SetCurrencyA (String account,int score) {
        this.account = account;
        this.score = score;
    }

    public static boolean setA(String account, int score) {
        // SQL插入语句（对应game_account表字段，?为占位符，避免SQL注入）
        String insertSql = "UPDATE game_user_asset SET currency_a_num = ?  WHERE account_id = ?";

        // 声明JDBC核心对象（Connection=连接，PreparedStatement=SQL执行器）
        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            // 步骤1：加载MySQL驱动（MySQL 8.0+可省略，IDE会自动加载）
            Class.forName("com.mysql.cj.jdbc.Driver");

            // 步骤2：建立数据库连接（IDE会自动补全参数，若报错可检查URL/用户名/密码）
            conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            System.out.println("\n数据库连接成功！开始导入数据...");

            // 步骤3：创建SQL执行器，传入SQL语句
            pstmt = conn.prepareStatement(insertSql);

            // 步骤4：给SQL占位符赋值（顺序与SQL中?的顺序一致，类型匹配表字段）

            pstmt.setInt(1, score);
            pstmt.setString(2, account);


            // 步骤5：执行SQL（executeUpdate()用于增删改，返回受影响行数）
            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                System.out.println("修改成功");
            } else {
                System.out.println("数据导入失败：未新增任何记录");
            }

        } catch (ClassNotFoundException e) {
            System.err.println("报错：找不到MySQL驱动（检查是否导入JDBC包）");
            e.printStackTrace();
        } catch (SQLException e) {
            System.err.println("报错：数据库操作异常（检查URL/账号密码/表结构）");
            e.printStackTrace();
        } finally {
            // 步骤6：关闭资源（逆序关闭，避免内存泄漏）
            try {
                if (pstmt != null) pstmt.close(); // 先关SQL执行器
                if (conn != null) conn.close(); // 再关数据库连接
                System.out.println("数据库资源已关闭");
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        return true;
    }

    public static boolean setCurrencyA(String account, int score, int bNum, int level) {
        // SQL插入语句（对应game_account表字段，?为占位符，避免SQL注入）
        String insertSql = "UPDATE game_user_asset SET process_b_num = ?, account_level = ? WHERE account_id = ?";

        // 声明JDBC核心对象（Connection=连接，PreparedStatement=SQL执行器）
        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            // 步骤1：加载MySQL驱动（MySQL 8.0+可省略，IDE会自动加载）
            Class.forName("com.mysql.cj.jdbc.Driver");

            // 步骤2：建立数据库连接（IDE会自动补全参数，若报错可检查URL/用户名/密码）
            conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            System.out.println("\n数据库连接成功！开始导入数据...");

            // 步骤3：创建SQL执行器，传入SQL语句
            pstmt = conn.prepareStatement(insertSql);

            // 步骤4：给SQL占位符赋值（顺序与SQL中?的顺序一致，类型匹配表字段）
            pstmt.setInt(1, bNum);
            pstmt.setInt(2, level);
            pstmt.setString(3, account); // 1号? → account_name（字符串）

            // 步骤5：执行SQL（executeUpdate()用于增删改，返回受影响行数）
            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                System.out.println("修改成功");
            } else {
                System.out.println("数据导入失败：未新增任何记录");
            }

        } catch (ClassNotFoundException e) {
            System.err.println("报错：找不到MySQL驱动（检查是否导入JDBC包）");
            e.printStackTrace();
        } catch (SQLException e) {
            System.err.println("报错：数据库操作异常（检查URL/账号密码/表结构）");
            e.printStackTrace();
        } finally {
            // 步骤6：关闭资源（逆序关闭，避免内存泄漏）
            try {
                if (pstmt != null) pstmt.close(); // 先关SQL执行器
                if (conn != null) conn.close(); // 再关数据库连接
                System.out.println("数据库资源已关闭");
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        return true;
    }


}
