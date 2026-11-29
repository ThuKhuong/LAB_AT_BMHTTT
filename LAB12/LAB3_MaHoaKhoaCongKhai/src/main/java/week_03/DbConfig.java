package week_03;

import com.microsoft.sqlserver.jdbc.SQLServerDataSource;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Arrays;

/** Cấu hình SQL Server dùng chung trong phiên chạy ứng dụng. */
public final class DbConfig {
    private static String server;
    private static int port;
    private static String database;
    private static String user;
    private static char[] password;

    private DbConfig() {
    }

    public static synchronized void set(String host, int serverPort, String db,
            String username, char[] secret) {
        if (host == null || host.isBlank() || db == null || db.isBlank()
                || username == null || username.isBlank()) {
            throw new IllegalArgumentException("Vui lòng nhập Server, Database và User.");
        }
        if (serverPort < 1 || serverPort > 65535) {
            throw new IllegalArgumentException("Port phải nằm trong khoảng 1 đến 65535.");
        }
        if (secret == null || secret.length == 0) {
            throw new IllegalArgumentException("Vui lòng nhập mật khẩu SQL Server.");
        }
        clear();
        server = host.trim();
        port = serverPort;
        database = db.trim();
        user = username.trim();
        password = secret.clone();
    }

    public static synchronized boolean isConfigured() {
        return password != null;
    }

    public static synchronized void clear() {
        if (password != null) {
            Arrays.fill(password, '\0');
        }
        password = null;
        server = database = user = null;
        port = 0;
    }

    public static Connection openConnection() throws SQLException {
        SQLServerDataSource source = new SQLServerDataSource();
        String username;
        char[] secret;
        synchronized (DbConfig.class) {
            if (!isConfigured()) {
                throw new SQLException("Chưa cấu hình kết nối. Hãy bấm Test Connection trước.");
            }
            source.setServerName(server);
            source.setPortNumber(port);
            source.setDatabaseName(database);
            username = user;
            secret = password.clone();
        }
        source.setEncrypt("true");
        // SQL Server của bài lab trên máy cá nhân có thể dùng chứng chỉ tự ký.
        source.setTrustServerCertificate(true);
        source.setLoginTimeout(5);
        source.setSocketTimeout(10000);
        try {
            return source.getConnection(username, new String(secret));
        } finally {
            Arrays.fill(secret, '\0');
        }
    }

    public static String test() throws SQLException {
        try (Connection connection = openConnection();
                Statement statement = connection.createStatement();
                ResultSet result = statement.executeQuery("SELECT DB_NAME()")) {
            if (!result.next()) {
                throw new SQLException("SQL Server không trả về tên cơ sở dữ liệu.");
            }
            return "Kết nối thành công: " + result.getString(1);
        }
    }
}
