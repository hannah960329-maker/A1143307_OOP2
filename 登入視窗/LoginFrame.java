import javax.swing.*;
import java.awt.*;
import java.util.Arrays;

public class LoginFrame extends JFrame {

    // 示範用的固定帳密，實際應用請改為查詢資料庫並比對雜湊值
    private static final String VALID_USER = "admin";
    private static final char[] VALID_PASS = "1234".toCharArray();

    private final JTextField userField = new JTextField(15);
    private final JPasswordField passField = new JPasswordField(15);
    private final JButton loginButton = new JButton("登入");

    public LoginFrame() {
        super("登入");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.anchor = GridBagConstraints.WEST;

        c.gridx = 0; c.gridy = 0;
        form.add(new JLabel("帳號："), c);
        c.gridx = 1;
        form.add(userField, c);

        c.gridx = 0; c.gridy = 1;
        form.add(new JLabel("密碼："), c);
        c.gridx = 1;
        form.add(passField, c);

        JPanel buttons = new JPanel();
        buttons.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));
        buttons.add(loginButton);

        add(form, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);

        // 按鈕或在密碼欄按 Enter 都會觸發登入
        loginButton.addActionListener(e -> doLogin());
        getRootPane().setDefaultButton(loginButton);

        pack();
        setResizable(false);
        setLocationRelativeTo(null); // 置中
    }

    private void doLogin() {
        String user = userField.getText().trim();
        char[] pass = passField.getPassword();

        // 防呆：帳號或密碼未輸入時直接提示，不進行比對
        if (user.isEmpty()) {
            Arrays.fill(pass, '\0');
            JOptionPane.showMessageDialog(this, "請輸入帳號。",
                    "提示", JOptionPane.WARNING_MESSAGE);
            userField.requestFocusInWindow();
            return;
        }
        if (pass.length == 0) {
            JOptionPane.showMessageDialog(this, "請輸入密碼。",
                    "提示", JOptionPane.WARNING_MESSAGE);
            passField.requestFocusInWindow();
            return;
        }

        boolean ok = VALID_USER.equals(user) && Arrays.equals(VALID_PASS, pass);
        Arrays.fill(pass, '\0'); // 用完清除記憶體中的密碼

        if (ok) {
            JOptionPane.showMessageDialog(this, "登入成功！歡迎，" + user,
                    "成功", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "帳號或密碼錯誤，請再試一次。",
                    "登入失敗", JOptionPane.ERROR_MESSAGE);
            passField.setText("");
            passField.requestFocusInWindow();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
