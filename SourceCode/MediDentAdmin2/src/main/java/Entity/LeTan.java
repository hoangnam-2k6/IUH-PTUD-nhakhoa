package Entity;

import java.util.Objects;

public class LeTan {

    private NhanVien nhanVien;
    private String caLamViec;

    public LeTan() {
    }

    public LeTan(NhanVien nhanVien, String caLamViec) {
        this.nhanVien = nhanVien;
        this.caLamViec = caLamViec;
    }

    public NhanVien getNhanVien() {
        return nhanVien;
    }

    public void setNhanVien(NhanVien nhanVien) {
        this.nhanVien = nhanVien;
    }

    public String getCaLamViec() {
        return caLamViec;
    }

    public void setCaLamViec(String caLamViec) {
        this.caLamViec = caLamViec;
    }

    @Override
    public String toString() {
        return "LeTan [" +
                "nhanVien=" + (nhanVien == null ? null : nhanVien.getMaNV()) + ", " +
                "caLamViec=" + caLamViec + "]";
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        LeTan other = (LeTan) obj;
        return nhanVien != null && Objects.equals(nhanVien, other.nhanVien);
    }

    @Override
    public int hashCode() {
        // Hash code ổn định theo loại Entity; equals dựa trên khóa chính.
        return getClass().hashCode();
    }
}
