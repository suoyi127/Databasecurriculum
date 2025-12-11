package GameInformation;

public class FriendList {
    private String Username;
    private String FriendUserName;
    public FriendList(String Username, String FriendUserName) {
        this.Username = Username;
        this.FriendUserName = FriendUserName;
    }


    public FriendList() {
    }

    /**
     * 获取
     * @return Username
     */
    public String getUsername() {
        return Username;
    }

    /**
     * 设置
     * @param Username
     */
    public void setUsername(String Username) {
        this.Username = Username;
    }

    /**
     * 获取
     * @return FriendUserName
     */
    public String getFriendUserName() {
        return FriendUserName;
    }

    /**
     * 设置
     * @param FriendUserName
     */
    public void setFriendUserName(String FriendUserName) {
        this.FriendUserName = FriendUserName;
    }

    public String toString() {
        return "FriendList{Username = " + Username + ", FriendUserName = " + FriendUserName + "}";
    }
}
