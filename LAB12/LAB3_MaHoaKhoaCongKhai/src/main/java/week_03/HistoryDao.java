package week_03;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.table.DefaultTableModel;

/** Đọc và ghi nhật ký trong dbo.History. */
public final class HistoryDao {
    private HistoryDao() {
    }

    public static DefaultTableModel emptyModel() {
        return new DefaultTableModel(new String[]{"ID", "Thuật toán", "Thao tác",
            "Độ dài đầu vào", "Thành công", "Thời gian"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    public static DefaultTableModel loadLatest(int limit) throws SQLException {
        if (limit < 1 || limit > 1000) {
            throw new IllegalArgumentException("Số dòng lịch sử phải từ 1 đến 1000.");
        }
        DefaultTableModel model = emptyModel();
        String sql = "SELECT TOP (?) Id, Algorithm, Operation, InputLength, Success, CreatedAt "
                + "FROM dbo.History ORDER BY Id DESC";
        try (Connection connection = DbConfig.openConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, limit);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    model.addRow(new Object[]{result.getLong("Id"), result.getString("Algorithm"),
                        result.getString("Operation"), result.getInt("InputLength"),
                        result.getBoolean("Success") ? "Có" : "Không", result.getTimestamp("CreatedAt")});
                }
            }
        }
        return model;
    }

    public static String tryInsert(String algorithm, String operation, int inputLength, boolean success) {
        if (!DbConfig.isConfigured()) {
            return "Chưa cấu hình kết nối SQL Server; chưa lưu lịch sử.";
        }
        String sql = "INSERT INTO dbo.History (Algorithm, Operation, InputLength, Success) VALUES (?, ?, ?, ?)";
        try (Connection connection = DbConfig.openConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, algorithm);
            statement.setString(2, operation);
            statement.setInt(3, inputLength);
            statement.setBoolean(4, success);
            statement.executeUpdate();
            return "Đã lưu lịch sử SQL Server.";
        } catch (SQLException ex) {
            return "Không lưu được lịch sử SQL Server: " + ex.getMessage();
        }
    }
}
