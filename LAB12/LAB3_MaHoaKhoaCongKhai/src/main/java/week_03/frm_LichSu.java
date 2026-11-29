package week_03;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.concurrent.ExecutionException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;

/**
 * Phần 1.5b: Form xem lịch sử thao tác từ bảng dbo.History (SQL Server).
 */
public class frm_LichSu extends JFrame {

    private final JTable tbl_history = new JTable();
    private final JButton btn_refresh = SwingUiHelper.button("Tải lại", new Dimension(110, 30));
    private final JLabel lbl_status = SwingUiHelper.bodyLabel("Sẵn sàng.");

    public frm_LichSu() {
        initComponents();
        setLocationRelativeTo(null);
        tbl_history.setModel(HistoryDao.emptyModel());
        loadData();
    }

    private void loadData() {
        if (!DbConfig.isConfigured()) {
            lbl_status.setText("Hãy mở form kết nối và Test Connection trước.");
            return;
        }
        btn_refresh.setEnabled(false);
        lbl_status.setText("Đang tải lịch sử...");
        lbl_status.setToolTipText(null);
        new SwingWorker<DefaultTableModel, Void>() {
            @Override
            protected DefaultTableModel doInBackground() throws Exception {
                return HistoryDao.loadLatest(100);
            }

            @Override
            protected void done() {
                btn_refresh.setEnabled(true);
                try {
                    DefaultTableModel model = get();
                    tbl_history.setModel(model);
                    lbl_status.setText("Đã tải " + model.getRowCount() + " dòng lịch sử mới nhất.");
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    lbl_status.setText("Đã ngắt tải lịch sử.");
                } catch (ExecutionException ex) {
                    lbl_status.setText("Không tải được lịch sử: " + ex.getCause().getMessage());
                    lbl_status.setToolTipText(ex.getCause().getMessage());
                }
            }
        }.execute();
    }

    private void initComponents() {
        setTitle("Lịch sử thao tác (SQL Server)");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        tbl_history.setFont(SwingUiHelper.FONT_BODY);
        tbl_history.setRowHeight(24);

        JPanel root = new JPanel(new BorderLayout(10, 12));
        root.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        root.add(SwingUiHelper.titleLabel("LỊCH SỬ THAO TÁC - BẢNG DBO.HISTORY"), BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(tbl_history);
        scroll.setPreferredSize(new Dimension(760, 260));
        root.add(scroll, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 2));
        bottom.add(btn_refresh);
        bottom.add(lbl_status);
        root.add(bottom, BorderLayout.SOUTH);

        setContentPane(root);
        pack();

        btn_refresh.addActionListener(e -> btn_refreshActionPerformed(e));
    }

    private void btn_refreshActionPerformed(java.awt.event.ActionEvent evt) {
        loadData();
    }

    public static void main(String[] args) {
        SwingUiHelper.launch(frm_LichSu::new);
    }
}
