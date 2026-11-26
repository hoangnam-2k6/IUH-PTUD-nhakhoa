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
    public String toString() { return tenDV == null ? "" : tenDV; }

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

    // Các phương thức tương thích với biểu mẫu, sử dụng dữ liệu Entity mới.
    public static final String HOAT_DONG = "Hoạt động", NGUNG_HOAT_DONG = "Ngừng hoạt động";
    private transient int soLuong = 1;
    public DichVu(String ma, String ten, String moTa, BigDecimal gia, trangthai_dichvu tt) { this(util.MaSo.doc(ma), ten, moTa, gia, tt); }
    public DichVu(Integer ma, String ten, BigDecimal gia, String tt) { this(ma, ten, null, gia, null); datTrangThai(tt); }
    public String layMaDV() { return util.MaSo.chuoi(maDV); }
    public void datMaDV(String v) { maDV = util.MaSo.doc(v); }
    public String layTenDV() { return tenDV; }
    public String layMota() { return moTa; }
    public BigDecimal layDongia() { return donGia; }
    public trangthai_dichvu layTrangthai() { return trangThai; }
    public String getTenDichVu() { return tenDV; }
    public void setTenDichVu(String v) { tenDV = v; }
    public String layTrangThai() { return trangThai == null ? null : trangThai == trangthai_dichvu.DANGAPDUNG ? HOAT_DONG : NGUNG_HOAT_DONG; }
    public void datTrangThai(String v) { trangThai = v == null ? null : (HOAT_DONG.equals(v) || "Đang áp dụng".equals(v) || "DANGAPDUNG".equalsIgnoreCase(v)) ? trangthai_dichvu.DANGAPDUNG : trangthai_dichvu.NGUNGAPDUNG; }
    public int getSoLuong() { return soLuong; }
    public void setSoLuong(int v) { soLuong = v; }

    public DichVu(Integer ma, String ten, BigDecimal gia) { this(ma, ten, null, gia, null); }
    public boolean isChoChonSoLuong() { return true; }

}
