package DAO;

import ConnectDB.ConnectDB;
import Entity.BenhNhan;
import enums.gioitinh;
import enums.trangthaidieutri;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;

public class BenhNhanDAO {

    ArrayList<BenhNhan> dsbn;
    BenhNhan bn;

    private static final String COT = "maBN, hoten, ngaysinh, gioitinh, sdt, email, diachi, tiensubenh, trangthai, TrangThaiHoSo, Cccd, NgheNghiep, TenNguoiLienHe, SdtNguoiLienHe, DiUng, GhiChu, NgayTao";

    public BenhNhanDAO() {
        dsbn = new ArrayList<>();
        bn = new BenhNhan();
    }

    // 1. Lấy tất cả bệnh nhân
    public ArrayList<BenhNhan> layTatCaBenhnhan() {
        return timBenhNhan(null, null, null);
    }

    // 2. Thêm bệnh nhân
    public boolean themMoi(BenhNhan bn) {
        String sql = "INSERT INTO BenhNhan (hoten, ngaysinh, gioitinh, sdt, email, diachi, tiensubenh, trangthai) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = ConnectDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ganDuLieu(ps, bn);
            if (ps.executeUpdate() != 1) return false;
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (!rs.next()) throw new SQLException("Không lấy được mã vừa tạo.");
                bn.setMaBN(rs.getInt(1));
            }
            return true;

        } catch (SQLException e) {
            throw new IllegalStateException("Thêm bệnh nhân thất bại: " + e.getMessage(), e);
        }
    }

    // 3. Cập nhật bệnh nhân
    public boolean capNhat(BenhNhan bn) {
        String sql = "UPDATE BenhNhan SET hoten = ?, ngaysinh = ?, gioitinh = ?, sdt = ?, email = ?, diachi = ?, tiensubenh = ?, trangthai = ? WHERE maBN = ?";

        try (Connection con = ConnectDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ganDuLieu(ps, bn);
            ps.setInt(9, bn.getMaBN());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new IllegalStateException("Cập nhật bệnh nhân thất bại: " + e.getMessage(), e);
        }
    }

    // 4. Xóa bệnh nhân
    public boolean xoa(String maBN) {
        String sql = "DELETE FROM BenhNhan WHERE maBN = ?";

        try (Connection con = ConnectDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, util.MaSo.doc(maBN));
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new IllegalStateException("Xóa bệnh nhân thất bại: " + e.getMessage(), e);
        }
    }

    // 5. Tìm kiếm và lọc bệnh nhân
    public ArrayList<BenhNhan> timBenhNhan(String tuKhoa, gioitinh gt, trangthaidieutri tt) {
        ArrayList<BenhNhan> ds = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT " + COT + " FROM BenhNhan WHERE 1 = 1");

        boolean coTuKhoa = tuKhoa != null && !tuKhoa.isBlank();

        // Tìm theo mã, họ tên, số điện thoại hoặc email
        if (coTuKhoa)
            sql.append(" AND (CAST(maBN AS NVARCHAR(30)) LIKE ? OR hoten LIKE ? OR sdt LIKE ? OR email LIKE ?)");

        // Lọc theo giới tính
        if (gt != null)
            sql.append(" AND gioitinh = ?");

        // Lọc theo trạng thái điều trị
        if (tt != null)
            sql.append(" AND trangthai = ?");

        try (Connection con = ConnectDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {

            int i = 1;

            if (coTuKhoa) {
                String mau = "%" + tuKhoa.trim() + "%";

                ps.setString(i++, mau);
                ps.setString(i++, mau);
                ps.setString(i++, mau);
                ps.setString(i++, mau);
            }

            if (gt != null)
                ps.setString(i++, gt.name());

            if (tt != null)
                ps.setString(i++, tt.name());

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ds.add(doc(rs));
                }
            }

        } catch (SQLException | IllegalArgumentException e) {
            throw new IllegalStateException("Tìm bệnh nhân thất bại: " + e.getMessage(), e);
        }

        return ds;
    }

    // 6. Tìm bệnh nhân theo mã
    public BenhNhan layBenhNhanByMaBN(String maBN) throws SQLException {
        String sql = "SELECT " + COT + " FROM BenhNhan WHERE maBN = ?";

        try (Connection con = ConnectDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, util.MaSo.doc(maBN));

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? doc(rs) : null;
            }
        }
    }

    // 7. Lấy mã bệnh nhân dự kiến tiếp theo
    public String layMaBenhNhanTiepTheo() throws SQLException {
        String sql = "SELECT ISNULL(MAX(MaBN), 0) + 1 FROM dbo.BenhNhan";

        try (Connection con = ConnectDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            return "BN" + String.format("%06d", rs.next() ? rs.getInt(1) : 1);
        }
    }

    // 8. Gán dữ liệu dùng chung cho thêm và cập nhật
    private void ganDuLieu(PreparedStatement ps, BenhNhan bn) throws SQLException {
        ps.setString(1, bn.layHoten());

        if (bn.layNgaysinh() != null)
            ps.setDate(2, Date.valueOf(bn.layNgaysinh()));
        else
            ps.setNull(2, Types.DATE);

        if (bn.layGioitinh() != null)
            ps.setString(3, bn.layGioitinh().name());
        else
            ps.setNull(3, Types.NVARCHAR);

        ps.setString(4, bn.laySdt());
        ps.setString(5, bn.layEmail());
        ps.setString(6, bn.layDiachi());
        ps.setString(7, bn.layTiensubenh());

        if (bn.layTrangthai() != null)
            ps.setString(8, bn.layTrangthai().name());
        else
            ps.setString(8, trangthaidieutri.MOI.name());
    }

    // 9. Chuyển chuỗi giới tính thành enum
    private static gioitinh docGioiTinh(String value) {
        if (value == null || value.isBlank()) return null;

        value = value.trim();

        if ("Nam".equalsIgnoreCase(value))
            return gioitinh.NAM;

        if ("Nữ".equalsIgnoreCase(value) || "Nu".equalsIgnoreCase(value))
            return gioitinh.NU;

        if ("Khác".equalsIgnoreCase(value) || "Khac".equalsIgnoreCase(value))
            return gioitinh.KHAC;

        return gioitinh.valueOf(value);
    }

    // 10. Chuyển dữ liệu SQL thành đối tượng bệnh nhân
    private BenhNhan doc(ResultSet rs) throws SQLException {
        int maBN = rs.getInt("maBN");
        String hoten = rs.getString("hoten");

        Date ngaySQL = rs.getDate("ngaysinh");
        LocalDate ngaysinh = ngaySQL == null ? null : ngaySQL.toLocalDate();

        gioitinh gt = docGioiTinh(rs.getString("gioitinh"));

        String sdt = rs.getString("sdt");
        String email = rs.getString("email");
        String diachi = rs.getString("diachi");
        String tiensubenh = rs.getString("tiensubenh");

        String tt = rs.getString("trangthai");
        trangthaidieutri trangthai = tt == null || tt.isBlank() ? null : trangthaidieutri.valueOf(tt.trim());

        Timestamp tao = rs.getTimestamp("NgayTao");
        return new BenhNhan(maBN, hoten, ngaysinh, gt, sdt, email, diachi, tiensubenh, trangthai, rs.getString("TrangThaiHoSo"), rs.getString("Cccd"), rs.getString("NgheNghiep"), rs.getString("TenNguoiLienHe"), rs.getString("SdtNguoiLienHe"), rs.getString("DiUng"), rs.getString("GhiChu"), tao == null ? null : tao.toLocalDateTime());
    }
}