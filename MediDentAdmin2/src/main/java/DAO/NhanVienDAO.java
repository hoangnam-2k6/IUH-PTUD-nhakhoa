package DAO;

import ConnectDB.ConnectDB;
import Entity.NhanVien;
import enums.gioitinh;
import enums.trangthai_NhanVien;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;

public class NhanVienDAO {

    ArrayList<NhanVien> dsnv;
    NhanVien nv;

    private static final String COT = "maNV, hoten, ngaysinh, gioitinh, sdt, email, diachi, chucvu, trangthai, maTK";

    public NhanVienDAO() {
        dsnv = new ArrayList<>();
        nv = new NhanVien();
    }

    // 1. Lấy tất cả nhân viên
    public ArrayList<NhanVien> layTatCaNhanvien() {
        return timNhanVien(null, null, null, null);
    }

    // 2. Thêm nhân viên
    public boolean themMoi(NhanVien nv) {
        String sql = "INSERT INTO NhanVien (hoten, ngaysinh, gioitinh, sdt, email, diachi, chucvu, trangthai) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = ConnectDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ganDuLieu(ps, nv);
            if (ps.executeUpdate() != 1) return false;
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (!rs.next()) throw new SQLException("Không lấy được mã vừa tạo.");
                nv.setMaNV(rs.getInt(1));
            }
            return true;

        } catch (SQLException e) {
            throw new IllegalStateException("Thêm nhân viên thất bại: " + e.getMessage(), e);
        }
    }

    // 3. Cập nhật nhân viên
    public boolean capNhat(NhanVien nv) {
        String sql = "UPDATE NhanVien SET hoten = ?, ngaysinh = ?, gioitinh = ?, sdt = ?, email = ?, diachi = ?, chucvu = ?, trangthai = ? WHERE maNV = ?";

        try (Connection con = ConnectDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ganDuLieu(ps, nv);
            ps.setInt(9, nv.getMaNV());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new IllegalStateException("Cập nhật nhân viên thất bại: " + e.getMessage(), e);
        }
    }

    // 4. Xóa nhân viên theo mã
    public boolean xoa(String maNV) {
        String sql = "DELETE FROM NhanVien WHERE maNV = ?";

        try (Connection con = ConnectDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, util.MaSo.doc(maNV));

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            if (e.getErrorCode() == 547)
                throw new IllegalStateException("Nhân viên đã có dữ liệu liên quan. Hãy chuyển trạng thái sang ngừng làm việc.", e);

            throw new IllegalStateException("Xóa nhân viên thất bại: " + e.getMessage(), e);
        }
    }

    // 5. Tìm kiếm và lọc nhân viên
    public ArrayList<NhanVien> timNhanVien(String tuKhoa, gioitinh gt, String chucVu, trangthai_NhanVien tt) {

        ArrayList<NhanVien> ds = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT " + COT + " FROM NhanVien WHERE 1 = 1");

        boolean coTuKhoa = tuKhoa != null && !tuKhoa.isBlank();
        boolean coChucVu = chucVu != null && !chucVu.isBlank();

        // Tìm theo mã, họ tên, số điện thoại và email
        if (coTuKhoa)
            sql.append(" AND (CAST(maNV AS NVARCHAR(30)) LIKE ? OR hoten LIKE ? OR sdt LIKE ? OR email LIKE ?)");

        // Lọc theo giới tính
        if (gt != null)
            sql.append(" AND gioitinh = ?");

        // Lọc theo chức vụ
        if (coChucVu)
            sql.append(" AND chucvu = ?");

        // Lọc theo trạng thái
        if (tt != null)
            sql.append(" AND trangthai = ?");

        try (Connection con = ConnectDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {

            int i = 1;

            if (coTuKhoa) {
                String mau = "%" + tuKhoa.trim() + "%";

                for (int j = 0; j < 4; j++)
                    ps.setString(i++, mau);
            }

            if (gt != null)
                ps.setString(i++, gt.name());

            if (coChucVu)
                ps.setString(i++, chucVu.trim());

            if (tt != null)
                ps.setString(i++, luuTrangThai(tt));

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next())
                    ds.add(doc(rs));
            }

        } catch (SQLException | IllegalArgumentException e) {
            throw new IllegalStateException("Tìm nhân viên thất bại: " + e.getMessage(), e);
        }

        return ds;
    }

    // 6. Tìm nhân viên theo mã
    public NhanVien layNhanVienByMaNV(String maNV) throws SQLException {
        String sql = "SELECT " + COT + " FROM NhanVien WHERE maNV = ?";

        try (Connection con = ConnectDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, util.MaSo.doc(maNV));

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? doc(rs) : null;
            }
        }
    }

    // 7. Lấy mã nhân viên dự kiến để hiển thị form
    public String layMaNhanVienTiepTheo() throws SQLException {
        String sql = "SELECT ISNULL(MAX(MaNV), 0) + 1 FROM dbo.NhanVien";

        try (Connection con = ConnectDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            return "NV" + String.format("%06d", rs.next() ? rs.getInt(1) : 1);
        }
    }

    // 8. Gán dữ liệu dùng chung cho thêm và cập nhật
    private void ganDuLieu(PreparedStatement ps, NhanVien nv) throws SQLException {

        ps.setString(1, nv.getHoTen());

        if (nv.getNgaySinh() != null)
            ps.setDate(2, Date.valueOf(nv.getNgaySinh()));
        else
            ps.setNull(2, Types.DATE);

        if (nv.getGioiTinh() != null)
            ps.setString(3, nv.getGioiTinh().name());
        else
            ps.setNull(3, Types.NVARCHAR);

        ps.setString(4, nv.getSdt());
        ps.setString(5, nv.getEmail());
        ps.setString(6, nv.getDiaChi());
        ps.setString(7, nv.getChucVu());

        if (nv.getTrangThai() != null)
            ps.setString(8, luuTrangThai(nv.getTrangThai()));
        else
            ps.setString(8, "Đang làm việc");

    }

    // 9. Chuyển trạng thái SQL thành enum
    private static trangthai_NhanVien docTrangThai(String value) {

        if (value == null || value.isBlank()) return null;

        value = value.trim();

        if ("Đang làm việc".equalsIgnoreCase(value))
            return trangthai_NhanVien.DANGLAMVIEC;

        if ("Tạm nghỉ".equalsIgnoreCase(value))
            return trangthai_NhanVien.TAMNGHI;

        if ("Ngừng làm việc".equalsIgnoreCase(value))
            return trangthai_NhanVien.NGHIVIEC;

        return trangthai_NhanVien.valueOf(value);
    }

    // 10. Chuyển enum trạng thái xuống SQL
    private static String luuTrangThai(trangthai_NhanVien value) {

        if (value == null) return null;

        return switch (value) {
            case DANGLAMVIEC -> "Đang làm việc";
            case TAMNGHI -> "Tạm nghỉ";
            case NGHIVIEC -> "Ngừng làm việc";
            default -> throw new IllegalArgumentException("Trạng thái nhân viên không hợp lệ.");
        };
    }

    // 11. Chuyển giới tính SQL thành enum
    private static gioitinh docGioiTinh(String value) {

        if (value == null || value.isBlank()) return null;

        value = value.trim();

        if ("Nam".equalsIgnoreCase(value))
            return gioitinh.NAM;

        if ("Nữ".equalsIgnoreCase(value) || "Nu".equalsIgnoreCase(value))
            return gioitinh.NU;

        if ("Khác".equalsIgnoreCase(value) || "Khac".equalsIgnoreCase(value))
            return gioitinh.KHAC;

        return gioitinh.valueOf(value);
    }

    // 12. Chuyển dữ liệu SQL thành đối tượng nhân viên
    private NhanVien doc(ResultSet rs) throws SQLException {

        int maNV = rs.getInt("maNV");
        String hoten = rs.getString("hoten");

        Date ngaySQL = rs.getDate("ngaysinh");
        LocalDate ngaysinh = ngaySQL == null ? null : ngaySQL.toLocalDate();

        gioitinh gt = docGioiTinh(rs.getString("gioitinh"));

        String sdt = rs.getString("sdt");
        String email = rs.getString("email");
        String diachi = rs.getString("diachi");
        String chucvu = rs.getString("chucvu");

        trangthai_NhanVien tt = docTrangThai(rs.getString("trangthai"));

        int maTK = rs.getInt("maTK");
        Entity.TaiKhoan tk = null;
        if (!rs.wasNull()) { tk = new Entity.TaiKhoan(); tk.setMaTK(maTK); }

        return new NhanVien(maNV, hoten, ngaysinh, gt, sdt, email, diachi, chucvu, tt, tk);
    }
}