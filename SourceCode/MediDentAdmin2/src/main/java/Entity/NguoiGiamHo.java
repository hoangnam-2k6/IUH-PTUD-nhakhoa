package Entity;

import java.util.Objects;


@Deprecated
public final class NguoiGiamHo {
    private String tenNguoiLienHe;
    private String sdtNguoiLienHe;

    public NguoiGiamHo() { }
    public NguoiGiamHo(String tenNguoiLienHe, String sdtNguoiLienHe) {
        setTenNguoiLienHe(tenNguoiLienHe);
        setSdtNguoiLienHe(sdtNguoiLienHe);
    }
    public String getTenNguoiLienHe() { return tenNguoiLienHe; }
    public void setTenNguoiLienHe(String value) {
        if (value != null && value.length() > 120) throw new IllegalArgumentException("Tên người liên hệ tối đa 120 ký tự.");
        tenNguoiLienHe = value;
    }
    public String getSdtNguoiLienHe() { return sdtNguoiLienHe; }
    public void setSdtNguoiLienHe(String value) {
        if (value != null && value.length() > 20) throw new IllegalArgumentException("Số điện thoại người liên hệ tối đa 20 ký tự.");
        sdtNguoiLienHe = value;
    }
    @Override public boolean equals(Object obj) {
        return this == obj || (obj instanceof NguoiGiamHo other
                && Objects.equals(tenNguoiLienHe, other.tenNguoiLienHe)
                && Objects.equals(sdtNguoiLienHe, other.sdtNguoiLienHe));
    }
    @Override public int hashCode() { return Objects.hash(tenNguoiLienHe, sdtNguoiLienHe); }

    @Override public String toString() {
        return "NguoiGiamHo{" + "tenNguoiLienHe='" + tenNguoiLienHe + '\''
                + ", sdtNguoiLienHe='" + sdtNguoiLienHe + '\'' + '}';
    }
}
