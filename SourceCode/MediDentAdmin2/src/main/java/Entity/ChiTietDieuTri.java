package Entity;

import java.math.BigDecimal;
import java.util.Objects;

public class ChiTietDieuTri {

    private Integer maCT;
    private PhieuKham phieuKham;
    private DichVuDieuTri dichVuDieuTri;
    private String noiDung;
    private Integer soLuong;
    private BigDecimal donGia;

    public ChiTietDieuTri() {
    }

    public ChiTietDieuTri(Integer maCT, PhieuKham phieuKham, DichVuDieuTri dichVuDieuTri, String noiDung, Integer soLuong, BigDecimal donGia) {
        this.maCT = maCT;
        this.phieuKham = phieuKham;
        this.dichVuDieuTri = dichVuDieuTri;
        this.noiDung = noiDung;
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

    public DichVuDieuTri getDichVuDieuTri() {
        return dichVuDieuTri;
    }

    public void setDichVuDieuTri(DichVuDieuTri dichVuDieuTri) {
        this.dichVuDieuTri = dichVuDieuTri;
    }

    public String getNoiDung() {
        return noiDung;
    }

    public void setNoiDung(String noiDung) {
        this.noiDung = noiDung;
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
        return "ChiTietDieuTri [" +
                "maCT=" + maCT + ", " +
                "phieuKham=" + (phieuKham == null ? null : phieuKham.getMaPK()) + ", " +
                "dichVuDieuTri=" + (dichVuDieuTri == null ? null : dichVuDieuTri.getMaDDT()) + ", " +
                "noiDung=" + noiDung + ", " +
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
        ChiTietDieuTri other = (ChiTietDieuTri) obj;
        return maCT != null && Objects.equals(maCT, other.maCT);
    }

    @Override
    public int hashCode() {
        // Hash code ổn định theo loại Entity; equals dựa trên khóa chính.
        return getClass().hashCode();
    }
}
