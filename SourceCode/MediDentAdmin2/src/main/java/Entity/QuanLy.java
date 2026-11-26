package Entity;

import java.util.Objects;

public class QuanLy {

    private NhanVien nhanVien;
    private String phongBan;

    public QuanLy() {
    }

    public QuanLy(NhanVien nhanVien, String phongBan) {
        this.nhanVien = nhanVien;
        this.phongBan = phongBan;
    }

    public NhanVien getNhanVien() {
        return nhanVien;
    }

    public void setNhanVien(NhanVien nhanVien) {
        this.nhanVien = nhanVien;
    }

    public String getPhongBan() {
        return phongBan;
    }

    public void setPhongBan(String phongBan) {
        this.phongBan = phongBan;
    }

    @Override
    public String toString() {
        return "QuanLy [" +
                "nhanVien=" + (nhanVien == null ? null : nhanVien.getMaNV()) + ", " +
                "phongBan=" + phongBan + "]";
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        QuanLy other = (QuanLy) obj;
        return nhanVien != null && Objects.equals(nhanVien, other.nhanVien);
    }

    @Override
    public int hashCode() {
        // Hash code ổn định theo loại Entity; equals dựa trên khóa chính.
        return getClass().hashCode();
    }
}
