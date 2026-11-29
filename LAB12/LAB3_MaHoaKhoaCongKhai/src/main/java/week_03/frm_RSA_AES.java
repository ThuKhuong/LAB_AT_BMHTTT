package week_03;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingWorker;

/**
 * Bài 3.4: Hệ mã lai RSA + AES-256-GCM cho văn bản dài.
 */
public class frm_RSA_AES extends JFrame {

    private final RSA_AES_Cipher hybrid = new RSA_AES_Cipher();

    private final JTextArea txt_public = SwingUiHelper.textArea(2, false);
    private final JTextArea txt_private = SwingUiHelper.textArea(2, false);
    private final JButton btn_generate = SwingUiHelper.button("Generate Keys", new Dimension(140, 30));
    private final JButton btn_savekeys = SwingUiHelper.button("Save Keys", new Dimension(120, 30));
    private final JButton btn_loadkeys = SwingUiHelper.button("Load Keys", new Dimension(120, 30));
    private final JTextArea txt_plaintext = SwingUiHelper.textArea(3, true);
    private final JTextArea txt_ciphertext = SwingUiHelper.textArea(3, true);
    private final JButton btn_encrypt = SwingUiHelper.button("Encrypt", new Dimension(110, 30));
    private final JButton btn_decrypt = SwingUiHelper.button("Decrypt", new Dimension(110, 30));
    private final JButton btn_tamper = SwingUiHelper.button("Sửa 1 ký tự bản mã", new Dimension(180, 30));
    private final JLabel lbl_status = SwingUiHelper.bodyLabel("Bấm Generate Keys hoặc Load Keys.");

    public frm_RSA_AES() {
        initComponents();
        setLocationRelativeTo(null);
    }

    private void showKeys() {
        txt_public.setText(hybrid.getPublicKeyBase64());
        txt_private.setText(hybrid.getPrivateKeyBase64());
        txt_public.setCaretPosition(0);
        txt_private.setCaretPosition(0);
    }

    private void setBusy(boolean busy) {
        for (JButton button : new JButton[]{btn_generate, btn_savekeys, btn_loadkeys,
                btn_encrypt, btn_decrypt, btn_tamper}) {
            button.setEnabled(!busy);
        }
        txt_plaintext.setEditable(!busy);
        txt_ciphertext.setEditable(!busy);
    }

    private <T> void runTask(String progress, String errorTitle, Callable<T> task, Consumer<T> onSuccess) {
        setBusy(true);
        lbl_status.setText(progress);
        lbl_status.setToolTipText(null);
        new SwingWorker<T, Void>() {
            @Override
            protected T doInBackground() throws Exception {
                return task.call();
            }

            @Override
            protected void done() {
                setBusy(false);
                try {
                    onSuccess.accept(get());
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    lbl_status.setText("Đã ngắt thao tác.");
                } catch (ExecutionException ex) {
                    String message = ex.getCause().getMessage();
                    lbl_status.setText(errorTitle);
                    lbl_status.setToolTipText(message);
                    JOptionPane.showMessageDialog(frm_RSA_AES.this, errorTitle + "\n" + message,
                            "Lỗi RSA + AES", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private record CryptoResult(String text, String history) {
    }

    private void processText(boolean encrypt) {
        String input = encrypt ? txt_plaintext.getText() : txt_ciphertext.getText();
        if (encrypt ? input.isEmpty() : input.isBlank()) {
            JOptionPane.showMessageDialog(this, encrypt
                    ? "Hãy nhập Plaintext trước khi mã hóa." : "Hãy nhập Ciphertext trước khi giải mã.");
            return;
        }
        if (txt_public.getText().isBlank() || (!encrypt && txt_private.getText().isBlank())) {
            JOptionPane.showMessageDialog(this, encrypt
                    ? "Hãy Generate Keys hoặc Load Keys trước khi mã hóa."
                    : "Cần nạp khóa riêng RSA để giải mã.");
            return;
        }
        String operation = encrypt ? "ENCRYPT" : "DECRYPT";
        runTask(encrypt ? "Đang mã hóa RSA + AES..." : "Đang giải mã RSA + AES...",
                encrypt ? "Mã hóa RSA + AES thất bại."
                        : "Giải mã thất bại: sai khóa riêng hoặc bản mã bị sửa/không hợp lệ.",
                () -> {
                    String result;
                    try {
                        result = encrypt ? hybrid.encrypt(input) : hybrid.decrypt(input);
                    } catch (Exception ex) {
                        HistoryDao.tryInsert("RSA-AES", operation, input.length(), false);
                        throw ex;
                    }
                    return new CryptoResult(result,
                            HistoryDao.tryInsert("RSA-AES", operation, input.length(), true));
                }, result -> {
                    JTextArea output = encrypt ? txt_ciphertext : txt_plaintext;
                    output.setText(result.text());
                    output.setCaretPosition(0);
                    String status = (encrypt ? "Đã mã hóa RSA + AES. " : "Đã giải mã RSA + AES. ")
                            + result.history();
                    lbl_status.setText(status);
                    lbl_status.setToolTipText(status);
                });
    }

    private void initComponents() {
        setTitle("RSA + AES Cipher");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout(10, 12));
        root.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        root.add(SwingUiHelper.titleLabel("HỆ MÃ LAI RSA + AES-GCM (VĂN BẢN DÀI)"), BorderLayout.NORTH);

        JPanel center = new JPanel(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 5, 4, 5);
        g.anchor = GridBagConstraints.NORTHWEST;
        g.fill = GridBagConstraints.HORIZONTAL;

        int row = 0;
        g.gridx = 0; g.gridy = row; g.weightx = 0;
        center.add(SwingUiHelper.bodyLabel("Public Key (RSA):"), g);
        g.gridx = 1; g.weightx = 1.0;
        JScrollPane spPub = new JScrollPane(txt_public);
        spPub.setPreferredSize(new Dimension(600, 50));
        center.add(spPub, g);

        g.gridx = 0; g.gridy = ++row; g.weightx = 0;
        center.add(SwingUiHelper.bodyLabel("Private Key (RSA):"), g);
        g.gridx = 1; g.weightx = 1.0;
        JScrollPane spPriv = new JScrollPane(txt_private);
        spPriv.setPreferredSize(new Dimension(600, 50));
        center.add(spPriv, g);

        g.gridx = 1; g.gridy = ++row;
        JPanel pnlKeyBtns = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 2));
        pnlKeyBtns.add(btn_generate);
        pnlKeyBtns.add(btn_savekeys);
        pnlKeyBtns.add(btn_loadkeys);
        center.add(pnlKeyBtns, g);

        g.gridx = 0; g.gridy = ++row; g.weightx = 0;
        center.add(SwingUiHelper.bodyLabel("Plaintext (văn bản dài):"), g);
        g.gridx = 1; g.weightx = 1.0;
        JScrollPane spPlain = new JScrollPane(txt_plaintext);
        spPlain.setPreferredSize(new Dimension(600, 75));
        center.add(spPlain, g);

        g.gridx = 0; g.gridy = ++row; g.weightx = 0;
        center.add(SwingUiHelper.bodyLabel("Ciphertext (Key+IV+Cipher):"), g);
        g.gridx = 1; g.weightx = 1.0;
        JScrollPane spCipher = new JScrollPane(txt_ciphertext);
        spCipher.setPreferredSize(new Dimension(600, 95));
        center.add(spCipher, g);

        g.gridx = 1; g.gridy = ++row;
        JPanel pnlCipherBtns = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 2));
        pnlCipherBtns.add(btn_encrypt);
        pnlCipherBtns.add(btn_decrypt);
        pnlCipherBtns.add(btn_tamper);
        center.add(pnlCipherBtns, g);

        root.add(center, BorderLayout.CENTER);
        root.add(lbl_status, BorderLayout.SOUTH);

        setContentPane(root);
        pack();

        btn_generate.addActionListener(e -> btn_generateActionPerformed(e));
        btn_savekeys.addActionListener(e -> btn_savekeysActionPerformed(e));
        btn_loadkeys.addActionListener(e -> btn_loadkeysActionPerformed(e));
        btn_encrypt.addActionListener(e -> btn_encryptActionPerformed(e));
        btn_decrypt.addActionListener(e -> btn_decryptActionPerformed(e));
        btn_tamper.addActionListener(e -> btn_tamperActionPerformed(e));
    }

    private void btn_generateActionPerformed(java.awt.event.ActionEvent evt) {
        runTask("Đang tạo cặp khóa RSA-2048...", "Không tạo được khóa RSA.",
                () -> {
                    hybrid.generateKeys();
                    return null;
                }, ignored -> {
                    showKeys();
                    lbl_status.setText("Đã tạo cặp khóa RSA-2048. Bản mã cũ cần đúng khóa riêng cũ để giải mã.");
                });
    }

    private void btn_savekeysActionPerformed(java.awt.event.ActionEvent evt) {
        if (txt_public.getText().isBlank()) {
            JOptionPane.showMessageDialog(this, "Chưa có khóa để lưu. Hãy Generate Keys hoặc Load Keys.");
            return;
        }
        String content = CryptoSupport.toKeyFile(txt_public.getText(), txt_private.getText());
        String path = FileTextIO.saveString(this, content, "rsa_aes_keys.txt");
        if (path != null) {
            lbl_status.setText("Đã lưu khóa vào: " + path);
            lbl_status.setToolTipText(path);
        }
    }

    private void btn_loadkeysActionPerformed(java.awt.event.ActionEvent evt) {
        String content = FileTextIO.openString(this);
        if (content == null) {
            return;
        }
        try {
            String[] keys = CryptoSupport.fromKeyFile(content);
            hybrid.loadKeys(keys[0], keys[1]);
            showKeys();
            lbl_status.setText(keys[1].isBlank()
                    ? "Đã nạp khóa công khai: có thể mã hóa, cần khóa riêng để giải mã."
                    : "Đã nạp cặp khóa RSA từ tệp.");
        } catch (Exception ex) {
            lbl_status.setText("Không nạp được khóa RSA.");
            JOptionPane.showMessageDialog(this, "Tệp khóa không hợp lệ: " + ex.getMessage(),
                    "Lỗi nạp khóa", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void btn_encryptActionPerformed(java.awt.event.ActionEvent evt) {
        processText(true);
    }

    private void btn_decryptActionPerformed(java.awt.event.ActionEvent evt) {
        processText(false);
    }

    private void btn_tamperActionPerformed(java.awt.event.ActionEvent evt) {
        String ciphertext = txt_ciphertext.getText().replaceAll("\\s+", "");
        try {
            if (ciphertext.length() < 4 || CryptoSupport.unb64(ciphertext).length < 284) {
                throw new IllegalArgumentException("Hãy mã hóa văn bản trước khi thử sửa bản mã.");
            }
            // Ký tự đầu nhóm Base64 cuối nằm trong tag GCM, tránh sửa phần bọc khóa RSA.
            int index = ciphertext.length() - 4;
            char replaced = ciphertext.charAt(index) == 'A' ? 'B' : 'A';
            txt_ciphertext.setText(ciphertext.substring(0, index) + replaced + ciphertext.substring(index + 1));
            lbl_status.setText("Đã sửa 1 ký tự bản mã. Bấm Decrypt để kiểm tra phát hiện sửa đổi.");
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Không sửa được bản mã", JOptionPane.WARNING_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUiHelper.launch(frm_RSA_AES::new);
    }
}
