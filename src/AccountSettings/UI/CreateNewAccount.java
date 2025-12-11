package AccountSettings.UI;

import java.util.Date;

import GameInformation.GameUserAsset;
import GameInformation.UserInfo; // 你的自定义包导入（确保包路径正确）
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/**
 * 创建游戏账号的工具类：初始化UserInfo对象 + 导入数据库
 */
public class CreateNewAccount {
    // -------------------------- 1. 配置数据库连接参数 --------------------------
    // 数据库URL（替换为你的数据库名，如game_db；端口默认3306）
    private static final String DB_URL = "jdbc:mysql://localhost:3306/zhanghao?useSSL=false&serverTimezone=UTC";
    // MySQL用户名（默认常为root，替换为你的实际用户名）
    private static final String DB_USER = "root";
    // MySQL密码（替换为你的数据库密码，若没密码则留空""）
    private static final String DB_PASSWORD = "wyqzs349699";

    public static void main(String[] args) {
        // -------------------------- 2. 原有逻辑：创建UserInfo对象 --------------------------
        String accountName = null;
        String passwordHash = "E10ADC3949BA59ABBE56E057F20F883E"; // 123456的MD5（实际需加盐）
        Integer accountStatus = 1; // 1=正常状态
        Date registerTime = new Date();
        Date lastLoginTime = null; // 新账号无登录记录

        // 创建UserInfo对象
        UserInfo newUser = new UserInfo(
                accountName,
                passwordHash,
                accountStatus,
                registerTime,
                lastLoginTime
        );
        System.out.println("成功创建新游戏账号：");
        System.out.println(newUser);

        // -------------------------- 3. 新增逻辑：将UserInfo导入数据库 --------------------------
        insertUserToDatabase(newUser);
    }

    /**
     * 核心方法：将UserInfo对象数据插入到MySQL的game_account表
     *
     * @param user 要导入的UserInfo对象
     */
    public static boolean insertUserToDatabase(UserInfo user) {
        // SQL插入语句（对应game_account表字段，?为占位符，避免SQL注入）
        String insertSql = "INSERT INTO game_account (" +
                "account_name, password_hash, account_status, register_time, last_login_time" +
                ") VALUES (?, ?, ?, ?, ?)";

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
            pstmt.setString(1, user.getAccountName()); // 1号? → account_name（字符串）
            pstmt.setString(2, user.getPasswordHash()); // 2号? → password_hash（字符串）
            pstmt.setInt(3, user.getAccountStatus()); // 3号? → account_status（整数）
            // 4号? → register_time（Date转SQL的Timestamp类型，适配数据库datetime字段）
            pstmt.setTimestamp(4, new java.sql.Timestamp(user.getRegisterTime().getTime()));
            // 5号? → last_login_time（新账号为null，直接传null）
            pstmt.setTimestamp(5, user.getLastLoginTime() != null ?
                    new java.sql.Timestamp(user.getLastLoginTime().getTime()) : null);

            // 步骤5：执行SQL（executeUpdate()用于增删改，返回受影响行数）
            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                System.out.println("数据导入成功！已在game_account表新增1条记录");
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

    public static UserInfo getUserFromDatabase(String account) {
        // SQL查询语句：根据账号名查询用户信息
        String selectSql = "SELECT account_name, password_hash, account_status, register_time, last_login_time " +
                "FROM game_account WHERE account_name = ?";

        Connection conn = null;
        PreparedStatement pstmt = null;
        java.sql.ResultSet rs = null;
        UserInfo user = null;

        try {
            // 加载驱动并建立连接
            Class.forName("com.mysql.cj.jdbc.Driver");
            conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);

            // 创建查询语句执行器
            pstmt = conn.prepareStatement(selectSql);
            pstmt.setString(1, account); // 设置查询参数（账号名）

            // 执行查询并获取结果集
            rs = pstmt.executeQuery();

            // 解析结果集（若存在匹配记录则封装为UserInfo对象）
            if (rs.next()) {
                user = new UserInfo(
                        rs.getString("account_name"),
                        rs.getString("password_hash"),
                        rs.getInt("account_status"),
                        rs.getTimestamp("register_time"),
                        rs.getTimestamp("last_login_time")
                );
            } else {
                System.out.println("未查询到账号为[" + account + "]的用户记录");
            }

        } catch (ClassNotFoundException e) {
            System.err.println("报错：找不到MySQL驱动（检查是否导入JDBC包）");
            e.printStackTrace();
        } catch (SQLException e) {
            System.err.println("报错：数据库查询异常");
            e.printStackTrace();
        } finally {
            // 关闭资源（ResultSet需要最先关闭）
            try {
                if (rs != null) rs.close();
                if (pstmt != null) pstmt.close();
                if (conn != null) conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }

        return user;
    }

    public static boolean setAsset(GameUserAsset gameUserAsset) {
        // SQL插入语句（对应game_account表字段，?为占位符，避免SQL注入）
        String insertSql = "INSERT INTO game_user_asset (" +
                "account_id, currency_a_num, process_b_num, account_level,update_time" +
                ") VALUES (?, ?, ?, ?, ?)";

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
            pstmt.setString(1, gameUserAsset.getUserId()); // 1号? → account_name（字符串）
            pstmt.setInt(2, gameUserAsset.getCurrencyANum()); // 2号? → password_hash（字符串）
            pstmt.setInt(3, gameUserAsset.getProcessBNum()); // 3号? → account_status（整数）
            pstmt.setInt(4, gameUserAsset.getAccountLevel());
            // 4号? → register_time（Date转SQL的Timestamp类型，适配数据库datetime字段）
            pstmt.setTimestamp(5, new java.sql.Timestamp(gameUserAsset.getUpdateTime().getTime()));
            // 5号? → last_login_time（新账号为null，直接传null）

            // 步骤5：执行SQL（executeUpdate()用于增删改，返回受影响行数）
            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                System.out.println("数据导入成功！已在game_user_asset表新增1条记录");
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