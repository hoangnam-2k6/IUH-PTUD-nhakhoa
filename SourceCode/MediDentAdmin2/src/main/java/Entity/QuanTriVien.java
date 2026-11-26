package Entity;

import java.util.Objects;


public class QuanTriVien {

    private NhanVien nhanVien;
    private String capDoQuyen;

    public QuanTriVien() {
    }

    public QuanTriVien(NhanVien nhanVien, String capDoQuyen) {
        this.nhanVien = nhanVien;
        this.capDoQuyen = capDoQuyen;
    }

    public NhanVien getNhanVien() {
        return nhanVien;
    }

    public void setNhanVien(NhanVien nhanVien) {
        this.nhanVien = nhanVien;
    }

    public String getCapDoQuyen() {
        return capDoQuyen;
    }

    public void setCapDoQuyen(String capDoQuyen) {
        this.capDoQuyen = capDoQuyen;
    }

    @Override
    public String toString() {
        return "QuanTriVien [" +
                "nhanVien=" + (nhanVien == null ? null : nhanVien.getMaNV()) + ", " +
                "capDoQuyen=" + capDoQuyen + "]";
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        QuanTriVien other = (QuanTriVien) obj;
        return nhanVien != null && Objects.equals(nhanVien, other.nhanVien);
    }

    @Override
    public int hashCode() {
        // Hash code ổn định theo loại Entity; equals dựa trên khóa chính.
        return getClass().hashCode();
    }
}
