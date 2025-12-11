package GamePackage;

import AccountSettings.UI.UserInfoGUI;

import javax.swing.*;
import java.awt.*;
import java.security.PublicKey;

public class TestGame extends JFrame {
    private UserInfoGUI parentFrame;
    public TestGame(UserInfoGUI parent) {
        this.parentFrame = parent;
    }

    public  int startGame(){
            // 直接显示父窗口
        parentFrame.setVisible(true);

            // 关闭当前窗口
            dispose();
            return 50000;
    }
}
