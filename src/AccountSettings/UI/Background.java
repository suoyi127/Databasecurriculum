package AccountSettings.UI;

import javax.swing.*;
import java.awt.*;

public class Background extends JPanel {
    private Image backgroundImage;

    // 构造方法：传入背景图片路径
    public Background(String imagePath) {
        // 加载图片（注意路径：若图片在src目录下，需用类加载器；若在项目根目录，直接用路径）
        backgroundImage = new ImageIcon(imagePath).getImage();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        // 绘制背景图片，铺满整个面板
        g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
    }

    // 测试示例
    public static void main(String[] args) {
        JFrame frame = new JFrame("Swing背景图片示例");
        frame.setSize(800, 600);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // 使用自定义背景面板
        Background panel = new Background("background.jpg"); // 替换为你的图片路径
        panel.setLayout(new FlowLayout()); // 可添加其他组件
        panel.add(new JButton("测试按钮"));

        frame.add(panel);
        frame.setVisible(true);
    }
}