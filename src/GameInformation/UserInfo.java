package GameInformation;
import java.util.Date;

/**
 * 游戏账号实体类，与 MySQL game_account 表字段对应
 */
public class UserInfo {
    // 账号唯一ID（对应表中 account_id）
    private Integer accountId;
    // 游戏账号（对应表中 account_name）
    private String accountName;
    // 密码哈希值（对应表中 password_hash，存储加密后的值）
    private String passwordHash;
    // 账号状态（对应表中 account_status：0未激活/1正常/2封禁/3注销）
    private Integer accountStatus;
    // 注册时间（对应表中 register_time）
    private Date registerTime;
    // 最后登录时间（对应表中 last_login_time）
    private Date lastLoginTime;

    // 1. 无参构造方法（默认初始化用）
    public UserInfo() {
    }

    // 2. 全参构造方法（创建完整对象用，不含自增的 accountId）
    public UserInfo(String accountName, String passwordHash, Integer accountStatus,
                    Date registerTime, Date lastLoginTime) {
        this.accountName = accountName;
        this.passwordHash = passwordHash;
        this.accountStatus = accountStatus;
        this.registerTime = registerTime;
        this.lastLoginTime = lastLoginTime;
    }

    // 3. Getter/Setter 方法（获取/修改字段值）
    public Integer getAccountId() {
        return accountId;
    }

    public void setAccountId(Integer accountId) {
        this.accountId = accountId;
    }

    public String getAccountName() {
        return accountName;
    }

    public void setAccountName(String accountName) {
        this.accountName = accountName;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public boolean setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
        return true;
    }

    public Integer getAccountStatus() {
        return accountStatus;
    }

    public void setAccountStatus(Integer accountStatus) {
        this.accountStatus = accountStatus;
    }

    public Date getRegisterTime() {
        return registerTime;
    }

    public void setRegisterTime(Date registerTime) {
        this.registerTime = registerTime;
    }

    public Date getLastLoginTime() {
        return lastLoginTime;
    }

    public void setLastLoginTime(Date lastLoginTime) {
        this.lastLoginTime = lastLoginTime;
    }

    // 4. toString 方法（打印对象信息用，便于调试）
    @Override
    public String toString() {
        return "UserInfo{" +
                "accountId=" + accountId +
                ", accountName='" + accountName + '\'' +
                ", passwordHash='" + passwordHash + '\'' +
                ", accountStatus=" + accountStatus +
                ", registerTime=" + registerTime +
                ", lastLoginTime=" + lastLoginTime +
                '}';
    }
}