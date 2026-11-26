package Entity;

import java.math.BigDecimal;
import java.util.Objects;

public class DichVuDieuTri {

    private Integer maDDT;
    private String tenDDT;
    private BigDecimal donGia;
    private String trangThai;

    public DichVuDieuTri() {
    }

    public DichVuDieuTri(Integer maDDT, String tenDDT, BigDecimal donGia, String trangThai) {
        this.maDDT = maDDT;
        this.tenDDT = tenDDT;
        this.donGia = donGia;
        this.trangThai = trangThai;
    }

    public Integer getMaDDT() {
        return maDDT;
    }

    public void setMaDDT(Integer maDDT) {
        this.maDDT = maDDT;
    }

    public String getTenDDT() {
        return tenDDT;
    }

    public void setTenDDT(String tenDDT) {
        this.tenDDT = tenDDT;
    }

    public BigDecimal getDonGia() {
        return donGia;
    }

    public void setDonGia(BigDecimal donGia) {
        this.donGia = donGia;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }

    @Override
    public String toString() {
        return "DichVuDieuTri [" +
                "maDDT=" + maDDT + ", " +
                "tenDDT=" + tenDDT + ", " +
                "donGia=" + donGia + ", " +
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
        DichVuDieuTri other = (DichVuDieuTri) obj;
        return maDDT != null && Objects.equals(maDDT, other.maDDT);
    }

    @Override
    public int hashCode() {
        // Hash code ổn định theo loại Entity; equals dựa trên khóa chính.
        return getClass().hashCode();
    }
}
