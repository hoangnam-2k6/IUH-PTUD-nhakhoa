package DAO;

import Entity.ThanhToan;
import Entity.TaiKhoan;
import Entity.PhongKham;
import Entity.LichHen;
import Entity.KhuyenMai;
import Entity.DichVu;
import Entity.BenhNhan;
import ConnectDB.ConnectDB;
import Entity.ChiTietHoaDon;
import Entity.HoaDon;
import Entity.PhieuKham;
import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public final class HoaDonLeTanDAO {
    private static final class DuLieuHoaDon extends HoaDon {
        String tenBacSi;
        List<ChiTietHoaDon> chiTiet = List.of();
    }

    public static String tenBacSi(HoaDon hd) {
        return hd instanceof DuLieuHoaDon dong ? dong.tenBacSi : null;
    }

    public static List<ChiTietHoaDon> chiTiet(HoaDon hd) {
        return hd instanceof DuLieuHoaDon dong ? dong.chiTiet : List.of();
    }


    private static final String SELECT = """
            SELECT h.*, tt.NgayThanhToan, p.NgayKham, p.SoThuTu, p.MaBN, p.MaPhong, p.MaLH,
            bn.HoTen AS TenBenhNhan, pk.TenPhong,
            COALESCE(nvk.hoTen, nvl.hoTen) AS TenBacSi, nv.HoTen AS TenNguoiLap
            FROM dbo.HoaDon h
            LEFT JOIN dbo.ThanhToan tt ON tt.MaTT = h.MaTT
            JOIN dbo.PhieuKham p ON p.MaPK = h.MaPK
            JOIN dbo.BenhNhan bn ON bn.MaBN = p.MaBN
            LEFT JOIN dbo.PhongKham pk ON pk.MaPhong = p.MaPhong
            LEFT JOIN dbo.LichHen lh ON lh.MaLH = p.MaLH
            LEFT JOIN dbo.NhanVien nvl ON nvl.maNV = lh.MaBS
            LEFT JOIN dbo.KetQuaKham kq ON kq.MaPK = p.MaPK
            LEFT JOIN dbo.NhanVien nvk ON nvk.maNV = kq.MaBS
            LEFT JOIN dbo.TaiKhoan tk ON tk.maTK = h.NguoiLap
            LEFT JOIN dbo.NhanVien nv ON nv.maTK = tk.maTK
            """;

    // 1. Lấy tất cả hóa đơn
    public List<HoaDon> timTatCa() throws SQLException {
        return tim("", "Tất cả", null, null);
    }

    // 2. Tìm kiếm và lọc hóa đơn
    public List<HoaDon> tim(String tuKhoa, String trangThai, LocalDate tu, LocalDate den) throws SQLException {

        if (tu != null && den != null && tu.isAfter(den))
            throw new IllegalArgumentException("Khoảng ngày không hợp lệ.");

        String sql = SELECT + """
                WHERE (? IS NULL OR h.NgayLap >= ?)
                AND (? IS NULL OR h.NgayLap < DATEADD(DAY, 1, ?))
                AND (? = N'Tất cả' OR h.TrangThai = ?)
                AND (CAST(h.MaHD AS NVARCHAR(20)) LIKE ?
                OR CAST(h.MaPK AS NVARCHAR(20)) LIKE ?
                OR bn.HoTen LIKE ? OR bn.Sdt LIKE ?)
                ORDER BY h.MaHD DESC
                """;

        List<HoaDon> ds = new ArrayList<>();

        try (Connection con = ConnectDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            if (tu == null) {
                ps.setNull(1, Types.DATE);
                ps.setNull(2, Types.DATE);
            } else {
                ps.setDate(1, Date.valueOf(tu));
                ps.setDate(2, Date.valueOf(tu));
            }

            if (den == null) {
                ps.setNull(3, Types.DATE);
                ps.setNull(4, Types.DATE);
            } else {
                ps.setDate(3, Date.valueOf(den));
                ps.setDate(4, Date.valueOf(den));
            }

            String tt = trangThai == null ? "Tất cả" : trangThai;

            ps.setString(5, tt);
            ps.setString(6, tt);

            String mau = "%" + (tuKhoa == null ? "" : tuKhoa.trim()) + "%";

            for (int i = 7; i <= 10; i++)
                ps.setString(i, mau);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ds.add(doc(rs));
                }
            }
        }

        return ds;
    }

    // 3. Tìm hóa đơn theo mã phiếu khám
    public HoaDon timTheoMaPK(int maPK) throws SQLException {
        String sql = SELECT + " WHERE h.MaPK = ? ORDER BY h.MaHD DESC";

        try (Connection con = ConnectDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, maPK);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? doc(rs) : null;
            }
        }
    }

    // 4. Lấy đầy đủ thông tin hóa đơn và chi tiết dịch vụ
    public HoaDon timDayDu(int maHD) throws SQLException {

        try (Connection con = ConnectDB.getConnection()) {

            DuLieuHoaDon hd;
            int maBN;

            try (PreparedStatement ps = con.prepareStatement(SELECT + " WHERE h.MaHD = ?")) {

                ps.setInt(1, maHD);

                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) return null;

                    hd = doc(rs);
                    maBN = rs.getInt("MaBN");
                }
            }

            // Lấy thông tin bệnh nhân thông qua DAO bệnh nhân
            hd.getPhieuKham().setBenhNhan(new BenhNhanLeTanDAO().timTheoMa(maBN));

            List<ChiTietHoaDon> chiTiet = new ArrayList<>();

            String sql = "SELECT MaCT, MaHD, MaDV, TenDichVu, SoLuong, DonGia FROM dbo.ChiTietHoaDon WHERE MaHD = ? ORDER BY MaCT";

            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, maHD);

                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        int ma = rs.getInt("MaDV");
                        Integer maDV = rs.wasNull() ? null : ma;

                        DichVu doiTuongDichVu = null;
                        if (maDV != null) {
                            doiTuongDichVu = new DichVu();
                            doiTuongDichVu.setMaDV(maDV);
                        }
                        ChiTietHoaDon ct = new ChiTietHoaDon(rs.getInt("MaCT"), hd, doiTuongDichVu, rs.getString("TenDichVu"), rs.getInt("SoLuong"), rs.getBigDecimal("DonGia"));


                        chiTiet.add(ct);
                    }
                }
            }

            hd.chiTiet = chiTiet;

            return hd;
        }
    }

    // 5. Lấy danh sách phiếu khám chưa lập hóa đơn
    public List<PhieuKham> timPhieuChuaLapHoaDon() throws SQLException {
        List<PhieuKham> ds = new ArrayList<>();

        String sql = """
                SELECT p.MaPK, p.MaBN, p.MaPhong, p.MaLH,
                p.NgayKham, p.SoThuTu, p.TrangThai, p.GhiChu,
                bn.HoTen AS TenBenhNhan, pk.TenPhong
                FROM dbo.PhieuKham p
                JOIN dbo.BenhNhan bn ON bn.MaBN = p.MaBN
                LEFT JOIN dbo.PhongKham pk ON pk.MaPhong = p.MaPhong
                WHERE p.TrangThai = N'Hoàn thành'
                AND NOT EXISTS (SELECT 1 FROM dbo.HoaDon h
                WHERE h.MaPK = p.MaPK AND h.TrangThai <> N'Đã hủy')
                ORDER BY p.MaPK DESC
                """;

        try (Connection con = ConnectDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                PhieuKham pk = new PhieuKham();

                pk.setMaPK(rs.getInt("MaPK"));
                BenhNhan doiTuongBenhNhan = new BenhNhan();
                doiTuongBenhNhan.setMaBN(rs.getInt("MaBN"));
                pk.setBenhNhan(doiTuongBenhNhan);
                int maPhong = rs.getInt("MaPhong");
                if (!rs.wasNull()) {
                    PhongKham doiTuongPhongKham = new PhongKham();
                    doiTuongPhongKham.setMaPhong(maPhong);
                    pk.setPhongKham(doiTuongPhongKham);
                }
                int maLH = rs.getInt("MaLH");
                if (!rs.wasNull()) {
                    LichHen doiTuongLichHen = new LichHen();
                    doiTuongLichHen.setMaLH(maLH);
                    pk.setLichHen(doiTuongLichHen);
                }
                pk.setSoThuTu(rs.getInt("SoThuTu"));
                pk.setTrangThai(rs.getString("TrangThai"));
                pk.getBenhNhan().setHoTen(rs.getString("TenBenhNhan"));
                if (pk.getPhongKham() != null) pk.getPhongKham().setTenPhong(rs.getString("TenPhong"));
                pk.setGhiChu(rs.getString("GhiChu"));

                Date ngay = rs.getDate("NgayKham");

                if (ngay != null)
                    pk.setNgayKham(ngay.toLocalDate());

                ds.add(pk);
            }
        }

        return ds;
    }

    // 6. Tính tổng tiền chi tiết hóa đơn
    private static BigDecimal tong(List<ChiTietHoaDon> cts) {
        BigDecimal tong = BigDecimal.ZERO;

        for (ChiTietHoaDon ct : cts) {
            tong = tong.add(util.TienHoaDon.thanhTien(ct));
        }

        return tong;
    }

    // 7. Thêm danh sách chi tiết hóa đơn
    private static void themChiTiet(Connection con, int maHD, List<ChiTietHoaDon> cts) throws SQLException {

        String sql = "INSERT dbo.ChiTietHoaDon (MaHD, MaDV, TenDichVu, SoLuong, DonGia) VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            for (ChiTietHoaDon ct : cts) {
                ps.setInt(1, maHD);

                ps.setObject(2, ct.getDichVu() == null ? null : ct.getDichVu().getMaDV(), Types.INTEGER);

                ps.setString(3, ct.getTenDichVu());
                ps.setInt(4, ct.getSoLuong());
                ps.setBigDecimal(5, ct.getDonGia());

                // Gom các câu lệnh INSERT để thực hiện cùng lúc
                ps.addBatch();
            }

            ps.executeBatch();
        }
    }

    // 8. Kiểm tra số tiền và danh sách dịch vụ
    private static void kiemTraTien(List<ChiTietHoaDon> cts, BigDecimal giam) {

        if (cts == null || cts.isEmpty() || giam == null || giam.signum() < 0)
            throw new IllegalArgumentException("Dịch vụ hoặc số tiền giảm không hợp lệ.");

        for (ChiTietHoaDon ct : cts) {
            if (ct == null || ct.getSoLuong() == null || ct.getSoLuong() <= 0 || ct.getDonGia() == null || ct.getDonGia().signum() < 0)
                throw new IllegalArgumentException("Số lượng hoặc đơn giá dịch vụ không hợp lệ.");
        }

        if (giam.compareTo(tong(cts)) > 0)
            throw new IllegalArgumentException("Tiền giảm không được lớn hơn tổng tiền.");
    }

    /** Chỉ cho lập hóa đơn khi phiếu khám đã hoàn thành điều trị. */
    static void kiemTraPhieuHoanThanh(Connection con, int maPK) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement("SELECT TrangThai FROM dbo.PhieuKham WHERE MaPK = ?")) {
            ps.setInt(1, maPK);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next())
                    throw new IllegalArgumentException("Không tìm thấy phiếu khám PK" + maPK + ".");
                if (!"Hoàn thành".equals(rs.getString(1)))
                    throw new IllegalArgumentException(
                            "Chỉ lập được hóa đơn cho bệnh nhân đã hoàn tất điều trị (phiếu khám phải ở trạng thái \"Hoàn thành\").");
            }
        }
    }

    // 9. Tạo hóa đơn mới
    public int taoHoaDon(int maPK, Integer nguoiLap, List<ChiTietHoaDon> chiTiet, BigDecimal giam, String ghiChu) throws SQLException {

        kiemTraTien(chiTiet, giam);

        try (Connection con = ConnectDB.getConnection()) {

            con.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
            con.setAutoCommit(false);

            try {
                kiemTraPhieuHoanThanh(con, maPK);
                int maHD;
                BigDecimal goc = tong(chiTiet);

                String sql = "INSERT dbo.HoaDon (MaPK, NgayLap, TongTien, TrangThai, TienGoc, TienGiam, NguoiLap, GhiChu) VALUES (?, SYSDATETIME(), ?, N'Chưa thanh toán', ?, ?, ?, ?)";

                try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

                    ps.setInt(1, maPK);
                    ps.setBigDecimal(2, goc.subtract(giam));
                    ps.setBigDecimal(3, goc);
                    ps.setBigDecimal(4, giam);

                    if (nguoiLap == null)
                        ps.setNull(5, Types.INTEGER);
                    else
                        ps.setInt(5, nguoiLap);

                    ps.setString(6, ghiChu);
                    ps.executeUpdate();

                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (!rs.next())
                            throw new SQLException("Không lấy được mã hóa đơn.");

                        maHD = rs.getInt(1);
                    }
                }

                // Thêm chi tiết bằng cùng kết nối của hóa đơn
                themChiTiet(con, maHD, chiTiet);

                con.commit();

                return maHD;

            } catch (SQLException | RuntimeException e) {
                rollback(con, e);
                throw e;
            }
        }
    }

    // 10. Cập nhật hóa đơn chưa thanh toán
    public void capNhatHoaDon(int ma, List<ChiTietHoaDon> chiTiet, BigDecimal giam, String ghiChu) throws SQLException {

        kiemTraTien(chiTiet, giam);

        try (Connection con = ConnectDB.getConnection()) {

            con.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
            con.setAutoCommit(false);

            try {
                BigDecimal goc = tong(chiTiet);

                String sql = "UPDATE dbo.HoaDon SET TienGoc = ?, TienGiam = ?, TongTien = ?, GhiChu = ? WHERE MaHD = ? AND TrangThai = N'Chưa thanh toán'";

                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setBigDecimal(1, goc);
                    ps.setBigDecimal(2, giam);
                    ps.setBigDecimal(3, goc.subtract(giam));
                    ps.setString(4, ghiChu);
                    ps.setInt(5, ma);

                    if (ps.executeUpdate() != 1)
                        throw new SQLException("Chỉ sửa được hóa đơn chưa thanh toán.");
                }

                // Xóa chi tiết cũ trong transaction
                sql = "DELETE FROM dbo.ChiTietHoaDon WHERE MaHD = ?";

                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setInt(1, ma);
                    ps.executeUpdate();
                }

                // Thêm danh sách chi tiết mới
                themChiTiet(con, ma, chiTiet);

                con.commit();

            } catch (SQLException | RuntimeException e) {
                rollback(con, e);
                throw e;
            }
        }
    }

    // 11. Lấy tổng tiền để tạo mã QR
    public BigDecimal layTienDeQuet(int maHD) throws SQLException {
        String sql = "SELECT TongTien FROM dbo.HoaDon WHERE MaHD = ?";

        try (Connection con = ConnectDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, maHD);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next())
                    throw new SQLException("Hóa đơn không tồn tại.");

                return rs.getBigDecimal(1);
            }
        }
    }

    // 12. Thu tiền và cập nhật trạng thái hóa đơn
    public void thuTien(int maHD, String phuongThuc, BigDecimal tienKhachDua, String ghiChu, BigDecimal tongXacNhan) throws SQLException {

        try (Connection con = ConnectDB.getConnection()) {

            con.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
            con.setAutoCommit(false);

            try {
                BigDecimal phaiThu;
                int maPK;

                // Khóa dữ liệu hóa đơn trong quá trình thanh toán
                String sql = "SELECT MaPK, TongTien FROM dbo.HoaDon WITH (UPDLOCK, HOLDLOCK) WHERE MaHD = ? AND TrangThai = N'Chưa thanh toán'";

                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setInt(1, maHD);

                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next())
                            throw new SQLException("Hóa đơn đã xử lý hoặc không tồn tại.");

                        maPK = rs.getInt(1);
                        phaiThu = rs.getBigDecimal(2);
                    }
                }

                // Kiểm tra tổng tiền trên giao diện có khớp database không
                if (tongXacNhan == null || phaiThu.compareTo(tongXacNhan) != 0)
                    throw new SQLException("Tổng thanh toán đã thay đổi. Hãy tải lại hóa đơn.");

                // Kiểm tra số tiền khách đưa
                if (tienKhachDua == null || tienKhachDua.compareTo(phaiThu) < 0)
                    throw new SQLException("Số tiền nhận không đủ.");

                int maTT;

                // Tạo thông tin thanh toán
                sql = "INSERT dbo.ThanhToan (MaPK, NgayThanhToan, SoTien, PhuongThuc, TrangThai) VALUES (?, SYSDATETIME(), ?, ?, N'Thành công')";

                try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

                    ps.setInt(1, maPK);
                    ps.setBigDecimal(2, phaiThu);
                    ps.setString(3, phuongThuc);

                    ps.executeUpdate();

                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (!rs.next())
                            throw new SQLException("Không lấy được mã thanh toán.");

                        maTT = rs.getInt(1);
                    }
                }

                // Tính tiền thừa trả lại khách
                BigDecimal tienThua = tienKhachDua.subtract(phaiThu);

                // Cập nhật hóa đơn đã thanh toán
                sql = "UPDATE dbo.HoaDon SET MaTT = ?, TrangThai = N'Đã thanh toán', PhuongThucTT = ?, TienKhachDua = ?, TienThua = ?, GhiChu = ? WHERE MaHD = ?";

                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setInt(1, maTT);
                    ps.setString(2, phuongThuc);
                    ps.setBigDecimal(3, tienKhachDua);
                    ps.setBigDecimal(4, tienThua);
                    ps.setString(5, ghiChu);
                    ps.setInt(6, maHD);

                    if (ps.executeUpdate() != 1)
                        throw new SQLException("Không thể cập nhật hóa đơn.");
                }

                con.commit();

            } catch (SQLException | RuntimeException e) {
                rollback(con, e);
                throw e;
            }
        }
    }

    // 13. Hủy hóa đơn chưa thanh toán
    public void huy(int maHD, String lyDo) throws SQLException {

        String sql = "UPDATE dbo.HoaDon SET TrangThai = N'Đã hủy', LyDoHuy = ? WHERE MaHD = ? AND TrangThai = N'Chưa thanh toán'";

        try (Connection con = ConnectDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, lyDo);
            ps.setInt(2, maHD);

            if (ps.executeUpdate() != 1)
                throw new SQLException("Chỉ hủy được hóa đơn chưa thanh toán.");
        }
    }

    // 14. Chuyển dữ liệu SQL thành đối tượng hóa đơn
    private static DuLieuHoaDon doc(ResultSet rs) throws SQLException {
        DuLieuHoaDon hd = new DuLieuHoaDon();

        hd.setMaHD(rs.getInt("MaHD"));
        PhieuKham pk = new PhieuKham();
        pk.setMaPK(rs.getInt("MaPK"));
        hd.setPhieuKham(pk);
        BenhNhan doiTuongBenhNhan = new BenhNhan();
        doiTuongBenhNhan.setMaBN(rs.getInt("MaBN"));
        pk.setBenhNhan(doiTuongBenhNhan);
        int phong = rs.getInt("MaPhong");
        if (!rs.wasNull()) {
            PhongKham doiTuongPhongKham = new PhongKham();
            doiTuongPhongKham.setMaPhong(phong);
            pk.setPhongKham(doiTuongPhongKham);
        }
        int lh = rs.getInt("MaLH");
        if (!rs.wasNull()) {
            LichHen doiTuongLichHen = new LichHen();
            doiTuongLichHen.setMaLH(lh);
            pk.setLichHen(doiTuongLichHen);
        }
        int tt = rs.getInt("MaTT");
        if (!rs.wasNull()) {
            ThanhToan doiTuongThanhToan = new ThanhToan();
            doiTuongThanhToan.setMaTT(tt);
            hd.setThanhToan(doiTuongThanhToan);
        }
        Timestamp ngayThu = rs.getTimestamp("NgayThanhToan");
        if (ngayThu != null) hd.getThanhToan().setNgayThanhToan(ngayThu.toLocalDateTime());
        String maKM = rs.getString("MaKM");
        if (maKM != null && !maKM.isBlank()) {
            KhuyenMai doiTuongKhuyenMai = new KhuyenMai();
            doiTuongKhuyenMai.setMaKM(maKM);
            hd.setKhuyenMai(doiTuongKhuyenMai);
        }
        pk.setSoThuTu(rs.getInt("SoThuTu"));
        pk.getBenhNhan().setHoTen(rs.getString("TenBenhNhan"));
        if (pk.getPhongKham() != null) pk.getPhongKham().setTenPhong(rs.getString("TenPhong"));
        hd.tenBacSi = rs.getString("TenBacSi");
        Integer maNguoiLap = rs.getObject("NguoiLap", Integer.class);
        if (maNguoiLap != null) {
            TaiKhoan doiTuongTaiKhoan = new TaiKhoanDAO.TaiKhoanNhanVien(maNguoiLap, null, null, null, null, null, false, null);
            doiTuongTaiKhoan.setMaTK(maNguoiLap);
            Entity.NhanVien nhanVien = TaiKhoanDAO.hoSo(doiTuongTaiKhoan);
            nhanVien.setHoTen(rs.getString("TenNguoiLap"));
            nhanVien.setTaiKhoan(doiTuongTaiKhoan);
            hd.setNguoiLap(doiTuongTaiKhoan);
        }
        hd.setTrangThai(enums.TrangThaiHoaDon.tuDb(rs.getString("TrangThai")));
        hd.setPhuongThucTT(rs.getString("PhuongThucTT"));
        hd.setGhiChu(rs.getString("GhiChu"));
        hd.setLyDoHuy(rs.getString("LyDoHuy"));
        hd.setTongtien(rs.getBigDecimal("TongTien"));

        BigDecimal goc = rs.getBigDecimal("TienGoc");
        BigDecimal giam = rs.getBigDecimal("TienGiam");

        hd.setTienGoc(goc == null ? hd.getTongtien() : goc);
        hd.setTienGiam(giam == null ? BigDecimal.ZERO : giam);

        hd.setTienKhachDua(rs.getBigDecimal("TienKhachDua"));
        hd.setTienThua(rs.getBigDecimal("TienThua"));

        Timestamp ngayLap = rs.getTimestamp("NgayLap");
        hd.setNgayLap(ngayLap == null ? null : ngayLap.toLocalDateTime());

        Date ngayKham = rs.getDate("NgayKham");
        pk.setNgayKham(ngayKham == null ? null : ngayKham.toLocalDate());

        return hd;
    }

    // 15. Hoàn tác transaction
    private static void rollback(Connection con, Exception e) {
        try {
            con.rollback();
        } catch (SQLException loiRollback) {
            e.addSuppressed(loiRollback);
        }
    }
}