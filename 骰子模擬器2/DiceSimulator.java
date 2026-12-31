import javax.swing.*;
import java.awt.*;
import java.util.Random;

public class DiceSimulator extends JFrame {
    private static final int DURATION_MS = 900;  // 動畫長度
    private static final Color DARK_GREEN = new Color(0, 128, 0);
    private final Random random = new Random();
    private final JLabel statsLabel = new JLabel("已擲 0 次，總和 0，平均 0.00", SwingConstants.CENTER);
    private final DiceLabel diceLabel = new DiceLabel();
    private final JButton rollButton = new JButton("擲骰子");
    private int count = 0;  // 擲骰次數
    private int sum = 0;    // 點數總和

    public DiceSimulator() {
        super("骰子模擬器");
        setSize(400, 320);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);  // 視窗置中（需在 setSize 之後）
        setLayout(new BorderLayout());

        // 統計文字放大，上方留白
        statsLabel.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 18));
        statsLabel.setBorder(BorderFactory.createEmptyBorder(16, 10, 8, 10));

        rollButton.addActionListener(e -> roll());

        // 用 JPanel 包住按鈕，避免按鈕被拉成整個視窗寬
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(rollButton);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(8, 0, 16, 0));  // 按鈕區墊高

        add(statsLabel, BorderLayout.NORTH);
        add(diceLabel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    // 按下按鈕：播放動畫，落地後才更新統計
    private void roll() {
        rollButton.setEnabled(false);  // 動畫中不能重複按
        int point = random.nextInt(6) + 1;  // 1 ~ 6
        long start = System.currentTimeMillis();

        Timer timer = new Timer(15, null);
        int[] frame = {0};
        timer.addActionListener(e -> {
            double t = Math.min(1.0, (System.currentTimeMillis() - start) / (double) DURATION_MS);
            if (t < 1.0) {
                if (frame[0]++ % 5 == 0) {  // 翻滾中快速換點數
                    showPoint(random.nextInt(6) + 1);
                }
                diceLabel.setProgress(t);
            } else {
                timer.stop();
                showPoint(point);
                diceLabel.setProgress(1.0);
                updateStats(point);
                rollButton.setEnabled(true);
            }
        });
        timer.start();
    }

    // 顯示點數並套用顏色
    private void showPoint(int point) {
        diceLabel.setText(String.valueOf(point));
        if (point == 6) {
            diceLabel.setForeground(DARK_GREEN);
        } else if (point == 1) {
            diceLabel.setForeground(Color.RED);
        } else {
            diceLabel.setForeground(Color.BLACK);
        }
    }

    private void updateStats(int point) {
        count++;
        sum += point;
        double average = (double) sum / count;
        statsLabel.setText(String.format("已擲 %d 次，總和 %d，平均 %.2f", count, sum, average));
    }

    // 畫成骰子的 JLabel，支援跳動、旋轉、翻面
    static class DiceLabel extends JLabel {
        private static final int SIZE = 90;  // 骰子邊長
        private double progress = 1.0;       // 0 = 剛擲出，1 = 靜止

        DiceLabel() {
            super("-", SwingConstants.CENTER);
            setFont(new Font(Font.SANS_SERIF, Font.BOLD, 60));
            setForeground(Color.BLACK);
        }

        void setProgress(double progress) {
            this.progress = progress;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // 彈跳高度越來越低，最後回到原位
            double jump = Math.abs(Math.sin(progress * 3 * Math.PI)) * (1 - progress) * 40;
            double angle = (1 - Math.pow(1 - progress, 2)) * 4 * Math.PI;   // 旋轉兩圈，漸漸變慢
            double flip = Math.max(0.15, Math.abs(Math.cos(progress * 5 * Math.PI)));  // 左右壓扁模擬翻面

            int cx = getWidth() / 2;
            int cy = getHeight() / 2;

            // 陰影：跳得越高越小
            int shadow = (int) (SIZE - jump);
            g2.setColor(new Color(0, 0, 0, 40));
            g2.fillOval(cx - shadow / 2, cy + SIZE / 2 + 2, shadow, 10);

            g2.translate(cx, cy - jump);
            g2.rotate(angle);
            g2.scale(flip, 1);

            g2.setColor(Color.WHITE);
            g2.fillRoundRect(-SIZE / 2, -SIZE / 2, SIZE, SIZE, 22, 22);
            g2.setColor(Color.GRAY);
            g2.setStroke(new BasicStroke(2));
            g2.drawRoundRect(-SIZE / 2, -SIZE / 2, SIZE, SIZE, 22, 22);

            g2.setFont(getFont());
            g2.setColor(getForeground());
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(getText(), -fm.stringWidth(getText()) / 2, (fm.getAscent() - fm.getDescent()) / 2);
            g2.dispose();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new DiceSimulator().setVisible(true));
    }
}
