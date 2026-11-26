
package ConnectDB;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConnectDB {
    public static Connection con;
    private static ConnectDB instance = new ConnectDB();

    private static final String url = "jdbc:sqlserver://localhost:1433;databaseName=MediDent;encrypt=true;trustServerCertificate=true;";
    private static final String user = "sa";
    private static final String password = "sapassword";

    public static ConnectDB getinstance() {
        return instance;
    }

    // Khởi tạo kết nối dùng cho các class cũ.
    public void connect() {
        try {
            if (con == null || con.isClosed()) {
                con = DriverManager.getConnection(url, user, password);
                System.out.println("Kết nối SQL Server thành công!");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Đóng kết nối dùng chung nếu có.
    public static void disconnect() {
        if (con != null) {
            try {
                con.close();
                con = null;
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    // Tạo kết nối mới để tránh sử dụng kết nối đã đóng.
    public static Connection getConnection() {
        try {
            DriverManager.setLoginTimeout(5);
            return DriverManager.getConnection(url, user, password);
        } catch (SQLException e) {
            throw new IllegalStateException("Không thể kết nối SQL Server: " + e.getMessage(), e);
        }
    }
}
