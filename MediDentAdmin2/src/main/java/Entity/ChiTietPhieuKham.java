package Entity;

import java.math.BigDecimal;
import java.util.Objects;

public class ChiTietPhieuKham {

    private Integer maCT;
    private PhieuKham phieuKham;
    private DichVu dichVu;
    private Integer soLuong;
    private BigDecimal donGia;

    public ChiTietPhieuKham() {
    }

    public ChiTietPhieuKham(Integer maCT, PhieuKham phieuKham, DichVu dichVu, Integer soLuong, BigDecimal donGia) {
        this.maCT = maCT;
        this.phieuKham = phieuKham;
        this.dichVu = dichVu;
        this.soLuong = soLuong;
        this.donGia = donGia;
    }

    public Integer getMaCT() {
        return maCT;
    }

    public void setMaCT(Integer maCT) {
        this.maCT = maCT;
    }

    public PhieuKham getPhieuKham() {
        return phieuKham;
    }

    public void setPhieuKham(PhieuKham phieuKham) {
        this.phieuKham = phieuKham;
    }

    public DichVu getDichVu() {
        return dichVu;
    }

    public void setDichVu(DichVu dichVu) {
        this.dichVu = dichVu;
    }

    public Integer getSoLuong() {
        return soLuong;
    }

    public void setSoLuong(Integer soLuong) {
        this.soLuong = soLuong;
    }

    public BigDecimal getDonGia() {
        return donGia;
    }

    public void setDonGia(BigDecimal donGia) {
        this.donGia = donGia;
    }

    @Override
    public String toString() {
        return "ChiTietPhieuKham [" +
                "maCT=" + maCT + ", " +
                "phieuKham=" + (phieuKham == null ? null : phieuKham.getMaPK()) + ", " +
                "dichVu=" + (dichVu == null ? null : dichVu.getMaDV()) + ", " +
                "soLuong=" + soLuong + ", " +
                "donGia=" + donGia + "]";
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        ChiTietPhieuKham other = (ChiTietPhieuKham) obj;
        return maCT != null && Objects.equals(maCT, other.maCT);
    }

    @Override
    public int hashCode() {
        // Hash code ổn định theo loại Entity; equals dựa trên khóa chính.
        return getClass().hashCode();
    }
}
