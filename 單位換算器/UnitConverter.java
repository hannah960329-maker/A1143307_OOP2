import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class UnitConverter extends JFrame {

    private static final String[] TYPES = {"長度", "重量", "溫度"};

    private static final String[][] UNITS = {
        {"公尺", "公分", "英吋", "英尺"},
        {"公斤", "公克", "磅", "盎司"},
        {"攝氏", "華氏", "克氏"}
    };

    // 每個單位等於多少基準單位（長度：公尺；重量：公斤），順序同 UNITS
    private static final double[][] FACTORS = {
        {1.0, 0.01, 0.0254, 0.3048},
        {1.0, 0.001, 0.45359237, 0.028349523125}
    };

    private static final int TEMPERATURE = 2;

    private final JComboBox<String> typeBox = new JComboBox<>(TYPES);
    private final JTextField fromField = new JTextField();
    private final JTextField toField = new JTextField();
    private final JComboBox<String> fromUnit = new JComboBox<>();
    private final JComboBox<String> toUnit = new JComboBox<>();
    private final JButton convertButton = new JButton("換算");

    public UnitConverter() {
        super("單位換算器");
        setSize(480, 280);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel content = new JPanel(new BorderLayout(10, 0));
        content.setBorder(new EmptyBorder(15, 20, 15, 20));
        setContentPane(content);

        // NORTH：換算類型
        content.add(typeBox, BorderLayout.NORTH);

        // CENTER：兩列，每列一個輸入框 + 一個單位選單
        JPanel center = new JPanel(new GridLayout(2, 1));
        center.add(createRow(fromField, fromUnit));
        center.add(createRow(toField, toUnit));
        content.add(center, BorderLayout.CENTER);
        toField.setEditable(false);

        // SOUTH：換算按鈕
        JPanel south = new JPanel(); // 預設 FlowLayout：按鈕維持自然寬度並置中
        south.add(convertButton);
        content.add(south, BorderLayout.SOUTH);

        typeBox.addActionListener(e -> updateUnits());
        fromUnit.addActionListener(e -> toField.setText(""));
        toUnit.addActionListener(e -> toField.setText(""));
        convertButton.addActionListener(e -> convert());
        fromField.addActionListener(e -> convert()); // 按 Enter 也可換算

        updateUnits();
    }

    private JPanel createRow(JTextField field, JComboBox<String> unitBox) {
        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setBorder(new EmptyBorder(18, 0, 18, 0));
        unitBox.setPreferredSize(new Dimension(120, 30));
        field.setFont(field.getFont().deriveFont(18f));
        row.add(field, BorderLayout.CENTER);
        row.add(unitBox, BorderLayout.EAST);
        return row;
    }

    /** 切換換算類型時，更新兩個單位選單 */
    private void updateUnits() {
        String[] units = UNITS[typeBox.getSelectedIndex()];
        fromUnit.setModel(new DefaultComboBoxModel<>(units));
        toUnit.setModel(new DefaultComboBoxModel<>(units));
        toUnit.setSelectedIndex(1);
        fromField.setText("");
        toField.setText("");
    }

    private void convert() {
        double value;
        try {
            value = Double.parseDouble(fromField.getText().trim());
            if (!Double.isFinite(value)) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException ex) {
            showError("請輸入有效的數字");
            return;
        }

        int type = typeBox.getSelectedIndex();
        int from = fromUnit.getSelectedIndex();
        int to = toUnit.getSelectedIndex();
        double result;

        if (type == TEMPERATURE) {
            double celsius = toCelsius(value, from);
            if (celsius < -273.15 - 1e-9) {
                showError("溫度不可低於絕對零度");
                return;
            }
            result = fromCelsius(celsius, to);
        } else {
            if (value < 0) {
                showError(TYPES[type] + "不可為負數");
                return;
            }
            result = value * FACTORS[type][from] / FACTORS[type][to];
        }

        toField.setText(format(result));
    }

    // 溫度單位索引：0 = 攝氏、1 = 華氏、2 = 克氏
    private static double toCelsius(double v, int unit) {
        switch (unit) {
            case 1:  return (v - 32) * 5 / 9;
            case 2:  return v - 273.15;
            default: return v;
        }
    }

    private static double fromCelsius(double c, int unit) {
        switch (unit) {
            case 1:  return c * 9 / 5 + 32;
            case 2:  return c + 273.15;
            default: return c;
        }
    }

    /** 取 10 位有效數字並去掉多餘的 0 */
    private static String format(double v) {
        if (!Double.isFinite(v)) {
            return "超出範圍";
        }
        if (Math.abs(v) < 1e-9) {
            return "0";
        }
        return new java.math.BigDecimal(v)
                .round(new java.math.MathContext(10))
                .stripTrailingZeros()
                .toPlainString();
    }

    private void showError(String message) {
        toField.setText("");
        JOptionPane.showMessageDialog(this, message, "輸入錯誤", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new UnitConverter().setVisible(true));
    }
}
