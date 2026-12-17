package hms.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DBConnection {
    // Cấu hình Cloud MySQL (Aiven) để đồng bộ dữ liệu giữa các máy theo thời gian thực
    private static final String URL = "jdbc:mysql://mysql-311-quanlykhachsan1234.l.aivencloud.com:23902/defaultdb"
            + "?sslMode=REQUIRED&useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Ho_Chi_Minh";
    private static final String USER = "avnadmin";
    private static final String PASSWORD = "AVNS_rlFyU2meVzsBtVTX3kP";

    // Dự phòng Localhost khi chạy offline:
    // URL = "jdbc:mysql://localhost:3306/quan_ly_khach_san?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Ho_Chi_Minh";
    // USER = "root"; PASSWORD = "123456";

    private DBConnection() {}

    public static Connection layKetNoi() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static Connection getConnection() throws SQLException {
        return layKetNoi();
    }
}
