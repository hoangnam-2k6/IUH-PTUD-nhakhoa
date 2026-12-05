package DAO;

import ConnectDB.ConnectDB;
import Entity.BenhNhan;
import java.math.BigDecimal;
import java.sql.*;
import java.util.*;

public class BenhNhanLeTanDAO {

    private static final String COT = "MaBN, HoTen, NgaySinh, GioiTinh, Sdt, Email, DiaChi, TienSuBenh, TrangThaiHoSo, Cccd, NgheNghiep, TenNguoiLienHe, SdtNguoiLienHe, DiUng, GhiChu, TrangThai, NgayTao";

    // 1. Lấy tất cả bệnh nhân
    public List<BenhNhan> timTatCa() throws SQLException {
        return tim("");
    }

    // 2. Tìm kiếm bệnh nhân
    public List<BenhNhan> tim(String tuKhoa) throws SQLException {
        List<BenhNhan> ds = new ArrayList<>();
        String sql = "SELECT " + COT + " FROM dbo.BenhNhan WHERE HoTen COLLATE Vietnamese_CI_AI LIKE ? OR Sdt LIKE ? OR CAST(MaBN AS VARCHAR(20)) LIKE ? OR Cccd LIKE ? ORDER BY MaBN DESC";

        try (Connection con = ConnectDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            String mau = "%" + (tuKhoa == null ? "" : tuKhoa.trim()) + "%";

            for (int i = 1; i <= 4; i++) {
                ps.setString(i, mau);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ds.add(doc(rs));
                }
            }
        }

        return ds;
    }

    // 3. Tìm bệnh nhân theo mã
    public BenhNhan timTheoMa(int ma) throws SQLException {
        String sql = "SELECT " + COT + " FROM dbo.BenhNhan WHERE MaBN = ?";

        try (Connection con = ConnectDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, ma);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? doc(rs) : null;
            }
        }
    }

    // 4. Tìm bệnh nhân theo họ tên và số điện thoại
    public BenhNhan timTheoTenVaSdt(String hoTen, String sdt) throws SQLException {
        String sql = "SELECT " + COT + " FROM dbo.BenhNhan WHERE HoTen = ? AND Sdt = ?";

        try (Connection con = ConnectDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, hoTen);
            ps.setString(2, sdt);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? doc(rs) : null;
            }
        }
    }

    // 5. Đếm bệnh nhân đang hoạt động
    public int demDangHoatDong() throws SQLException {
        String sql = "SELECT COUNT(*) FROM dbo.BenhNhan WHERE TrangThaiHoSo = ?";

        try (Connection con = ConnectDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, DAO.LeTanBenhNhanDao.HOAT_DONG);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    // 6. Thêm bệnh nhân
    public int them(BenhNhan bn) throws SQLException {
        String sql = "INSERT INTO dbo.BenhNhan (HoTen, NgaySinh, GioiTinh, Sdt, Email, DiaChi, TienSuBenh, TrangThaiHoSo, Cccd, NgheNghiep, TenNguoiLienHe, SdtNguoiLienHe, DiUng, GhiChu) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = ConnectDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            datThongTin(ps, bn);
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }

            throw new SQLException("Không lấy được mã bệnh nhân vừa tạo.");
        }
    }

    // Giữ phương thức cũ để tương thích với giao diện
    public int themMoi(BenhNhan bn) throws SQLException {
        return them(bn);
    }

    // 7. Cập nhật bệnh nhân
    public void capNhat(BenhNhan bn) throws SQLException {
        String sql = "UPDATE dbo.BenhNhan SET HoTen = ?, NgaySinh = ?, GioiTinh = ?, Sdt = ?, Email = ?, DiaChi = ?, TienSuBenh = ?, TrangThaiHoSo = ?, Cccd = ?, NgheNghiep = ?, TenNguoiLienHe = ?, SdtNguoiLienHe = ?, DiUng = ?, GhiChu = ? WHERE MaBN = ?";

        try (Connection con = ConnectDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            datThongTin(ps, bn);
            ps.setInt(15, bn.getMaBN());

            if (ps.executeUpdate() != 1) {
                throw new SQLException("Không tìm thấy bệnh nhân.");
            }
        }
    }

    // 8. Thay đổi trạng thái hồ sơ
    public void doiTrangThai(int ma, String trangThai) throws SQLException {
        String sql = "UPDATE dbo.BenhNhan SET TrangThaiHoSo = ? WHERE MaBN = ?";

        try (Connection con = ConnectDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, trangThai);
            ps.setInt(2, ma);

            if (ps.executeUpdate() != 1) {
                throw new SQLException("Không tìm thấy bệnh nhân.");
            }
        }
    }

    // 9. Thống kê số lượt khám và ngày khám gần nhất
    public Object[] thongKeKham(int maBN) throws SQLException {
        String sql = "SELECT COUNT(*), MAX(NgayKham) FROM dbo.PhieuKham WHERE MaBN = ?";

        try (Connection con = ConnectDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, maBN);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    java.sql.Date ngay = rs.getDate(2);
                    return new Object[]{rs.getInt(1), ngay == null ? null : ngay.toLocalDate()};
                }
            }
        }

        return new Object[]{0, null};
    }

    // 10. Tính tổng tiền bệnh nhân đã thanh toán
    public BigDecimal tongDaThanhToan(int maBN) throws SQLException {
        String sql = "SELECT ISNULL(SUM(h.TongTien), 0) FROM dbo.HoaDon h JOIN dbo.PhieuKham p ON p.MaPK = h.MaPK WHERE p.MaBN = ? AND h.TrangThai = N'Đã thanh toán'";

        try (Connection con = ConnectDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, maBN);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getBigDecimal(1) : BigDecimal.ZERO;
            }
        }
    }

    // 11. Gán dữ liệu dùng chung cho thêm và cập nhật
    private static void datThongTin(PreparedStatement ps, BenhNhan bn) throws SQLException {
        ps.setString(1, bn.getHoTen());

        if (bn.getNgaySinh() == null)
            ps.setNull(2, Types.DATE);
        else
            ps.setDate(2, java.sql.Date.valueOf(bn.getNgaySinh()));

        ps.setString(3, bn.getGioiTinh() == null ? null : bn.getGioiTinh().name());
        ps.setString(4, bn.getSdt());
        ps.setString(5, bn.getEmail());
        ps.setString(6, bn.getDiaChi());
        ps.setString(7, bn.getTienSuBenh());
        ps.setString(8, bn.getTrangThaiHoSo());
        ps.setString(9, bn.getCccd());
        ps.setString(10, bn.getNgheNghiep());
        ps.setString(11, bn.getTenNguoiLienHe());
        ps.setString(12, bn.getSdtNguoiLienHe());
        ps.setString(13, bn.getDiUng());
        ps.setString(14, bn.getGhiChu());
    }

    // 12. Chuyển dữ liệu SQL thành đối tượng bệnh nhân
    private static BenhNhan doc(ResultSet rs) throws SQLException {
        BenhNhan bn = new BenhNhan();

        bn.setMaBN(rs.getInt("MaBN"));
        bn.setHoTen(rs.getString("HoTen"));

        java.sql.Date ngay = rs.getDate("NgaySinh");
        bn.setNgaySinh(ngay == null ? null : ngay.toLocalDate());

        bn.setGioiTinh(enums.gioitinh.tuDb(rs.getString("GioiTinh")));
        bn.setSdt(rs.getString("Sdt"));
        bn.setEmail(rs.getString("Email"));
        bn.setDiaChi(rs.getString("DiaChi"));
        bn.setTienSuBenh(rs.getString("TienSuBenh"));
        bn.setTrangThaiHoSo(rs.getString("TrangThaiHoSo"));
        String dieuTri = rs.getString("TrangThai");
        bn.setTrangThai(dieuTri == null || dieuTri.isBlank() ? null : enums.trangthaidieutri.valueOf(dieuTri.trim()));
        bn.setCccd(rs.getString("Cccd"));
        bn.setNgheNghiep(rs.getString("NgheNghiep"));
        bn.setTenNguoiLienHe(rs.getString("TenNguoiLienHe"));
        bn.setSdtNguoiLienHe(rs.getString("SdtNguoiLienHe"));
        bn.setDiUng(rs.getString("DiUng"));
        bn.setGhiChu(rs.getString("GhiChu"));

        Timestamp ngayTao = rs.getTimestamp("NgayTao");
        bn.setNgayTao(ngayTao == null ? null : ngayTao.toLocalDateTime());

        return bn;
    }
}