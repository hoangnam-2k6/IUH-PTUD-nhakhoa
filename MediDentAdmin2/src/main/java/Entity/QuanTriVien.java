package Entity;

import java.time.LocalDate;
import java.util.Objects;

import enums.gioitinh;
import enums.trangthai_NhanVien;

public class QuanTriVien extends NhanVien {

    private String capDoQuyen;

    public QuanTriVien() {
        super();
    }

    public QuanTriVien(
            Integer maNV,
            String hoTen,
            LocalDate ngaySinh,
            gioitinh gioiTinh,
            String sdt,
            String email,
            String diaChi,
            String chucVu,
            trangthai_NhanVien trangThaiNhanVien,
            TaiKhoan taiKhoan,
            String capDoQuyen) {
        super(maNV, hoTen, ngaySinh, gioiTinh, sdt, email, diaChi,
                chucVu, trangThaiNhanVien, taiKhoan);
        this.capDoQuyen = capDoQuyen;
    }

    public String getCapDoQuyen() {
        return capDoQuyen;
    }

    public void setCapDoQuyen(String capDoQuyen) {
        this.capDoQuyen = capDoQuyen;
    }

    @Override
    public String toString() {
        return "QuanTriVien [" + super.toString()
                + ", capDoQuyen=" + capDoQuyen + "]";
    }

    @Override
    public boolean equals(Object obj) {
        return super.equals(obj);
    }

    @Override
    public int hashCode() {
        return Objects.hash(getClass(), getMaNV());
    }
}
