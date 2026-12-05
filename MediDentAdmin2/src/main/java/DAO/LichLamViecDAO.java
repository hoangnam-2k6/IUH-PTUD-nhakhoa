package DAO;

import ConnectDB.ConnectDB;
import Entity.LichLamViec;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public final class LichLamViecDAO {

    private static final String COT = "maLLV, maNV, ngayLamViec, gioBatDau, gioKetThuc, phongKham, trangThai";

    // 1. Lấy danh sách và tìm kiếm lịch làm việc
    public List<LichLamViec> danhSach(String tuKhoa) throws SQLException {
        List<LichLamViec> ds = new ArrayList<>();

        String sql = "SELECT " + COT + " FROM dbo.LichLamViec WHERE CONVERT(VARCHAR(20), maLLV) LIKE ? OR CONVERT(VARCHAR(20), maNV) LIKE ? OR ISNULL(phongKham, N'') LIKE ? ORDER BY ngayLamViec DESC, gioBatDau";

        try (Connection con = ConnectDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            String mau = "%" + (tuKhoa == null ? "" : tuKhoa.trim()) + "%";

            ps.setString(1, mau);
            ps.setString(2, mau);
            ps.setString(3, mau);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next())
                    ds.add(doc(rs));
            }
        }

        return ds;
    }

    // 2. Lấy danh sách nhân viên đang làm việc
    public List<String[]> danhSachNhanVien() throws SQLException {
        List<String[]> ds = new ArrayList<>();

        String sql = "SELECT maNV, hoTen FROM dbo.NhanVien WHERE trangThai = N'Đang làm việc' ORDER BY hoTen";

        try (Connection con = ConnectDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                ds.add(new String[]{
                    rs.getString("maNV"),
                    rs.getString("hoTen")
                });
            }
        }

        return ds;
    }

    // 3. Thêm hoặc cập nhật ca làm việc
    public void luu(LichLamViec l, boolean sua) throws SQLException {

        if (l == null)
            throw new IllegalArgumentException("Thông tin ca làm việc không được để trống.");

        // Kiểm tra ràng buộc từ class validation có sẵn
        validation.Regex_LichLamViec.kiemTra(l);

        String sql = sua
                ? "UPDATE dbo.LichLamViec SET maNV = ?, ngayLamViec = ?, gioBatDau = ?, gioKetThuc = ?, phongKham = ?, trangThai = ? WHERE maLLV = ?"
                : "INSERT INTO dbo.LichLamViec (maNV, ngayLamViec, gioBatDau, gioKetThuc, phongKham, trangThai) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection con = ConnectDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ganDuLieu(ps, l);

            if (sua)
                ps.setInt(7, l.getMaLLV());

            if (ps.executeUpdate() != 1)
                throw new SQLException("Không lưu được ca làm việc.");
        }
    }

    // 4. Hủy ca làm việc
    public void huy(int ma) throws SQLException {

        if (ma <= 0)
            throw new IllegalArgumentException("Mã lịch làm việc không hợp lệ.");

        String sql = "UPDATE dbo.LichLamViec SET trangThai = N'Đã hủy' WHERE maLLV = ?";

        try (Connection con = ConnectDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, ma);

            if (ps.executeUpdate() != 1)
                throw new SQLException("Không tìm thấy ca làm việc.");
        }
    }

    // 5. Gán dữ liệu dùng chung cho thêm và sửa
    private void ganDuLieu(PreparedStatement ps, LichLamViec l) throws SQLException {

        ps.setInt(1, l.getNhanVien().getMaNV());
        ps.setDate(2, Date.valueOf(l.getNgayLamViec()));
        ps.setTime(3, Time.valueOf(l.getGioBatDau()));
        ps.setTime(4, Time.valueOf(l.getGioKetThuc()));
        ps.setString(5, l.getPhongKham());
        ps.setString(6, l.getTrangThai().toString());
    }

    // 6. Chuyển dữ liệu SQL thành đối tượng LichLamViec
    private LichLamViec doc(ResultSet rs) throws SQLException {
        Entity.NhanVien nv = new Entity.NhanVien();
        nv.setMaNV(rs.getInt("maNV"));
        return new LichLamViec(
                rs.getInt("maLLV"),
                nv,
                rs.getDate("ngayLamViec").toLocalDate(),
                rs.getTime("gioBatDau").toLocalTime(),
                rs.getTime("gioKetThuc").toLocalTime(),
                rs.getString("phongKham"),
                enums.TrangThaiLichLamViec.tuDb(rs.getString("trangThai")));
    }
}