package DAO;

import ConnectDB.ConnectDB;
import Entity.LichHen;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Quản lý và lễ tân sử dụng cùng bảng LichHen, cùng Entity. */
public class LichHenDAO {
    public static final String CHO_XAC_NHAN = enums.TrangThaiLichHen.CHO_XAC_NHAN.toString();
    public static final String DA_XAC_NHAN = enums.TrangThaiLichHen.DA_XAC_NHAN.toString();
    public static final String DA_HUY = enums.TrangThaiLichHen.DA_HUY.toString();
    public static final String DA_KHAM = enums.TrangThaiLichHen.HOAN_THANH.toString();
    private final LeTanLichHenDao goc = new LeTanLichHenDao();

    public ArrayList<LichHen> layTatCaLichhen() throws SQLException { return timLichHen(""); }
    public List<LichHen> danhSach(String tuKhoa) throws SQLException { return timLichHen(tuKhoa); }
    public void kiemTraBang() throws SQLException {
        try (Connection con = ConnectDB.getConnection(); PreparedStatement ps = con.prepareStatement("SELECT OBJECT_ID(N'dbo.LichHen', N'U')"); ResultSet rs = ps.executeQuery()) {
            if (!rs.next() || rs.getObject(1) == null) throw new SQLException("Chưa có bảng LichHen.");
        }
    }
    public ArrayList<LichHen> timLichHen(String tuKhoa) throws SQLException {
        String k = tuKhoa == null ? "" : tuKhoa.trim().toLowerCase(Locale.ROOT);
        ArrayList<LichHen> ds = new ArrayList<>();
        for (LichHen l : goc.findAll()) {
            String chuoi = l.getMaLH() + " " + l.getBenhNhan().getMaBN() + " " + l.getBacSi().getMaNV() + " " + l.getBenhNhan().getHoTen() + " " + l.getBacSi().getHoTen() + " " + l.getTrangThai().toString() + " " + l.getNgayGio();
            if (chuoi.toLowerCase(Locale.ROOT).contains(k)) ds.add(l);
        }
        return ds;
    }
    public LichHen layLichHenByMaLichHen(int ma) throws SQLException { return goc.findById(ma); }
    public List<String[]> danhSachBenhNhan() throws SQLException {
        return docDanhMuc("SELECT MaBN,HoTen FROM dbo.BenhNhan WHERE TrangThaiHoSo=N'Hoạt động' ORDER BY HoTen");
    }
    public List<String[]> danhSachBacSi() throws SQLException {
        return docDanhMuc("SELECT MaBS,HoTen FROM dbo.BacSi WHERE TrangThai=N'Hoạt động' ORDER BY HoTen");
    }
    private List<String[]> docDanhMuc(String sql) throws SQLException {
        List<String[]> ds = new ArrayList<>();
        try (Connection con = ConnectDB.getConnection(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) ds.add(new String[]{rs.getString(1),rs.getString(2)});
        }
        return ds;
    }
    public void luu(LichHen l, boolean sua) throws SQLException {
        validation.Regex_LichHen.kiemTra(l);
        if (sua && (l.getMaLH() == null || l.getMaLH() <= 0)) throw new IllegalArgumentException("Mã lịch hẹn không hợp lệ.");
        if (sua) goc.capNhat(l.getMaLH(),l.getBenhNhan().getMaBN(),l.getBacSi().getMaNV(),l.getNgayGio(),l.getGhiChu());
        else l.setMaLH(goc.tao(l.getBenhNhan().getMaBN(),l.getBacSi().getMaNV(),l.getNgayGio(),l.getGhiChu(),(l.getTaiKhoan() == null ? null : l.getTaiKhoan().getMaTK())));
    }
    public void huy(int ma) throws SQLException { goc.huy(ma,null); }
    public void doiTrangThai(int ma, String trangThaiMoi) throws SQLException {
        if (DA_XAC_NHAN.equals(trangThaiMoi)) { goc.xacNhan(ma); return; }
        if (!DA_KHAM.equals(trangThaiMoi)) throw new IllegalArgumentException("Trạng thái không hợp lệ.");
        // Chỉ đánh dấu hoàn thành khi phiếu khám liên kết đã hoàn thành.
        String sql = "UPDATE dbo.LichHen SET TrangThai=N'Hoàn thành' WHERE MaLH=? AND TrangThai IN (N'Đã đến',N'Đã xác nhận') AND EXISTS (SELECT 1 FROM dbo.PhieuKham p WHERE p.MaLH=LichHen.MaLH AND p.TrangThai=N'Hoàn thành')";
        try (Connection con=ConnectDB.getConnection(); PreparedStatement ps=con.prepareStatement(sql)) {
            ps.setInt(1,ma); if (ps.executeUpdate()!=1) throw new SQLException("Cần hoàn thành phiếu khám liên kết trước, hoặc lịch đã được xử lý.");
        }
    }
    public List<Object[]> thongKeLichDaKham(LocalDate tu, LocalDate den, String theo) throws SQLException {
        if (tu == null || den == null || tu.isAfter(den)) throw new IllegalArgumentException("Khoảng ngày không hợp lệ.");
        String ky = switch (theo == null ? "Ngày" : theo) {
            case "Tháng" -> "CONVERT(VARCHAR(7),NgayGio,23)";
            case "Năm" -> "CONVERT(VARCHAR(4),YEAR(NgayGio))";
            default -> "CONVERT(VARCHAR(10),NgayGio,23)";
        };
        String sql = "SELECT "+ky+" AS ky,COUNT(*) FROM dbo.LichHen WHERE TrangThai IN (N'Hoàn thành',N'Đã khám') AND NgayGio>=? AND NgayGio<DATEADD(DAY,1,?) GROUP BY "+ky+" ORDER BY ky";
        List<Object[]> ds = new ArrayList<>();
        try (Connection con=ConnectDB.getConnection(); PreparedStatement ps=con.prepareStatement(sql)) {
            ps.setDate(1,Date.valueOf(tu)); ps.setDate(2,Date.valueOf(den));
            try (ResultSet rs=ps.executeQuery()) { while (rs.next()) ds.add(new Object[]{rs.getString(1),rs.getInt(2)}); }
        }
        return ds;
    }
}
