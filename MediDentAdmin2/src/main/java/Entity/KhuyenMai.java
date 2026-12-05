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
    public String toString() {
        return "KhuyenMai [" +
                "maKM=" + maKM + ", " +
                "tenKM=" + tenKM + ", " +
                "loaiGiam=" + loaiGiam + ", " +
                "giaTri=" + giaTri + ", " +
                "ngayBatDau=" + ngayBatDau + ", " +
                "ngayKetThuc=" + ngayKetThuc + ", " +
                "trangThai=" + trangThai + "]";
    }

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
}
