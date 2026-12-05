package util;

import java.sql.Connection;
import java.sql.SQLException;

/** Hoàn tác giao dịch mà không làm mất ngoại lệ gốc. */
public final class GiaoDichSQL {
    private GiaoDichSQL() {}

    public static void rollback(Connection con, Exception e) {
        try {
            con.rollback();
        } catch (SQLException loi) {
            e.addSuppressed(loi);
        }
    }
}
