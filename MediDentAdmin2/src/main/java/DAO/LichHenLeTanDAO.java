package DAO;

import Entity.TaiKhoan;
import Entity.BenhNhan;
import Entity.BacSi;
import ConnectDB.ConnectDB;
import Entity.LichHen;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class LichHenLeTanDAO {

    public static final String CHO_XAC_NHAN = "Chờ xác nhận";
    public static final String DA_XAC_NHAN = "Đã xác nhận";
    public static final String DA_DEN = "Đã đến";
    public static final String HOAN_THANH = "Hoàn thành";
    public static final String DA_HUY = "Đã hủy";

    private static final String SELECT = "SELECT l.MaLH, l.MaBN, l.MaBS, l.MaTK, l.NgayGio, l.TrangThai, l.GhiChu, l.YeuCau, l.NgayGioMoi, b.HoTen AS BenhNhan, nv.hoTen AS BacSi FROM dbo.LichHen l JOIN dbo.BenhNhan b ON b.MaBN = l.MaBN JOIN dbo.NhanVien nv ON nv.maNV = l.MaBS ";

    // 1. Lấy tất cả lịch hẹn
    public List<LichHen> timTatCa() throws SQLException {
        List<LichHen> ds = new ArrayList<>();

        String sql = SELECT + "ORDER BY l.NgayGio DESC";

        try (Connection con = ConnectDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next())
                ds.add(doc(rs));
        }

        return ds;
    }

    // 2. Lấy lịch hẹn theo ngày
    public List<LichHen> timTheoNgay(LocalDate ngay) throws SQLException {
        List<LichHen> ds = new ArrayList<>();

        String sql = SELECT + "WHERE l.NgayGio >= ? AND l.NgayGio < ? ORDER BY l.NgayGio";

        try (Connection con = ConnectDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setTimestamp(1, Timestamp.valueOf(ngay.atStartOfDay()));
            ps.setTimestamp(2, Timestamp.valueOf(ngay.plusDays(1).atStartOfDay()));

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next())
                    ds.add(doc(rs));
            }
        }

        return ds;
    }

    // 3. Tạo lịch hẹn
    public int tao(int maBN, int maBS, LocalDateTime ngayGio, String ghiChu, Integer maTK) throws SQLException {

        kiemTra(maBN, maBS, ngayGio);

        String sql = "INSERT INTO dbo.LichHen (MaBN, MaBS, MaTK, NgayGio, TrangThai, GhiChu) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection con = ConnectDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, maBN);
            ps.setInt(2, maBS);

            if (maTK == null)
                ps.setNull(3, Types.INTEGER);
            else
                ps.setInt(3, maTK);

            ps.setTimestamp(4, Timestamp.valueOf(ngayGio));
            ps.setString(5, CHO_XAC_NHAN);
            ps.setString(6, ghiChu);

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (!rs.next())
                    throw new SQLException("Không lấy được mã lịch hẹn.");

                return rs.getInt(1);
            }
        }
    }

    // 4. Cập nhật lịch hẹn chưa kết thúc
    public void capNhat(int ma, int maBN, int maBS, LocalDateTime ngayGio, String ghiChu) throws SQLException {

        kiemTra(maBN, maBS, ngayGio);

        String sql = "UPDATE dbo.LichHen SET MaBN = ?, MaBS = ?, NgayGio = ?, GhiChu = ? WHERE MaLH = ? AND TrangThai IN (?, ?)";

        try (Connection con = ConnectDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, maBN);
            ps.setInt(2, maBS);
            ps.setTimestamp(3, Timestamp.valueOf(ngayGio));
            ps.setString(4, ghiChu);
            ps.setInt(5, ma);
            ps.setString(6, CHO_XAC_NHAN);
            ps.setString(7, DA_XAC_NHAN);

            if (ps.executeUpdate() != 1)
                throw new SQLException("Lịch không thể chỉnh sửa.");
        }
    }

    // 5. Xác nhận lịch hẹn
    public void xacNhan(int ma) throws SQLException {

        String sql = "UPDATE dbo.LichHen SET TrangThai = ? WHERE MaLH = ? AND TrangThai = ?";

        try (Connection con = ConnectDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, DA_XAC_NHAN);
            ps.setInt(2, ma);
            ps.setString(3, CHO_XAC_NHAN);

            if (ps.executeUpdate() != 1)
                throw new SQLException("Lịch đã được xử lý.");
        }
    }

    // 6. Hủy lịch hẹn
    public void huy(int ma, String lyDo) throws SQLException {

        String sql = "UPDATE dbo.LichHen SET TrangThai = ?, GhiChu = ?, YeuCau = NULL, NgayGioMoi = NULL WHERE MaLH = ? AND TrangThai NOT IN (?, ?)";

        try (Connection con = ConnectDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, DA_HUY);
            ps.setString(2, lyDo);
            ps.setInt(3, ma);
            ps.setString(4, HOAN_THANH);
            ps.setString(5, DA_HUY);

            if (ps.executeUpdate() != 1)
                throw new SQLException("Không thể hủy lịch này.");
        }
    }

    // 7. Xử lý yêu cầu thay đổi lịch
    public void xuLyYeuCau(int ma, boolean chapNhan) throws SQLException {

        String sql = chapNhan
                ? "UPDATE dbo.LichHen SET NgayGio = ISNULL(NgayGioMoi, NgayGio), NgayGioMoi = NULL, YeuCau = NULL WHERE MaLH = ? AND YeuCau IS NOT NULL"
                : "UPDATE dbo.LichHen SET NgayGioMoi = NULL, YeuCau = NULL WHERE MaLH = ? AND YeuCau IS NOT NULL";

        try (Connection con = ConnectDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, ma);

            if (ps.executeUpdate() != 1)
                throw new SQLException("Không tìm thấy lịch có yêu cầu cần xử lý.");
        }
    }

    // 8. Kiểm tra thông tin lịch hẹn
    private void kiemTra(int maBN, int maBS, LocalDateTime ngayGio) {

        if (maBN <= 0 || maBS <= 0)
            throw new IllegalArgumentException("Phải chọn bệnh nhân và bác sĩ.");

        if (ngayGio == null)
            throw new IllegalArgumentException("Vui lòng chọn ngày giờ hẹn.");

        if (!ngayGio.isAfter(LocalDateTime.now()))
            throw new IllegalArgumentException("Thời gian hẹn phải ở tương lai.");
    }

    // 9. Chuyển dữ liệu SQL thành đối tượng lịch hẹn
    private static LichHen doc(ResultSet rs) throws SQLException {
        LichHen l = new LichHen();

        l.setMaLH(rs.getInt("MaLH"));
        BenhNhan doiTuongBenhNhan = new BenhNhan();
        doiTuongBenhNhan.setMaBN(rs.getInt("MaBN"));
        l.setBenhNhan(doiTuongBenhNhan);
        BacSi doiTuongBacSi = new BacSi();
        doiTuongBacSi.setMaNV(rs.getInt("MaBS"));
        l.setBacSi(doiTuongBacSi);
        int maTK = rs.getInt("MaTK");
        if (!rs.wasNull()) {
            TaiKhoan doiTuongTaiKhoan = new TaiKhoan();
            doiTuongTaiKhoan.setMaTK(maTK);
            l.setTaiKhoan(doiTuongTaiKhoan);
        }

        Timestamp ngay = rs.getTimestamp("NgayGio");
        l.setNgayGio(ngay == null ? null : ngay.toLocalDateTime());

        Timestamp moi = rs.getTimestamp("NgayGioMoi");
        l.setNgayGioMoi(moi == null ? null : moi.toLocalDateTime());

        l.setTrangThai(enums.TrangThaiLichHen.tuDb(rs.getString("TrangThai")));
        l.setGhiChu(rs.getString("GhiChu"));
        l.setYeuCau(rs.getString("YeuCau"));
        l.getBenhNhan().setHoTen(rs.getString("BenhNhan"));
        l.getBacSi().setHoTen(rs.getString("BacSi"));

        return l;
    }
}