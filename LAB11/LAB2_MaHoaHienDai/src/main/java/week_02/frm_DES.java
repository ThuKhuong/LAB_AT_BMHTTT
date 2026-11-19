package week_02;

import java.awt.Dimension;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

/**
 * Bài 2.1: Giao diện Mật mã DES (CBC).
 */
public class frm_DES extends JFrame {

    private final JTextArea txt_plaintext = SwingUiHelper.textArea(3, true);
    private final JTextField txt_key = SwingUiHelper.textField("12345678", 22);
    private final JTextArea txt_ciphertext = SwingUiHelper.textArea(3, true);
    private final JButton btn_encrypt = SwingUiHelper.button("Encrypt", new Dimension(100, 30));
    private final JButton btn_decrypt = SwingUiHelper.button("Decrypt", new Dimension(100, 30));
    private final JButton btn_save = SwingUiHelper.button("Save File", new Dimension(120, 30));
    private final JButton btn_open = SwingUiHelper.button("Open File", new Dimension(120, 30));
    private final JLabel lbl_status = SwingUiHelper.bodyLabel("Sẵn sàng.");

    public frm_DES() {
        initComponents();
        setLocationRelativeTo(null);
    }

    private void initComponents() {
        SwingUiHelper.buildBasicCipherForm(
                this,
                "DES Cipher",
                "MẬT MÃ DES",
                "12345678",
                "Đúng 8 ký tự không dấu (8 byte)",
                txt_plaintext, txt_key, txt_ciphertext,
                btn_encrypt, btn_decrypt, btn_open, btn_save, lbl_status,
                null, null);

        btn_encrypt.addActionListener(e -> btn_encryptActionPerformed());
        btn_decrypt.addActionListener(e -> btn_decryptActionPerformed());
        btn_save.addActionListener(e -> btn_saveActionPerformed());
        btn_open.addActionListener(e -> btn_openActionPerformed());
    }

    private void btn_encryptActionPerformed() {
        String plaintext = txt_plaintext.getText();
if (plaintext.isEmpty()) {
    JOptionPane.showMessageDialog(this, "Hãy nhập Plaintext trước khi mã hóa.");
    return;
}
try {
    String ciphertext = DESCipher.encrypt(plaintext, txt_key.getText());
    txt_ciphertext.setText(ciphertext);
    lbl_status.setText("<html>Đã mã hóa DES. " + HistoryDao.tryInsert("DES", "ENCRYPT", null,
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
    String plaintext = DESCipher.decrypt(ciphertext, txt_key.getText());
    txt_plaintext.setText(plaintext);
    lbl_status.setText("<html>Đã giải mã DES. " + HistoryDao.tryInsert("DES", "DECRYPT", null,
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
        String path = FileTextIO.saveText(this, txt_ciphertext, "des_ciphertext.txt");
if (path != null) {
    lbl_status.setText("Đã lưu tệp: " + path);
}

    }

    private void btn_openActionPerformed() {
        String path = FileTextIO.openText(this, txt_ciphertext);
if (path != null) {
    lbl_status.setText("Đã mở tệp: " + path);
}

    }

    public static void main(String[] args) {
        SwingUiHelper.launch(frm_DES::new);
    }
}
