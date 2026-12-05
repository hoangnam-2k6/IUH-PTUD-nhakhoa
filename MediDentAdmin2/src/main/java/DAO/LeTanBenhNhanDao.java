package DAO;

import ConnectDB.ConnectDB;
import Entity.BenhNhan;
import java.sql.*;
import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class LeTanBenhNhanDao {
    public static final String HOAT_DONG = "Hoạt động";
    public static final String NGUNG_HOAT_DONG = "Ngừng hoạt động";

    public static Integer tuoi(BenhNhan bn) {
        return bn.getNgaySinh() == null ? null :
                java.time.Period.between(bn.getNgaySinh(), java.time.LocalDate.now()).getYears();
    }


    private static final String COT = "MaBN, HoTen, NgaySinh, GioiTinh, Sdt, DiaChi, Cccd, Email, NgheNghiep, TenNguoiLienHe, SdtNguoiLienHe, DiUng, TienSuBenh, GhiChu, TrangThaiHoSo, TrangThai, NgayTao";

    // 1. Lấy tất cả bệnh nhân
    public List<BenhNhan> findAll() throws SQLException {
        String sql = "SELECT " + COT + " FROM BenhNhan ORDER BY CASE WHEN TrangThaiHoSo = N'Hoạt động' THEN 0 ELSE 1 END, MaBN DESC";

        try (Connection con = ConnectDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            return docDanhSach(rs);
        }
    }

    // 2. Tìm kiếm bệnh nhân
    public List<BenhNhan> search(String tuKhoaGoc) throws SQLException {
        String tuKhoa = tuKhoaGoc == null ? "" : tuKhoaGoc.trim();

        if (tuKhoa.isEmpty())
            return findAll();

        String sql = """
                SELECT %s FROM BenhNhan
                WHERE HoTen COLLATE Vietnamese_CI_AI LIKE ?
                OR Sdt LIKE ? OR Cccd LIKE ?
                OR Email COLLATE Vietnamese_CI_AI LIKE ?
                OR CAST(MaBN AS VARCHAR(20)) = ?
                OR 'BN' + CASE WHEN MaBN < 1000
                THEN RIGHT('000' + CAST(MaBN AS VARCHAR(20)), 3)
                ELSE CAST(MaBN AS VARCHAR(20)) END = ?
                ORDER BY CASE WHEN TrangThaiHoSo = N'Hoạt động' THEN 0 ELSE 1 END, MaBN DESC
                """.formatted(COT);

        try (Connection con = ConnectDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            String mau = "%" + tuKhoa + "%";

            for (int i = 1; i <= 4; i++)
                ps.setString(i, mau);

            ps.setString(5, tuKhoa);
            ps.setString(6, tuKhoa.toUpperCase());

            try (ResultSet rs = ps.executeQuery()) {
                return docDanhSach(rs);
            }
        }
    }

    // 3. Tìm theo mã bệnh nhân
    public BenhNhan findById(int maBN) throws SQLException {
        String sql = "SELECT " + COT + " FROM BenhNhan WHERE MaBN = ?";

        try (Connection con = ConnectDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, maBN);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? doc(rs) : null;
            }
        }
    }

    // 4. Tìm bệnh nhân theo CCCD
    public BenhNhan findByCccd(String cccd) throws SQLException {

        if (cccd == null || cccd.isBlank())
            return null;

        String sql = "SELECT " + COT + " FROM BenhNhan WHERE Cccd = ?";

        try (Connection con = ConnectDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, cccd.trim());

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? doc(rs) : null;
            }
        }
    }

    // 5. Đếm tất cả bệnh nhân
    public int demTatCa() throws SQLException {
        String sql = "SELECT COUNT(*) FROM BenhNhan";

        try (Connection con = ConnectDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    // 6. Đếm bệnh nhân đang hoạt động
    public int demDangHoatDong() throws SQLException {
        String sql = "SELECT COUNT(*) FROM BenhNhan WHERE TrangThaiHoSo = N'Hoạt động'";

        try (Connection con = ConnectDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    // 7. Tìm theo họ tên và số điện thoại
    public BenhNhan findByTenVaSdt(String hoTen, String sdt) throws SQLException {

        if (hoTen == null || sdt == null || hoTen.isBlank() || sdt.isBlank())
            return null;

        String sql = "SELECT TOP 1 " + COT + " FROM BenhNhan WHERE HoTen COLLATE Vietnamese_CI_AI = ? AND Sdt = ? ORDER BY MaBN";

        try (Connection con = ConnectDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, hoTen.trim());
            ps.setString(2, sdt.trim());

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? doc(rs) : null;
            }
        }
    }

    // 8. Thêm bệnh nhân
    public int them(BenhNhan bn) throws SQLException {
        chuanHoaVaKiemTra(bn);
        if (bn.getCccd() == null)
            throw new IllegalArgumentException("CMND/CCCD không được để trống.");
        kiemTraTrungCccd(bn);

        return insert(bn);
    }

    // 9. Cập nhật thông tin bệnh nhân
    public void capNhat(BenhNhan bn) throws SQLException {
        chuanHoaVaKiemTra(bn);
        kiemTraTrungCccd(bn);

        String sql = "UPDATE BenhNhan SET HoTen = ?, NgaySinh = ?, GioiTinh = ?, Sdt = ?, DiaChi = ?, Cccd = ?, Email = ?, NgheNghiep = ?, TenNguoiLienHe = ?, SdtNguoiLienHe = ?, DiUng = ?, TienSuBenh = ?, GhiChu = ? WHERE MaBN = ?";

        try (Connection con = ConnectDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            int i = gan(ps, bn);
            ps.setInt(i, bn.getMaBN());

            if (ps.executeUpdate() == 0)
                throw new IllegalArgumentException("Không tìm thấy bệnh nhân BN" + String.format("%03d", bn.getMaBN()));
        }
    }

    // 10. Ngừng hoạt động hoặc kích hoạt lại hồ sơ
    public void doiTrangThai(int maBN, String trangThai) throws SQLException {

        if (!DAO.LeTanBenhNhanDao.HOAT_DONG.equals(trangThai) && !DAO.LeTanBenhNhanDao.NGUNG_HOAT_DONG.equals(trangThai))
            throw new IllegalArgumentException("Trạng thái hồ sơ không hợp lệ.");

        String sql = "UPDATE BenhNhan SET TrangThaiHoSo = ? WHERE MaBN = ?";

        try (Connection con = ConnectDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, trangThai);
            ps.setInt(2, maBN);

            if (ps.executeUpdate() == 0)
                throw new IllegalArgumentException("Không tìm thấy bệnh nhân.");
        }
    }

    // 11. Thống kê số phiếu khám không bị hủy và ngày gần nhất
    public Object[] thongKeKham(int maBN) throws SQLException {
        String sql = "SELECT COUNT(*), MAX(NgayKham) FROM PhieuKham WHERE MaBN = ? AND TrangThai <> N'Đã hủy'";

        try (Connection con = ConnectDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, maBN);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Date ngay = rs.getDate(2);
                    return new Object[]{rs.getInt(1), ngay == null ? null : ngay.toLocalDate()};
                }
            }
        }

        return new Object[]{0, null};
    }

    // 12. Tính tổng số tiền đã thanh toán
    public BigDecimal tongDaThanhToan(int maBN) throws SQLException {
        String sql = "SELECT ISNULL(SUM(hd.TongTien), 0) FROM HoaDon hd JOIN PhieuKham pk ON pk.MaPK = hd.MaPK WHERE pk.MaBN = ? AND hd.TrangThai = N'Đã thanh toán'";

        try (Connection con = ConnectDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, maBN);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getBigDecimal(1) : BigDecimal.ZERO;
            }
        }
    }

    // 13. Chuẩn hóa chuỗi
    private static String rong(String s) {
        if (s == null) return null;

        String t = s.trim();
        return t.isEmpty() ? null : t;
    }

    // 14. Kiểm tra ràng buộc và chuẩn hóa bệnh nhân
    private void chuanHoaVaKiemTra(BenhNhan bn) {

        if (bn == null)
            throw new IllegalArgumentException("Bệnh nhân không được để trống.");

        String hoTen = rong(bn.getHoTen());
        String sdt = rong(bn.getSdt());
        String sdtLh = rong(bn.getSdtNguoiLienHe());
        String cccd = rong(bn.getCccd());
        String email = rong(bn.getEmail());
        String gioiTinh = rong((bn.getGioiTinh() == null ? null : bn.getGioiTinh().getNhan()));

        // Kiểm tra họ tên
        if (hoTen == null)
            throw new IllegalArgumentException("Họ tên không được để trống.");

        if (!hoTen.matches("[\\p{L}\\p{M} ]+"))
            throw new IllegalArgumentException("Họ tên chỉ được gồm chữ cái, không chứa số hoặc ký hiệu.");

        // Kiểm tra số điện thoại
        if (sdt != null && !sdt.matches("0\\d{9,10}"))
            throw new IllegalArgumentException("Số điện thoại phải bắt đầu bằng 0 và có 10-11 chữ số.");

        // Kiểm tra số điện thoại người liên hệ
        if (sdtLh != null && !sdtLh.matches("0\\d{9,10}"))
            throw new IllegalArgumentException("SĐT người liên hệ phải bắt đầu bằng 0 và có 10-11 chữ số.");

        // Kiểm tra CCCD
        if (cccd != null && !cccd.matches("\\d{9}|\\d{12}"))
            throw new IllegalArgumentException("CMND/CCCD phải gồm 9 hoặc 12 chữ số.");

        // Kiểm tra email
        if (email != null && !email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+"))
            throw new IllegalArgumentException("Email không đúng định dạng.");

        // Kiểm tra ngày sinh
        if (bn.getNgaySinh() != null && bn.getNgaySinh().isAfter(LocalDate.now()))
            throw new IllegalArgumentException("Ngày sinh không được ở tương lai.");

        // Chuẩn hóa giới tính theo quy ước hiện tại
        if (gioiTinh != null && !gioiTinh.equals("Nam") && !gioiTinh.equals("Nữ") && !gioiTinh.equals("Khác"))
            gioiTinh = null;

        // Chuẩn hóa dữ liệu trước khi lưu
        bn.setHoTen(hoTen);
        bn.setSdt(sdt);
        bn.setSdtNguoiLienHe(sdtLh);
        bn.setCccd(cccd);
        bn.setEmail(email);
        bn.setGioiTinh(enums.gioitinh.tuDb(gioiTinh));
        bn.setDiaChi(rong(bn.getDiaChi()));
        bn.setNgheNghiep(rong(bn.getNgheNghiep()));
        bn.setTenNguoiLienHe(rong(bn.getTenNguoiLienHe()));
        bn.setDiUng(rong(bn.getDiUng()));
        bn.setTienSuBenh(rong(bn.getTienSuBenh()));
        bn.setGhiChu(rong(bn.getGhiChu()));

        if (bn.getTrangThaiHoSo() == null)
            bn.setTrangThaiHoSo(DAO.LeTanBenhNhanDao.HOAT_DONG);
    }

    // 15. Kiểm tra trùng CCCD
    private void kiemTraTrungCccd(BenhNhan bn) throws SQLException {

        if (bn.getCccd() == null)
            return;

        String sql = "SELECT TOP 1 MaBN FROM BenhNhan WHERE Cccd = ? AND MaBN <> ?";

        try (Connection con = ConnectDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, bn.getCccd());
            ps.setInt(2, bn.getMaBN() == null ? 0 : bn.getMaBN());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next())
                    throw new IllegalArgumentException("CMND/CCCD này đã thuộc hồ sơ BN" + String.format("%03d", rs.getInt(1)));
            }
        }
    }

    // 16. Gán dữ liệu dùng chung cho thêm và cập nhật
    private int gan(PreparedStatement ps, BenhNhan bn) throws SQLException {
        ps.setString(1, bn.getHoTen());

        if (bn.getNgaySinh() == null)
            ps.setNull(2, Types.DATE);
        else
            ps.setDate(2, Date.valueOf(bn.getNgaySinh()));

        ps.setString(3, bn.getGioiTinh() == null ? null : bn.getGioiTinh().name());
        ps.setString(4, bn.getSdt());
        ps.setString(5, bn.getDiaChi());
        ps.setString(6, bn.getCccd());
        ps.setString(7, bn.getEmail());
        ps.setString(8, bn.getNgheNghiep());
        ps.setString(9, bn.getTenNguoiLienHe());
        ps.setString(10, bn.getSdtNguoiLienHe());
        ps.setString(11, bn.getDiUng());
        ps.setString(12, bn.getTienSuBenh());
        ps.setString(13, bn.getGhiChu());

        return 14;
    }

    // 17. Thực hiện INSERT bệnh nhân
    private int insert(BenhNhan bn) throws SQLException {
        String sql = "INSERT INTO BenhNhan (HoTen, NgaySinh, GioiTinh, Sdt, DiaChi, Cccd, Email, NgheNghiep, TenNguoiLienHe, SdtNguoiLienHe, DiUng, TienSuBenh, GhiChu, TrangThaiHoSo) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = ConnectDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            gan(ps, bn);
            ps.setString(14, bn.getTrangThaiHoSo());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (!rs.next())
                    throw new SQLException("Không lấy được mã bệnh nhân vừa tạo.");

                return rs.getInt(1);
            }
        }
    }

    // 18. Chuyển giới tính từ SQL sang giao diện
    private static String gioiTinhTuDb(String giaTri) {
        if (giaTri == null) return null;

        String t = giaTri.trim().toUpperCase();

        if ("NAM".equals(t)) return "Nam";
        if ("NU".equals(t) || "NỮ".equals(t)) return "Nữ";

        return null;
    }

    // 19. Chuyển giới tính từ giao diện xuống SQL
    private static String gioiTinhXuongDb(String giaTri) {
        if (giaTri == null) return null;

        if ("Nam".equals(giaTri)) return "NAM";
        if ("Nữ".equals(giaTri)) return "NU";

        return null;
    }

    // 20. Đọc danh sách bệnh nhân
    private List<BenhNhan> docDanhSach(ResultSet rs) throws SQLException {
        List<BenhNhan> ds = new ArrayList<>();

        while (rs.next()) {
            ds.add(doc(rs));
        }

        return ds;
    }

    // 21. Chuyển dữ liệu SQL thành đối tượng
    private BenhNhan doc(ResultSet rs) throws SQLException {
        BenhNhan bn = new BenhNhan();

        bn.setMaBN(rs.getInt("MaBN"));
        bn.setHoTen(rs.getString("HoTen"));

        Date ngaySinh = rs.getDate("NgaySinh");
        bn.setNgaySinh(ngaySinh == null ? null : ngaySinh.toLocalDate());

        bn.setGioiTinh(enums.gioitinh.tuDb(rs.getString("GioiTinh")));
        bn.setSdt(rs.getString("Sdt"));
        bn.setDiaChi(rs.getString("DiaChi"));
        bn.setCccd(rs.getString("Cccd"));
        bn.setEmail(rs.getString("Email"));
        bn.setNgheNghiep(rs.getString("NgheNghiep"));
        bn.setTenNguoiLienHe(rs.getString("TenNguoiLienHe"));
        bn.setSdtNguoiLienHe(rs.getString("SdtNguoiLienHe"));
        bn.setDiUng(rs.getString("DiUng"));
        bn.setTienSuBenh(rs.getString("TienSuBenh"));
        bn.setGhiChu(rs.getString("GhiChu"));
        bn.setTrangThaiHoSo(rs.getString("TrangThaiHoSo"));
        String dieuTri = rs.getString("TrangThai");
        bn.setTrangThai(dieuTri == null || dieuTri.isBlank() ? null : enums.trangthaidieutri.valueOf(dieuTri.trim()));

        Timestamp ngayTao = rs.getTimestamp("NgayTao");
        bn.setNgayTao(ngayTao == null ? null : ngayTao.toLocalDateTime());

        return bn;
    }
}