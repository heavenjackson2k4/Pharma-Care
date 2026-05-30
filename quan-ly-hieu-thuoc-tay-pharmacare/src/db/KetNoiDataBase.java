package db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class KetNoiDataBase {
    private static final String URL =
            "jdbc:sqlserver://LAPTOP-UAVUR733\\\\THIENVO:1434;"
            + "databaseName=QuanLyHieuThuocPharmaCare_v2_1;encrypt=false;trustServerCertificate=true";
    private static final String USER = "sa";
    private static final String PASS = "sapassword";

    private static Connection ketNoi = null;
    private static final KetNoiDataBase theHien = new KetNoiDataBase();

    private KetNoiDataBase() {}

    public static KetNoiDataBase layTheHien() {
        return theHien;
    }

    public static Connection taoKetNoiMoi() throws SQLException {
        Connection conn = DriverManager.getConnection(URL, USER, PASS);
        System.out.println("[DB] Kết nối SQL Server thành công.");
        return conn;
    }

    // Tự động tạo kết nối mới nếu connection bị đóng
    public static Connection layKetNoi() {
        try {
            if (ketNoi == null || ketNoi.isClosed()) {
                ketNoi = taoKetNoiMoi();
            }
        } catch (SQLException e) {
            System.err.println("[DB] Lỗi khi kiểm tra/tạo kết nối: " + e.getMessage());
        }
        return ketNoi;
    }

    // Hỗ trợ cách gọi cũ: layTheHien().ketNoi()
    public Connection ketNoi() {
        try {
            if (ketNoi == null || ketNoi.isClosed()) {
                ketNoi = taoKetNoiMoi();
            }
        } catch (SQLException e) {
            System.err.println("[DB] Lỗi khi tạo kết nối: " + e.getMessage());
        }
        return ketNoi;
    }

    public static void ngatKetNoi() {
        if (ketNoi != null) {
            try {
                if (!ketNoi.isClosed()) {
                    ketNoi.close();
                    System.out.println("[DB] Đã ngắt kết nối cơ sở dữ liệu.");
                }
            } catch (SQLException e) {
                System.err.println("[DB] Lỗi khi ngắt kết nối: " + e.getMessage());
            } finally {
                ketNoi = null;
            }
        }
    }
}