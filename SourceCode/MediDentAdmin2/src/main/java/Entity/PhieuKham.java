package Entity;

import java.time.LocalDate;
import java.util.Objects;

public class PhieuKham {

    private Integer maPK;
    private BenhNhan benhNhan;
    private PhongKham phongKham;
    private LichHen lichHen;
    private LocalDate ngayKham;
    private Integer soThuTu;
    private String trangThai;
    private String ghiChu;

    public PhieuKham() {
    }

    public PhieuKham(Integer maPK, BenhNhan benhNhan, PhongKham phongKham, LichHen lichHen, LocalDate ngayKham, Integer soThuTu, String trangThai, String ghiChu) {
        this.maPK = maPK;
        this.benhNhan = benhNhan;
        this.phongKham = phongKham;
        this.lichHen = lichHen;
        this.ngayKham = ngayKham;
        this.soThuTu = soThuTu;
        this.trangThai = trangThai;
        this.ghiChu = ghiChu;
    }

    public Integer getMaPK() {
        return maPK;
    }

    public void setMaPK(Integer maPK) {
        this.maPK = maPK;
    }

    public BenhNhan getBenhNhan() {
        return benhNhan;
    }

    public void setBenhNhan(BenhNhan benhNhan) {
        this.benhNhan = benhNhan;
    }

    public PhongKham getPhongKham() {
        return phongKham;
    }

    public void setPhongKham(PhongKham phongKham) {
        this.phongKham = phongKham;
    }

    public LichHen getLichHen() {
        return lichHen;
    }

    public void setLichHen(LichHen lichHen) {
        this.lichHen = lichHen;
    }

    public LocalDate getNgayKham() {
        return ngayKham;
    }

    public void setNgayKham(LocalDate ngayKham) {
        this.ngayKham = ngayKham;
    }

    public Integer getSoThuTu() {
        return soThuTu;
    }

    public void setSoThuTu(Integer soThuTu) {
        this.soThuTu = soThuTu;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }

    public String getGhiChu() {
        return ghiChu;
    }

    public void setGhiChu(String ghiChu) {
        this.ghiChu = ghiChu;
    }

    @Override
    public String toString() { return "PK" + maPK + " - " + getTenBenhNhan(); }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        PhieuKham other = (PhieuKham) obj;
        return maPK != null && Objects.equals(maPK, other.maPK);
    }

    @Override
    public int hashCode() {
        // Hash code ổn định theo loại Entity; equals dựa trên khóa chính.
        return getClass().hashCode();
    }

    // Các phương thức tương thích với biểu mẫu, sử dụng dữ liệu Entity mới.
    public Integer getMaBN() { return benhNhan == null ? null : benhNhan.getMaBN(); }
    public void setMaBN(Integer v) {
        if (v == null) { benhNhan = null; return; }
        if (benhNhan == null) benhNhan = new BenhNhan();
        benhNhan.setMaBN(v);
    }
    public Integer layMaBN() { return getMaBN(); }
    public void datMaBN(Integer v) { setMaBN(v); }
    public String getTenBenhNhan() { return benhNhan == null ? null : benhNhan.getHoTen(); }
    public void setTenBenhNhan(String v) { if (benhNhan == null) { if (v == null) return; benhNhan = new BenhNhan(); } benhNhan.setHoTen(v); }
    public String layTenBenhNhan() { return getTenBenhNhan(); }
    public void datTenBenhNhan(String v) { setTenBenhNhan(v); }


    // Các phương thức tương thích với biểu mẫu, sử dụng dữ liệu Entity mới.
    public String getMaBenhNhanHienThi() { return getMaBN() == null ? "" : String.format("BN%03d", getMaBN()); }
    public void setMaBenhNhanHienThi(String v) { /* Mã hiển thị được tính từ khóa chính. */ }
    public void datMaBenhNhanHienThi(String v) { setMaBenhNhanHienThi(v); }


    // Các phương thức tương thích với biểu mẫu, sử dụng dữ liệu Entity mới.
    public Integer getMaPhong() { return phongKham == null ? null : phongKham.getMaPhong(); }
    public void setMaPhong(Integer v) {
        if (v == null) { phongKham = null; return; }
        if (phongKham == null) phongKham = new PhongKham();
        phongKham.setMaPhong(v);
    }
    public Integer layMaPhong() { return getMaPhong(); }
    public void datMaPhong(Integer v) { setMaPhong(v); }
    public String getTenPhong() { return phongKham == null ? null : phongKham.getTenPhong(); }
    public void setTenPhong(String v) { if (phongKham == null) { if (v == null) return; phongKham = new PhongKham(); } phongKham.setTenPhong(v); }
    public String layTenPhong() { return getTenPhong(); }
    public void datTenPhong(String v) { setTenPhong(v); }


    // Các phương thức tương thích với biểu mẫu, sử dụng dữ liệu Entity mới.
    public Integer getMaLH() { return lichHen == null ? null : lichHen.getMaLH(); }
    public void setMaLH(Integer v) {
        if (v == null) { lichHen = null; return; }
        if (lichHen == null) lichHen = new LichHen();
        lichHen.setMaLH(v);
    }
    public Integer layMaLH() { return getMaLH(); }
    public void datMaLH(Integer v) { setMaLH(v); }


    // Các phương thức tương thích với biểu mẫu, sử dụng dữ liệu Entity mới.
    public Integer layMaPK() { return maPK; }
    public void datMaPK(Integer v) { maPK = v; }
    public LocalDate layNgayKham() { return ngayKham; }
    public void datNgayKham(LocalDate v) { ngayKham = v; }
    public Integer laySoThuTu() { return soThuTu; }
    public void datSoThuTu(Integer v) { soThuTu = v; }
    public String layTrangThai() { return trangThai; }
    public void datTrangThai(String v) { trangThai = v; }
    public String layGhiChu() { return ghiChu; }
    public void datGhiChu(String v) { ghiChu = v; }


    // Các phương thức tương thích với biểu mẫu, sử dụng dữ liệu Entity mới.
    public static final String CHO_KHAM = "Chờ khám", DANG_KHAM = "Đang khám", HOAN_THANH = "Hoàn thành", DA_HUY = "Đã hủy";
    private transient java.util.Map<Integer,Integer> soLuongDichVu = new java.util.LinkedHashMap<>();
    public java.util.Map<Integer,Integer> getSoLuongDichVu() { return soLuongDichVu; }
    public void setSoLuongDichVu(java.util.Map<Integer,Integer> v) { soLuongDichVu = v == null ? new java.util.LinkedHashMap<>() : new java.util.LinkedHashMap<>(v); }
    public boolean choKham() { return CHO_KHAM.equals(trangThai); }
    public boolean dangKham() { return DANG_KHAM.equals(trangThai); }
    public boolean daKetThuc() { return HOAN_THANH.equals(trangThai) || DA_HUY.equals(trangThai); }

    public boolean daHuy() { return DA_HUY.equals(trangThai); }

}
