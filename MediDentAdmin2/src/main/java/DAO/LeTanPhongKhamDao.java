package DAO;

import ConnectDB.ConnectDB;
import Entity.PhongKham;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class LeTanPhongKhamDao {

    public static final String HOAT_DONG = "Hoạt động";
    public static final String NGUNG_HOAT_DONG = "Ngừng hoạt động";

    private static final String COT = "MaPhong, TenPhong, SucChua, TrangThai";

    // 1. Lấy tất cả phòng khám
    public List<PhongKham> findAll() throws SQLException {
        return danhSach(false);
    }

    // 2. Lấy phòng khám đang hoạt động
    public List<PhongKham> findDangHoatDong() throws SQLException {
        return danhSach(true);
    }

    // 3. Hàm lấy danh sách phòng khám dùng chung
    private List<PhongKham> danhSach(boolean chiHoatDong) throws SQLException {
        List<PhongKham> ds = new ArrayList<>();

        String sql = "SELECT " + COT + " FROM PhongKham";

        if (chiHoatDong)
            sql += " WHERE TrangThai = ?";

        sql += " ORDER BY TenPhong";

        try (Connection con = ConnectDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            if (chiHoatDong)
                ps.setString(1, HOAT_DONG);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next())
                    ds.add(doc(rs));
            }
        }

        return ds;
    }

    // 4. Tìm phòng khám theo mã
    public PhongKham findById(int maPhong) throws SQLException {
        String sql = "SELECT " + COT + " FROM PhongKham WHERE MaPhong = ?";

        try (Connection con = ConnectDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, maPhong);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? doc(rs) : null;
            }
        }
    }

    // 5. Thêm phòng khám
    public int them(PhongKham p) throws SQLException {
        kiemTra(p);

        String sql = "INSERT INTO PhongKham (TenPhong, SucChua, TrangThai) VALUES (?, ?, ?)";

        try (Connection con = ConnectDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ganDuLieu(ps, p);
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (!rs.next())
                    throw new SQLException("Không lấy được mã phòng khám.");

                return rs.getInt(1);
            }
        }
    }

    // 6. Cập nhật phòng khám
    public void capNhat(PhongKham p) throws SQLException {
        kiemTra(p);

        String sql = "UPDATE PhongKham SET TenPhong = ?, SucChua = ?, TrangThai = ? WHERE MaPhong = ?";

        try (Connection con = ConnectDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ganDuLieu(ps, p);
            ps.setInt(4, p.getMaPhong());

            if (ps.executeUpdate() != 1)
                throw new SQLException("Không tìm thấy phòng khám.");
        }
    }

    // 7. Thay đổi trạng thái phòng khám
    public void doiTrangThai(int maPhong, String trangThai) throws SQLException {
        if (!HOAT_DONG.equals(trangThai) && !NGUNG_HOAT_DONG.equals(trangThai))
            throw new IllegalArgumentException("Trạng thái phòng khám không hợp lệ.");

        String sql = "UPDATE PhongKham SET TrangThai = ? WHERE MaPhong = ?";

        try (Connection con = ConnectDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, trangThai);
            ps.setInt(2, maPhong);

            if (ps.executeUpdate() != 1)
                throw new SQLException("Không tìm thấy phòng khám.");
        }
    }

    // 8. Đếm số bệnh nhân đã nhận trong phòng theo ngày
    public int demBenhNhanTrongPhong(int maPhong, LocalDate ngay) throws SQLException {
        String sql = "SELECT COUNT(*) FROM PhieuKham WHERE MaPhong = ? AND NgayKham = ? AND TrangThai <> ?";

        try (Connection con = ConnectDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, maPhong);
            ps.setDate(2, Date.valueOf(ngay));
            ps.setString(3, LeTanPhieuKhamDao.DA_HUY);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    // 9. Đếm phòng khám đang hoạt động
    public int demDangHoatDong() throws SQLException {
        String sql = "SELECT COUNT(*) FROM PhongKham WHERE TrangThai = ?";

        try (Connection con = ConnectDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, HOAT_DONG);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    // 10. Gán dữ liệu dùng chung
    private void ganDuLieu(PreparedStatement ps, PhongKham p) throws SQLException {
        ps.setString(1, p.getTenPhong().trim());
        ps.setInt(2, p.getSucChua());
        ps.setString(3, p.getTrangThai() == null ? HOAT_DONG : p.getTrangThai());
    }

    // 11. Kiểm tra dữ liệu phòng khám
    private void kiemTra(PhongKham p) {

        if (p == null || p.getTenPhong() == null || p.getTenPhong().isBlank())
            throw new IllegalArgumentException("Tên phòng không được để trống.");

        if (p.getSucChua() <= 0)
            throw new IllegalArgumentException("Sức chứa phải lớn hơn 0.");

        String tt = p.getTrangThai();

        if (tt != null && !HOAT_DONG.equals(tt) && !NGUNG_HOAT_DONG.equals(tt))
            throw new IllegalArgumentException("Trạng thái phòng khám không hợp lệ.");
    }

    // 12. Chuyển dữ liệu SQL thành đối tượng
    private PhongKham doc(ResultSet rs) throws SQLException {
        PhongKham p = new PhongKham();

        p.setMaPhong(rs.getInt("MaPhong"));
        p.setTenPhong(rs.getString("TenPhong"));
        p.setSucChua(rs.getInt("SucChua"));
        p.setTrangThai(rs.getString("TrangThai"));

        return p;
    }

    // 10. Bác sĩ cố định của phòng: {MaBS, HoTen}, hoặc null nếu phòng chưa có bác sĩ
    public String[] bacSiCuaPhong(int maPhong) throws SQLException {
        String sql = "SELECT b.maNV, nv.hoTen FROM PhongKham p JOIN BacSi b ON b.maNV = p.MaBS "
                + "JOIN NhanVien nv ON nv.maNV = b.maNV "
                + "WHERE p.MaPhong = ? AND b.TrangThaiBacSi = N'Hoạt động'";
        try (Connection con = ConnectDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, maPhong);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? new String[]{String.valueOf(rs.getInt(1)), rs.getString(2)} : null;
            }
        }
    }
}