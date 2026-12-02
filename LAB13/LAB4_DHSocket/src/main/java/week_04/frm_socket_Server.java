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
import javax.swing.SwingUtilities;

/**
 * Bài 4.2 (E): Form TCP Socket Server - Diffie-Hellman + AES-GCM.
 */
public class frm_socket_Server extends JFrame {

   private ServerWorker worker;

    private final JTextField txt_port = SwingUiHelper.textField("12345", 8);
    private final JButton btn_start = SwingUiHelper.button("Start", new Dimension(100, 30));
    private final JButton btn_stop = SwingUiHelper.button("Stop", new Dimension(100, 30));
    private final JTextArea txt_log = SwingUiHelper.textArea(12, false);
    private final JLabel lbl_status = SwingUiHelper.bodyLabel("Server chưa chạy.");

    public frm_socket_Server() {
        initComponents();
        setLocationRelativeTo(null);
       btn_stop.setEnabled(false);
    }

   private void log(String line) {
    SwingUtilities.invokeLater(() -> txt_log.append(line + "\n"));
}


    private void initComponents() {
        setTitle("Socket Server - DH + AES-GCM");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout(10, 12));
        root.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        root.add(SwingUiHelper.titleLabel("TCP SOCKET SERVER (DIFFIE-HELLMAN + AES-GCM)"), BorderLayout.NORTH);

        JPanel center = new JPanel(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 5, 5, 5);
        g.anchor = GridBagConstraints.WEST;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1.0;

        JPanel pTop = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        pTop.add(SwingUiHelper.bodyLabel("Port:"));
        pTop.add(txt_port);
        pTop.add(btn_start);
        pTop.add(btn_stop);
        g.gridx = 0; g.gridy = 0;
        center.add(pTop, g);

        g.gridy = 1;
        center.add(SwingUiHelper.bodyLabel("Nhật ký: bản mã nhận được và bản rõ sau khi giải mã"), g);

        g.gridy = 2; g.weighty = 1.0; g.fill = GridBagConstraints.BOTH;
        JScrollPane sp = new JScrollPane(txt_log);
        sp.setPreferredSize(new Dimension(640, 260));
        center.add(sp, g);

        root.add(center, BorderLayout.CENTER);
        root.add(lbl_status, BorderLayout.SOUTH);

        setContentPane(root);
        pack();

        btn_start.addActionListener(e -> btn_startActionPerformed(e));
        btn_stop.addActionListener(e -> btn_stopActionPerformed(e));
    }

    private void btn_startActionPerformed(java.awt.event.ActionEvent evt) {
      try {
    int port = Integer.parseInt(txt_port.getText().trim());
    worker = new ServerWorker(port, this::log);
    worker.start();
    btn_start.setEnabled(false);
    btn_stop.setEnabled(true);
    lbl_status.setText("Đang chạy ở cổng " + port + ". "
            + HistoryDao.tryInsert("Server", "START " + port, "SUCCESS"));
} catch (Exception ex) {
    JOptionPane.showMessageDialog(this, "Không mở được cổng: " + ex.getMessage(),
            "Lỗi", JOptionPane.ERROR_MESSAGE);
}

    }

    private void btn_stopActionPerformed(java.awt.event.ActionEvent evt) {
       if (worker != null) {
    worker.stop();
}
btn_start.setEnabled(true);
btn_stop.setEnabled(false);
lbl_status.setText("Đã dừng server. " + HistoryDao.tryInsert("Server", "STOP", "SUCCESS"));

    }

    public static void main(String[] args) {
        SwingUiHelper.launch(frm_socket_Server::new);
    }
}
