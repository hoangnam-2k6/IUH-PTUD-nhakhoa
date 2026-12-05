package DAO;

import ConnectDB.ConnectDB;
import Entity.BacSi;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BacSiDao {
    public static final String HOAT_DONG = "Hoạt động";
    public static final String NGUNG_HOAT_DONG = "Ngừng hoạt động";

    private static final String COT = "MaBS, HoTen, ChuyenKhoa, TrangThai";

    // 1. Lấy tất cả bác sĩ
    public List<BacSi> timTatCa() throws SQLException {
        return tim(null, false);
    }

    // 2. Lấy bác sĩ đang hoạt động
    public List<BacSi> timDangHoatDong() throws SQLException {
        return tim(null, true);
    }

    // 3. Tìm kiếm bác sĩ
    public List<BacSi> tim(String tuKhoa, boolean chiHoatDong) throws SQLException {
        List<BacSi> ds = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT " + COT + " FROM BacSi WHERE 1 = 1");

        if (chiHoatDong)
            sql.append(" AND TrangThai = N'Hoạt động'");

        if (tuKhoa != null && !tuKhoa.isBlank())
            sql.append(" AND (HoTen COLLATE Vietnamese_CI_AI LIKE ? OR ChuyenKhoa COLLATE Vietnamese_CI_AI LIKE ?)");

        sql.append(" ORDER BY HoTen");

        try (Connection con = ConnectDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {

            if (tuKhoa != null && !tuKhoa.isBlank()) {
                String mau = "%" + tuKhoa.trim() + "%";
                ps.setString(1, mau);
                ps.setString(2, mau);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ds.add(doc(rs));
                }
            }
        }

        return ds;
    }

    // 4. Tìm bác sĩ theo mã
    public BacSi timTheoMa(int maBS) throws SQLException {
        String sql = "SELECT " + COT + " FROM BacSi WHERE MaBS = ?";

        try (Connection con = ConnectDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, maBS);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? doc(rs) : null;
            }
        }
    }

    // 5. Thêm bác sĩ
    public int them(BacSi bs) throws SQLException {
        kiemTra(bs);
        String sql = "INSERT INTO BacSi (HoTen, ChuyenKhoa, TrangThai) VALUES (?, ?, ?)";

        try (Connection con = ConnectDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, bs.getHoTen().trim());
            ps.setString(2, rong(bs.getChuyenKhoa()));
            ps.setString(3, bs.getTrangThaiBacSi() == null ? HOAT_DONG : bs.getTrangThaiBacSi());

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (!rs.next())
                    throw new SQLException("Không lấy được mã bác sĩ vừa tạo.");

                return rs.getInt(1);
            }
        }
    }

    // 6. Cập nhật bác sĩ
    public void capNhat(BacSi bs) throws SQLException {
        kiemTra(bs);
        String sql = "UPDATE BacSi SET HoTen = ?, ChuyenKhoa = ?, TrangThai = ? WHERE MaBS = ?";

        try (Connection con = ConnectDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, bs.getHoTen().trim());
            ps.setString(2, rong(bs.getChuyenKhoa()));
            ps.setString(3, bs.getTrangThaiBacSi() == null ? HOAT_DONG : bs.getTrangThaiBacSi());
            ps.setInt(4, bs.getMaNV());

            if (ps.executeUpdate() == 0)
                throw new IllegalArgumentException("Không tìm thấy bác sĩ.");
        }
    }

    // 7. Thay đổi trạng thái bác sĩ
    public void doiTrangThai(int maBS, String trangThai) throws SQLException {
        if (!HOAT_DONG.equals(trangThai) && !NGUNG_HOAT_DONG.equals(trangThai))
            throw new IllegalArgumentException("Trạng thái bác sĩ không hợp lệ.");

        String sql = "UPDATE BacSi SET TrangThai = ? WHERE MaBS = ?";

        try (Connection con = ConnectDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, trangThai);
            ps.setInt(2, maBS);

            if (ps.executeUpdate() == 0)
                throw new IllegalArgumentException("Không tìm thấy bác sĩ.");
        }
    }

    // 8. Kiểm tra dữ liệu bác sĩ
    private void kiemTra(BacSi bs) {
        if (bs == null || bs.getHoTen() == null || bs.getHoTen().isBlank())
            throw new IllegalArgumentException("Họ tên bác sĩ không được để trống.");

        String trangThai = bs.getTrangThaiBacSi();

        if (trangThai != null && !HOAT_DONG.equals(trangThai) && !NGUNG_HOAT_DONG.equals(trangThai))
            throw new IllegalArgumentException("Trạng thái bác sĩ không hợp lệ.");
    }

    // 9. Chuẩn hóa chuỗi
    private static String rong(String s) {
        if (s == null) return null;

        String t = s.trim();
        return t.isEmpty() ? null : t;
    }

    // 10. Chuyển dữ liệu SQL thành đối tượng bác sĩ
    private BacSi doc(ResultSet rs) throws SQLException {
        BacSi bs = new BacSi();

        bs.setMaNV(rs.getInt("MaBS"));
        bs.setHoTen(rs.getString("HoTen"));
        bs.setChuyenKhoa(rs.getString("ChuyenKhoa"));
        bs.setTrangThaiBacSi(rs.getString("TrangThai"));

        return bs;
    }
}