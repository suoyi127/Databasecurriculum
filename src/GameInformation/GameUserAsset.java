package GameInformation;
import java.util.Date;

/**
 * 游戏账号资产实体类，对应 game_user_asset 表（关联 user 表）
 */
public class GameUserAsset {
    // 资产记录唯一ID（对应表中 id）
    private Integer id;
    // 关联 user 表的主键（对应表中 user_id，绑定具体账号）
    private String userId;
    // 游戏货币A数量（对应表中 currency_a_num）
    private Integer currencyANum;
    // 游戏过程B数量（对应表中 process_b_num）
    private Integer processBNum;
    // 账号等级（对应表中 account_level）
    private Integer accountLevel;
    // 数据最后更新时间（对应表中 update_time，自动维护）
    private Date updateTime;

    // 1. 无参构造方法（框架自动注入、对象初始化用）
    public GameUserAsset() {
        currencyANum = 0;
        processBNum = 0;
        accountLevel = 1;
        updateTime = new Date();
    }

    // 2. 全参构造方法（不含自增 id，创建资产对象用）
    public GameUserAsset(String userId, Integer currencyANum,
                         Integer processBNum, Integer accountLevel, Date updateTime) {
        this.userId = userId;
        this.currencyANum = currencyANum;
        this.processBNum = processBNum;
        this.accountLevel = accountLevel;
        this.updateTime = updateTime;
    }

    // 3. Getter/Setter 方法（封装字段，安全操作属性）
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public Integer getCurrencyANum() {
        return currencyANum;
    }

    public void setCurrencyANum(Integer currencyANum) {
        this.currencyANum = currencyANum;
    }

    public Integer getProcessBNum() {
        return processBNum;
    }

    public void setProcessBNum(Integer processBNum) {
        this.processBNum = processBNum;
    }

    public Integer getAccountLevel() {
        return accountLevel;
    }

    public void setAccountLevel(Integer accountLevel) {
        this.accountLevel = accountLevel;
    }

    public Date getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }

    // 4. toString 方法（打印资产信息，方便调试）
    @Override
    public String toString() {
        return "GameInformation.GameUserAsset{" +
                "id=" + id +
                ", userId=" + userId +
                ", currencyANum=" + currencyANum +
                ", processBNum=" + processBNum +
                ", accountLevel=" + accountLevel +
                ", updateTime=" + updateTime +
                '}';
    }
}