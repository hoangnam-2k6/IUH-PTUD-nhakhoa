package DAO;

import ConnectDB.ConnectDB;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public final class ThongKeMoRongDAO {

    // Dữ liệu trả về để hiển thị JTable
    public record Bang(String[] cot, List<Object[]> dong) {}

    // Tiêu đề bảng doanh thu
    private static final String[] COT_DOANH_THU = {
        "STT", "Kỳ báo cáo", "Hóa đơn đã thu", "Hóa đơn chờ", "Doanh thu (VNĐ)"
    };

    // Tiêu đề bảng lượt khám
    private static final String[] COT_LUOT_KHAM = {
        "STT", "Kỳ báo cáo", "Tổng phiếu", "Chờ khám", "Hoàn thành"
    };

    // 1. Lấy dữ liệu báo cáo thống kê
    public Bang baoCao(String loai, String nhom, LocalDate tu, LocalDate den) throws SQLException {

        if (tu != null && den != null && tu.isAfter(den))
            throw new IllegalArgumentException("Ngày bắt đầu không được lớn hơn ngày kết thúc.");

        boolean thu = "Doanh thu".equals(loai);

        // Xác định cột ngày theo loại báo cáo
        String ngay = thu ? "NgayBaoCao" : "NgayKham";

        // Xác định kiểu nhóm thống kê
        String ky = layKyBaoCao(nhom, ngay);

        // Tạo câu lệnh SQL tương ứng
        String sql = thu ? sqlDoanhThu(ky) : sqlLuotKham(ky);

        List<Object[]> ds = new ArrayList<>();

        try (Connection con = ConnectDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            // Gán khoảng ngày cần thống kê
            ganNgay(ps, 1, tu);
            ganNgay(ps, 3, den);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    int stt = ds.size() + 1;

                    if (thu) {
                        ds.add(new Object[]{
                            stt, rs.getString(1), rs.getInt(2),
                            rs.getInt(3), rs.getBigDecimal(4)
                        });
                    } else {
                        ds.add(new Object[]{
                            stt, rs.getString(1), rs.getInt(2),
                            rs.getInt(3), rs.getInt(4)
                        });
                    }
                }
            }
        }

        return new Bang(thu ? COT_DOANH_THU.clone() : COT_LUOT_KHAM.clone(), ds);
    }

    // 2. Xác định nhóm báo cáo theo ngày, tháng hoặc năm
    private String layKyBaoCao(String nhom, String ngay) {

        return switch (nhom == null ? "Ngày" : nhom) {

            case "Năm" -> "CONVERT(VARCHAR(4), YEAR(" + ngay + "))";

            case "Tháng" -> "CONVERT(VARCHAR(7), " + ngay + ", 23)";

            default -> "CONVERT(VARCHAR(10), " + ngay + ", 23)";
        };
    }

    // 3. Tạo câu lệnh SQL thống kê doanh thu
    private String sqlDoanhThu(String ky) {

        return """
                SELECT %s AS Ky,
                SUM(CASE WHEN DaThu = 1 THEN 1 ELSE 0 END) AS Thu,
                SUM(CASE WHEN TrangThai IN (N'Chưa thanh toán', N'Chờ thanh toán') THEN 1 ELSE 0 END) AS Cho,
                ISNULL(SUM(CASE WHEN DaThu = 1 THEN TongTien ELSE 0 END), 0) AS Tien
                FROM (SELECT h.TrangThai,h.TongTien,
                      CASE WHEN t.MaTT IS NOT NULL AND h.TrangThai=N'Đã thanh toán' THEN 1 ELSE 0 END AS DaThu,
                      CASE WHEN h.TrangThai=N'Đã thanh toán' AND t.MaTT IS NOT NULL THEN t.NgayThanhToan ELSE h.NgayLap END AS NgayBaoCao
                      FROM dbo.HoaDon h LEFT JOIN dbo.ThanhToan t ON t.MaTT=h.MaTT AND t.MaPK=h.MaPK
                      AND t.TrangThai=N'Thành công' AND t.SoTien=h.TongTien
                      WHERE h.TrangThai IN (N'Đã thanh toán',N'Chưa thanh toán',N'Chờ thanh toán')) q
                WHERE (? IS NULL OR NgayBaoCao >= ?)
                AND (? IS NULL OR NgayBaoCao < DATEADD(DAY, 1, ?))
                GROUP BY %s
                ORDER BY Ky
                """.formatted(ky, ky);
    }

    // 4. Tạo câu lệnh SQL thống kê lượt khám
    private String sqlLuotKham(String ky) {

        return """
                SELECT %s AS Ky,
                COUNT(*) AS Tong,
                SUM(CASE WHEN TrangThai = N'Chờ khám' THEN 1 ELSE 0 END) AS Cho,
                SUM(CASE WHEN TrangThai IN (N'Hoàn thành',N'Hoàn tất',N'Đã hoàn thành') THEN 1 ELSE 0 END) AS HoanThanh
                FROM dbo.PhieuKham
                WHERE (? IS NULL OR NgayKham >= ?)
                AND (? IS NULL OR NgayKham < DATEADD(DAY, 1, ?))
                GROUP BY %s
                ORDER BY Ky
                """.formatted(ky, ky);
    }

    // 5. Gán tham số ngày dùng chung
    private void ganNgay(PreparedStatement ps, int i, LocalDate ngay) throws SQLException {

        if (ngay == null) {
            ps.setNull(i, Types.DATE);
            ps.setNull(i + 1, Types.DATE);
        } else {
            ps.setDate(i, Date.valueOf(ngay));
            ps.setDate(i + 1, Date.valueOf(ngay));
        }
    }
}