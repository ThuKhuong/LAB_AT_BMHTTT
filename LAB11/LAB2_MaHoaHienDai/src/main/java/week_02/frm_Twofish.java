package week_02;

import java.awt.Dimension;
import java.awt.FlowLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.JTextField;

/**
 * Bài 2.5: Giao diện Mật mã Twofish (CBC) dùng thư viện BouncyCastle.
 */
public class frm_Twofish extends JFrame {

    private final JTextArea txt_plaintext = SwingUiHelper.textArea(3, true);
    private final JTextField txt_key = SwingUiHelper.textField("Twofish@Lab2", 24);
    private final JTextField txt_iv = SwingUiHelper.textField("", 30);
    private final JButton btn_iv = SwingUiHelper.button("Generate IV", new Dimension(130, 30));
    private final JTextArea txt_ciphertext = SwingUiHelper.textArea(3, true);
    private final JButton btn_encrypt = SwingUiHelper.button("Encrypt", new Dimension(100, 30));
    private final JButton btn_decrypt = SwingUiHelper.button("Decrypt", new Dimension(100, 30));
    private final JButton btn_save = SwingUiHelper.button("Save File", new Dimension(120, 30));
    private final JButton btn_open = SwingUiHelper.button("Open File", new Dimension(120, 30));
    private final JLabel lbl_status = SwingUiHelper.bodyLabel("Sẵn sàng.");

    public frm_Twofish() {
        initComponents();
        setLocationRelativeTo(null);
    }

    private void initComponents() {
        JPanel pnlIv = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        pnlIv.add(SwingUiHelper.bodyLabel("IV (HEX):"));
        pnlIv.add(txt_iv);
        pnlIv.add(btn_iv);

        SwingUiHelper.buildBasicCipherForm(
                this,
                "Twofish Cipher",
                "MẬT MÃ TWOFISH (CBC)",
                "Twofish@Lab2",
                "Mật khẩu bất kỳ (khóa = SHA-256)",
                txt_plaintext, txt_key, txt_ciphertext,
                btn_encrypt, btn_decrypt, btn_open, btn_save, lbl_status,
                null, pnlIv);

        btn_iv.addActionListener(e -> btn_ivActionPerformed());
        btn_encrypt.addActionListener(e -> btn_encryptActionPerformed());
        btn_decrypt.addActionListener(e -> btn_decryptActionPerformed());
        btn_save.addActionListener(e -> btn_saveActionPerformed());
        btn_open.addActionListener(e -> btn_openActionPerformed());
    }

    private void btn_ivActionPerformed() {
        txt_iv.setText(TwofishCipher.newIv());
lbl_status.setText("Đã tạo IV ngẫu nhiên 16 byte. Giữ nguyên IV này để giải mã.");

    }

    private void btn_encryptActionPerformed() {
        String plaintext = txt_plaintext.getText();
if (plaintext.isEmpty()) {
    JOptionPane.showMessageDialog(this, "Hãy nhập Plaintext trước khi mã hóa.");
    return;
}
try {
    String ciphertext = TwofishCipher.encrypt(plaintext, txt_key.getText(), txt_iv.getText());
    txt_ciphertext.setText(ciphertext);
    lbl_status.setText("<html>Đã mã hóa Twofish. " + HistoryDao.tryInsert("Twofish", "ENCRYPT", null,
            plaintext.length(), ciphertext.length()) + "</html>");
} catch (IllegalArgumentException ex) {
    JOptionPane.showMessageDialog(this, ex.getMessage(),
            "Dữ liệu không hợp lệ", JOptionPane.ERROR_MESSAGE);
} catch (Exception ex) {
    JOptionPane.showMessageDialog(this, "Mã hóa thất bại:\n" + ex.getMessage(),
            "Lỗi", JOptionPane.ERROR_MESSAGE);
}

    }

    private void btn_decryptActionPerformed() {
        String ciphertext = txt_ciphertext.getText();
if (ciphertext.isEmpty()) {
    JOptionPane.showMessageDialog(this, "Hãy nhập Ciphertext trước khi giải mã.");
    return;
}
try {
    String plaintext = TwofishCipher.decrypt(ciphertext, txt_key.getText(), txt_iv.getText());
    txt_plaintext.setText(plaintext);
    lbl_status.setText("<html>Đã giải mã Twofish. " + HistoryDao.tryInsert("Twofish", "DECRYPT", null,
            ciphertext.length(), plaintext.length()) + "</html>");
} catch (IllegalArgumentException ex) {
    JOptionPane.showMessageDialog(this, ex.getMessage(),
            "Dữ liệu không hợp lệ", JOptionPane.ERROR_MESSAGE);
} catch (Exception ex) {
    JOptionPane.showMessageDialog(this, "Giải mã thất bại: sai Key hoặc bản mã bị sửa.\n" + ex.getMessage(),
            "Lỗi", JOptionPane.ERROR_MESSAGE);
}

    }

    private void btn_saveActionPerformed() {
        if (txt_ciphertext.getText().isBlank()) {
    JOptionPane.showMessageDialog(this, "Chưa có bản mã để lưu.");
    return;
}
String content = TwofishCipher.toFile(txt_iv.getText(), txt_ciphertext.getText());
String path = FileTextIO.saveString(this, content, "twofish_ciphertext.txt");
if (path != null) {
    lbl_status.setText("Đã lưu IV + bản mã vào: " + path);
}

    }

    private void btn_openActionPerformed() {
       String content = FileTextIO.openString(this);
if (content == null) {
    return;
}
try {
    String[] parts = TwofishCipher.fromFile(content);
    txt_iv.setText(parts[0]);
    txt_ciphertext.setText(parts[1]);
    lbl_status.setText("Đã mở tệp, khôi phục IV và bản mã. Nhập đúng Key rồi bấm Decrypt.");
} catch (IllegalArgumentException ex) {
    JOptionPane.showMessageDialog(this, ex.getMessage(),
            "Tệp không hợp lệ", JOptionPane.ERROR_MESSAGE);
}

    }

    public static void main(String[] args) {
        SwingUiHelper.launch(frm_Twofish::new);
    }
}
