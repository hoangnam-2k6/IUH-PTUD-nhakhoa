package Entity;

import enums.trangthai_dichvu;
import java.math.BigDecimal;
import java.util.Objects;

public class DichVu {

    private Integer maDV;
    private String tenDV;
    private String moTa;
    private BigDecimal donGia;
    private trangthai_dichvu trangThai;

    public DichVu() {
    }

    public DichVu(Integer maDV, String tenDV, String moTa, BigDecimal donGia, trangthai_dichvu trangThai) {
        this.maDV = maDV;
        this.tenDV = tenDV;
        this.moTa = moTa;
        this.donGia = donGia;
        this.trangThai = trangThai;
    }

    public Integer getMaDV() {
        return maDV;
    }

    public void setMaDV(Integer maDV) {
        this.maDV = maDV;
    }

    public String getTenDV() {
        return tenDV;
    }

    public void setTenDV(String tenDV) {
        this.tenDV = tenDV;
    }

    public String getMoTa() {
        return moTa;
    }

    public void setMoTa(String moTa) {
        this.moTa = moTa;
    }

    public BigDecimal getDonGia() {
        return donGia;
    }

    public void setDonGia(BigDecimal donGia) {
        this.donGia = donGia;
    }

    public trangthai_dichvu getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(trangthai_dichvu trangThai) {
        this.trangThai = trangThai;
    }

    @Override
    public String toString() {
        return "DichVu [" +
                "maDV=" + maDV + ", " +
                "tenDV=" + tenDV + ", " +
                "moTa=" + moTa + ", " +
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
        DichVu other = (DichVu) obj;
        return maDV != null && Objects.equals(maDV, other.maDV);
    }

    @Override
    public int hashCode() {
        // Hash code ổn định theo loại Entity; equals dựa trên khóa chính.
        return getClass().hashCode();
    }
}
