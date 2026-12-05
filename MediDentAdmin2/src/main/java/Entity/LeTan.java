package Entity;

import java.time.LocalDate;
import java.util.Objects;

import enums.gioitinh;
import enums.trangthai_NhanVien;

public class LeTan extends NhanVien {

    private String caLamViec;

    public LeTan() {
        super();
    }

    public LeTan(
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
            String caLamViec) {
        super(maNV, hoTen, ngaySinh, gioiTinh, sdt, email, diaChi,
                chucVu, trangThaiNhanVien, taiKhoan);
        this.caLamViec = caLamViec;
    }

    public String getCaLamViec() {
        return caLamViec;
    }

    public void setCaLamViec(String caLamViec) {
        this.caLamViec = caLamViec;
    }

    @Override
    public String toString() {
        return "LeTan [" + super.toString()
                + ", caLamViec=" + caLamViec + "]";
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
