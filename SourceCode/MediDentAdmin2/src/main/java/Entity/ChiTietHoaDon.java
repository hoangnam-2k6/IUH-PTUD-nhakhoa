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

    // Các phương thức tương thích với biểu mẫu, sử dụng dữ liệu Entity mới.
    public Integer getMaHD() { return hoaDon == null ? null : hoaDon.getMaHD(); }
    public void setMaHD(Integer v) {
        if (v == null) { hoaDon = null; return; }
        if (hoaDon == null) hoaDon = new HoaDon();
        hoaDon.setMaHD(v);
    }
    public Integer layMaHD() { return getMaHD(); }
    public void datMaHD(Integer v) { setMaHD(v); }


    // Các phương thức tương thích với biểu mẫu, sử dụng dữ liệu Entity mới.
    public Integer getMaDV() { return dichVu == null ? null : dichVu.getMaDV(); }
    public void setMaDV(Integer v) {
        if (v == null) { dichVu = null; return; }
        if (dichVu == null) dichVu = new DichVu();
        dichVu.setMaDV(v);
    }
    public Integer layMaDV() { return getMaDV(); }
    public void datMaDV(Integer v) { setMaDV(v); }


    // Các phương thức tương thích với biểu mẫu, sử dụng dữ liệu Entity mới.
    public Integer layMaCT() { return maCT; }
    public void datMaCT(Integer v) { maCT = v; }
    public String layTenDichVu() { return tenDichVu; }
    public void datTenDichVu(String v) { tenDichVu = v; }
    public Integer laySoLuong() { return soLuong; }
    public void datSoLuong(Integer v) { soLuong = v; }
    public BigDecimal layDonGia() { return donGia; }
    public void datDonGia(BigDecimal v) { donGia = v; }


    // Các phương thức tương thích với biểu mẫu, sử dụng dữ liệu Entity mới.
    public ChiTietHoaDon(Integer maDV, String ten, Integer sl, BigDecimal gia) { this(null, null, null, ten, sl, gia); setMaDV(maDV); }
    public BigDecimal getThanhTien() { return donGia == null || soLuong == null ? BigDecimal.ZERO : donGia.multiply(BigDecimal.valueOf(soLuong)); }
    public BigDecimal layThanhTien() { return getThanhTien(); }

}
