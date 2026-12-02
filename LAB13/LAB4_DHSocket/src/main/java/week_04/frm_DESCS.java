package week_04;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

/**
 * Bài 4.1 (D): Form DESCS - Mã hóa DES bằng khóa chung Diffie-Hellman.
 */
public class frm_DESCS extends JFrame {

    private final JTextField txt_key = SwingUiHelper.textField("", 20);
    private final JButton btn_alicekey = SwingUiHelper.button("Open Alice's Key", new Dimension(160, 30));
    private final JButton btn_bobkey = SwingUiHelper.button("Open Bob's Key", new Dimension(160, 30));
    private final JTextArea txt_plaintext = SwingUiHelper.textArea(3, true);
    private final JTextArea txt_ciphertext = SwingUiHelper.textArea(3, true);
    private final JButton btn_encrypt = SwingUiHelper.button("Encrypt", new Dimension(100, 30));
    private final JButton btn_decrypt = SwingUiHelper.button("Decrypt", new Dimension(100, 30));
    private final JButton btn_save = SwingUiHelper.button("Save to File", new Dimension(130, 30));
    private final JButton btn_open = SwingUiHelper.button("Open File", new Dimension(120, 30));
    private final JLabel lbl_status = SwingUiHelper.bodyLabel("Bấm Open Alice's Key hoặc Open Bob's Key.");

    public frm_DESCS() {
        initComponents();
        setLocationRelativeTo(null);
    }

    private void initComponents() {
        setTitle("DESCS - DES với khóa Diffie-Hellman");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout(10, 12));
        root.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        root.add(SwingUiHelper.titleLabel("MÃ HÓA DES BẰNG KHÓA CHUNG DIFFIE-HELLMAN"), BorderLayout.NORTH);

        JPanel center = new JPanel(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 5, 5, 5);
        g.anchor = GridBagConstraints.NORTHWEST;
        g.fill = GridBagConstraints.HORIZONTAL;

        g.gridx = 0; g.gridy = 0; g.weightx = 0;
        center.add(SwingUiHelper.bodyLabel("Key (HEX):"), g);
        JPanel pKey = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        pKey.add(txt_key);
        pKey.add(btn_alicekey);
        pKey.add(btn_bobkey);
        g.gridx = 1; g.weightx = 1.0;
        center.add(pKey, g);

        g.gridx = 0; g.gridy = 1; g.weightx = 0;
        center.add(SwingUiHelper.bodyLabel("Plaintext:"), g);
        g.gridx = 1; g.weightx = 1.0;
        JScrollPane sp1 = new JScrollPane(txt_plaintext);
        sp1.setPreferredSize(new Dimension(580, 75));
        center.add(sp1, g);

        g.gridx = 0; g.gridy = 2; g.weightx = 0;
        center.add(SwingUiHelper.bodyLabel("Ciphertext:"), g);
        g.gridx = 1; g.weightx = 1.0;
        JScrollPane sp2 = new JScrollPane(txt_ciphertext);
        sp2.setPreferredSize(new Dimension(580, 75));
        center.add(sp2, g);

        g.gridx = 1; g.gridy = 3;
        JPanel pBtns = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 2));
        pBtns.add(btn_encrypt);
        pBtns.add(btn_decrypt);
        pBtns.add(btn_save);
        pBtns.add(btn_open);
        center.add(pBtns, g);

        root.add(center, BorderLayout.CENTER);
        root.add(lbl_status, BorderLayout.SOUTH);

        setContentPane(root);
        pack();

        btn_alicekey.addActionListener(e -> btn_alicekeyActionPerformed(e));
        btn_bobkey.addActionListener(e -> btn_bobkeyActionPerformed(e));
        btn_encrypt.addActionListener(e -> btn_encryptActionPerformed(e));
        btn_decrypt.addActionListener(e -> btn_decryptActionPerformed(e));
        btn_save.addActionListener(e -> btn_saveActionPerformed(e));
        btn_open.addActionListener(e -> btn_openActionPerformed(e));
    }

    private void btn_alicekeyActionPerformed(java.awt.event.ActionEvent evt) {
        try {
    txt_key.setText(LocalExchange.loadText("A.txt"));
    lbl_status.setText("Đã nạp khóa DES của Alice từ A.txt.");
} catch (Exception ex) {
    JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
}

    }

    private void btn_bobkeyActionPerformed(java.awt.event.ActionEvent evt) {
    try {
    txt_key.setText(LocalExchange.loadText("B.txt"));
    lbl_status.setText("Đã nạp khóa DES của Bob từ B.txt.");
} catch (Exception ex) {
    JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
}

    }

    private void btn_encryptActionPerformed(java.awt.event.ActionEvent evt) {
       String plaintext = txt_plaintext.getText();
try {
    txt_ciphertext.setText(CryptoUtil.encryptDes(plaintext, txt_key.getText()));
    lbl_status.setText("Đã mã hóa DES. " + HistoryDao.tryInsert("DESCS", "ENCRYPT", "SUCCESS"));
} catch (Exception ex) {
    HistoryDao.tryInsert("DESCS", "ENCRYPT", "FAIL");
    JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
}

    }

    private void btn_decryptActionPerformed(java.awt.event.ActionEvent evt) {
       try {
    txt_plaintext.setText(CryptoUtil.decryptDes(txt_ciphertext.getText(), txt_key.getText()));
    lbl_status.setText("Đã giải mã DES. " + HistoryDao.tryInsert("DESCS", "DECRYPT", "SUCCESS"));
} catch (Exception ex) {
    HistoryDao.tryInsert("DESCS", "DECRYPT", "FAIL");
    JOptionPane.showMessageDialog(this, "Giải mã thất bại (sai khóa hoặc bản mã hỏng): " + ex.getMessage(),
            "Lỗi", JOptionPane.ERROR_MESSAGE);
}

    }

    private void btn_saveActionPerformed(java.awt.event.ActionEvent evt) {
       String path = FileTextIO.saveText(this, txt_ciphertext, "descs_ciphertext.txt");
if (path != null) {
    lbl_status.setText("Đã lưu: " + path);
}

    }

    private void btn_openActionPerformed(java.awt.event.ActionEvent evt) {
        String path = FileTextIO.openText(this, txt_ciphertext);
if (path != null) {
    lbl_status.setText("Đã mở: " + path);
}

    }

    public static void main(String[] args) {
        SwingUiHelper.launch(frm_DESCS::new);
    }
}
