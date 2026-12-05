package Entity;

import java.math.BigDecimal;
import java.util.Objects;

public class ChiTietHoaDon {

    private Integer maCT;
    private HoaDon hoaDon;
    private DichVu dichVu;
    private String tenDichVu;
    private Integer soLuong;
    private BigDecimal donGia;
    

    public ChiTietHoaDon() {
    	
    }

    public ChiTietHoaDon(Integer maCT, HoaDon hoaDon, DichVu dichVu, String tenDichVu, Integer soLuong, BigDecimal donGia) {
        this.maCT = maCT;
        this.hoaDon = hoaDon;
        this.dichVu = dichVu;
        this.tenDichVu = tenDichVu;
        this.soLuong = soLuong;
        this.donGia = donGia;
    }

    public Integer getMaCT() {
        return maCT;
    }

    public void setMaCT(Integer maCT) {
        this.maCT = maCT;
    }

    public HoaDon getHoaDon() {
        return hoaDon;
    }

    public void setHoaDon(HoaDon hoaDon) {
        this.hoaDon = hoaDon;
    }

    public DichVu getDichVu() {
        return dichVu;
    }

    public void setDichVu(DichVu dichVu) {
        this.dichVu = dichVu;
    }

    public String getTenDichVu() {
        return tenDichVu;
    }

    public void setTenDichVu(String tenDichVu) {
        this.tenDichVu = tenDichVu;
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
        return "ChiTietHoaDon [" +
                "maCT=" + maCT + ", " +
                "hoaDon=" + (hoaDon == null ? null : hoaDon.getMaHD()) + ", " +
                "dichVu=" + (dichVu == null ? null : dichVu.getMaDV()) + ", " +
                "tenDichVu=" + tenDichVu + ", " +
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
        ChiTietHoaDon other = (ChiTietHoaDon) obj;
        return maCT != null && Objects.equals(maCT, other.maCT);
    }

    @Override
    public int hashCode() {
        // Hash code ổn định theo loại Entity; equals dựa trên khóa chính.
        return getClass().hashCode();
    }
}
