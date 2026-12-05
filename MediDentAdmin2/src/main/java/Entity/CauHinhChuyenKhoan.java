package Entity;

import java.util.Objects;

public class CauHinhChuyenKhoan {

    private Short id;
    private String binNganHang;
    private String soTaiKhoan;
    private String chuTaiKhoan;

    public CauHinhChuyenKhoan() {
    }

    public CauHinhChuyenKhoan(Short id, String binNganHang, String soTaiKhoan, String chuTaiKhoan) {
        this.id = id;
        this.binNganHang = binNganHang;
        this.soTaiKhoan = soTaiKhoan;
        this.chuTaiKhoan = chuTaiKhoan;
    }

    public Short getId() {
        return id;
    }

    public void setId(Short id) {
        this.id = id;
    }

    public String getBinNganHang() {
        return binNganHang;
    }

    public void setBinNganHang(String binNganHang) {
        this.binNganHang = binNganHang;
    }

    public String getSoTaiKhoan() {
        return soTaiKhoan;
    }

    public void setSoTaiKhoan(String soTaiKhoan) {
        this.soTaiKhoan = soTaiKhoan;
    }

    public String getChuTaiKhoan() {
        return chuTaiKhoan;
    }

    public void setChuTaiKhoan(String chuTaiKhoan) {
        this.chuTaiKhoan = chuTaiKhoan;
    }

    @Override
    public String toString() {
        return "CauHinhChuyenKhoan [" +
                "id=" + id + ", " +
                "binNganHang=" + binNganHang + ", " +
                "soTaiKhoan=" + soTaiKhoan + ", " +
                "chuTaiKhoan=" + chuTaiKhoan + "]";
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        CauHinhChuyenKhoan other = (CauHinhChuyenKhoan) obj;
        return id != null && Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        // Hash code ổn định theo loại Entity; equals dựa trên khóa chính.
        return getClass().hashCode();
    }
}
