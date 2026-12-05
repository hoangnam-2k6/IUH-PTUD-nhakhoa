package DAO;

import ConnectDB.ConnectDB;
import Entity.BacSi;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LeTanBacSiDao {

    public static final String HOAT_DONG = "Hoạt động";
    public static final String NGUNG_HOAT_DONG = "Ngừng hoạt động";

    private static final String COT = "bs.maNV AS MaBS, nv.hoTen AS HoTen, bs.ChuyenKhoa, bs.TrangThaiBacSi AS TrangThai";
    private static final String TU = " FROM dbo.BacSi bs JOIN dbo.NhanVien nv ON nv.maNV = bs.maNV";

    // 1. Lấy tất cả bác sĩ
    public List<BacSi> findAll() throws SQLException {
        return tim(null, false);
    }

    // 2. Lấy bác sĩ đang hoạt động
    public List<BacSi> findDangHoatDong() throws SQLException {
        return tim(null, true);
    }

    // 3. Tìm kiếm bác sĩ
    public List<BacSi> tim(String tuKhoa, boolean chiHoatDong) throws SQLException {
        List<BacSi> ds = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT " + COT + TU + " WHERE 1 = 1");

        boolean coTuKhoa = tuKhoa != null && !tuKhoa.isBlank();

        if (chiHoatDong)
            sql.append(" AND bs.TrangThaiBacSi = N'Hoạt động'");

        if (coTuKhoa)
            sql.append(" AND (nv.hoTen COLLATE Vietnamese_CI_AI LIKE ? OR bs.ChuyenKhoa COLLATE Vietnamese_CI_AI LIKE ?)");

        sql.append(" ORDER BY nv.hoTen");

        try (Connection con = ConnectDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {

            if (coTuKhoa) {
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
    public BacSi findById(int maBS) throws SQLException {
        String sql = "SELECT " + COT + TU + " WHERE bs.maNV = ?";

        try (Connection con = ConnectDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, maBS);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? doc(rs) : null;
            }
        }
    }

    // 5. Thêm bác sĩ (NhanVien + BacSi trong một giao dịch)
    public int them(BacSi bs) throws SQLException {
        kiemTra(bs);

        try (Connection con = ConnectDB.getConnection()) {
            con.setAutoCommit(false);
            try {
                int ma;
                try (PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO dbo.NhanVien (hoTen, chucVu) VALUES (?, N'Bác sĩ')",
                        Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, bs.getHoTen().trim());
                    ps.executeUpdate();
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (!rs.next())
                            throw new SQLException("Không lấy được mã bác sĩ vừa tạo.");
                        ma = rs.getInt(1);
                    }
                }
                try (PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO dbo.BacSi (maNV, ChuyenKhoa, TrangThaiBacSi) VALUES (?, ?, ?)")) {
                    ps.setInt(1, ma);
                    ps.setString(2, rong(bs.getChuyenKhoa()));
                    ps.setString(3, bs.getTrangThaiBacSi() == null ? HOAT_DONG : bs.getTrangThaiBacSi());
                    ps.executeUpdate();
                }
                con.commit();
                return ma;
            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        }
    }

    // 6. Cập nhật bác sĩ
    public void capNhat(BacSi bs) throws SQLException {
        kiemTra(bs);

        try (Connection con = ConnectDB.getConnection()) {
            con.setAutoCommit(false);
            try {
                try (PreparedStatement ps = con.prepareStatement(
                        "UPDATE dbo.BacSi SET ChuyenKhoa = ?, TrangThaiBacSi = ? WHERE maNV = ?")) {
                    ps.setString(1, rong(bs.getChuyenKhoa()));
                    ps.setString(2, bs.getTrangThaiBacSi() == null ? HOAT_DONG : bs.getTrangThaiBacSi());
                    ps.setInt(3, bs.getMaNV());
                    if (ps.executeUpdate() == 0)
                        throw new IllegalArgumentException("Không tìm thấy bác sĩ.");
                }
                try (PreparedStatement ps = con.prepareStatement(
                        "UPDATE dbo.NhanVien SET hoTen = ? WHERE maNV = ?")) {
                    ps.setString(1, bs.getHoTen().trim());
                    ps.setInt(2, bs.getMaNV());
                    ps.executeUpdate();
                }
                con.commit();
            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        }
    }

    // 7. Thay đổi trạng thái
    public void doiTrangThai(int maBS, String trangThai) throws SQLException {

        if (!HOAT_DONG.equals(trangThai) && !NGUNG_HOAT_DONG.equals(trangThai))
            throw new IllegalArgumentException("Trạng thái bác sĩ không hợp lệ.");

        String sql = "UPDATE dbo.BacSi SET TrangThaiBacSi = ? WHERE maNV = ?";

        try (Connection con = ConnectDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, trangThai);
            ps.setInt(2, maBS);

            if (ps.executeUpdate() == 0)
                throw new IllegalArgumentException("Không tìm thấy bác sĩ.");
        }
    }

    // 9. Kiểm tra dữ liệu
    private void kiemTra(BacSi bs) {

        if (bs == null || bs.getHoTen() == null || bs.getHoTen().isBlank())
            throw new IllegalArgumentException("Họ tên bác sĩ không được để trống.");

        String trangThai = bs.getTrangThaiBacSi();

        if (trangThai != null && !HOAT_DONG.equals(trangThai) && !NGUNG_HOAT_DONG.equals(trangThai))
            throw new IllegalArgumentException("Trạng thái bác sĩ không hợp lệ.");
    }

    // 10. Chuẩn hóa chuỗi
    private static String rong(String s) {
        if (s == null) return null;

        String t = s.trim();
        return t.isEmpty() ? null : t;
    }

    // 11. Chuyển dữ liệu SQL thành đối tượng
    private BacSi doc(ResultSet rs) throws SQLException {
        BacSi bs = new BacSi();

        bs.setMaNV(rs.getInt("MaBS"));
        bs.setHoTen(rs.getString("HoTen"));
        bs.setChuyenKhoa(rs.getString("ChuyenKhoa"));
        bs.setTrangThaiBacSi(rs.getString("TrangThai"));

        return bs;
    }
}