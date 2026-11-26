package Entity;

import enums.TrangThaiLichHen;
import java.time.LocalDateTime;
import java.util.Objects;

public class LichHen {

    private Integer maLH;
    private BenhNhan benhNhan;
    private BacSi bacSi;
    private TaiKhoan taiKhoan;
    private LocalDateTime ngayGio;
    private TrangThaiLichHen trangThai;
    private String ghiChu;
    private String yeuCau;
    private LocalDateTime ngayGioMoi;

    public LichHen() {
    }

    public LichHen(Integer maLH, BenhNhan benhNhan, BacSi bacSi, TaiKhoan taiKhoan, LocalDateTime ngayGio, TrangThaiLichHen trangThai, String ghiChu, String yeuCau, LocalDateTime ngayGioMoi) {
        this.maLH = maLH;
        this.benhNhan = benhNhan;
        this.bacSi = bacSi;
        this.taiKhoan = taiKhoan;
        this.ngayGio = ngayGio;
        this.trangThai = trangThai;
        this.ghiChu = ghiChu;
        this.yeuCau = yeuCau;
        this.ngayGioMoi = ngayGioMoi;
    }

    public Integer getMaLH() {
        return maLH;
    }

    public void setMaLH(Integer maLH) {
        this.maLH = maLH;
    }

    public BenhNhan getBenhNhan() {
        return benhNhan;
    }

    public void setBenhNhan(BenhNhan benhNhan) {
        this.benhNhan = benhNhan;
    }

    public BacSi getBacSi() {
        return bacSi;
    }

    public void setBacSi(BacSi bacSi) {
        this.bacSi = bacSi;
    }

    public TaiKhoan getTaiKhoan() {
        return taiKhoan;
    }

    public void setTaiKhoan(TaiKhoan taiKhoan) {
        this.taiKhoan = taiKhoan;
    }

    public LocalDateTime getNgayGio() {
        return ngayGio;
    }

    public void setNgayGio(LocalDateTime ngayGio) {
        this.ngayGio = ngayGio;
    }

    public TrangThaiLichHen getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(TrangThaiLichHen trangThai) {
        this.trangThai = trangThai;
    }

    public String getGhiChu() {
        return ghiChu;
    }

    public void setGhiChu(String ghiChu) {
        this.ghiChu = ghiChu;
    }

    public String getYeuCau() {
        return yeuCau;
    }

    public void setYeuCau(String yeuCau) {
        this.yeuCau = yeuCau;
    }

    public LocalDateTime getNgayGioMoi() {
        return ngayGioMoi;
    }

    public void setNgayGioMoi(LocalDateTime ngayGioMoi) {
        this.ngayGioMoi = ngayGioMoi;
    }

    @Override
    public String toString() {
        return "LichHen [" +
                "maLH=" + maLH + ", " +
                "benhNhan=" + (benhNhan == null ? null : benhNhan.getMaBN()) + ", " +
                "bacSi=" + (bacSi == null ? null : bacSi.getMaBS()) + ", " +
                "taiKhoan=" + (taiKhoan == null ? null : taiKhoan.getMaTK()) + ", " +
                "ngayGio=" + ngayGio + ", " +
                "trangThai=" + trangThai + ", " +
                "ghiChu=" + ghiChu + ", " +
                "yeuCau=" + yeuCau + ", " +
                "ngayGioMoi=" + ngayGioMoi + "]";
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        LichHen other = (LichHen) obj;
        return maLH != null && Objects.equals(maLH, other.maLH);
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
    public Integer getMaBS() { return bacSi == null ? null : bacSi.getMaBS(); }
    public void setMaBS(Integer v) {
        if (v == null) { bacSi = null; return; }
        if (bacSi == null) bacSi = new BacSi();
        bacSi.setMaBS(v);
    }
    public Integer layMaBS() { return getMaBS(); }
    public void datMaBS(Integer v) { setMaBS(v); }
    public String getTenBacSi() { return bacSi == null ? null : bacSi.getHoTen(); }
    public void setTenBacSi(String v) { if (bacSi == null) { if (v == null) return; bacSi = new BacSi(); } bacSi.setHoTen(v); }
    public String layTenBacSi() { return getTenBacSi(); }
    public void datTenBacSi(String v) { setTenBacSi(v); }


    // Các phương thức tương thích với biểu mẫu, sử dụng dữ liệu Entity mới.
    public Integer getMaTK() { return taiKhoan == null ? null : taiKhoan.getMaTK(); }
    public void setMaTK(Integer v) {
        if (v == null) { taiKhoan = null; return; }
        if (taiKhoan == null) taiKhoan = new TaiKhoan();
        taiKhoan.setMaTK(v);
    }
    public Integer layMaTK() { return getMaTK(); }
    public void datMaTK(Integer v) { setMaTK(v); }


    // Các phương thức tương thích với biểu mẫu, sử dụng dữ liệu Entity mới.
    public Integer layMaLH() { return maLH; }
    public void datMaLH(Integer v) { maLH = v; }
    public LocalDateTime layNgayGio() { return ngayGio; }
    public void datNgayGio(LocalDateTime v) { ngayGio = v; }
    public LocalDateTime layNgayGioMoi() { return ngayGioMoi; }
    public void datNgayGioMoi(LocalDateTime v) { ngayGioMoi = v; }
    public String layGhiChu() { return ghiChu; }
    public void datGhiChu(String v) { ghiChu = v; }
    public String layYeuCau() { return yeuCau; }
    public void datYeuCau(String v) { yeuCau = v; }


    // Các phương thức tương thích với biểu mẫu, sử dụng dữ liệu Entity mới.
    public static final String CHO_XAC_NHAN = "Chờ xác nhận", DA_XAC_NHAN = "Đã xác nhận", DA_DEN = "Đã đến", HOAN_THANH = "Hoàn thành", DA_HUY = "Đã hủy";
    public static final String DOI_LICH = "Đổi lịch", HUY_LICH = "Hủy lịch";
    public String layTrangThai() { return trangThai == null ? null : trangThai.toString(); }
    public void datTrangThai(String v) { trangThai = TrangThaiLichHen.tuDb(v); }
    public boolean daKetThuc() { return trangThai == TrangThaiLichHen.HOAN_THANH || trangThai == TrangThaiLichHen.DA_HUY || trangThai == TrangThaiLichHen.DA_KHAM; }
    public boolean coYeuCau() { return yeuCau != null && !yeuCau.isBlank(); }
    public boolean choXacNhan() { return trangThai == TrangThaiLichHen.CHO_XAC_NHAN; }
    public boolean daXacNhan() { return trangThai == TrangThaiLichHen.DA_XAC_NHAN; }
    public Integer maLichHen() { return maLH; }
    public String maBN() { return util.MaSo.chuoi(getMaBN()); }
    public String maNV() { return util.MaSo.chuoi(getMaBS()); }
    public java.time.LocalDate ngayHen() { return ngayGio == null ? null : ngayGio.toLocalDate(); }
    public java.time.LocalTime gioHen() { return ngayGio == null ? null : ngayGio.toLocalTime(); }
    public String trangThai() { return layTrangThai(); }

}
