package week_04;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Bước 9: Menu chính LAB 4 - Diffie-Hellman và TCP Socket.
 */
public class frm_Menu extends JFrame {

    private final JButton btn_alice = SwingUiHelper.button("4.1 Alice", new Dimension(200, 32));
    private final JButton btn_bob = SwingUiHelper.button("4.1 Bob", new Dimension(200, 32));
    private final JButton btn_descs = SwingUiHelper.button("4.1 DESCS", new Dimension(200, 32));
    private final JButton btn_server = SwingUiHelper.button("4.2 Socket Server", new Dimension(200, 32));
    private final JButton btn_client = SwingUiHelper.button("4.2 Socket Client", new Dimension(200, 32));
    private final JButton btn_sql = SwingUiHelper.button("Kết nối SQL Server", new Dimension(200, 32));
    private final JButton btn_history = SwingUiHelper.button("Xem lịch sử", new Dimension(200, 32));

    public frm_Menu() {
        initComponents();
        setLocationRelativeTo(null);
    }

    private void initComponents() {
        setTitle("LAB 4 - Diffie-Hellman và Socket");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout(10, 14));
        root.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        JPanel header = new JPanel(new GridLayout(2, 1, 0, 6));
        JLabel title = new JLabel("LAB 4 - DIFFIE-HELLMAN VÀ TCP SOCKET");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        header.add(title);
        header.add(SwingUiHelper.bodyLabel("Chọn form cần mở (có thể mở nhiều form cùng lúc):"));
        root.add(header, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(3, 3, 12, 10));
        grid.add(btn_alice);
        grid.add(btn_bob);
        grid.add(btn_descs);
        grid.add(btn_server);
        grid.add(btn_client);
        grid.add(btn_sql);
        grid.add(btn_history);
        grid.add(new JLabel());
        grid.add(new JLabel());
        root.add(grid, BorderLayout.CENTER);

        setContentPane(root);
        pack();
        setMinimumSize(new Dimension(660, 260));

        btn_alice.addActionListener(e -> btn_aliceActionPerformed(e));
        btn_bob.addActionListener(e -> btn_bobActionPerformed(e));
        btn_descs.addActionListener(e -> btn_descsActionPerformed(e));
        btn_server.addActionListener(e -> btn_serverActionPerformed(e));
        btn_client.addActionListener(e -> btn_clientActionPerformed(e));
        btn_sql.addActionListener(e -> btn_sqlActionPerformed(e));
        btn_history.addActionListener(e -> btn_historyActionPerformed(e));
    }

    private void btn_aliceActionPerformed(java.awt.event.ActionEvent evt) {
        new frm_Alice().setVisible(true);
    }

    private void btn_bobActionPerformed(java.awt.event.ActionEvent evt) {
        new frm_Bob().setVisible(true);
    }

    private void btn_descsActionPerformed(java.awt.event.ActionEvent evt) {
       new frm_DESCS().setVisible(true);
    }

    private void btn_serverActionPerformed(java.awt.event.ActionEvent evt) {
        new frm_socket_Server().setVisible(true);
    }

    private void btn_clientActionPerformed(java.awt.event.ActionEvent evt) {
        new frm_socket_Client().setVisible(true);
    }

    private void btn_sqlActionPerformed(java.awt.event.ActionEvent evt) {
        new frm_KetNoiSQL().setVisible(true);
    }

    private void btn_historyActionPerformed(java.awt.event.ActionEvent evt) {new frm_LichSu().setVisible(true);
    }

    public static void main(String[] args) {
        SwingUiHelper.launch(frm_Menu::new);
    }
}
