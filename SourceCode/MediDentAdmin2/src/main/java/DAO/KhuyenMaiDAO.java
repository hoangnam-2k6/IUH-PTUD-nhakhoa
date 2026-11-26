package DAO;

import ConnectDB.ConnectDB;
import Entity.KhuyenMai;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class KhuyenMaiDAO {

    @FunctionalInterface
    public interface NguonKetNoi {
        Connection mo() throws SQLException;
    }

    private final NguonKetNoi ketNoi;

    // Constructor mặc định sử dụng ConnectDB
    public KhuyenMaiDAO() {
        this(ConnectDB::getConnection);
    }

    // Giữ constructor cũ để tương thích với các class khác
    public KhuyenMaiDAO(NguonKetNoi ketNoi) {
        this.ketNoi = Objects.requireNonNull(ketNoi);
    }

    // 1. Kiểm tra quyền quản lý khuyến mãi
    private void canQuanLy(Connection con, int maTK) throws SQLException {
        String sql = """
                SELECT 1 FROM dbo.TaiKhoan t
                JOIN dbo.VaiTro v ON v.maVaiTro = t.maVaiTro
                JOIN dbo.NhanVien n ON n.maTK = t.maTK
                WHERE t.maTK = ?
                AND t.trangThai = N'Hoạt động'
                AND n.trangThai = N'Đang làm việc'
                AND ((t.tenDangNhap = 'full' AND v.tenVaiTro = N'Quản trị viên')
                OR (v.tenVaiTro IN (N'Quản lý phòng khám', N'Lễ tân')
                AND EXISTS (SELECT 1 FROM dbo.VaiTroQuyen p
                WHERE p.maVaiTro = t.maVaiTro AND p.maQuyen = 'QL_KHUYENMAI')))
                """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, maTK);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next())
                    throw new SQLException("Bạn không có quyền quản lý mã khuyến mãi.");
            }
        }
    }

    // 2. Tính số tiền được giảm
    public static BigDecimal tinhGiam(BigDecimal tienGoc, String loai, BigDecimal giaTri) {

        if (tienGoc == null || tienGoc.signum() < 0 || giaTri == null || giaTri.signum() <= 0)
            throw new IllegalArgumentException("Giá trị khuyến mãi không hợp lệ.");

        // Giảm theo phần trăm
        if ("PHAN_TRAM".equals(loai)) {
            if (giaTri.compareTo(new BigDecimal("100")) > 0)
                throw new IllegalArgumentException("Phần trăm quá 100.");

            return tienGoc.multiply(giaTri).divide(new BigDecimal("100"), 0, RoundingMode.HALF_UP).min(tienGoc);
        }

        // Giảm theo số tiền cố định
        if ("SO_TIEN".equals(loai))
            return giaTri.setScale(0, RoundingMode.HALF_UP).min(tienGoc);

        throw new IllegalArgumentException("Loại khuyến mãi không hợp lệ.");
    }

    // 3. Lấy danh sách khuyến mãi
    public List<KhuyenMai> danhSachKhuyenMai(int actor) throws SQLException {
        List<KhuyenMai> ds = new ArrayList<>();
        String sql = "SELECT maKM, tenKM, loaiGiam, giaTri, ngayBatDau, ngayKetThuc, trangThai FROM dbo.KhuyenMai ORDER BY trangThai DESC, ngayKetThuc DESC, maKM";

        try (Connection con = ketNoi.mo()) {
            canQuanLy(con, actor);

            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    ds.add(doc(rs));
                }
            }
        }

        return ds;
    }

    // 4. Thêm hoặc cập nhật khuyến mãi
    public String luuKhuyenMai(KhuyenMai km, boolean taoMoi, int actor) throws SQLException {
        kiemTra(km, taoMoi);

        String sql = taoMoi
                ? "INSERT dbo.KhuyenMai (maKM, tenKM, loaiGiam, giaTri, ngayBatDau, ngayKetThuc, trangThai) VALUES (?, ?, ?, ?, ?, ?, ?)"
                : "UPDATE dbo.KhuyenMai SET tenKM = ?, loaiGiam = ?, giaTri = ?, ngayBatDau = ?, ngayKetThuc = ?, trangThai = ? WHERE maKM = ?";

        try (Connection con = ketNoi.mo()) {
            con.setAutoCommit(false);

            try {
                canQuanLy(con, actor);

                String maLuu = km.getMaKM();

                // Tạo mã khuyến mãi mới từ SQL Server Sequence
                if (taoMoi) {
                    try (PreparedStatement ps = con.prepareStatement("SELECT NEXT VALUE FOR dbo.SeqKhuyenMai");
                         ResultSet rs = ps.executeQuery()) {

                        if (!rs.next())
                            throw new SQLException("Không tạo được mã khuyến mãi.");

                        maLuu = "KM" + rs.getLong(1);
                    }
                }

                // Gán thông tin khuyến mãi
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    int i = 1;

                    if (taoMoi)
                        ps.setString(i++, maLuu);

                    ps.setString(i++, km.getTenKM().trim());
                    ps.setString(i++, km.getLoaiGiam());
                    ps.setBigDecimal(i++, km.getGiaTri());
                    ps.setDate(i++, Date.valueOf(km.getNgayBatDau()));
                    ps.setDate(i++, Date.valueOf(km.getNgayKetThuc()));
                    ps.setBoolean(i++, km.getTrangThai());

                    if (!taoMoi)
                        ps.setString(i, maLuu);

                    if (ps.executeUpdate() != 1)
                        throw new SQLException(taoMoi ? "Không thêm được mã khuyến mãi." : "Không tìm thấy mã khuyến mãi.");
                }

                // Ghi nhật ký thao tác
                ghiNhatKy(con, taoMoi ? "Tạo khuyến mãi" : "Cập nhật khuyến mãi",
                        "maTK=" + actor + " | maKM=" + maLuu + " | trangThai=" + km.getTrangThai());

                con.commit();

                return maLuu;

            } catch (SQLException | RuntimeException e) {
                rollback(con, e);
                throw e;
            }
        }
    }

    // 5. Xóa chương trình khuyến mãi
    public void xoaKhuyenMai(String maKM, int actor) throws SQLException {

        try (Connection con = ketNoi.mo()) {
            con.setAutoCommit(false);

            try {
                canQuanLy(con, actor);

                // Kiểm tra khuyến mãi đã được sử dụng chưa
                String sql = "SELECT 1 FROM dbo.HoaDon WHERE maKM = ?";

                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setString(1, maKM);

                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next())
                            throw new SQLException("Khuyến mãi đã dùng trong hóa đơn, không thể xóa. Hãy tạm dừng áp dụng.");
                    }
                }

                // Xóa khuyến mãi chưa được sử dụng
                sql = "DELETE FROM dbo.KhuyenMai WHERE maKM = ?";

                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setString(1, maKM);

                    if (ps.executeUpdate() != 1)
                        throw new SQLException("Không tìm thấy khuyến mãi cần xóa.");
                }

                ghiNhatKy(con, "Xóa khuyến mãi", "maTK=" + actor + " | maKM=" + maKM);

                con.commit();

            } catch (SQLException | RuntimeException e) {
                rollback(con, e);
                throw e;
            }
        }
    }

    // 6. Lấy khuyến mãi đang hoạt động và còn hiệu lực
    // Sử dụng kết nối do DAO gọi truyền vào
    static List<KhuyenMai> docKhuyenMaiHieuLuc(Connection con) throws SQLException {
        List<KhuyenMai> ds = new ArrayList<>();

        String sql = "SELECT maKM, tenKM, loaiGiam, giaTri, ngayBatDau, ngayKetThuc, trangThai FROM dbo.KhuyenMai WITH (HOLDLOCK) WHERE trangThai = 1 AND CONVERT(date, GETDATE()) BETWEEN ngayBatDau AND ngayKetThuc ORDER BY maKM";

        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                ds.add(doc(rs));
            }
        }

        return ds;
    }

    // 7. Kiểm tra ràng buộc khuyến mãi
    private void kiemTra(KhuyenMai km, boolean taoMoi) throws SQLException {

        if (km == null || (!taoMoi && (km.getMaKM() == null || !km.getMaKM().matches("[A-Za-z0-9_-]{2,30}"))))
            throw new SQLException("Mã khuyến mãi 2-30 ký tự (chữ, số, _, -).");

        if (km.getTenKM() == null || km.getTenKM().isBlank() || km.getTenKM().length() > 120)
            throw new SQLException("Tên khuyến mãi không hợp lệ.");

        if (km.getNgayBatDau() == null || km.getNgayKetThuc() == null || km.getNgayBatDau().isAfter(km.getNgayKetThuc()))
            throw new SQLException("Khoảng ngày khuyến mãi không hợp lệ.");

        try {
            tinhGiam(new BigDecimal("1000000"), km.getLoaiGiam(), km.getGiaTri());
        } catch (IllegalArgumentException e) {
            throw new SQLException(e.getMessage(), e);
        }
    }

    // 8. Ghi nhật ký hệ thống
    private void ghiNhatKy(Connection con, String hanhDong, String moTa) throws SQLException {
        String sql = "INSERT dbo.NhatKyHeThong (hanhDong, doiTuong, moTa) VALUES (?, ?, ?)";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, hanhDong);
            ps.setString(2, "KhuyenMai");
            ps.setString(3, moTa);

            ps.executeUpdate();
        }
    }

    // 9. Chuyển dữ liệu SQL thành đối tượng khuyến mãi
    private static KhuyenMai doc(ResultSet rs) throws SQLException {
        return new KhuyenMai(
                rs.getString("maKM"),
                rs.getString("tenKM"),
                rs.getString("loaiGiam"),
                rs.getBigDecimal("giaTri"),
                rs.getDate("ngayBatDau").toLocalDate(),
                rs.getDate("ngayKetThuc").toLocalDate(),
                rs.getBoolean("trangThai"));
    }

    // 10. Hoàn tác transaction khi gặp lỗi
    private void rollback(Connection con, Exception e) {
        try {
            con.rollback();
        } catch (SQLException loiRollback) {
            e.addSuppressed(loiRollback);
        }
    }
}