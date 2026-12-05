package Entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

public class ThanhToan {

    private Integer maTT;
    private PhieuKham phieuKham;
    private LocalDateTime ngayThanhToan;
    private BigDecimal soTien;
    private String phuongThuc;
    private String trangThai;
    private String maGiaoDich;

    public ThanhToan() {
    }

    public ThanhToan(Integer maTT, PhieuKham phieuKham, LocalDateTime ngayThanhToan, BigDecimal soTien, String phuongThuc, String trangThai, String maGiaoDich) {
        this.maTT = maTT;
        this.phieuKham = phieuKham;
        this.ngayThanhToan = ngayThanhToan;
        this.soTien = soTien;
        this.phuongThuc = phuongThuc;
        this.trangThai = trangThai;
        this.maGiaoDich = maGiaoDich;
    }

    public Integer getMaTT() {
        return maTT;
    }

    public void setMaTT(Integer maTT) {
        this.maTT = maTT;
    }

    public PhieuKham getPhieuKham() {
        return phieuKham;
    }

    public void setPhieuKham(PhieuKham phieuKham) {
        this.phieuKham = phieuKham;
    }

    public LocalDateTime getNgayThanhToan() {
        return ngayThanhToan;
    }

    public void setNgayThanhToan(LocalDateTime ngayThanhToan) {
        this.ngayThanhToan = ngayThanhToan;
    }

    public BigDecimal getSoTien() {
        return soTien;
    }

    public void setSoTien(BigDecimal soTien) {
        this.soTien = soTien;
    }

    public String getPhuongThuc() {
        return phuongThuc;
    }

    public void setPhuongThuc(String phuongThuc) {
        this.phuongThuc = phuongThuc;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }

    public String getMaGiaoDich() {
        return maGiaoDich;
    }

    public void setMaGiaoDich(String maGiaoDich) {
        this.maGiaoDich = maGiaoDich;
    }

    @Override
    public String toString() {
        return "ThanhToan [" +
                "maTT=" + maTT + ", " +
                "phieuKham=" + (phieuKham == null ? null : phieuKham.getMaPK()) + ", " +
                "ngayThanhToan=" + ngayThanhToan + ", " +
                "soTien=" + soTien + ", " +
                "phuongThuc=" + phuongThuc + ", " +
                "trangThai=" + trangThai + ", " +
                "maGiaoDich=" + maGiaoDich + "]";
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        ThanhToan other = (ThanhToan) obj;
        return maTT != null && Objects.equals(maTT, other.maTT);
    }

    @Override
    public int hashCode() {
        // Hash code ổn định theo loại Entity; equals dựa trên khóa chính.
        return getClass().hashCode();
    }
}
