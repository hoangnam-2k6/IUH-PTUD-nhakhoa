package DAO;

import ConnectDB.ConnectDB;
import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public final class TrangChuDAO {

    // Dữ liệu hiển thị trên các thẻ thống kê
    public record TongQuan(int benhNhan, int lichHen, int caLamViec, BigDecimal doanhThu, int choThanhToan) {}

    // Dữ liệu hiển thị trên bảng lịch hẹn
    public record LichSapToi(int maLich, String benhNhan, String ngay, String gio, String bacSi, String trangThai) {}

    // Điều kiện lấy lịch hẹn còn lại trong hôm nay
    private static final String DIEU_KIEN_LICH_HEN = """
            NgayGio >= SYSDATETIME()
            AND NgayGio < DATEADD(DAY, 1, CONVERT(DATE, SYSDATETIME()))
            AND TrangThai NOT IN (N'Đã hủy', N'Hủy', N'Hoàn thành', N'Đã khám')
            """;

    // 1. Lấy toàn bộ dữ liệu tổng quan trang chủ
    public TongQuan layTongQuan() throws SQLException {

        try (Connection con = ConnectDB.getConnection()) {

            // Đếm tổng số bệnh nhân
            int bn = dem(con, "SELECT COUNT(*) FROM dbo.BenhNhan");

            // Đếm lịch hẹn còn lại hôm nay
            int lh = dem(con, "SELECT COUNT(*) FROM dbo.LichHen WHERE " + DIEU_KIEN_LICH_HEN);

            // Đếm ca làm việc đang hoạt động hôm nay
            int ca = dem(con, "SELECT COUNT(*) FROM dbo.LichLamViec WHERE ngayLamViec = CONVERT(DATE, GETDATE()) AND trangThai = N'Hoạt động'");

            // Đếm hóa đơn đang chờ thanh toán
            int cho = dem(con, "SELECT COUNT(*) FROM dbo.HoaDon WHERE TrangThai IN (N'Chưa thanh toán', N'Chờ thanh toán')");

            // Tính doanh thu tháng hiện tại
            BigDecimal doanhThu = tinhDoanhThuThang(con);

            // Trả dữ liệu về giao diện
            return new TongQuan(bn, lh, ca, doanhThu, cho);
        }
    }

    // 2. Lấy tối đa 15 lịch hẹn còn lại trong hôm nay
    public List<LichSapToi> layLichSapToi() throws SQLException {

        List<LichSapToi> ds = new ArrayList<>();

        String sql = """
                SELECT TOP 15 l.MaLH, b.HoTen,
                CONVERT(VARCHAR(10), l.NgayGio, 103) AS Ngay,
                CONVERT(VARCHAR(5), l.NgayGio, 108) AS Gio,
                bs.HoTen AS BacSi, l.TrangThai
                FROM dbo.LichHen l
                JOIN dbo.BenhNhan b ON b.MaBN = l.MaBN
                JOIN dbo.BacSi bs ON bs.MaBS = l.MaBS
                WHERE l.NgayGio >= SYSDATETIME()
                AND l.NgayGio < DATEADD(DAY, 1, CONVERT(DATE, SYSDATETIME()))
                AND l.TrangThai NOT IN (N'Đã hủy', N'Hủy', N'Hoàn thành', N'Đã khám')
                ORDER BY l.NgayGio ASC
                """;

        try (Connection con = ConnectDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                ds.add(doc(rs));
            }
        }

        return ds;
    }

    // 3. Hàm đếm số lượng dùng chung
    private int dem(Connection con, String sql) throws SQLException {

        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    // 4. Tính doanh thu tháng hiện tại theo ngày thực thu
    private BigDecimal tinhDoanhThuThang(Connection con) throws SQLException {

        String sql = """
                SELECT ISNULL(SUM(t.SoTien), 0)
                FROM dbo.HoaDon h JOIN dbo.ThanhToan t ON t.MaTT=h.MaTT AND t.MaPK=h.MaPK
                WHERE h.TrangThai = N'Đã thanh toán' AND t.TrangThai=N'Thành công' AND t.SoTien=h.TongTien
                AND t.NgayThanhToan >= DATEFROMPARTS(YEAR(GETDATE()), MONTH(GETDATE()), 1)
                AND t.NgayThanhToan < DATEADD(MONTH, 1, DATEFROMPARTS(YEAR(GETDATE()), MONTH(GETDATE()), 1))
                """;

        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                BigDecimal tien = rs.getBigDecimal(1);
                return tien == null ? BigDecimal.ZERO : tien;
            }
        }

        return BigDecimal.ZERO;
    }

    // 5. Chuyển dữ liệu SQL thành đối tượng lịch hẹn
    private LichSapToi doc(ResultSet rs) throws SQLException {

        return new LichSapToi(
                rs.getInt("MaLH"),
                rs.getString("HoTen"),
                rs.getString("Ngay"),
                rs.getString("Gio"),
                rs.getString("BacSi"),
                rs.getString("TrangThai"));
    }
}