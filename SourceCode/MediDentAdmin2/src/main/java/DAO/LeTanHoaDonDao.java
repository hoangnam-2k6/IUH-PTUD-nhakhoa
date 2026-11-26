package DAO;

import ConnectDB.ConnectDB;
import Entity.ChiTietHoaDon;
import Entity.HoaDon;
import Entity.PhieuKham;
import java.sql.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class LeTanHoaDonDao {

    private final HoaDonLeTanDAO goc = new HoaDonLeTanDAO();

    // 1. Lấy danh sách hóa đơn
    public List<HoaDon> findAll() throws SQLException {
        List<HoaDon> ds = new ArrayList<>();

        for (Entity.HoaDon hd : goc.timTatCa())
            ds.add(chuyen(hd));

        return ds;
    }

    // 2. Lấy đầy đủ thông tin hóa đơn
    public HoaDon findDayDu(int maHD) throws SQLException {
        HoaDon hd = chuyen(goc.timDayDu(maHD));

        if (hd == null)
            return null;

        String sql = "SELECT MaKM FROM dbo.HoaDon WHERE MaHD = ?";

        try (Connection con = ConnectDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, maHD);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next())
                    hd.setMaGiam(rs.getString(1));
            }
        }

        return hd;
    }

    // 3. Lấy phiếu khám đã hoàn thành và chưa lập hóa đơn
    public List<PhieuKham> findPhieuChuaLapHoaDon() throws SQLException {
        List<PhieuKham> ds = new ArrayList<>();

        for (Entity.PhieuKham p : goc.timPhieuChuaLapHoaDon()) {

            if (!"Hoàn thành".equals(p.layTrangThai()))
                continue;

            PhieuKham pk = new PhieuKham();

            pk.setMaPK(p.layMaPK());
            pk.setMaBN(p.layMaBN());
            pk.setNgayKham(p.layNgayKham());
            pk.setSoThuTu(p.laySoThuTu());
            pk.datTrangThai(p.layTrangThai());
            pk.setTenBenhNhan(p.layTenBenhNhan());
            pk.setTenPhong(p.layTenPhong());

            ds.add(pk);
        }

        return ds;
    }

    // 4. Tạo hóa đơn mới
    public int taoHoaDon(int maPK, Integer nguoiLap, List<ChiTietHoaDon> chiTiet, String maGiam, BigDecimal giam, String ghiChu) throws SQLException {
        kiemTra(chiTiet, giam);

        try (Connection con = ConnectDB.getConnection()) {
            con.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
            con.setAutoCommit(false);

            try {
                BigDecimal tienGoc = tong(chiTiet);
                int maHD;

                String sql = "INSERT dbo.HoaDon (MaPK, NgayLap, TongTien, TrangThai, TienGoc, TienGiam, NguoiLap, GhiChu, MaKM) VALUES (?, SYSDATETIME(), ?, N'Chưa thanh toán', ?, ?, ?, ?, ?)";

                try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

                    ps.setInt(1, maPK);
                    ps.setBigDecimal(2, tienGoc.subtract(giam));
                    ps.setBigDecimal(3, tienGoc);
                    ps.setBigDecimal(4, giam);

                    if (nguoiLap == null)
                        ps.setNull(5, Types.INTEGER);
                    else
                        ps.setInt(5, nguoiLap);

                    ps.setString(6, ghiChu);
                    ganMaGiam(ps, 7, maGiam);

                    if (ps.executeUpdate() != 1)
                        throw new SQLException("Không tạo được hóa đơn.");

                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (!rs.next())
                            throw new SQLException("Không lấy được mã hóa đơn.");

                        maHD = rs.getInt(1);
                    }
                }

                // Lưu toàn bộ chi tiết bằng cùng một kết nối
                ghiChiTiet(con, maHD, chiTiet);

                con.commit();
                return maHD;

            } catch (SQLException | RuntimeException e) {
                rollback(con, e);
                throw e;
            }
        }
    }

    // 5. Cập nhật hóa đơn chưa thanh toán
    public void capNhatHoaDon(int maHD, List<ChiTietHoaDon> chiTiet, String maGiam, BigDecimal giam, String ghiChu) throws SQLException {
        kiemTra(chiTiet, giam);

        try (Connection con = ConnectDB.getConnection()) {
            con.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
            con.setAutoCommit(false);

            try {
                BigDecimal tienGoc = tong(chiTiet);

                String sql = "UPDATE dbo.HoaDon SET TienGoc = ?, TienGiam = ?, TongTien = ?, MaKM = ?, GhiChu = ? WHERE MaHD = ? AND TrangThai = N'Chưa thanh toán'";

                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setBigDecimal(1, tienGoc);
                    ps.setBigDecimal(2, giam);
                    ps.setBigDecimal(3, tienGoc.subtract(giam));
                    ganMaGiam(ps, 4, maGiam);
                    ps.setString(5, ghiChu);
                    ps.setInt(6, maHD);

                    if (ps.executeUpdate() != 1)
                        throw new SQLException("Chỉ sửa được hóa đơn chưa thanh toán.");
                }

                // Xóa danh sách chi tiết cũ
                sql = "DELETE FROM dbo.ChiTietHoaDon WHERE MaHD = ?";

                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setInt(1, maHD);
                    ps.executeUpdate();
                }

                // Thêm lại danh sách chi tiết mới
                ghiChiTiet(con, maHD, chiTiet);

                con.commit();

            } catch (SQLException | RuntimeException e) {
                rollback(con, e);
                throw e;
            }
        }
    }

    // 6. Tính tổng tiền dịch vụ
    private static BigDecimal tong(List<ChiTietHoaDon> ds) {
        BigDecimal tong = BigDecimal.ZERO;

        for (ChiTietHoaDon ct : ds)
            tong = tong.add(ct.getThanhTien());

        return tong;
    }

    // 7. Kiểm tra thông tin chi tiết và tiền giảm
    private static void kiemTra(List<ChiTietHoaDon> ds, BigDecimal giam) {

        if (ds == null || ds.isEmpty() || giam == null || giam.signum() < 0)
            throw new IllegalArgumentException("Dịch vụ hoặc số tiền giảm không hợp lệ.");

        for (ChiTietHoaDon ct : ds) {
            if (ct == null || ct.getSoLuong() <= 0 || ct.getDonGia() == null || ct.getDonGia().signum() < 0)
                throw new IllegalArgumentException("Chi tiết dịch vụ không hợp lệ.");
        }

        if (giam.compareTo(tong(ds)) > 0)
            throw new IllegalArgumentException("Tiền giảm không được lớn hơn tổng tiền.");
    }

    // 8. Ghi chi tiết hóa đơn
    private static void ghiChiTiet(Connection con, int maHD, List<ChiTietHoaDon> ds) throws SQLException {
        String sql = "INSERT dbo.ChiTietHoaDon (MaHD, MaDV, TenDichVu, SoLuong, DonGia) VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            for (ChiTietHoaDon ct : ds) {

                ps.setInt(1, maHD);

                if (ct.getMaDV() == null)
                    ps.setNull(2, Types.INTEGER);
                else
                    ps.setInt(2, ct.getMaDV());

                ps.setString(3, ct.getTenDichVu());
                ps.setInt(4, ct.getSoLuong());
                ps.setBigDecimal(5, ct.getDonGia());

                ps.addBatch();
            }

            ps.executeBatch();
        }
    }

    // 9. Gán mã giảm giá
    private static void ganMaGiam(PreparedStatement ps, int i, String maGiam) throws SQLException {
        if (maGiam == null || maGiam.isBlank() || "OLD".equals(maGiam))
            ps.setNull(i, Types.VARCHAR);
        else
            ps.setString(i, maGiam);
    }

    // 10. Chuyển Entity hóa đơn sang Entity lễ tân
    private static HoaDon chuyen(HoaDon v) { return v; }

    // 11. Hoàn tác giao dịch
    private static void rollback(Connection con, Exception e) {
        try {
            con.rollback();
        } catch (SQLException loi) {
            e.addSuppressed(loi);
        }
    }
}