package hms.dao;

import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

public final class DBConnection {
    // Cấu hình Cloud MySQL (Aiven) tối ưu tốc độ: giữ kết nối sống + cache PreparedStatement
    private static final String URL = "jdbc:mysql://mysql-311-quanlykhachsan1234.l.aivencloud.com:23902/defaultdb"
            + "?sslMode=REQUIRED&useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Ho_Chi_Minh"
            + "&tcpKeepAlive=true&cachePrepStmts=true&prepStmtCacheSize=250&useServerPrepStmts=true&rewriteBatchedStatements=true";
    private static final String USER = "avnadmin";
    private static final String PASSWORD = "AVNS_rlFyU2meVzsBtVTX3kP";

    // Dự phòng Localhost khi chạy offline:
    // URL = "jdbc:mysql://localhost:3306/quan_ly_khach_san?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Ho_Chi_Minh";
    // USER = "root"; PASSWORD = "123456";

    private static final int POOL_SIZE = 6;
    private static final long PING_IDLE_MS = 30_000L; // Chỉ ping kiểm tra nếu kết nối nghỉ > 30 giây

    private static final class PooledEntry {
        final Connection raw;
        final long returnedAt;
        PooledEntry(Connection raw) {
            this.raw = raw;
            this.returnedAt = System.currentTimeMillis();
        }
    }

    private static final BlockingQueue<PooledEntry> POOL = new ArrayBlockingQueue<>(POOL_SIZE);

    private DBConnection() {}

    /**
     * Khởi động trước kết nối SSL trên luồng nền ngay khi mở màn hình Đăng nhập.
     */
    public static void khoiDongTruoc() {
        Thread t = new Thread(() -> {
            try (Connection c1 = layKetNoi(); Connection c2 = layKetNoi()) {
                // Trả sẵn 2 kết nối SSL vào Pool
            } catch (SQLException ignored) {}
        }, "db-pool-warmup");
        t.setDaemon(true);
        t.start();
    }

    public static Connection layKetNoi() throws SQLException {
        PooledEntry entry = POOL.poll();
        while (entry != null) {
            try {
                if (!entry.raw.isClosed()) {
                    boolean idleLau = (System.currentTimeMillis() - entry.returnedAt) > PING_IDLE_MS;
                    if (!idleLau || entry.raw.isValid(2)) {
                        return wrapPooledConnection(entry.raw);
                    }
                }
            } catch (SQLException ignored) {}
            dongKetNoiThat(entry.raw);
            entry = POOL.poll();
        }
        Connection moi = DriverManager.getConnection(URL, USER, PASSWORD);
        return wrapPooledConnection(moi);
    }

    public static Connection getConnection() throws SQLException {
        return layKetNoi();
    }

    private static Connection wrapPooledConnection(Connection raw) {
        return (Connection) Proxy.newProxyInstance(
            DBConnection.class.getClassLoader(),
            new Class<?>[]{Connection.class},
            (proxy, method, args) -> {
                if ("close".equals(method.getName()) && (args == null || args.length == 0)) {
                    try {
                        if (!raw.isClosed()) {
                            if (!raw.getAutoCommit()) {
                                raw.setAutoCommit(true);
                            }
                            if (POOL.offer(new PooledEntry(raw))) {
                                return null;
                            }
                        }
                    } catch (SQLException ignored) {}
                    dongKetNoiThat(raw);
                    return null;
                }
                return method.invoke(raw, args);
            }
        );
    }

    private static void dongKetNoiThat(Connection c) {
        if (c != null) {
            try { c.close(); } catch (SQLException ignored) {}
        }
    }
}
