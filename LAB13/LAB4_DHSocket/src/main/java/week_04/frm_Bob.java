package week_04;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.security.KeyPair;
import java.security.PublicKey;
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
 * Bài 4.1 (B): Form Bob - Trao đổi khóa Diffie-Hellman (dùng cùng p, g của Alice).
 */
public class frm_Bob extends JFrame {

    private KeyPair myKeys;   // cặp khóa DH của Bob
private PublicKey peerKey; // khóa công khai của Alice
private byte[] secret;     // bí mật chung


    private final JButton btn_generate = SwingUiHelper.button("Bob's Key Generate", new Dimension(200, 30));
    private final JTextArea txt_mykey = SwingUiHelper.textArea(2, false);
    private final JButton btn_display = SwingUiHelper.button("Alice's Key Display", new Dimension(200, 30));
    private final JTextArea txt_peerkey = SwingUiHelper.textArea(2, false);
    private final JButton btn_secret = SwingUiHelper.button("Make Secret Key", new Dimension(200, 30));
    private final JTextArea txt_secret = SwingUiHelper.textArea(2, false);
    private final JTextField txt_fingerprint = SwingUiHelper.textField("", 20);
    private final JButton btn_encryptkey = SwingUiHelper.button("Encrypt Secret Key", new Dimension(200, 30));
    private final JTextField txt_deskey = SwingUiHelper.textField("", 20);
    private final JLabel lbl_status = SwingUiHelper.bodyLabel("Sẵn sàng.");

    public frm_Bob() {
        initComponents();
        setLocationRelativeTo(null);
    }

    private void initComponents() {
        setTitle("Bob - Diffie-Hellman");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        txt_fingerprint.setEditable(false);
        txt_deskey.setEditable(false);

        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));
        root.add(SwingUiHelper.titleLabel("BOB - TRAO ĐỔI KHÓA DIFFIE-HELLMAN"), BorderLayout.NORTH);

        JPanel center = new JPanel(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 5, 4, 5);
        g.anchor = GridBagConstraints.NORTHWEST;
        g.fill = GridBagConstraints.HORIZONTAL;
        int row = 0;

        JPanel p1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        p1.add(btn_generate);
        p1.add(SwingUiHelper.bodyLabel("-> lưu data_lab4\\B.pub"));
        g.gridx = 0; g.gridy = row; g.gridwidth = 2; g.weightx = 1.0;
        center.add(p1, g);

        g.gridwidth = 1;
        g.gridx = 0; g.gridy = ++row; g.weightx = 0;
        center.add(SwingUiHelper.bodyLabel("Bob public key:"), g);
        g.gridx = 1; g.weightx = 1.0;
        JScrollPane sp1 = new JScrollPane(txt_mykey);
        sp1.setPreferredSize(new Dimension(560, 48));
        center.add(sp1, g);

        JPanel p2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        p2.add(btn_display);
        p2.add(SwingUiHelper.bodyLabel("<- đọc data_lab4\\A.pub"));
        g.gridx = 0; g.gridy = ++row; g.gridwidth = 2; g.weightx = 1.0;
        center.add(p2, g);

        g.gridwidth = 1;
        g.gridx = 0; g.gridy = ++row; g.weightx = 0;
        center.add(SwingUiHelper.bodyLabel("Alice public key:"), g);
        g.gridx = 1; g.weightx = 1.0;
        JScrollPane sp2 = new JScrollPane(txt_peerkey);
        sp2.setPreferredSize(new Dimension(560, 48));
        center.add(sp2, g);

        JPanel p3 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        p3.add(btn_secret);
        g.gridx = 0; g.gridy = ++row; g.gridwidth = 2; g.weightx = 1.0;
        center.add(p3, g);

        g.gridwidth = 1;
        g.gridx = 0; g.gridy = ++row; g.weightx = 0;
        center.add(SwingUiHelper.bodyLabel("Shared secret:"), g);
        g.gridx = 1; g.weightx = 1.0;
        JScrollPane sp3 = new JScrollPane(txt_secret);
        sp3.setPreferredSize(new Dimension(560, 48));
        center.add(sp3, g);

        g.gridx = 0; g.gridy = ++row; g.weightx = 0;
        center.add(SwingUiHelper.bodyLabel("Vân tay SHA-256:"), g);
        JPanel pFp = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        pFp.add(txt_fingerprint);
        pFp.add(SwingUiHelper.bodyLabel("(so sánh với form bên kia: phải giống nhau)"));
        g.gridx = 1; g.weightx = 1.0;
        center.add(pFp, g);

        JPanel p4 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        p4.add(btn_encryptkey);
        p4.add(SwingUiHelper.bodyLabel("-> tạo khóa DES, lưu data_lab4\\B.txt"));
        g.gridx = 0; g.gridy = ++row; g.gridwidth = 2; g.weightx = 1.0;
        center.add(p4, g);

        g.gridwidth = 1;
        g.gridx = 0; g.gridy = ++row; g.weightx = 0;
        center.add(SwingUiHelper.bodyLabel("Khóa DES (HEX):"), g);
        JPanel pDes = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        pDes.add(txt_deskey);
        g.gridx = 1; g.weightx = 1.0;
        center.add(pDes, g);

        root.add(center, BorderLayout.CENTER);
        lbl_status.setPreferredSize(new Dimension(660, 36));
        root.add(lbl_status, BorderLayout.SOUTH);

        setContentPane(root);
        pack();

        btn_generate.addActionListener(e -> btn_generateActionPerformed(e));
        btn_display.addActionListener(e -> btn_displayActionPerformed(e));
        btn_secret.addActionListener(e -> btn_secretActionPerformed(e));
        btn_encryptkey.addActionListener(e -> btn_encryptkeyActionPerformed(e));
    }

    private void btn_generateActionPerformed(java.awt.event.ActionEvent evt) {
        try {
    PublicKey aliceKey = LocalExchange.loadPublicKey("A.pub");
    myKeys = CryptoUtil.generateDhKeyPair(aliceKey); // Bob dùng CÙNG p, g của Alice
    LocalExchange.savePublicKey("B.pub", myKeys.getPublic());
    txt_mykey.setText(CryptoUtil.toBase64(myKeys.getPublic().getEncoded()));
    txt_mykey.setCaretPosition(0);
    secret = null;
    txt_secret.setText("");
    txt_fingerprint.setText("");
    txt_deskey.setText("");
    lbl_status.setText("<html>Đã tạo khóa Bob, lưu " + LocalExchange.path("B.pub") + " "
            + HistoryDao.tryInsert("Bob", "GENERATE_KEY", "SUCCESS") + "</html>");
} catch (Exception ex) {
    HistoryDao.tryInsert("Bob", "GENERATE_KEY", "FAIL");
    JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
}

    }

    private void btn_displayActionPerformed(java.awt.event.ActionEvent evt) {
       try {
    peerKey = LocalExchange.loadPublicKey("A.pub");
    txt_peerkey.setText(CryptoUtil.toBase64(peerKey.getEncoded()));
    txt_peerkey.setCaretPosition(0);
    lbl_status.setText("Đã đọc khóa công khai của Alice. "
            + HistoryDao.tryInsert("Bob", "READ_A.PUB", "SUCCESS"));
} catch (Exception ex) {
    HistoryDao.tryInsert("Bob", "READ_A.PUB", "FAIL");
    JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
}

    }

    private void btn_secretActionPerformed(java.awt.event.ActionEvent evt) {
       if (myKeys == null || peerKey == null) {
    JOptionPane.showMessageDialog(this, "Cần bấm Bob's Key Generate và Alice's Key Display trước.");
    return;
}
try {
    secret = CryptoUtil.sharedSecret(myKeys.getPrivate(), peerKey);
    txt_secret.setText(CryptoUtil.toHex(secret));
    txt_secret.setCaretPosition(0);
    txt_fingerprint.setText(CryptoUtil.fingerprint(secret));
    lbl_status.setText("Bí mật chung " + secret.length + " byte. "
            + HistoryDao.tryInsert("Bob", "MAKE_SECRET", "SUCCESS"));
} catch (Exception ex) {
    HistoryDao.tryInsert("Bob", "MAKE_SECRET", "FAIL");
    JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
}

    }

    private void btn_encryptkeyActionPerformed(java.awt.event.ActionEvent evt) {
        if (secret == null) {
    JOptionPane.showMessageDialog(this, "Hãy bấm Make Secret Key trước.");
    return;
}
try {
    String desKey = CryptoUtil.toHex(CryptoUtil.deriveDesKey(secret));
    LocalExchange.saveText("B.txt", desKey);
    txt_deskey.setText(desKey);
    lbl_status.setText("<html>Đã lưu khóa DES vào " + LocalExchange.path("B.txt") + " "
            + HistoryDao.tryInsert("Bob", "SAVE_B.TXT", "SUCCESS") + "</html>");
} catch (Exception ex) {
    HistoryDao.tryInsert("Bob", "SAVE_B.TXT", "FAIL");
    JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
}
    }

    public static void main(String[] args) {
        SwingUiHelper.launch(frm_Bob::new);
    }
}
