// Ch18_10, 骰子遊戲伺服器（可同時服務多位玩家）
import java.io.*;
import java.net.*;
import java.util.Random;

public class Ch18_10 {
    static final int START_CHIPS = 100;

    public static void main(String[] args) throws IOException {
        ServerSocket svs = new ServerSocket(2525);
        System.out.println("骰子伺服器啟動，等候玩家連線...");
        while (true) {
            Socket s = svs.accept();                  // 等候玩家連線
            System.out.println("玩家加入: " + s.getInetAddress());
            new Thread(() -> serve(s)).start();   // 一位玩家一條執行緒
        }
    }

    static void serve(Socket s) {
        Random rnd = new Random();
        int chips = START_CHIPS;                      // 每位玩家各自的籌碼
        try (BufferedReader in = new BufferedReader(
                 new InputStreamReader(s.getInputStream(), "UTF-8"));
             PrintWriter out = new PrintWriter(new OutputStreamWriter(
                 s.getOutputStream(), "UTF-8"), true)) {
            String cmd;
            while ((cmd = in.readLine()) != null) {   // 讀取玩家指令
                if (cmd.startsWith("ROLL ")) {
                    int bet = parseBet(cmd.substring(5));
                    if (bet < 1 || bet > chips) {     // 金額不合法，不擲骰
                        out.println("ERROR");
                        continue;
                    }
                    int p1 = roll(rnd), p2 = roll(rnd);   // 玩家兩顆
                    int d1 = roll(rnd), d2 = roll(rnd);   // 莊家兩顆
                    String r = judge(p1, p2, d1, d2);
                    if (r.equals("WIN"))       chips += bet;
                    else if (r.equals("LOSE")) chips -= bet;
                    out.println(p1 + "," + p2 + "," + d1 + "," + d2
                                + "," + r + "," + chips);   // 例: 3,5,2,4,WIN,120
                    if (chips == 0) break;            // 輸光，遊戲結束
                } else if (cmd.equals("BYE")) {
                    break;
                }
            }
        } catch (IOException e) {
            System.out.println("連線中斷: " + e.getMessage());
        }
        System.out.println("玩家離開");
    }

    // 判定勝負：豹子勝非豹子；同為豹子或同非豹子則比點數總和
    static String judge(int p1, int p2, int d1, int d2) {
        boolean pPair = (p1 == p2), dPair = (d1 == d2);
        if (pPair != dPair) return pPair ? "WIN" : "LOSE";
        int p = p1 + p2, d = d1 + d2;
        return (p > d) ? "WIN" : (p < d) ? "LOSE" : "TIE";
    }

    static int parseBet(String text) {                // 格式錯誤回傳 0
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    static int roll(Random rnd) { return rnd.nextInt(6) + 1; }   // 1~6 點
}
