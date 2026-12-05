package Entity;

import java.time.LocalDate;
import java.util.Objects;

import enums.gioitinh;
import enums.trangthai_NhanVien;

public class QuanLy extends NhanVien {

    private String phongBan;

    public QuanLy() {
        super();
    }

    public QuanLy(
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
            String phongBan) {
        super(maNV, hoTen, ngaySinh, gioiTinh, sdt, email, diaChi,
                chucVu, trangThaiNhanVien, taiKhoan);
        this.phongBan = phongBan;
    }

    public String getPhongBan() {
        return phongBan;
    }

    public void setPhongBan(String phongBan) {
        this.phongBan = phongBan;
    }

    @Override
    public String toString() {
        return "QuanLy [" + super.toString()
                + ", phongBan=" + phongBan + "]";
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
