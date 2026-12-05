package DAO;

import ConnectDB.ConnectDB;
import Entity.DichVu;
import enums.trangthai_dichvu;
import java.sql.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class DichVuDAO {

    ArrayList<DichVu> dsdv;
    DichVu dv;

    private static final String COT = "maDV, tenDV, moTa, donGia, trangThai";

    public DichVuDAO() {
        dsdv = new ArrayList<>();
        dv = new DichVu();
    }

    // 1. Lấy tất cả dịch vụ
    public ArrayList<DichVu> layTatCaDichvu() {
        return timDichVu(null, null, null, null);
    }

    // 2. Thêm dịch vụ mới
    public boolean themMoi(DichVu dv) {
        String sql = "INSERT INTO DichVu (tenDV, moTa, donGia, trangThai) VALUES (?, ?, ?, ?)";

        try (Connection con = ConnectDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ganDuLieu(ps, dv);

            int n = ps.executeUpdate();

            if (n > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        dv.setMaDV(rs.getInt(1));
                    }
                }
            }

            return n > 0;

        } catch (SQLException e) {
            throw new IllegalStateException("Thêm dịch vụ thất bại: " + e.getMessage(), e);
        }
    }

    // 3. Cập nhật dịch vụ
    public boolean capNhat(DichVu dv) {
        String sql = "UPDATE DichVu SET tenDV = ?, moTa = ?, donGia = ?, trangThai = ? WHERE maDV = ?";

        try (Connection con = ConnectDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ganDuLieu(ps, dv);
            ps.setInt(5, dv.getMaDV());

            return ps.executeUpdate() > 0;

        } catch (SQLException | NumberFormatException e) {
            throw new IllegalStateException("Cập nhật dịch vụ thất bại: " + e.getMessage(), e);
        }
    }

    // 4. Ngừng áp dụng dịch vụ, không xóa dữ liệu khỏi SQL
    public boolean xoa(String maDV) {
        String sql = "UPDATE DichVu SET trangThai = ? WHERE maDV = ?";

        try (Connection con = ConnectDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, trangthai_dichvu.NGUNGAPDUNG.name());
            ps.setInt(2, util.MaSo.doc(maDV));

            return ps.executeUpdate() > 0;

        } catch (SQLException | NumberFormatException e) {
            throw new IllegalStateException("Ngừng áp dụng dịch vụ thất bại: " + e.getMessage(), e);
        }
    }

    // 5. Tìm kiếm và lọc dịch vụ
    public ArrayList<DichVu> timDichVu(String tuKhoa, BigDecimal giaTu, BigDecimal giaDen, trangthai_dichvu tt) {

        if (giaTu != null && giaDen != null && giaTu.compareTo(giaDen) > 0) {
            throw new IllegalArgumentException("Giá từ không được lớn hơn giá đến.");
        }

        ArrayList<DichVu> ds = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT " + COT + " FROM DichVu WHERE 1 = 1");

        boolean coTuKhoa = tuKhoa != null && !tuKhoa.isBlank();

        if (coTuKhoa)
            sql.append(" AND (CAST(maDV AS NVARCHAR(30)) LIKE ? OR tenDV LIKE ? OR moTa LIKE ?)");

        if (giaTu != null)
            sql.append(" AND donGia >= ?");

        if (giaDen != null)
            sql.append(" AND donGia <= ?");

        if (tt != null)
            sql.append(" AND trangThai = ?");

        sql.append(" ORDER BY maDV DESC");

        try (Connection con = ConnectDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {

            int i = 1;

            if (coTuKhoa) {
                String mau = "%" + tuKhoa.trim() + "%";
                ps.setString(i++, mau);
                ps.setString(i++, mau);
                ps.setString(i++, mau);
            }

            if (giaTu != null)
                ps.setBigDecimal(i++, giaTu);

            if (giaDen != null)
                ps.setBigDecimal(i++, giaDen);

            if (tt != null)
                ps.setString(i++, tt.name());

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ds.add(doc(rs));
                }
            }

        } catch (SQLException | IllegalArgumentException e) {
            throw new IllegalStateException("Tìm dịch vụ thất bại: " + e.getMessage(), e);
        }

        return ds;
    }

    // 6. Tìm dịch vụ theo mã
    public DichVu layDichVuByMaDV(String maDV) throws SQLException {
        String sql = "SELECT " + COT + " FROM DichVu WHERE maDV = ?";

        try (Connection con = ConnectDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, util.MaSo.doc(maDV));

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? doc(rs) : null;
            }
        }
    }

    // 7. Lấy dịch vụ đang áp dụng
    public List<DichVu> timDangHoatDong() throws SQLException {
        List<DichVu> ds = new ArrayList<>();
        String sql = "SELECT " + COT + " FROM dbo.DichVu WHERE TrangThai = ? ORDER BY TenDV";

        try (Connection con = ConnectDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, trangthai_dichvu.DANGAPDUNG.name());

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ds.add(doc(rs));
                }
            }
        }

        return ds;
    }

    // 8. Lấy mã dịch vụ dự kiến để hiển thị trên form
    public String layMaDichVuTiepTheo() throws SQLException {
        String sql = "SELECT ISNULL(MAX(MaDV), 0) + 1 FROM dbo.DichVu";

        try (Connection con = ConnectDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            return "DV" + String.format("%06d", rs.next() ? rs.getInt(1) : 1);
        }
    }

    // 9. Gán dữ liệu dùng chung cho thêm và cập nhật
    private void ganDuLieu(PreparedStatement ps, DichVu dv) throws SQLException {
        ps.setString(1, dv.getTenDV());
        ps.setString(2, dv.getMoTa());
        ps.setBigDecimal(3, dv.getDonGia());

        if (dv.getTrangThai() != null)
            ps.setString(4, dv.getTrangThai().name());
        else
            ps.setString(4, trangthai_dichvu.DANGAPDUNG.name());
    }

    // 10. Chuyển dữ liệu SQL thành đối tượng dịch vụ
    private DichVu doc(ResultSet rs) throws SQLException {
        int maDV = rs.getInt("maDV");
        String tenDV = rs.getString("tenDV");
        String moTa = rs.getString("moTa");
        BigDecimal donGia = rs.getBigDecimal("donGia");

        String tt = rs.getString("trangThai");

        trangthai_dichvu trangThai = tt == null || tt.isBlank() ? null : trangthai_dichvu.valueOf(tt.trim());

        return new DichVu(maDV, tenDV, moTa, donGia, trangThai);
    }
}