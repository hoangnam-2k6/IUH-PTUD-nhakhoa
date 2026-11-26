package DAO;

import ConnectDB.ConnectDB;
import Entity.DichVu;
import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LeTanDichVuDao {
    public static final String HOAT_DONG = "Hoạt động";
    public static final String NGUNG_HOAT_DONG = "Ngừng hoạt động";

    private static final String COT = "MaDV, TenDV, DonGia, TrangThai";
    private static final String DANG_AP_DUNG = "DANGAPDUNG";
    private static final String NGUNG_AP_DUNG = "NGUNGAPDUNG";
    private static final String[] DICH_VU_BI_AN = {"Tư vấn niềng răng"};

    // 1. Lấy toàn bộ dịch vụ
    public List<DichVu> findAll() throws SQLException {
        return tim(null, false);
    }

    // 2. Lấy dịch vụ đang áp dụng
    public List<DichVu> findDangHoatDong() throws SQLException {
        return tim(null, true);
    }

    // 3. Tìm kiếm và lọc dịch vụ
    public List<DichVu> tim(String tuKhoa, boolean chiHoatDong) throws SQLException {
        List<DichVu> ds = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT " + COT + " FROM DichVu WHERE 1 = 1");
        boolean coTuKhoa = tuKhoa != null && !tuKhoa.isBlank();

        if (chiHoatDong) {
            sql.append(" AND TrangThai = ?");

            for (String ten : DICH_VU_BI_AN)
                sql.append(" AND TenDV <> ?");
        }

        if (coTuKhoa)
            sql.append(" AND TenDV COLLATE Vietnamese_CI_AI LIKE ?");

        sql.append(" ORDER BY TenDV");

        try (Connection con = ConnectDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {

            int i = 1;

            if (chiHoatDong) {
                ps.setString(i++, DANG_AP_DUNG);

                for (String ten : DICH_VU_BI_AN)
                    ps.setString(i++, ten);
            }

            if (coTuKhoa)
                ps.setString(i, "%" + tuKhoa.trim() + "%");

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next())
                    ds.add(doc(rs));
            }
        }

        return ds;
    }

    // 4. Tìm dịch vụ theo mã
    public DichVu findById(int maDV) throws SQLException {
        String sql = "SELECT " + COT + " FROM DichVu WHERE MaDV = ?";

        try (Connection con = ConnectDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, maDV);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? doc(rs) : null;
            }
        }
    }

    // 5. Thêm dịch vụ
    public int them(DichVu dv) throws SQLException {
        kiemTra(dv);
        String sql = "INSERT INTO DichVu (TenDV, DonGia, TrangThai) VALUES (?, ?, ?)";

        try (Connection con = ConnectDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ganDuLieu(ps, dv);
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (!rs.next())
                    throw new SQLException("Không lấy được mã dịch vụ vừa tạo.");

                return rs.getInt(1);
            }
        }
    }

    // 6. Cập nhật dịch vụ
    public void capNhat(DichVu dv) throws SQLException {
        kiemTra(dv);
        String sql = "UPDATE DichVu SET TenDV = ?, DonGia = ?, TrangThai = ? WHERE MaDV = ?";

        try (Connection con = ConnectDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ganDuLieu(ps, dv);
            ps.setInt(4, dv.getMaDV());

            if (ps.executeUpdate() != 1)
                throw new SQLException("Không tìm thấy dịch vụ cần cập nhật.");
        }
    }

    // 7. Thay đổi trạng thái dịch vụ
    public void doiTrangThai(int maDV, String trangThai) throws SQLException {
        if (!HOAT_DONG.equals(trangThai) && !NGUNG_HOAT_DONG.equals(trangThai))
            throw new IllegalArgumentException("Trạng thái dịch vụ không hợp lệ.");

        String sql = "UPDATE DichVu SET TrangThai = ? WHERE MaDV = ?";

        try (Connection con = ConnectDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, trangThaiXuongDb(trangThai));
            ps.setInt(2, maDV);

            if (ps.executeUpdate() != 1)
                throw new SQLException("Không tìm thấy dịch vụ.");
        }
    }

    // 8. Gán dữ liệu dùng chung cho thêm và cập nhật
    private void ganDuLieu(PreparedStatement ps, DichVu dv) throws SQLException {
        ps.setString(1, dv.getTenDichVu().trim());
        ps.setBigDecimal(2, dv.getDonGia());
        ps.setString(3, trangThaiXuongDb(dv.layTrangThai() == null ? HOAT_DONG : dv.layTrangThai()));
    }

    // 9. Kiểm tra ràng buộc
    private void kiemTra(DichVu dv) {
        if (dv == null || dv.getTenDichVu() == null || dv.getTenDichVu().isBlank())
            throw new IllegalArgumentException("Tên dịch vụ không được để trống.");

        if (dv.getDonGia() == null || dv.getDonGia().compareTo(BigDecimal.ZERO) < 0)
            throw new IllegalArgumentException("Đơn giá dịch vụ phải lớn hơn hoặc bằng 0.");

        String tt = dv.layTrangThai();

        if (tt != null && !HOAT_DONG.equals(tt) && !NGUNG_HOAT_DONG.equals(tt))
            throw new IllegalArgumentException("Trạng thái dịch vụ không hợp lệ.");
    }

    // 10. Chuyển dữ liệu SQL thành đối tượng
    private DichVu doc(ResultSet rs) throws SQLException {
        DichVu dv = new DichVu();

        dv.setMaDV(rs.getInt("MaDV"));
        dv.setTenDichVu(rs.getString("TenDV"));
        dv.setDonGia(rs.getBigDecimal("DonGia"));
        dv.datTrangThai(trangThaiTuDb(rs.getString("TrangThai")));

        return dv;
    }

    // 11. Chuyển trạng thái từ SQL sang giao diện
    static String trangThaiTuDb(String ma) {
        return DANG_AP_DUNG.equalsIgnoreCase(ma) ? HOAT_DONG : NGUNG_HOAT_DONG;
    }

    // 12. Chuyển trạng thái từ giao diện xuống SQL
    static String trangThaiXuongDb(String trangThai) {
        return HOAT_DONG.equals(trangThai) ? DANG_AP_DUNG : NGUNG_AP_DUNG;
    }
}