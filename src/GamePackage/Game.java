package GamePackage;
import AccountSettings.UI.LoginRegisterChoiceGUI;
import AccountSettings.UI.UserInfoGUI;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.ActionEvent;
import java.util.Random;

public class Game extends JFrame {
    private UserInfoGUI parentFrame;
    private String account;
    public Game(UserInfoGUI parent,String account) {
        this.parentFrame = parent;
        this.account = account;
        initUI();         // 初始化界面
        initGame();       // 初始化游戏
    }

    // 游戏常量
    private static final int BLOCK_SIZE = 30;
    private static final int GRID_ROWS = 20;
    private static final int GRID_COLS = 10;
    private static final int PREVIEW_COLS = 5;
    private static final int FALL_INTERVAL = 800;

    // 游戏状态
    private final int[][] gameGrid = new int[GRID_ROWS][GRID_COLS];
    private Tetromino currentTetromino = new Tetromino();
    private Tetromino nextTetromino;  // 声明时未初始化
    private int score = 0;
    private boolean isGameOver = false;
    private Timer fallTimer;

    // 界面组件
    private final GamePanel gamePanel = new GamePanel();
    private final PreviewPanel previewPanel = new PreviewPanel();
    private final JLabel scoreLabel = new JLabel("得分: 0");

    // 俄罗斯方块形状和颜色定义
    private static final int[][][] SHAPES = {
            {{1, 1, 1, 1}},                                    // I
            {{1, 1}, {1, 1}},                                  // O
            {{0, 1, 0}, {1, 1, 1}},                            // T
            {{0, 0, 1}, {1, 1, 1}},                            // L
            {{1, 0, 0}, {1, 1, 1}},                            // J
            {{0, 1, 1}, {1, 1, 0}},                            // S
            {{1, 1, 0}, {0, 1, 1}}                             // Z
    };

    private static final Color[] COLORS = {
            Color.CYAN,    // I
            Color.YELLOW,  // O
            Color.MAGENTA, // T
            Color.ORANGE,  // L
            Color.BLUE,    // J
            Color.GREEN,   // S
            Color.RED      // Z
    };

    // 空参构造方法
    public Game() {
        initUI();         // 初始化界面
        initGame();       // 初始化游戏
    }

    int returnScore = 0;  // 初始化返回分数为0

    public int startGame() {
        startGameLoop();  // 启动自动下落定时器
        setVisible(true); // 显示游戏窗口
        return returnScore;
    }

    /**
     * 初始化游戏界面
     */
    private void initUI() {
        setTitle("俄罗斯方块");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setResizable(false);
        setLayout(new BorderLayout(10, 10));
        setBackground(Color.WHITE);

        JPanel rightPanel = new JPanel();
        rightPanel.setLayout(new BoxLayout(rightPanel, BoxLayout.Y_AXIS));
        rightPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        rightPanel.add(new JLabel("下一方块:"));
        rightPanel.add(previewPanel);
        rightPanel.add(Box.createVerticalStrut(20));
        scoreLabel.setFont(new Font("微软雅黑", Font.PLAIN, 16));
        rightPanel.add(scoreLabel);

        add(gamePanel, BorderLayout.CENTER);
        add(rightPanel, BorderLayout.EAST);

        addKeyListener(new GameKeyListener());

        pack();
        setLocationRelativeTo(null);
    }

    /**
     * 初始化游戏数据
     */
    private void initGame() {
        for (int i = 0; i < GRID_ROWS; i++) {
            for (int j = 0; j < GRID_COLS; j++) {
                gameGrid[i][j] = 0;
            }
        }
        score = 0;
        isGameOver = false;
        scoreLabel.setText("得分: " + score);

        currentTetromino = createRandomTetromino();
        nextTetromino = createRandomTetromino();  // 确保初始化

        gamePanel.repaint();
        previewPanel.repaint();
    }

    /**
     * 游戏重置方法
     */
    private void restartGame() {
        fallTimer.stop();
        initGame(); // 复用初始化游戏方法
        fallTimer.start();
    }

    /**
     * 启动自动下落定时器
     */
    private void startGameLoop() {
        fallTimer = new Timer(FALL_INTERVAL, e -> {
            if (!isGameOver) {
                moveDown();
            }
        });
        fallTimer.start();
    }

    private Tetromino createRandomTetromino() {
        Random random = new Random();
        int shapeIndex = random.nextInt(SHAPES.length);
        int[][] shape = SHAPES[shapeIndex];
        Color color = COLORS[shapeIndex];
        int x = GRID_COLS / 2 - shape[0].length / 2;
        int y = 0;
        return new Tetromino(shape, color, x, y);
    }

    private boolean isMoveValid(Tetromino tetromino, int newX, int newY) {
        int[][] shape = tetromino.shape;
        for (int i = 0; i < shape.length; i++) {
            for (int j = 0; j < shape[i].length; j++) {
                if (shape[i][j] == 1) {
                    int gridX = newX + j;
                    int gridY = newY + i;
                    if (gridX < 0 || gridX >= GRID_COLS || gridY >= GRID_ROWS) {
                        return false;
                    }
                    if (gridY >= 0 && gameGrid[gridY][gridX] != 0) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    private void lockTetromino() {
        int[][] shape = currentTetromino.shape;
        int x = currentTetromino.x;
        int y = currentTetromino.y;
        for (int i = 0; i < shape.length; i++) {
            for (int j = 0; j < shape[i].length; j++) {
                if (shape[i][j] == 1) {
                    int gridY = y + i;
                    int gridX = x + j;
                    if (gridY >= 0) {
                        gameGrid[gridY][gridX] = 1;
                    }
                }
            }
        }

        clearFullLines();

        currentTetromino = nextTetromino;
        nextTetromino = createRandomTetromino();  // 确保重新赋值

        if (!isMoveValid(currentTetromino, currentTetromino.x, currentTetromino.y)) {
            gameOver();
        }

        gamePanel.repaint();
        previewPanel.repaint();
    }

    private void clearFullLines() {
        int linesCleared = 0;
        for (int i = GRID_ROWS - 1; i >= 0; i--) {
            boolean isFull = true;
            for (int j = 0; j < GRID_COLS; j++) {
                if (gameGrid[i][j] == 0) {
                    isFull = false;
                    break;
                }
            }
            if (isFull) {
                linesCleared++;
                for (int row = i; row > 0; row--) {
                    System.arraycopy(gameGrid[row - 1], 0, gameGrid[row], 0, GRID_COLS);
                }
                java.util.Arrays.fill(gameGrid[0], 0);
                i++;
            }
        }

        if (linesCleared > 0) {
            score += linesCleared * 100;
            scoreLabel.setText("得分: " + score);
        }
    }

    /**
     * 游戏结束处理
     */
    private void gameOver() {
        isGameOver = true;
        fallTimer.stop();
        returnScore = score; // 记录最终得分

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        SetCurrencyA.setA(account,score);
        JLabel messageLabel = new JLabel("游戏结束！最终得分: " + score);
        messageLabel.setFont(new Font("微软雅黑", Font.PLAIN, 16));
        messageLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(messageLabel);
        panel.add(Box.createVerticalStrut(20));

        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 20, 0));

        JButton restartButton = new JButton("再来一次");
        restartButton.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        restartButton.addActionListener((ActionEvent e) -> {
            Window window = SwingUtilities.getWindowAncestor(panel);
            window.dispose();
            restartGame();
        });

        JButton returnButton = new JButton("返回");
        returnButton.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        // 移除重复的ActionListener，避免多重触发
        returnButton.addActionListener((ActionEvent e) -> {
            Window window = SwingUtilities.getWindowAncestor(panel);
            window.dispose();
            if (parentFrame != null) {
                parentFrame.setVisible(true);
            }
            dispose();
        });

        buttonPanel.add(restartButton);
        buttonPanel.add(returnButton);
        panel.add(buttonPanel);

        JDialog dialog = new JDialog(this, "游戏结束", true);
        dialog.setContentPane(panel);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setResizable(false);
        dialog.setVisible(true);
    }

    // 方块控制方法
    private void moveLeft() {
        if (isMoveValid(currentTetromino, currentTetromino.x - 1, currentTetromino.y)) {
            currentTetromino.x--;
            gamePanel.repaint();
        }
    }

    private void moveRight() {
        if (isMoveValid(currentTetromino, currentTetromino.x + 1, currentTetromino.y)) {
            currentTetromino.x++;
            gamePanel.repaint();
        }
    }

    private void moveDown() {
        if (isMoveValid(currentTetromino, currentTetromino.x, currentTetromino.y + 1)) {
            currentTetromino.y++;
        } else {
            lockTetromino();
        }
        gamePanel.repaint();
    }

    private void hardDrop() {
        while (isMoveValid(currentTetromino, currentTetromino.x, currentTetromino.y + 1)) {
            currentTetromino.y++;
        }
        lockTetromino();
        gamePanel.repaint();
    }

    private void rotate() {
        int[][] originalShape = currentTetromino.shape;
        int[][] rotatedShape = new int[originalShape[0].length][originalShape.length];
        for (int i = 0; i < originalShape.length; i++) {
            for (int j = 0; j < originalShape[i].length; j++) {
                rotatedShape[j][originalShape.length - 1 - i] = originalShape[i][j];
            }
        }
        int[][] temp = currentTetromino.shape;
        currentTetromino.shape = rotatedShape;
        if (!isMoveValid(currentTetromino, currentTetromino.x, currentTetromino.y)) {
            currentTetromino.shape = temp;
        }
        gamePanel.repaint();
    }

    // 内部类
    private static class Tetromino {
        int[][] shape;
        Color color;
        int x, y;

        public Tetromino(int[][] shape, Color color, int x, int y) {
            this.shape = shape;
            this.color = color;
            this.x = x;
            this.y = y;
        }

        public Tetromino() {
            // 空构造时初始化默认值，避免空指针
            this.shape = new int[0][0];
            this.color = Color.BLACK;
            this.x = 0;
            this.y = 0;
        }
    }

    private class GamePanel extends JPanel {
        public GamePanel() {
            setPreferredSize(new Dimension(GRID_COLS * BLOCK_SIZE, GRID_ROWS * BLOCK_SIZE));
            setBackground(Color.BLACK);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            for (int i = 0; i < GRID_ROWS; i++) {
                for (int j = 0; j < GRID_COLS; j++) {
                    if (gameGrid[i][j] != 0) {
                        // 修复颜色索引问题，使用正确的方块颜色
                        drawBlock(g2d, j * BLOCK_SIZE, i * BLOCK_SIZE, COLORS[0]);
                    }
                }
            }

            if (currentTetromino != null && !isGameOver) {
                int[][] shape = currentTetromino.shape;
                int x = currentTetromino.x;
                int y = currentTetromino.y;
                Color color = currentTetromino.color;
                for (int i = 0; i < shape.length; i++) {
                    for (int j = 0; j < shape[i].length; j++) {
                        if (shape[i][j] == 1) {
                            int blockX = (x + j) * BLOCK_SIZE;
                            int blockY = (y + i) * BLOCK_SIZE;
                            drawBlock(g2d, blockX, blockY, color);
                        }
                    }
                }
            }

            g2d.setColor(Color.GRAY);
            for (int i = 0; i <= GRID_ROWS; i++) {
                g2d.drawLine(0, i * BLOCK_SIZE, GRID_COLS * BLOCK_SIZE, i * BLOCK_SIZE);
            }
            for (int j = 0; j <= GRID_COLS; j++) {
                g2d.drawLine(j * BLOCK_SIZE, 0, j * BLOCK_SIZE, GRID_ROWS * BLOCK_SIZE);
            }

            if (isGameOver) {
                g2d.setColor(Color.RED);
                g2d.setFont(new Font("微软雅黑", Font.BOLD, 30));
                g2d.drawString("游戏结束", BLOCK_SIZE * 2, BLOCK_SIZE * 10);
            }
        }

        private void drawBlock(Graphics2D g2d, int x, int y, Color color) {
            g2d.setColor(color);
            g2d.fillRoundRect(x + 1, y + 1, BLOCK_SIZE - 2, BLOCK_SIZE - 2, 4, 4);
            g2d.setColor(Color.WHITE);
            g2d.drawRoundRect(x + 1, y + 1, BLOCK_SIZE - 2, BLOCK_SIZE - 2, 4, 4);
        }
    }

    private class PreviewPanel extends JPanel {
        public PreviewPanel() {
            setPreferredSize(new Dimension(PREVIEW_COLS * BLOCK_SIZE, PREVIEW_COLS * BLOCK_SIZE));
            setBackground(Color.LIGHT_GRAY);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            if (nextTetromino != null) {  // 增加非空判断
                int[][] shape = nextTetromino.shape;
                Color color = nextTetromino.color;
                int offsetX = (PREVIEW_COLS - shape[0].length) / 2 * BLOCK_SIZE;
                int offsetY = (PREVIEW_COLS - shape.length) / 2 * BLOCK_SIZE;
                for (int i = 0; i < shape.length; i++) {
                    for (int j = 0; j < shape[i].length; j++) {
                        if (shape[i][j] == 1) {
                            int blockX = offsetX + j * BLOCK_SIZE;
                            int blockY = offsetY + i * BLOCK_SIZE;
                            drawBlock(g2d, blockX, blockY, color);
                        }
                    }
                }
            }
        }

        private void drawBlock(Graphics2D g2d, int x, int y, Color color) {
            g2d.setColor(color);
            g2d.fillRoundRect(x + 1, y + 1, BLOCK_SIZE - 2, BLOCK_SIZE - 2, 4, 4);
            g2d.setColor(Color.WHITE);
            g2d.drawRoundRect(x + 1, y + 1, BLOCK_SIZE - 2, BLOCK_SIZE - 2, 4, 4);
        }
    }

    private class GameKeyListener extends KeyAdapter {
        @Override
        public void keyPressed(KeyEvent e) {
            if (isGameOver) {
                return;
            }
            switch (e.getKeyCode()) {
                case KeyEvent.VK_LEFT:
                    moveLeft();
                    break;
                case KeyEvent.VK_RIGHT:
                    moveRight();
                    break;
                case KeyEvent.VK_DOWN:
                    moveDown();
                    break;
                case KeyEvent.VK_UP:
                    rotate();
                    break;
                case KeyEvent.VK_SPACE:
                    hardDrop();
                    break;
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Game tetrisGame = new Game();
            tetrisGame.startGame();
        });
    }
}