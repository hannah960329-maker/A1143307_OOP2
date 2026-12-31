import javax.swing.*;
import java.awt.*;

public class MyHouse extends JPanel {

    public MyHouse() {
        setPreferredSize(new Dimension(500, 400));   // 畫布 500x400
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        // 開啟反鋸齒，讓斜線和圓邊更平滑
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                            RenderingHints.VALUE_ANTIALIAS_ON);

        // 1. 天空與草地
        g.setColor(new Color(135, 206, 235));
        g.fillRect(0, 0, 500, 200);
        g.setColor(new Color(80, 180, 70));
        g.fillRect(0, 200, 500, 200);

        // 2. 太陽與光芒
        int sunX = 70, sunY = 70, r = 30;            // 圓心與半徑
        g.setColor(Color.YELLOW);
        g.fillOval(sunX - r, sunY - r, r * 2, r * 2);
        // 光芒加粗為 4px，線頭為圓角
        g2.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (int i = 0; i < 12; i++) {
            double angle = Math.toRadians(i * 30);   // 每 30 度一條
            int x1 = sunX + (int) (38 * Math.cos(angle));
            int y1 = sunY + (int) (38 * Math.sin(angle));
            int x2 = sunX + (int) (55 * Math.cos(angle));
            int y2 = sunY + (int) (55 * Math.sin(angle));
            g.drawLine(x1, y1, x2, y2);
        }
        g2.setStroke(new BasicStroke(1f));           // 還原成細線

        // 3. 雲朵（兩朵）
        drawCloud(g, 175, 45);
        drawCloud(g, 370, 70);

        // 4. 房屋主體
        g.setColor(new Color(255, 228, 181));
        g.fillRect(150, 200, 220, 130);
        g.setColor(Color.BLACK);
        g.drawRect(150, 200, 220, 130);

        // 5. 屋頂（只用 drawLine）
        // 先由上到下畫橫線，把三角形內部填成淺咖啡色
        g.setColor(new Color(181, 136, 99));
        for (int y = 120; y <= 200; y++) {
            int half = 130 * (y - 120) / 80;         // 這一列寬度的一半
            g.drawLine(260 - half, y, 260 + half, y);
        }
        // 再用三條線段畫深咖啡色外框
        g.setColor(new Color(110, 70, 45));
        g.drawLine(130, 200, 260, 120);              // 左斜邊
        g.drawLine(260, 120, 390, 200);              // 右斜邊
        g.drawLine(130, 200, 390, 200);              // 底邊

        // 6. 門與門把
        g.setColor(new Color(139, 69, 19));
        g.fillRoundRect(235, 260, 50, 70, 12, 12);
        g.setColor(Color.YELLOW);
        g.fillOval(272, 295, 7, 7);

        // 7. 窗戶（兩扇）
        drawWindow(g, 172, 225);
        drawWindow(g, 303, 225);

        // 8. 簽名：白色粗體，靠右下角對齊
        String sign = "A1143307 譚羽涵";
        g.setFont(g.getFont().deriveFont(Font.BOLD, 16f));
        FontMetrics fm = g.getFontMetrics();         // 要在 setFont 之後取得
        int signX = 500 - fm.stringWidth(sign) - 10; // 距右邊界 10px
        g.setColor(Color.WHITE);
        g.drawString(sign, signX, 385);
    }

    // 用 4 個重疊的白色橢圓組成一朵雲
    private void drawCloud(Graphics g, int x, int y) {
        g.setColor(Color.WHITE);
        g.fillOval(x, y, 50, 35);
        g.fillOval(x + 25, y - 15, 50, 45);
        g.fillOval(x + 55, y, 45, 35);
        g.fillOval(x + 25, y + 8, 50, 32);
    }

    // 畫一扇 45x45 的窗戶，(x, y) 為左上角
    private void drawWindow(Graphics g, int x, int y) {
        g.setColor(new Color(200, 240, 255));
        g.fillRect(x, y, 45, 45);
        g.setColor(Color.BLACK);
        g.drawRect(x, y, 45, 45);
        g.drawLine(x + 22, y, x + 22, y + 45);       // 直線
        g.drawLine(x, y + 22, x + 45, y + 22);       // 橫線
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("我的小房子");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.add(new MyHouse());
            frame.pack();                            // 讓畫布剛好是 500x400
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
