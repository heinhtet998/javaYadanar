package foundation;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.util.Date;

public class MiniRegisterApp extends JFrame {

    // Product data
    private final String[] productNames = {"Apple", "Bread", "Milk", "Water", "Juice"};
    private final int[] productPrices = {150, 200, 250, 120, 180};
    private final JTextField[] quantityFields = new JTextField[5];
    private final JLabel[] subtotalLabels = new JLabel[5];

    // UI Components
    private JLabel subtotalLabel, taxLabel, totalLabel;
    private JTextField paymentField;
    private JButton calculateBtn, checkoutBtn, clearBtn, discountBtn;
    private JComboBox<String> paymentMethodCombo;
    private JCheckBox discountCheckBox;

    // Data
    private int subtotal = 0;
    private int tax = 0;
    private int total = 0;
    private int change = 0;
    private boolean isDiscounted = false;
    private double discountRate = 0.10;

    public MiniRegisterApp() {
        setTitle("ミニレジアプリ - Mini Register");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        setSize(700, 600);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        mainPanel.add(createProductPanel(), BorderLayout.CENTER);
        mainPanel.add(createBottomPanel(), BorderLayout.SOUTH);

        add(mainPanel);
        setVisible(true);
    }

    private JPanel createProductPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(new TitledBorder("商品入力 - Product Input"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(new JLabel("商品名"), gbc);
        gbc.gridx = 1;
        panel.add(new JLabel("単価 (円)"), gbc);
        gbc.gridx = 2;
        panel.add(new JLabel("数量"), gbc);
        gbc.gridx = 3;
        panel.add(new JLabel("小計 (円)"), gbc);

        for (int i = 0; i < productNames.length; i++) {
            gbc.gridx = 0;
            gbc.gridy = i + 1;
            panel.add(new JLabel(productNames[i]), gbc);

            gbc.gridx = 1;
            panel.add(new JLabel(String.valueOf(productPrices[i])), gbc);

            gbc.gridx = 2;
            quantityFields[i] = new JTextField("0", 5);
            quantityFields[i].setHorizontalAlignment(JTextField.RIGHT);
            panel.add(quantityFields[i], gbc);

            gbc.gridx = 3;
            subtotalLabels[i] = new JLabel("0");
            subtotalLabels[i].setHorizontalAlignment(SwingConstants.RIGHT);
            panel.add(subtotalLabels[i], gbc);
        }

        return panel;
    }

    private JPanel createBottomPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new TitledBorder("会計 - Checkout"));

        JPanel summaryPanel = new JPanel(new GridLayout(6, 2, 10, 5));
        summaryPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        summaryPanel.add(new JLabel("小計:"));
        subtotalLabel = new JLabel("0 円");
        subtotalLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        summaryPanel.add(subtotalLabel);

        summaryPanel.add(new JLabel("消費税 (10%):"));
        taxLabel = new JLabel("0 円");
        taxLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        summaryPanel.add(taxLabel);

        summaryPanel.add(new JLabel("合計:"));
        totalLabel = new JLabel("0 円");
        totalLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        summaryPanel.add(totalLabel);

        summaryPanel.add(new JLabel("割引 (10% OFF):"));
        discountCheckBox = new JCheckBox("適用");
        discountCheckBox.setHorizontalAlignment(SwingConstants.RIGHT);
        summaryPanel.add(discountCheckBox);

        summaryPanel.add(new JLabel("預かり金:"));
        paymentField = new JTextField(10);
        paymentField.setHorizontalAlignment(JTextField.RIGHT);
        summaryPanel.add(paymentField);

        summaryPanel.add(new JLabel("おつり:"));
        JLabel changeLabel = new JLabel("0 円");
        changeLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        changeLabel.setName("changeLabel");
        summaryPanel.add(changeLabel);

        JPanel buttonPanel = new JPanel(new GridLayout(5, 1, 5, 5));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        calculateBtn = new JButton("計算する");
        checkoutBtn = new JButton("会計する");
        clearBtn = new JButton("クリア");
        discountBtn = new JButton("割引適用 (10% OFF)");

        JPanel paymentMethodPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        paymentMethodPanel.add(new JLabel("支払い方法:"));
        paymentMethodCombo = new JComboBox<>(new String[]{"Cash (現金)", "Credit Card (クレジット)", "QR Payment (QR決済)"});
        paymentMethodPanel.add(paymentMethodCombo);

        buttonPanel.add(calculateBtn);
        buttonPanel.add(discountBtn);
        buttonPanel.add(checkoutBtn);
        buttonPanel.add(clearBtn);
        buttonPanel.add(paymentMethodPanel);

        calculateBtn.addActionListener(new CalculateAction());
        checkoutBtn.addActionListener(new CheckoutAction(changeLabel));
        clearBtn.addActionListener(new ClearAction());
        discountBtn.addActionListener(new DiscountAction());
        discountCheckBox.addActionListener(e -> {
            isDiscounted = discountCheckBox.isSelected();
            calculateTotal();
        });

        panel.add(summaryPanel, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.EAST);

        return panel;
    }

    private class CalculateAction implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            boolean valid = true;
            subtotal = 0;

            for (int i = 0; i < productNames.length; i++) {
                try {
                    String text = quantityFields[i].getText().trim();
                    if (text.isEmpty()) text = "0";
                    int qty = Integer.parseInt(text);
                    if (qty < 0) {
                        JOptionPane.showMessageDialog(MiniRegisterApp.this,
                                productNames[i] + ": 0以上の数字を入力してください。",
                                "入力エラー", JOptionPane.ERROR_MESSAGE);
                        valid = false;
                        break;
                    }
                    int itemSubtotal = productPrices[i] * qty;
                    subtotalLabels[i].setText(String.valueOf(itemSubtotal));
                    subtotal += itemSubtotal;
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(MiniRegisterApp.this,
                            productNames[i] + ": 数字を入力してください。",
                            "入力エラー", JOptionPane.ERROR_MESSAGE);
                    valid = false;
                    break;
                }
            }

            if (valid) {
                calculateTotal();
            }
        }
    }

    private void calculateTotal() {
        tax = (int) Math.floor(subtotal * 0.10);
        total = subtotal + tax;

        if (isDiscounted) {
            int discountAmount = (int) Math.floor(total * discountRate);
            total = total - discountAmount;
        }

        subtotalLabel.setText(subtotal + " 円");
        taxLabel.setText(tax + " 円");
        totalLabel.setText(total + " 円");
    }

    private class DiscountAction implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            if (subtotal == 0 && total == 0) {
                JOptionPane.showMessageDialog(MiniRegisterApp.this,
                        "先に「計算する」ボタンを押してください。",
                        "割引エラー", JOptionPane.WARNING_MESSAGE);
                return;
            }
            isDiscounted = !isDiscounted;
            discountCheckBox.setSelected(isDiscounted);
            calculateTotal();
            JOptionPane.showMessageDialog(MiniRegisterApp.this,
                    isDiscounted ? "10% OFF が適用されました。" : "割引が解除されました。",
                    "割引", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private class CheckoutAction implements ActionListener {
        private final JLabel changeLabel;

        public CheckoutAction(JLabel changeLabel) {
            this.changeLabel = changeLabel;
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            if (total == 0) {
                JOptionPane.showMessageDialog(MiniRegisterApp.this,
                        "先に「計算する」ボタンを押してください。",
                        "会計エラー", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try {
                String paymentText = paymentField.getText().trim();
                if (paymentText.isEmpty()) {
                    JOptionPane.showMessageDialog(MiniRegisterApp.this,
                            "預かり金を入力してください。",
                            "入力エラー", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                int payment = Integer.parseInt(paymentText);

                if (payment < total) {
                    int shortage = total - payment;
                    JOptionPane.showMessageDialog(MiniRegisterApp.this,
                            "お金が足りません。\nあと " + shortage + " 円必要です。",
                            "支払いエラー", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                change = payment - total;
                changeLabel.setText(change + " 円");
                showReceipt(payment);

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(MiniRegisterApp.this,
                        "預かり金には数字を入力してください。",
                        "入力エラー", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void showReceipt(int payment) {
        StringBuilder receipt = new StringBuilder();
        receipt.append("------ RECEIPT ------\n");
        receipt.append(new SimpleDateFormat("yyyy/MM/dd HH:mm:ss").format(new Date())).append("\n");
        receipt.append("---------------------\n");

        boolean hasItems = false;
        for (int i = 0; i < productNames.length; i++) {
            try {
                int qty = Integer.parseInt(quantityFields[i].getText().trim());
                if (qty > 0) {
                    receipt.append(productNames[i]).append("\n");
                    receipt.append(productPrices[i]).append(" 円 × ").append(qty).append(" 個 = ")
                            .append(productPrices[i] * qty).append(" 円\n\n");
                    hasItems = true;
                }
            } catch (NumberFormatException ignored) {
            }
        }

        if (!hasItems) {
            receipt.append("(商品なし)\n\n");
        }

        receipt.append("---------------------\n");
        receipt.append("小計: ").append(subtotal).append(" 円\n");
        receipt.append("消費税: ").append(tax).append(" 円\n");
        if (isDiscounted) {
            receipt.append("割引 (10% OFF): 適用\n");
        }
        receipt.append("合計: ").append(total).append(" 円\n");
        receipt.append("預かり金: ").append(payment).append(" 円\n");
        receipt.append("おつり: ").append(change).append(" 円\n");
        receipt.append("支払い方法: ").append(paymentMethodCombo.getSelectedItem()).append("\n");
        receipt.append("---------------------\n");
        receipt.append("Thank you!\n");

        JTextArea textArea = new JTextArea(receipt.toString());
        textArea.setEditable(false);
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(400, 500));

        int option = JOptionPane.showConfirmDialog(this,
                scrollPane,
                "レシート - Receipt",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);

        if (option == JOptionPane.OK_OPTION) {
            saveReceiptToFile(receipt.toString());
        }
    }

    private void saveReceiptToFile(String receipt) {
        try (PrintWriter writer = new PrintWriter(new FileWriter("receipt_" +
                new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date()) + ".txt"))) {
            writer.print(receipt);
            JOptionPane.showMessageDialog(this,
                    "レシートをファイルに保存しました。",
                    "保存完了", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "レシートの保存に失敗しました: " + ex.getMessage(),
                    "エラー", JOptionPane.ERROR_MESSAGE);
        }
    }

    private class ClearAction implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            for (JTextField field : quantityFields) {
                field.setText("0");
            }

            for (JLabel label : subtotalLabels) {
                label.setText("0");
            }

            subtotal = 0;
            tax = 0;
            total = 0;
            change = 0;
            isDiscounted = false;
            discountCheckBox.setSelected(false);

            subtotalLabel.setText("0 円");
            taxLabel.setText("0 円");
            totalLabel.setText("0 円");

            paymentField.setText("");

            for (Component comp : getContentPane().getComponents()) {
                if (comp instanceof JPanel) {
                    findAndUpdateChangeLabel((JPanel) comp, "0 円");
                }
            }
        }

        private void findAndUpdateChangeLabel(JPanel panel, String text) {
            for (Component comp : panel.getComponents()) {
                if (comp instanceof JLabel && "changeLabel".equals(comp.getName())) {
                    ((JLabel) comp).setText(text);
                } else if (comp instanceof JPanel) {
                    findAndUpdateChangeLabel((JPanel) comp, text);
                }
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }
            new MiniRegisterApp();
        });
    }
}