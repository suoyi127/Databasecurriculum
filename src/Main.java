
import AccountSettings.UI.*;
import javax.swing.SwingUtilities;

// 程序主入口类
public class Main {
    public static void main(String[] args) {
        // 在Swing事件调度线程中启动界面，保证线程安全
        SwingUtilities.invokeLater(LoginRegisterChoiceGUI::new);
    }
}