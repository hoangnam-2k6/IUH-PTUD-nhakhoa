package Entity;

import enums.gioitinh;
import enums.trangthai_NhanVien;
import java.time.LocalDate;
import java.util.Objects;

public class NhanVien {

    private Integer maNV;
    private String hoTen;
    private LocalDate ngaySinh;
    private gioitinh gioiTinh;
    private String sdt;
    private String email;
    private String diaChi;
    private String chucVu;
    private trangthai_NhanVien trangThai;
    private TaiKhoan taiKhoan;

    public NhanVien() {
    }

    public NhanVien(Integer maNV, String hoTen, LocalDate ngaySinh, gioitinh gioiTinh, String sdt, String email, String diaChi, String chucVu, trangthai_NhanVien trangThai, TaiKhoan taiKhoan) {
        this.maNV = maNV;
        this.hoTen = hoTen;
        this.ngaySinh = ngaySinh;
        this.gioiTinh = gioiTinh;
        this.sdt = sdt;
        this.email = email;
        this.diaChi = diaChi;
        this.chucVu = chucVu;
        this.trangThai = trangThai;
        this.taiKhoan = taiKhoan;
    }

    public Integer getMaNV() {
        return maNV;
    }

    public void setMaNV(Integer maNV) {
        this.maNV = maNV;
    }

    public String getHoTen() {
        return hoTen;
    }

    public void setHoTen(String hoTen) {
        this.hoTen = hoTen;
    }

    public LocalDate getNgaySinh() {
        return ngaySinh;
    }

    public void setNgaySinh(LocalDate ngaySinh) {
        this.ngaySinh = ngaySinh;
    }

    public gioitinh getGioiTinh() {
        return gioiTinh;
    }

    public void setGioiTinh(gioitinh gioiTinh) {
        this.gioiTinh = gioiTinh;
    }

    public String getSdt() {
        return sdt;
    }

    public void setSdt(String sdt) {
        this.sdt = sdt;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getDiaChi() {
        return diaChi;
    }

    public void setDiaChi(String diaChi) {
        this.diaChi = diaChi;
    }

    public String getChucVu() {
        return chucVu;
    }

    public void setChucVu(String chucVu) {
        this.chucVu = chucVu;
    }

    public trangthai_NhanVien getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(trangthai_NhanVien trangThai) {
        this.trangThai = trangThai;
    }

    public TaiKhoan getTaiKhoan() {
        return taiKhoan;
    }

    public void setTaiKhoan(TaiKhoan taiKhoan) {
        this.taiKhoan = taiKhoan;
    }

    @Override
    public String toString() {
        return "NhanVien [" +
                "maNV=" + maNV + ", " +
                "hoTen=" + hoTen + ", " +
                "ngaySinh=" + ngaySinh + ", " +
                "gioiTinh=" + gioiTinh + ", " +
                "sdt=" + sdt + ", " +
                "email=" + email + ", " +
                "diaChi=" + diaChi + ", " +
                "chucVu=" + chucVu + ", " +
                "trangThai=" + trangThai + ", " +
                "taiKhoan=" + (taiKhoan == null ? null : taiKhoan.getMaTK()) + "]";
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        NhanVien other = (NhanVien) obj;
        return maNV != null && Objects.equals(maNV, other.maNV);
    }

    @Override
    public int hashCode() {
        // Hash code ổn định theo loại Entity; equals dựa trên khóa chính.
        return getClass().hashCode();
    }
}
