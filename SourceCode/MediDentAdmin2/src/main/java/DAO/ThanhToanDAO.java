package DAO;

import ConnectDB.ConnectDB;
import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

import Entity.KhuyenMai;
import Entity.ThanhToan.Phieu;
import Entity.ThanhToan.ChiTiet;
import Entity.ThanhToan.DuToan;
import Entity.ThanhToan.HoaDon;
import Entity.ThanhToan.KetQua;
import Entity.ThanhToan.NganHang;

public final class ThanhToanDAO {

    // Interface cung cấp kết nối SQL Server
    @FunctionalInterface
    public interface NguonKetNoi {
        Connection mo() throws SQLException;
    }

    private final NguonKetNoi ketNoi;

    // Constructor mặc định sử dụng ConnectDB
    public ThanhToanDAO() {
        this(ConnectDB::getConnection);
    }

    // Giữ constructor cũ để tương thích giao diện
    public ThanhToanDAO(NguonKetNoi ketNoi) {
        this.ketNoi = Objects.requireNonNull(ketNoi);
    }

    // Mở kết nối mới và chuyển lỗi kết nối thành SQLException
    private Connection moKetNoi() throws SQLException {
        try {
            return ketNoi.mo();
        } catch (IllegalStateException e) {
            throw new SQLException("Không thể kết nối SQL Server.", e);
        }
    }

    // 1. Kiểm tra quyền thanh toán của tài khoản
    private void canQuyen(Connection con, int maTK, String quyen) throws SQLException {

        String sql = """
                SELECT 1 FROM dbo.TaiKhoan t
                JOIN dbo.VaiTro v ON v.maVaiTro = t.maVaiTro
                JOIN dbo.NhanVien n ON n.maTK = t.maTK
                WHERE t.maTK = ?
                AND t.trangThai = N'Hoạt động'
                AND n.trangThai = N'Đang làm việc'
                AND ((t.tenDangNhap = 'full' AND v.tenVaiTro = N'Quản trị viên')
                OR EXISTS (SELECT 1 FROM dbo.VaiTroQuyen p
                WHERE p.maVaiTro = t.maVaiTro
                AND p.maQuyen IN ('LT_THANHTOAN', 'QL_THANHTOAN')
                AND v.tenVaiTro IN (N'Lễ tân', N'Quản lý phòng khám')))
                """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, maTK);

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next())
                    throw new SQLException("Tài khoản không được phép thanh toán hóa đơn.");
            }
        }
    }

    // Dùng chi tiết điều trị nếu có; nếu không, dùng dịch vụ đã chỉ định của phiếu hoàn thành.
    // Không cộng hai nguồn để tránh thu trùng một dịch vụ.
    static final String NGUON_TIEN = """
            (SELECT c.maPK, c.maCT, dv.MaDV AS maDV, d.tenDDT AS tenDichVu, c.soLuong, c.donGia, c.thanhTien
             FROM dbo.ChiTietDieuTri c JOIN dbo.DichVuDieuTri d ON d.maDDT=c.maDDT
             LEFT JOIN dbo.DichVu dv ON dv.TenDV=d.tenDDT
             UNION ALL
             SELECT c.maPK, c.maCT, c.maDV, dv.TenDV, c.soLuong, c.donGia, c.thanhTien
             FROM dbo.ChiTietPhieuKham c JOIN dbo.DichVu dv ON dv.MaDV=c.maDV
             JOIN dbo.PhieuKham pk ON pk.MaPK=c.maPK
             WHERE pk.TrangThai IN (N'Hoàn thành',N'Hoàn tất',N'Đã hoàn thành')
             AND NOT EXISTS (SELECT 1 FROM dbo.ChiTietDieuTri dt WHERE dt.maPK=c.maPK))
            """;

    // 2. Lấy danh sách phiếu khám đang chờ thu tiền
    public List<Phieu> phieuChoThu(int actor) throws SQLException {

        List<Phieu> ds = new ArrayList<>();

        String sql = """
                SELECT TOP 150 p.maPK, COALESCE(h.maHD, 0) AS maHD,
                b.hoTen, p.trangThai, SUM(c.thanhTien) AS tongGoc
                FROM dbo.PhieuKham p
                JOIN dbo.BenhNhan b ON p.maBN = b.maBN
                JOIN %s c ON c.maPK = p.maPK
                LEFT JOIN dbo.HoaDon h ON h.maPK = p.maPK
                AND h.trangThai IN (N'Chưa thanh toán', N'Chờ thanh toán')
                WHERE p.trangThai IN (N'Hoàn tất', N'Hoàn thành', N'Đã hoàn thành')
                AND NOT EXISTS (
                    SELECT 1 FROM dbo.HoaDon hdHuy
                    WHERE hdHuy.maPK = p.maPK AND hdHuy.trangThai = N'Đã hủy'
                )
                AND NOT EXISTS (
                    SELECT 1 FROM dbo.ThanhToan t WHERE t.maPK = p.maPK
                    AND t.trangThai NOT IN (N'Đã hủy', N'Thất bại', N'Chờ xử lý', N'Chờ thanh toán')
                )
                AND NOT EXISTS (
                    SELECT 1 FROM dbo.HoaDon h2 WHERE h2.maPK = p.maPK
                    AND h2.trangThai NOT IN (N'Đã hủy', N'Chưa thanh toán', N'Chờ thanh toán')
                )
                GROUP BY p.maPK, h.maHD, b.hoTen, p.trangThai
                HAVING SUM(c.thanhTien) > 0
                ORDER BY p.maPK DESC
                """.formatted(NGUON_TIEN);

        try (Connection con = moKetNoi()) {

            canQuyen(con, actor, "THANHTOAN");

            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    ds.add(new Phieu(rs.getInt(1), rs.getInt(2), rs.getString(3), rs.getString(4), rs.getBigDecimal(5)));
                }
            }
        }

        return ds;
    }

    // 3. Lấy danh sách chi tiết điều trị của phiếu khám
    public List<ChiTiet> chiTietDieuTri(int maPK, int actor) throws SQLException {

        String sql = "SELECT c.tenDichVu, c.soLuong, c.donGia, c.thanhTien FROM " + NGUON_TIEN + " c WHERE c.maPK = ? ORDER BY c.maCT";

        try (Connection con = moKetNoi()) {

            canQuyen(con, actor, "THANHTOAN");

            return docChiTiet(con, sql, maPK);
        }
    }

    // 4. Kiểm tra phiếu khám hợp lệ trước khi thanh toán
    private Phieu phieuHopLe(Connection con, int maPK, boolean khoa) throws SQLException {

        String lock = khoa ? " WITH (UPDLOCK, HOLDLOCK) " : " ";

        String sql = "SELECT p.maPK, b.hoTen, p.trangThai, "
                + "(SELECT COALESCE(SUM(d.thanhTien), 0) FROM " + NGUON_TIEN + " d WHERE d.maPK = p.maPK) AS tongGoc "
                + "FROM dbo.PhieuKham p" + lock
                + "JOIN dbo.BenhNhan b ON p.maBN = b.maBN WHERE p.maPK = ?";

        Phieu p;

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, maPK);

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next())
                    throw new SQLException("Không tìm thấy phiếu khám.");

                p = new Phieu(rs.getInt(1), rs.getString(2), rs.getString(3), rs.getBigDecimal(4));
            }
        }

        // Chỉ thanh toán phiếu đã hoàn thành điều trị
        if (!Arrays.asList("Hoàn tất", "Hoàn thành", "Đã hoàn thành").contains(p.trangThai))
            throw new SQLException("Phiếu khám chưa hoàn tất điều trị.");

        // Kiểm tra phiếu có chi tiết điều trị tính tiền
        if (p.tongGoc == null || p.tongGoc.signum() <= 0)
            throw new SQLException("Phiếu khám chưa có chi tiết điều trị tính tiền.");

        // Kiểm tra giao dịch đã thanh toán trước đó
        sql = "SELECT COUNT(*) FROM dbo.ThanhToan WITH (UPDLOCK, HOLDLOCK) WHERE maPK = ? AND trangThai NOT IN (N'Đã hủy', N'Thất bại', N'Chờ xử lý', N'Chờ thanh toán')";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, maPK);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next() && rs.getInt(1) > 0)
                    throw new SQLException("Phiếu khám đã có giao dịch; không được thu trùng.");
            }
        }

        // Kiểm tra hóa đơn đã được thanh toán chưa
        sql = "SELECT 1 FROM dbo.HoaDon WITH (UPDLOCK, HOLDLOCK) WHERE maPK = ? AND trangThai NOT IN (N'Chưa thanh toán', N'Chờ thanh toán')";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, maPK);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next())
                    throw new SQLException("Phiếu khám đã có hóa đơn thanh toán hoặc đã hủy; không thể thu lại.");
            }
        }

        return p;
    }

    // 5. Tính dự toán và áp dụng khuyến mãi
    private DuToan duToan(Connection con, Phieu phieu, String maChon) throws SQLException {

        KhuyenMai totNhat = null;
        BigDecimal giamMax = BigDecimal.ZERO;

        // Lấy danh sách khuyến mãi còn hiệu lực
        for (KhuyenMai km : KhuyenMaiDAO.docKhuyenMaiHieuLuc(con)) {

            // Tính tiền giảm theo chương trình khuyến mãi
            BigDecimal giam = KhuyenMaiDAO.tinhGiam(phieu.tongGoc, km.getLoaiGiam(), km.getGiaTri());

            // Nếu không chọn mã thì lấy mã có mức giảm cao nhất
            if (maChon == null ? giam.compareTo(giamMax) > 0 : maChon.equals(km.getMaKM())) {

                totNhat = km;
                giamMax = giam;
            }
        }

        // Kiểm tra mã khuyến mãi người dùng đã chọn
        if (maChon != null && totNhat == null)
            throw new SQLException("Mã khuyến mãi đã hết hiệu lực hoặc ngừng áp dụng.");

        return new DuToan(phieu, totNhat, giamMax);
    }

    // 6. Xem dự toán tự động áp dụng khuyến mãi tốt nhất
    public DuToan xemDuToan(int maPK, int actor) throws SQLException {
        return xemDuToan(maPK, actor, null);
    }

    // 7. Xem dự toán với mã khuyến mãi được chọn
    public DuToan xemDuToan(int maPK, int actor, String maKhuyenMai) throws SQLException {

        try (Connection con = moKetNoi()) {

            canQuyen(con, actor, "THANHTOAN");

            Phieu phieu = phieuHopLe(con, maPK, false);

            return duToan(con, phieu, maKhuyenMai);
        }
    }

    // 8. Lấy danh sách khuyến mãi còn hiệu lực
    public List<KhuyenMai> khuyenMaiHieuLuc(int actor) throws SQLException {

        try (Connection con = moKetNoi()) {

            canQuyen(con, actor, "THANHTOAN");

            return KhuyenMaiDAO.docKhuyenMaiHieuLuc(con);
        }
    }

    // 9. Lấy thông tin tài khoản ngân hàng để chuyển khoản
    public NganHang nganHang(int actor) throws SQLException {

        String sql = "SELECT BinNganHang, SoTaiKhoan, ChuTaiKhoan FROM dbo.CauHinhChuyenKhoan WHERE Id = 1";

        try (Connection con = moKetNoi()) {

            canQuyen(con, actor, "THANHTOAN");

            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                if (!rs.next())
                    throw new SQLException("Chưa cấu hình tài khoản ngân hàng.");

                String bin = rs.getString(1);
                String soTaiKhoan = rs.getString(2);
                String chuTaiKhoan = rs.getString(3);

                // Kiểm tra thông tin ngân hàng
                if (bin == null || !bin.matches("[0-9]{6}")
                        || soTaiKhoan == null || !soTaiKhoan.matches("[0-9]{6,19}")
                        || chuTaiKhoan == null || chuTaiKhoan.isBlank()) {

                    throw new SQLException("Thông tin ngân hàng không hợp lệ. Hãy cập nhật dbo.CauHinhChuyenKhoan.");
                }

                return new NganHang(bin, soTaiKhoan, chuTaiKhoan);
            }
        }
    }

    // 10. Thanh toán theo phương thức cũ
    public KetQua thuTien(int maPK, int actor, String phuongThuc, BigDecimal tienNhan,
                          String maGiaoDich, boolean daXacNhanNhanTien) throws SQLException {

        return thuTien(maPK, actor, phuongThuc, tienNhan, maGiaoDich, daXacNhanNhanTien, null, null);
    }

    // 11. Thanh toán đầy đủ có mã khuyến mãi
    public KetQua thuTien(int maPK, int actor, String phuongThuc, BigDecimal tienNhan,
                          String maGiaoDich, boolean daXacNhanNhanTien,
                          String maKhuyenMai, BigDecimal soTienDaXacNhan) throws SQLException {

        // Kiểm tra phương thức thanh toán
        if (!"Tiền mặt".equals(phuongThuc) && !"Chuyển khoản".equals(phuongThuc))
            throw new SQLException("Chỉ hỗ trợ Tiền mặt hoặc Chuyển khoản.");

        // Phải xác nhận đã nhận tiền
        if (!daXacNhanNhanTien)
            throw new SQLException("Phải xác nhận đã nhận tiền trước khi lưu.");

        try (Connection con = moKetNoi()) {

            // Khóa dữ liệu để hạn chế thanh toán trùng
            con.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
            con.setAutoCommit(false);

            try {

                // Kiểm tra quyền người thực hiện thanh toán
                canQuyen(con, actor, "THANHTOAN");

                // Tính lại số tiền trực tiếp từ SQL
                DuToan d = duToan(con, phieuHopLe(con, maPK, true), maKhuyenMai);

                // Kiểm tra số tiền đã xác nhận trên giao diện
                if (soTienDaXacNhan != null && d.phaiThu.compareTo(soTienDaXacNhan) != 0)
                    throw new SQLException("Tiền phải thu đã thay đổi. Tải lại dự toán và mã QR trước khi xác nhận.");

                BigDecimal tienThua = BigDecimal.ZERO;

                // Thanh toán bằng tiền mặt
                if ("Tiền mặt".equals(phuongThuc)) {

                    if (tienNhan == null || tienNhan.compareTo(d.phaiThu) < 0)
                        throw new SQLException("Tiền khách đưa không đủ thanh toán.");

                    tienThua = tienNhan.subtract(d.phaiThu);
                }

                // Lấy hóa đơn và thanh toán đang chờ
                int[] ma = layHoaDonCho(con, maPK);

                int maHD = ma[0];
                int maTT = ma[1];

                // Tạo hoặc cập nhật thanh toán
                maTT = luuThanhToan(con, maTT, maPK, d.phaiThu, phuongThuc, maGiaoDich);

                // Tạo hoặc cập nhật hóa đơn
                maHD = luuHoaDon(con, maHD, maTT, maPK, d, phuongThuc, tienNhan, tienThua);

                // Lưu chi tiết dịch vụ tại thời điểm thanh toán
                luuChiTietHoaDon(con, maHD, maPK);

                // Ghi nhật ký hệ thống
                ghiNhatKy(con, "Thanh toán hóa đơn",
                        "maTK=" + actor + " | maPK=" + maPK + " | maHD=" + maHD
                        + " | maKM=" + (d.khuyenMai == null ? "" : d.khuyenMai.getMaKM()));

                // Lưu toàn bộ thay đổi
                con.commit();

                return new KetQua(maHD, maTT, d, tienThua);

            } catch (SQLException | RuntimeException e) {

                rollback(con, e);

                throw e;
            }
        }
    }

    // 12. Lấy mã hóa đơn và mã thanh toán đang chờ
    private int[] layHoaDonCho(Connection con, int maPK) throws SQLException {

        String sql = "SELECT maHD, maTT FROM dbo.HoaDon WITH (UPDLOCK, HOLDLOCK) WHERE maPK = ? AND trangThai IN (N'Chưa thanh toán', N'Chờ thanh toán')";

        int maHD = 0;
        int maTT = 0;

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, maPK);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    maHD = rs.getInt(1);
                    maTT = rs.getInt(2);

                    if (rs.wasNull())
                        maTT = 0;
                }
            }
        }

        return new int[]{maHD, maTT};
    }

    // 13. Tạo hoặc cập nhật giao dịch thanh toán
    private int luuThanhToan(Connection con, int maTT, int maPK,
                             BigDecimal soTien, String phuongThuc, String maGiaoDich) throws SQLException {
        String thamChieu = maGiaoDich == null ? null : maGiaoDich.trim();
        if (thamChieu != null && thamChieu.length() > 100) throw new SQLException("Mã giao dịch tối đa 100 ký tự.");

        // Nếu đã có thanh toán đang chờ thì cập nhật
        if (maTT > 0) {

            String sql = "UPDATE dbo.ThanhToan SET ngayThanhToan = SYSDATETIME(), soTien = ?, phuongThuc = ?, trangThai = N'Thành công', maGiaoDich = ? WHERE maTT = ? AND trangThai IN (N'Chờ xử lý', N'Chờ thanh toán')";

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setBigDecimal(1, soTien);
                ps.setString(2, phuongThuc);
                ps.setString(3, thamChieu == null || thamChieu.isEmpty() ? null : thamChieu);
                ps.setInt(4, maTT);

                if (ps.executeUpdate() != 1)
                    throw new SQLException("Giao dịch chờ đã được xử lý.");
            }

            return maTT;
        }

        // Nếu chưa có giao dịch thì thêm mới
        String sql = "INSERT dbo.ThanhToan (maPK, ngayThanhToan, soTien, phuongThuc, trangThai, maGiaoDich) OUTPUT INSERTED.maTT VALUES (?, SYSDATETIME(), ?, ?, N'Thành công', ?)";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, maPK);
            ps.setBigDecimal(2, soTien);
            ps.setString(3, phuongThuc);
            ps.setString(4, thamChieu == null || thamChieu.isEmpty() ? null : thamChieu);

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next())
                    throw new SQLException("Không lấy được mã thanh toán.");

                return rs.getInt(1);
            }
        }
    }

    // 14. Tạo hoặc cập nhật hóa đơn sau khi thanh toán
    private int luuHoaDon(Connection con, int maHD, int maTT, int maPK,
                          DuToan d, String phuongThuc,
                          BigDecimal tienNhan, BigDecimal tienThua) throws SQLException {

        BigDecimal tienKhachDua = "Tiền mặt".equals(phuongThuc) ? tienNhan : d.phaiThu;

        // Nếu đã có hóa đơn chờ thì cập nhật
        if (maHD > 0) {

            String sql = """
                    UPDATE dbo.HoaDon SET maTT = ?, tongTien = ?,
                    trangThai = N'Đã thanh toán', maKM = ?, tienGoc = ?,
                    tienGiam = ?, PhuongThucTT = ?, TienKhachDua = ?, TienThua = ?
                    WHERE maHD = ?
                    AND trangThai IN (N'Chưa thanh toán', N'Chờ thanh toán')
                    """;

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, maTT);
                ps.setBigDecimal(2, d.phaiThu);

                ganMaKhuyenMai(ps, 3, d.khuyenMai);

                ps.setBigDecimal(4, d.phieu.tongGoc);
                ps.setBigDecimal(5, d.giam);
                ps.setString(6, phuongThuc);
                ps.setBigDecimal(7, tienKhachDua);
                ps.setBigDecimal(8, tienThua);
                ps.setInt(9, maHD);

                if (ps.executeUpdate() != 1)
                    throw new SQLException("Hóa đơn chờ đã thay đổi.");
            }

            return maHD;
        }

        // Nếu chưa có hóa đơn thì thêm mới
        String sql = """
                INSERT dbo.HoaDon (
                    maTT, maPK, ngayLap, tongTien, trangThai,
                    maKM, tienGoc, tienGiam, PhuongThucTT,
                    TienKhachDua, TienThua
                )
                OUTPUT INSERTED.maHD
                VALUES (?, ?, SYSDATETIME(), ?, N'Đã thanh toán', ?, ?, ?, ?, ?, ?)
                """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, maTT);
            ps.setInt(2, maPK);
            ps.setBigDecimal(3, d.phaiThu);

            ganMaKhuyenMai(ps, 4, d.khuyenMai);

            ps.setBigDecimal(5, d.phieu.tongGoc);
            ps.setBigDecimal(6, d.giam);
            ps.setString(7, phuongThuc);
            ps.setBigDecimal(8, tienKhachDua);
            ps.setBigDecimal(9, tienThua);

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next())
                    throw new SQLException("Không lấy được mã hóa đơn.");

                return rs.getInt(1);
            }
        }
    }

    // 15. Gán mã khuyến mãi vào câu lệnh SQL
    private void ganMaKhuyenMai(PreparedStatement ps, int i, KhuyenMai km) throws SQLException {

        if (km == null)
            ps.setNull(i, Types.VARCHAR);
        else
            ps.setString(i, km.getMaKM());
    }

    // 16. Lưu chi tiết hóa đơn từ chi tiết điều trị
    private void luuChiTietHoaDon(Connection con, int maHD, int maPK) throws SQLException {

        try (PreparedStatement ps = con.prepareStatement("DELETE FROM dbo.ChiTietHoaDon WHERE maHD=?")) {
            ps.setInt(1, maHD);
            ps.executeUpdate();
        }
        String sql = "INSERT dbo.ChiTietHoaDon(maHD,maDV,tenDichVu,soLuong,donGia) "
                + "SELECT ?,c.maDV,c.tenDichVu,c.soLuong,c.donGia FROM " + NGUON_TIEN + " c WHERE c.maPK=?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, maHD);
            ps.setInt(2, maPK);
            if (ps.executeUpdate() < 1) throw new SQLException("Phiếu khám không có chi tiết tính tiền.");
        }
    }

    // 17. Hủy hóa đơn chưa thanh toán
    public void huyHoaDonCho(int maHD, int actor) throws SQLException {

        try (Connection con = moKetNoi()) {

            con.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
            con.setAutoCommit(false);

            try {

                canQuyen(con, actor, "THANHTOAN");

                int maTT;

                // Lấy mã thanh toán của hóa đơn chưa thu
                String sql = "SELECT maTT FROM dbo.HoaDon WITH (UPDLOCK, HOLDLOCK) WHERE maHD = ? AND trangThai IN (N'Chưa thanh toán', N'Chờ thanh toán')";

                try (PreparedStatement ps = con.prepareStatement(sql)) {

                    ps.setInt(1, maHD);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next())
                            throw new SQLException("Không tìm thấy hóa đơn chưa thanh toán.");

                        maTT = rs.getInt(1);

                        if (rs.wasNull())
                            maTT = 0;
                    }
                }

                // Hủy thanh toán đang chờ nếu có
                if (maTT > 0) {

                    sql = "UPDATE dbo.ThanhToan SET trangThai = N'Đã hủy' WHERE maTT = ? AND trangThai IN (N'Chờ xử lý', N'Chờ thanh toán')";

                    try (PreparedStatement ps = con.prepareStatement(sql)) {

                        ps.setInt(1, maTT);

                        if (ps.executeUpdate() != 1)
                            throw new SQLException("Giao dịch đã được xử lý, không thể hủy.");
                    }
                }

                // Chuyển trạng thái hóa đơn sang đã hủy
                sql = "UPDATE dbo.HoaDon SET trangThai = N'Đã hủy' WHERE maHD = ? AND trangThai IN (N'Chưa thanh toán', N'Chờ thanh toán')";

                try (PreparedStatement ps = con.prepareStatement(sql)) {

                    ps.setInt(1, maHD);

                    if (ps.executeUpdate() != 1)
                        throw new SQLException("Hóa đơn đã thay đổi.");
                }

                // Ghi nhật ký hủy hóa đơn
                ghiNhatKy(con, "Hủy hóa đơn chưa thanh toán",
                        "maTK=" + actor + " | maHD=" + maHD);

                con.commit();

            } catch (SQLException | RuntimeException e) {

                rollback(con, e);

                throw e;
            }
        }
    }

    // 18. Lấy danh sách chi tiết hóa đơn
    public List<ChiTiet> chiTietHoaDon(int maHD, int actor) throws SQLException {

        String sql = "SELECT TenDichVu, SoLuong, DonGia, ThanhTien FROM dbo.ChiTietHoaDon WHERE maHD = ? ORDER BY maCT";

        try (Connection con = moKetNoi()) {

            canQuyen(con, actor, "THANHTOAN");

            return docChiTiet(con, sql, maHD);
        }
    }

    // 19. Tìm hóa đơn đã thanh toán theo mã
    public HoaDon hoaDonTheoMa(int maHD, int actor) throws SQLException {

        String sql = """
                SELECT h.maHD, h.maPK, b.hoTen,
                CONVERT(VARCHAR(19), h.ngayLap, 120) AS ngayLap,
                ISNULL(t.phuongThuc, '') AS phuongThuc,
                h.trangThai, ISNULL(h.maKM, '') AS maKM,
                COALESCE(h.tienGoc, h.tongTien) AS tienGoc,
                COALESCE(h.tienGiam, 0) AS tienGiam, h.tongTien
                FROM dbo.HoaDon h
                JOIN dbo.ThanhToan t ON h.maTT = t.maTT AND h.maPK = t.maPK
                JOIN dbo.PhieuKham p ON h.maPK = p.maPK
                JOIN dbo.BenhNhan b ON p.maBN = b.maBN
                WHERE h.maHD = ?
                AND h.trangThai = N'Đã thanh toán'
                AND t.trangThai = N'Thành công'
                AND t.soTien = h.tongTien
                """;

        try (Connection con = moKetNoi()) {

            canQuyen(con, actor, "THANHTOAN");

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, maHD);

                try (ResultSet rs = ps.executeQuery()) {

                    return rs.next() ? docHoaDon(rs) : null;
                }
            }
        }
    }

    // 20. Lấy danh sách hóa đơn đã thanh toán
    public List<HoaDon> hoaDonGanDay(int actor) throws SQLException {

        List<HoaDon> ds = new ArrayList<>();

        String sql = """
                SELECT h.maHD, h.maPK, b.hoTen,
                CONVERT(VARCHAR(19), h.ngayLap, 120) AS ngayLap,
                COALESCE(t.phuongThuc, h.PhuongThucTT, '') AS phuongThuc,
                CASE WHEN t.trangThai = N'Thành công' AND t.soTien = h.tongTien
                THEN N'Đã thanh toán' ELSE N'Cần đối soát' END AS trangThai,
                ISNULL(h.maKM, '') AS maKM,
                COALESCE(h.tienGoc, h.tongTien) AS tienGoc,
                COALESCE(h.tienGiam, 0) AS tienGiam, h.tongTien
                FROM dbo.HoaDon h
                LEFT JOIN dbo.ThanhToan t ON h.maTT = t.maTT AND h.maPK = t.maPK
                JOIN dbo.PhieuKham p ON h.maPK = p.maPK
                JOIN dbo.BenhNhan b ON p.maBN = b.maBN
                WHERE h.trangThai = N'Đã thanh toán'
                ORDER BY h.maHD DESC
                """;

        try (Connection con = moKetNoi()) {

            canQuyen(con, actor, "THANHTOAN");

            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    ds.add(docHoaDon(rs));
                }
            }
        }

        return ds;
    }

    // 21. Hàm đọc danh sách chi tiết dùng chung
    private List<ChiTiet> docChiTiet(Connection con, String sql, int ma) throws SQLException {

        List<ChiTiet> ds = new ArrayList<>();

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, ma);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    ds.add(new ChiTiet(
                            rs.getString(1),
                            rs.getInt(2),
                            rs.getBigDecimal(3),
                            rs.getBigDecimal(4)));
                }
            }
        }

        return ds;
    }

    // 22. Chuyển ResultSet thành đối tượng hóa đơn
    private HoaDon docHoaDon(ResultSet rs) throws SQLException {

        return new HoaDon(
                rs.getInt(1),
                rs.getInt(2),
                rs.getString(3),
                rs.getString(4),
                rs.getString(5),
                rs.getString(6),
                rs.getString(7),
                rs.getBigDecimal(8),
                rs.getBigDecimal(9),
                rs.getBigDecimal(10));
    }

    // 23. Ghi nhật ký thanh toán vào hệ thống
    private void ghiNhatKy(Connection con, String hanhDong, String moTa) throws SQLException {

        String sql = "INSERT dbo.NhatKyHeThong (hanhDong, doiTuong, moTa) VALUES (?, ?, ?)";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, hanhDong);
            ps.setString(2, "HoaDon");
            ps.setString(3, moTa);

            ps.executeUpdate();
        }
    }

    // 24. Hoàn tác giao dịch khi có lỗi
    private void rollback(Connection con, Exception e) {

        try {
            con.rollback();
        } catch (SQLException loi) {
            e.addSuppressed(loi);
        }
    }
}