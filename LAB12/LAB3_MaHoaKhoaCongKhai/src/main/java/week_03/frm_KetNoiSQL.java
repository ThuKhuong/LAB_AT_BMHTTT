package week_03;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.Arrays;
import java.util.concurrent.ExecutionException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingWorker;

/**
 * Phần 1.5a: Form cấu hình kết nối Microsoft SQL Server (LAB3_MaHoaKhoaCongKhai).
 */
public class frm_KetNoiSQL extends JFrame {

    private final JTextField txt_server = SwingUiHelper.textField("127.0.0.1", 22);
    private final JTextField txt_port = SwingUiHelper.textField("14333", 10);
    private final JTextField txt_database = SwingUiHelper.textField("LAB3_MaHoaKhoaCongKhai", 22);
    private final JTextField txt_user = SwingUiHelper.textField("lab3_user", 22);
    private final JPasswordField txt_password = new JPasswordField(22);
    private final JButton btn_test = SwingUiHelper.button("Test Connection", new Dimension(150, 30));
    private final JButton btn_history = SwingUiHelper.button("Xem lịch sử", new Dimension(130, 30));
    private final JLabel lbl_status = SwingUiHelper.bodyLabel("Chưa kết nối.");

    public frm_KetNoiSQL() {
        initComponents();
        setLocationRelativeTo(null);
    }

    private void initComponents() {
        setTitle("Kết nối Microsoft SQL Server");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        txt_password.setFont(SwingUiHelper.FONT_MONO);
        txt_password.setPreferredSize(new Dimension(txt_password.getPreferredSize().width, 30));

        JPanel root = new JPanel(new BorderLayout(10, 12));
        root.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        root.add(SwingUiHelper.titleLabel("KẾT NỐI MICROSOFT SQL SERVER"), BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 5, 5, 5);
        g.anchor = GridBagConstraints.WEST;

        g.gridx = 0; g.gridy = 0; form.add(SwingUiHelper.bodyLabel("Server:"), g);
        g.gridx = 1; form.add(txt_server, g);

        g.gridx = 0; g.gridy = 1; form.add(SwingUiHelper.bodyLabel("Port:"), g);
        g.gridx = 1; form.add(txt_port, g);

        g.gridx = 0; g.gridy = 2; form.add(SwingUiHelper.bodyLabel("Database:"), g);
        g.gridx = 1; form.add(txt_database, g);

        g.gridx = 0; g.gridy = 3; form.add(SwingUiHelper.bodyLabel("User:"), g);
        g.gridx = 1; form.add(txt_user, g);

        g.gridx = 0; g.gridy = 4; form.add(SwingUiHelper.bodyLabel("Password:"), g);
        g.gridx = 1; form.add(txt_password, g);

        g.gridx = 0; g.gridy = 5; g.gridwidth = 2;
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        btns.add(btn_test);
        btns.add(btn_history);
        form.add(btns, g);

        root.add(form, BorderLayout.CENTER);

        lbl_status.setPreferredSize(new Dimension(450, 40));
        JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 2));
        statusPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, java.awt.Color.LIGHT_GRAY));
        statusPanel.add(lbl_status);
        root.add(statusPanel, BorderLayout.SOUTH);

        setContentPane(root);
        pack();
        setMinimumSize(new Dimension(490, 360));

        btn_test.addActionListener(e -> btn_testActionPerformed(e));
        btn_history.addActionListener(e -> btn_historyActionPerformed(e));
    }

    private void btn_testActionPerformed(java.awt.event.ActionEvent evt) {
        char[] password = txt_password.getPassword();
        try {
            int port = Integer.parseInt(txt_port.getText().trim());
            DbConfig.set(txt_server.getText(), port, txt_database.getText(),
                    txt_user.getText(), password);
        } catch (IllegalArgumentException ex) {
            String message = ex instanceof NumberFormatException
                    ? "Port phải là số nguyên từ 1 đến 65535." : ex.getMessage();
            lbl_status.setText("Thông tin kết nối chưa hợp lệ.");
            JOptionPane.showMessageDialog(this, message, "Kiểm tra cấu hình", JOptionPane.WARNING_MESSAGE);
            return;
        } finally {
            Arrays.fill(password, '\0');
        }

        setConnectionControlsEnabled(false);
        lbl_status.setText("Đang kết nối SQL Server...");
        lbl_status.setToolTipText(null);
        new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() throws Exception {
                return DbConfig.test();
            }

            @Override
            protected void done() {
                setConnectionControlsEnabled(true);
                try {
                    String message = get();
                    lbl_status.setText(message);
                    lbl_status.setToolTipText(message);
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    DbConfig.clear();
                    lbl_status.setText("Đã ngắt kiểm tra kết nối.");
                } catch (ExecutionException ex) {
                    DbConfig.clear();
                    String message = ex.getCause().getMessage();
                    lbl_status.setText("Kết nối thất bại. Kiểm tra cấu hình SQL Server.");
                    lbl_status.setToolTipText(message);
                    JOptionPane.showMessageDialog(frm_KetNoiSQL.this,
                            "Không kết nối được SQL Server:\n" + message,
                            "Lỗi kết nối", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private void setConnectionControlsEnabled(boolean enabled) {
        txt_server.setEnabled(enabled);
        txt_port.setEnabled(enabled);
        txt_database.setEnabled(enabled);
        txt_user.setEnabled(enabled);
        txt_password.setEnabled(enabled);
        btn_test.setEnabled(enabled);
        btn_history.setEnabled(enabled);
    }

    private void btn_historyActionPerformed(java.awt.event.ActionEvent evt) {
        if (!DbConfig.isConfigured()) {
            JOptionPane.showMessageDialog(this, "Hãy Test Connection thành công trước khi xem lịch sử.",
                    "Chưa kết nối", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        new frm_LichSu().setVisible(true);
    }

    public static void main(String[] args) {
        SwingUiHelper.launch(frm_KetNoiSQL::new);
    }
}
