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

    // Các phương thức tương thích với biểu mẫu, sử dụng dữ liệu Entity mới.
    public String layHoten() { return hoTen; }
    public void datHoten(String v) { hoTen = v; }
    public LocalDate layNgaysinh() { return ngaySinh; }
    public void datNgaysinh(LocalDate v) { ngaySinh = v; }
    public gioitinh layGioitinh() { return gioiTinh; }
    public void datGioitinh(gioitinh v) { gioiTinh = v; }
    public String laySdt() { return sdt; }
    public void datSdt(String v) { sdt = v; }
    public String layEmail() { return email; }
    public void datEmail(String v) { email = v; }
    public String layDiachi() { return diaChi; }
    public void datDiachi(String v) { diaChi = v; }
    public String layChucvu() { return chucVu; }
    public void datChucvu(String v) { chucVu = v; }


    // Các phương thức tương thích với biểu mẫu, sử dụng dữ liệu Entity mới.
    public String layMaNV() { return util.MaSo.chuoi(maNV); }
    public void datMaNV(String v) { maNV = util.MaSo.doc(v); }


    // Các phương thức tương thích với biểu mẫu, sử dụng dữ liệu Entity mới.
    public NhanVien(String ma, String ten, LocalDate ngay, gioitinh gt, String sdt, String email, String dc, String cv, trangthai_NhanVien tt, String maTK) {
        this(util.MaSo.doc(ma), ten, ngay, gt, sdt, email, dc, cv, tt, null);
        if (maTK != null && !maTK.isBlank()) { taiKhoan = new TaiKhoan(); taiKhoan.setMaTK(util.MaSo.doc(maTK)); }
    }
    public String layMaTK() { return taiKhoan == null ? null : util.MaSo.chuoi(taiKhoan.getMaTK()); }
    public trangthai_NhanVien layTrangthai() { return trangThai; }

}
