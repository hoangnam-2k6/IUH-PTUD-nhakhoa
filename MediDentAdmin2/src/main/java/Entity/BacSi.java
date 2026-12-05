package Entity;

import java.time.LocalDate;
import java.util.Objects;

import enums.gioitinh;
import enums.trangthai_NhanVien;

public class BacSi extends NhanVien {

    private String chuyenKhoa;
    private String trangThaiBacSi;

    public BacSi() {
        super();
    }

    public BacSi(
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
            String chuyenKhoa,
            String trangThaiBacSi) {
        super(maNV, hoTen, ngaySinh, gioiTinh, sdt, email, diaChi,
                chucVu, trangThaiNhanVien, taiKhoan);
        this.chuyenKhoa = chuyenKhoa;
        this.trangThaiBacSi = trangThaiBacSi;
    }

    public String getChuyenKhoa() {
        return chuyenKhoa;
    }

    public void setChuyenKhoa(String chuyenKhoa) {
        this.chuyenKhoa = chuyenKhoa;
    }

    public String getTrangThaiBacSi() {
        return trangThaiBacSi;
    }

    public void setTrangThaiBacSi(String trangThaiBacSi) {
        this.trangThaiBacSi = trangThaiBacSi;
    }

    @Override
    public String toString() {
        return "BacSi [" + super.toString()
                + ", chuyenKhoa=" + chuyenKhoa
                + ", trangThaiBacSi=" + trangThaiBacSi + "]";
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
