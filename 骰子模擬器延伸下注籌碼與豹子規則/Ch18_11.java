// Ch18_11, 骰子遊戲客戶端（Swing 視窗 + Socket）
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.*;
import javax.swing.*;
import javax.swing.plaf.basic.BasicArrowButton;
import javax.swing.plaf.basic.BasicSpinnerUI;

public class Ch18_11 extends JFrame {
    private DicePanel[] dice = new DicePanel[4];  // 0,1 玩家; 2,3 莊家
    private JLabel lblMsg = new JLabel("按「擲骰子」開始", JLabel.CENTER);
    private JLabel lblScore = new JLabel("勝0 敗0 和0", JLabel.CENTER);
    private JButton btnRoll = new JButton("擲骰子");
    private int win, lose, tie;
    private int chips = 100;                      // 以伺服器回傳值為準
    private JLabel lblChips = new JLabel("籌碼: 100", JLabel.CENTER);
    private JSpinner spnBet = new JSpinner(
            new SpinnerNumberModel(10, 1, 100, 1));   // 初值, 最小, 最大, 間隔
    private BufferedReader in;
    private PrintWriter out;

    public Ch18_11(String host) throws IOException {
        super("網路骰子對戰");
        Socket s = new Socket(host, 2525);            // 連上伺服器
        in = new BufferedReader(
                 new InputStreamReader(s.getInputStream(), "UTF-8"));
        out = new PrintWriter(new OutputStreamWriter(
                 s.getOutputStream(), "UTF-8"), true);   // 自動 flush

        JPanel board = new JPanel(new GridLayout(2, 3, 12, 12));
        board.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        Color blue = new Color(30, 110, 200);
        Color red = new Color(210, 60, 50);
        board.add(new JLabel("玩家", JLabel.CENTER));
        board.add(dice[0] = new DicePanel(blue));
        board.add(dice[1] = new DicePanel(blue));
        board.add(new JLabel("莊家", JLabel.CENTER));
        board.add(dice[2] = new DicePanel(red));
        board.add(dice[3] = new DicePanel(red));

        lblMsg.setFont(new Font(Font.DIALOG, Font.BOLD, 20));
        JPanel bottom = new JPanel(new GridLayout(5, 1, 5, 5));
        bottom.setBorder(BorderFactory.createEmptyBorder(0, 15, 15, 15));
        bottom.add(lblMsg);
        bottom.add(lblScore);
        bottom.add(lblChips);
        JPanel betPanel = new JPanel();
        betPanel.add(new JLabel("下注金額"));
        betPanel.add(spnBet);
        bottom.add(betPanel);
        // 換成大箭頭按鈕 (內建箭頭固定 16x16，setPreferredSize 無效)
        spnBet.setUI(new BasicSpinnerUI() {
            protected Component createNextButton() {      // 上箭頭
                Component c = bigArrow(SwingConstants.NORTH);
                installNextButtonListeners(c);            // 保留原本的加值功能
                return c;
            }
            protected Component createPreviousButton() {  // 下箭頭
                Component c = bigArrow(SwingConstants.SOUTH);
                installPreviousButtonListeners(c);
                return c;
            }
        });
        // 下注欄位禁止鍵盤輸入，只能用上下箭頭調整
        JFormattedTextField txtBet =
                ((JSpinner.DefaultEditor) spnBet.getEditor()).getTextField();
        txtBet.setEditable(false);
        txtBet.setBackground(Color.WHITE);        // 避免看起來像停用
        // 放大金額欄位與上下箭頭，方便點按
        txtBet.setFont(new Font(Font.DIALOG, Font.BOLD, 20));
        spnBet.setPreferredSize(new Dimension(140, 48));
        bottom.add(btnRoll);
        add(board, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        btnRoll.addActionListener(e -> roll());
        addWindowListener(new WindowAdapter() {   // 關窗時通知伺服器
            public void windowClosing(WindowEvent e) {
                out.println("BYE");
            }
        });
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        pack();
        setLocationRelativeTo(null);
    }

    private static BasicArrowButton bigArrow(int direction) {
        return new BasicArrowButton(direction) {
            public Dimension getPreferredSize() { return new Dimension(48, 24); }
        };
    }

    private void roll() {
        int bet = (Integer) spnBet.getValue();
        btnRoll.setEnabled(false);
        spnBet.setEnabled(false);                 // 等結果時不可改注
        new SwingWorker<String, Void>() {
            protected String doInBackground() throws Exception {
                out.println("ROLL " + bet);         // 送出擲骰請求與下注金額
                return in.readLine();                 // 等候伺服器回應
            }
            protected void done() {
                try {
                    String reply = get();
                    if (reply.equals("ERROR")) {
                        lblMsg.setText("下注金額不正確");
                        btnRoll.setEnabled(true);
                        spnBet.setEnabled(true);
                        return;
                    }
                    animate(reply.split(","));
                } catch (Exception ex) {
                    lblMsg.setText("與伺服器的連線中斷");
                }
            }
        }.execute();
    }

    private void animate(String[] r) {                // 骰子滾動動畫
        int[] tick = {0};
        Timer t = new Timer(60, e -> {
            for (DicePanel d : dice)
                d.setValue((int) (Math.random() * 6) + 1);
            if (++tick[0] == 12) {
                ((Timer) e.getSource()).stop();
                showResult(r);
            }
        });
        t.start();
    }

    private void showResult(String[] r) {
        for (int i = 0; i < 4; i++)
            dice[i].setValue(Integer.parseInt(r[i]));
        int p = dice[0].getValue() + dice[1].getValue();
        int d = dice[2].getValue() + dice[3].getValue();
        chips = Integer.parseInt(r[5]);
        String msg;
        if (r[4].equals("WIN"))       { win++;  msg = "你贏了！"; }
        else if (r[4].equals("LOSE")) { lose++; msg = "莊家贏！"; }
        else                          { tie++;  msg = "平手！"; }
        String pText = (dice[0].getValue() == dice[1].getValue() ? "豹子" : "") + p;
        String dText = (dice[2].getValue() == dice[3].getValue() ? "豹子" : "") + d;
        lblMsg.setText(msg + " " + pText + " : " + dText);
        lblScore.setText("勝" + win + " 敗" + lose + " 和" + tie);
        lblChips.setText("籌碼: " + chips);
        if (chips == 0) {                         // 輸光，按鈕保持停用
            JOptionPane.showMessageDialog(this, "籌碼輸光了，遊戲結束！");
            return;
        }
        SpinnerNumberModel model = (SpinnerNumberModel) spnBet.getModel();
        model.setMaximum(chips);                  // 下注上限 = 目前籌碼
        if ((Integer) spnBet.getValue() > chips) spnBet.setValue(chips);
        btnRoll.setEnabled(true);
        spnBet.setEnabled(true);
    }

    public static void main(String[] args) {
        String host = (args.length > 0) ? args[0] : "127.0.0.1";
        SwingUtilities.invokeLater(() -> {
            try {
                new Ch18_11(host).setVisible(true);
            } catch (IOException e) {
                JOptionPane.showMessageDialog(null,
                        "無法連線，請先執行 Ch18_10 伺服器");
            }
        });
    }
}

// 骰子面板：用 Graphics 畫出 1~6 點（貼在 Ch18_11.java 最下方）
class DicePanel extends JPanel {
    private int value = 1;
    private Color color;

    DicePanel(Color color) {
        this.color = color;
        setPreferredSize(new Dimension(90, 90));
    }

    void setValue(int v) { value = v; repaint(); }   // 改點數後重畫
    int getValue() { return value; }

    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                            RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth() - 10, h = getHeight() - 10;
        g2.setColor(Color.WHITE);
        g2.fillRoundRect(5, 5, w, h, 20, 20);
        g2.setColor(color);
        g2.setStroke(new BasicStroke(3));
        g2.drawRoundRect(5, 5, w, h, 20, 20);

        int L = 5 + w / 4, M = 5 + w / 2, R = 5 + w * 3 / 4;   // 左中右
        int T = 5 + h / 4, C = 5 + h / 2, B = 5 + h * 3 / 4;   // 上中下
        int[][][] pips = {
            {},
            {{M, C}},
            {{L, T}, {R, B}},
            {{L, T}, {M, C}, {R, B}},
            {{L, T}, {R, T}, {L, B}, {R, B}},
            {{L, T}, {R, T}, {M, C}, {L, B}, {R, B}},
            {{L, T}, {R, T}, {L, C}, {R, C}, {L, B}, {R, B}}
        };
        int rad = w / 10;
        for (int[] p : pips[value])
            g2.fillOval(p[0] - rad, p[1] - rad, rad * 2, rad * 2);
    }
}
