package week_04;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.net.Socket;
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
 * Bài 4.2 (F): Form TCP Socket Client - Diffie-Hellman + AES-GCM.
 */
public class frm_socket_Client extends JFrame {

private SocketProtocol.Channel channel;

    private final JTextField txt_host = SwingUiHelper.textField("127.0.0.1", 14);
    private final JTextField txt_port = SwingUiHelper.textField("12345", 6);
    private final JButton btn_connect = SwingUiHelper.button("Connect", new Dimension(110, 30));
    private final JButton btn_disconnect = SwingUiHelper.button("Disconnect", new Dimension(120, 30));
    private final JTextArea txt_message = SwingUiHelper.textArea(3, true);
    private final JButton btn_send = SwingUiHelper.button("Send to Server", new Dimension(160, 30));
    private final JTextArea txt_log = SwingUiHelper.textArea(6, false);
    private final JLabel lbl_status = SwingUiHelper.bodyLabel("Chưa kết nối.");

    public frm_socket_Client() {
        initComponents();
        setLocationRelativeTo(null);
        btn_send.setEnabled(false);
btn_disconnect.setEnabled(false);

    }

    private void initComponents() {
        setTitle("Socket Client - DH + AES-GCM");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout(10, 12));
        root.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        root.add(SwingUiHelper.titleLabel("TCP SOCKET CLIENT (DIFFIE-HELLMAN + AES-GCM)"), BorderLayout.NORTH);

        JPanel center = new JPanel(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 5, 5, 5);
        g.anchor = GridBagConstraints.WEST;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1.0;

        JPanel pTop = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        pTop.add(SwingUiHelper.bodyLabel("Server IP:"));
        pTop.add(txt_host);
        pTop.add(SwingUiHelper.bodyLabel("Port:"));
        pTop.add(txt_port);
        pTop.add(btn_connect);
        pTop.add(btn_disconnect);
        g.gridx = 0; g.gridy = 0;
        center.add(pTop, g);

        g.gridy = 1;
        center.add(SwingUiHelper.bodyLabel("Thông điệp:"), g);

        g.gridy = 2;
        JScrollPane spMsg = new JScrollPane(txt_message);
        spMsg.setPreferredSize(new Dimension(640, 75));
        center.add(spMsg, g);

        g.gridy = 3;
        JPanel pSend = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 2));
        pSend.add(btn_send);
        center.add(pSend, g);

        g.gridy = 4;
        center.add(SwingUiHelper.bodyLabel("Nhật ký phía Client:"), g);

        g.gridy = 5; g.weighty = 1.0; g.fill = GridBagConstraints.BOTH;
        JScrollPane spLog = new JScrollPane(txt_log);
        spLog.setPreferredSize(new Dimension(640, 140));
        center.add(spLog, g);

        root.add(center, BorderLayout.CENTER);
        root.add(lbl_status, BorderLayout.SOUTH);

        setContentPane(root);
        pack();

        btn_connect.addActionListener(e -> btn_connectActionPerformed(e));
        btn_send.addActionListener(e -> btn_sendActionPerformed(e));
        btn_disconnect.addActionListener(e -> btn_disconnectActionPerformed(e));
    }

    private void btn_connectActionPerformed(java.awt.event.ActionEvent evt) {
        try {
    String host = txt_host.getText().trim();
    int port = Integer.parseInt(txt_port.getText().trim());
    Socket socket = new Socket(host, port);
    channel = SocketProtocol.client(socket);
    txt_log.append("Đã kết nối " + host + ":" + port + " | vân tay khóa AES = "
            + channel.keyFingerprint() + "\n");
    btn_connect.setEnabled(false);
    btn_send.setEnabled(true);
    btn_disconnect.setEnabled(true);
    lbl_status.setText("Đã kết nối. " + HistoryDao.tryInsert("Client", "CONNECT " + host + ":" + port, "SUCCESS"));
} catch (Exception ex) {
    HistoryDao.tryInsert("Client", "CONNECT", "FAIL");
    JOptionPane.showMessageDialog(this, "Không kết nối được (Server đã Start chưa?): " + ex.getMessage(),
            "Lỗi", JOptionPane.ERROR_MESSAGE);
}

    }

    private void btn_sendActionPerformed(java.awt.event.ActionEvent evt) {
  String message = txt_message.getText();
if (message.isEmpty()) {
    JOptionPane.showMessageDialog(this, "Hãy nhập thông điệp.");
    return;
}
try {
    String ciphertext = channel.send(message);
    txt_log.append("Đã gửi ciphertext: " + ciphertext + "\n");
    lbl_status.setText("Đã gửi " + message.length() + " ký tự. "
            + HistoryDao.tryInsert("Client", "SEND", "SUCCESS"));
} catch (Exception ex) {
    HistoryDao.tryInsert("Client", "SEND", "FAIL");
    JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
}

    }

    private void btn_disconnectActionPerformed(java.awt.event.ActionEvent evt) {
        try {
    channel.close();
} catch (Exception ex) {
    // bỏ qua lỗi khi đóng
}
channel = null;
txt_log.append("Đã ngắt kết nối.\n");
btn_connect.setEnabled(true);
btn_send.setEnabled(false);
btn_disconnect.setEnabled(false);
lbl_status.setText("Đã ngắt kết nối. " + HistoryDao.tryInsert("Client", "DISCONNECT", "SUCCESS"));

    }

    public static void main(String[] args) {
        SwingUiHelper.launch(frm_socket_Client::new);
    }
}
