import javax.swing.*;
import java.awt.*;
import java.util.Random;

public class DiceSimulator extends JFrame {
    private static final Color DARK_GREEN = new Color(0, 128, 0);
    private final Random random = new Random();
    private final JLabel statsLabel = new JLabel("已擲 0 次，總和 0，平均 0.00", SwingConstants.CENTER);
    private final JLabel diceLabel = new JLabel("-", SwingConstants.CENTER);
    private int count = 0;  // 擲骰次數
    private int sum = 0;    // 點數總和

    public DiceSimulator() {
        super("骰子模擬器");
        setSize(400, 320);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);  // 視窗置中（需在 setSize 之後）
        setLayout(new BorderLayout());

        diceLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 60));
        diceLabel.setForeground(Color.BLACK);

        // 統計文字放大，上方留白
        statsLabel.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 18));
        statsLabel.setBorder(BorderFactory.createEmptyBorder(16, 10, 8, 10));

        JButton rollButton = new JButton("擲骰子");
        rollButton.addActionListener(e -> roll());

        // 用 JPanel 包住按鈕，避免按鈕被拉成整個視窗寬
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(rollButton);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(8, 0, 16, 0));  // 按鈕區墊高

        add(statsLabel, BorderLayout.NORTH);
        add(diceLabel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void roll() {
        int point = random.nextInt(6) + 1;  // 1 ~ 6
        count++;
        sum += point;

        diceLabel.setText(String.valueOf(point));
        if (point == 6) {
            diceLabel.setForeground(DARK_GREEN);
        } else if (point == 1) {
            diceLabel.setForeground(Color.RED);
        } else {
            diceLabel.setForeground(Color.BLACK);
        }

        double average = (double) sum / count;
        statsLabel.setText(String.format("已擲 %d 次，總和 %d，平均 %.2f", count, sum, average));
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new DiceSimulator().setVisible(true));
    }
}
