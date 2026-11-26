package Entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

public class KhuyenMai {

    private String maKM;
    private String tenKM;
    private String loaiGiam;
    private BigDecimal giaTri;
    private LocalDate ngayBatDau;
    private LocalDate ngayKetThuc;
    private Boolean trangThai;

    public KhuyenMai() {
    }

    public KhuyenMai(String maKM, String tenKM, String loaiGiam, BigDecimal giaTri, LocalDate ngayBatDau, LocalDate ngayKetThuc, Boolean trangThai) {
        this.maKM = maKM;
        this.tenKM = tenKM;
        this.loaiGiam = loaiGiam;
        this.giaTri = giaTri;
        this.ngayBatDau = ngayBatDau;
        this.ngayKetThuc = ngayKetThuc;
        this.trangThai = trangThai;
    }

    public String getMaKM() {
        return maKM;
    }

    public void setMaKM(String maKM) {
        this.maKM = maKM;
    }

    public String getTenKM() {
        return tenKM;
    }

    public void setTenKM(String tenKM) {
        this.tenKM = tenKM;
    }

    public String getLoaiGiam() {
        return loaiGiam;
    }

    public void setLoaiGiam(String loaiGiam) {
        this.loaiGiam = loaiGiam;
    }

    public BigDecimal getGiaTri() {
        return giaTri;
    }

    public void setGiaTri(BigDecimal giaTri) {
        this.giaTri = giaTri;
    }

    public LocalDate getNgayBatDau() {
        return ngayBatDau;
    }

    public void setNgayBatDau(LocalDate ngayBatDau) {
        this.ngayBatDau = ngayBatDau;
    }

    public LocalDate getNgayKetThuc() {
        return ngayKetThuc;
    }

    public void setNgayKetThuc(LocalDate ngayKetThuc) {
        this.ngayKetThuc = ngayKetThuc;
    }

    public Boolean getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(Boolean trangThai) {
        this.trangThai = trangThai;
    }

    @Override
    public String toString() { return tenKM == null ? "" : tenKM; }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        KhuyenMai other = (KhuyenMai) obj;
        return maKM != null && Objects.equals(maKM, other.maKM);
    }

    @Override
    public int hashCode() {
        // Hash code ổn định theo loại Entity; equals dựa trên khóa chính.
        return getClass().hashCode();
    }

    // Các phương thức tương thích với biểu mẫu, sử dụng dữ liệu Entity mới.
    public static final String SO_TIEN = "SO_TIEN", PHAN_TRAM = "PHAN_TRAM", HOAT_DONG = "Hoạt động";
    public KhuyenMai(String ma, String ten, String loai, BigDecimal gia) { this(ma, ten, loai, gia, null, null, true); }
    public KhuyenMai(String ma, String ten, String loai, BigDecimal gia, String tt) { this(ma, ten, loai, gia, null, null, HOAT_DONG.equals(tt)); }
    public static KhuyenMai khongGiamGia() { return new KhuyenMai(null, "Không giảm giá", SO_TIEN, BigDecimal.ZERO); }
    public boolean laKhongGiam() { return maKM == null || maKM.isBlank(); }
    public String getMaGiam() { return maKM; }
    public BigDecimal tinhGiam(BigDecimal goc) { if (laKhongGiam()) return BigDecimal.ZERO; return DAO.KhuyenMaiDAO.tinhGiam(goc, loaiGiam, giaTri); }

}
