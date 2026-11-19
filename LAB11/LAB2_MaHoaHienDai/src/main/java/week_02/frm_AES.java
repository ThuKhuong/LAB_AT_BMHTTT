package week_02;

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
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

/**
 * Bài 2.3: AES-256 GCM tích hợp Đăng ký, Đăng nhập và SQL Server.
 */
public class frm_AES extends JFrame {

   /** Tên người dùng đã Login thành công; null = chưa đăng nhập. */
private String currentUser = null;


    private final JTextField txt_username = SwingUiHelper.textField("sinhvien01", 18);
    private final JPasswordField txt_password = new JPasswordField(18);
    private final JButton btn_sql = SwingUiHelper.button("Kết nối SQL Server", new Dimension(170, 30));
    private final JButton btn_register = SwingUiHelper.button("Register", new Dimension(110, 30));
    private final JButton btn_login = SwingUiHelper.button("Login", new Dimension(110, 30));
    private final JTextField txt_ticket = SwingUiHelper.textField("", 32);

    private final JTextArea txt_plaintext = SwingUiHelper.textArea(3, true);
    private final JTextField txt_key = SwingUiHelper.textField("", 24);
    private final JTextArea txt_ciphertext = SwingUiHelper.textArea(3, true);
    private final JButton btn_encrypt = SwingUiHelper.button("Encrypt", new Dimension(100, 30));
    private final JButton btn_decrypt = SwingUiHelper.button("Decrypt", new Dimension(100, 30));
    private final JButton btn_save = SwingUiHelper.button("Save File", new Dimension(120, 30));
    private final JButton btn_open = SwingUiHelper.button("Open File", new Dimension(120, 30));
    private final JLabel lbl_status = SwingUiHelper.bodyLabel("Sẵn sàng.");

    public frm_AES() {
        initComponents();
        setLocationRelativeTo(null);
    }

    private void initComponents() {
        setTitle("AES Cipher - Register / Login");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        txt_password.setFont(SwingUiHelper.FONT_MONO);
        txt_password.setPreferredSize(new Dimension(txt_password.getPreferredSize().width, 30));
        txt_ticket.setEditable(false);

        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));
        root.add(SwingUiHelper.titleLabel("AES-GCM - ĐĂNG KÝ / ĐĂNG NHẬP (SQL SERVER)"), BorderLayout.NORTH);

        JPanel center = new JPanel(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 4, 4, 4);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1.0;
        int row = 0;

        JPanel pnlUser = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        pnlUser.add(SwingUiHelper.bodyLabel("Username:"));
        pnlUser.add(txt_username);
        center.add(pnlUser, g);

        g.gridy = ++row;
        JPanel pnlPass = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        pnlPass.add(SwingUiHelper.bodyLabel("Password:"));
        pnlPass.add(txt_password);
        pnlPass.add(SwingUiHelper.bodyLabel("(ít nhất 8 ký tự)"));
        center.add(pnlPass, g);

        g.gridy = ++row;
        JPanel pnlAuthBtns = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        pnlAuthBtns.add(btn_sql);
        pnlAuthBtns.add(btn_register);
        pnlAuthBtns.add(btn_login);
        center.add(pnlAuthBtns, g);

        g.gridy = ++row;
        JPanel pnlTicket = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        pnlTicket.add(SwingUiHelper.bodyLabel("Ticket:"));
        pnlTicket.add(txt_ticket);
        center.add(pnlTicket, g);

        g.gridy = ++row;
        center.add(SwingUiHelper.bodyLabel("Plaintext:"), g);
        g.gridy = ++row;
        center.add(new JScrollPane(txt_plaintext), g);

        g.gridy = ++row;
        JPanel pnlKey = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        pnlKey.add(SwingUiHelper.bodyLabel("Key AES:"));
        pnlKey.add(txt_key);
        pnlKey.add(SwingUiHelper.bodyLabel("Mật khẩu để tạo khóa AES-256"));
        center.add(pnlKey, g);

        g.gridy = ++row;
        center.add(SwingUiHelper.bodyLabel("Ciphertext:"), g);
        g.gridy = ++row;
        center.add(new JScrollPane(txt_ciphertext), g);

        g.gridy = ++row;
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        actions.add(btn_encrypt);
        actions.add(btn_decrypt);
        actions.add(btn_save);
        actions.add(btn_open);
        center.add(actions, g);

        root.add(center, BorderLayout.CENTER);

        JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 2));
        statusPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, java.awt.Color.LIGHT_GRAY));
        statusPanel.add(lbl_status);
        root.add(statusPanel, BorderLayout.SOUTH);

        setContentPane(root);
        pack();
        setMinimumSize(new Dimension(640, 620));

        btn_sql.addActionListener(e -> btn_sqlActionPerformed());
        btn_register.addActionListener(e -> btn_registerActionPerformed());
        btn_login.addActionListener(e -> btn_loginActionPerformed());
        btn_encrypt.addActionListener(e -> btn_encryptActionPerformed());
        btn_decrypt.addActionListener(e -> btn_decryptActionPerformed());
        btn_save.addActionListener(e -> btn_saveActionPerformed());
        btn_open.addActionListener(e -> btn_openActionPerformed());
    }

    private void btn_sqlActionPerformed() {
        new frm_KetNoiSQL().setVisible(true);
    }

    private void btn_registerActionPerformed() {
        try {
    String user = txt_username.getText().trim();
    UserDao.register(user, txt_password.getPassword());
    HistoryDao.tryInsert("AES", "REGISTER", user, 0, 0);
    lbl_status.setText("Register thành công: " + user + ". Bấm Login để đăng nhập.");
} catch (IllegalArgumentException ex) {
    JOptionPane.showMessageDialog(this, ex.getMessage(),
            "Dữ liệu không hợp lệ", JOptionPane.ERROR_MESSAGE);
} catch (java.sql.SQLException ex) {
    JOptionPane.showMessageDialog(this, "Lỗi SQL Server: " + ex.getMessage(),
            "Lỗi SQL Server", JOptionPane.ERROR_MESSAGE);
}

    }

    private void btn_loginActionPerformed() {
       try {
    String user = txt_username.getText().trim();
    if (UserDao.login(user, txt_password.getPassword())) {
        currentUser = user;
        txt_ticket.setText(UserDao.newTicket());
        HistoryDao.tryInsert("AES", "LOGIN", user, 0, 0);
        lbl_status.setText("Login thành công: " + user + ". Có thể dùng Encrypt/Decrypt.");
    } else {
        currentUser = null;
        txt_ticket.setText("");
        JOptionPane.showMessageDialog(this, "Sai username hoặc mật khẩu.",
                "Login thất bại", JOptionPane.ERROR_MESSAGE);
    }
} catch (java.sql.SQLException ex) {
    JOptionPane.showMessageDialog(this, "Lỗi SQL Server: " + ex.getMessage(),
            "Lỗi SQL Server", JOptionPane.ERROR_MESSAGE);
}

    }

    private void btn_encryptActionPerformed() {
        if (currentUser == null) {
    JOptionPane.showMessageDialog(this, "Hãy Login trước khi dùng AES.");
    return;
}
String plaintext = txt_plaintext.getText();
if (plaintext.isEmpty()) {
    JOptionPane.showMessageDialog(this, "Hãy nhập Plaintext trước khi mã hóa.");
    return;
}
try {
    String ciphertext = AESCipher.encrypt(plaintext, txt_key.getText());
    txt_ciphertext.setText(ciphertext);
    lbl_status.setText("<html>Đã mã hóa AES. " + HistoryDao.tryInsert("AES", "ENCRYPT", currentUser,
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
       if (currentUser == null) {
    JOptionPane.showMessageDialog(this, "Hãy Login trước khi dùng AES.");
    return;
}
String ciphertext = txt_ciphertext.getText();
if (ciphertext.isEmpty()) {
    JOptionPane.showMessageDialog(this, "Hãy nhập Ciphertext trước khi giải mã.");
    return;
}
try {
    String plaintext = AESCipher.decrypt(ciphertext, txt_key.getText());
    txt_plaintext.setText(plaintext);
    lbl_status.setText("<html>Đã giải mã AES. " + HistoryDao.tryInsert("AES", "DECRYPT", currentUser,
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
        String path = FileTextIO.saveText(this, txt_ciphertext, "aes_ciphertext.txt");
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
        SwingUiHelper.launch(frm_AES::new);
    }
}
