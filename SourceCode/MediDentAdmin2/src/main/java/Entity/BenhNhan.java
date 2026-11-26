package Entity;

import enums.gioitinh;
import enums.trangthaidieutri;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;


public class BenhNhan {

    private Integer maBN;
    private String hoTen;
    private LocalDate ngaySinh;
    private gioitinh gioiTinh;
    private String sdt;
    private String email;
    private String diaChi;
    private String tienSuBenh;
    private trangthaidieutri trangThai = trangthaidieutri.MOI;
    private String trangThaiHoSo = "Hoạt động";
    private String cccd;
    private String ngheNghiep;
    private String tenNguoiLienHe;
    private String sdtNguoiLienHe;
    private String diUng;
    private String ghiChu;
    private LocalDateTime ngayTao;

    public BenhNhan() {
    }

    public BenhNhan(Integer maBN, String hoTen, LocalDate ngaySinh, gioitinh gioiTinh, String sdt, String email, String diaChi, String tienSuBenh, trangthaidieutri trangThai, String trangThaiHoSo, String cccd, String ngheNghiep, String tenNguoiLienHe, String sdtNguoiLienHe, String diUng, String ghiChu, LocalDateTime ngayTao) {
        this.maBN = maBN;
        this.hoTen = hoTen;
        this.ngaySinh = ngaySinh;
        this.gioiTinh = gioiTinh;
        this.sdt = sdt;
        this.email = email;
        this.diaChi = diaChi;
        this.tienSuBenh = tienSuBenh;
        this.trangThai = trangThai;
        this.trangThaiHoSo = trangThaiHoSo;
        this.cccd = cccd;
        this.ngheNghiep = ngheNghiep;
        this.tenNguoiLienHe = tenNguoiLienHe;
        this.sdtNguoiLienHe = sdtNguoiLienHe;
        this.diUng = diUng;
        this.ghiChu = ghiChu;
        this.ngayTao = ngayTao;
    }

    public Integer getMaBN() {
        return maBN;
    }

    public void setMaBN(Integer maBN) {
        this.maBN = maBN;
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

    public String getTienSuBenh() {
        return tienSuBenh;
    }

    public void setTienSuBenh(String tienSuBenh) {
        this.tienSuBenh = tienSuBenh;
    }

    public trangthaidieutri getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(trangthaidieutri trangThai) {
        this.trangThai = trangThai;
    }

    public String getTrangThaiHoSo() {
        return trangThaiHoSo;
    }

    public void setTrangThaiHoSo(String trangThaiHoSo) {
        this.trangThaiHoSo = trangThaiHoSo;
    }

    public String getCccd() {
        return cccd;
    }

    public void setCccd(String cccd) {
        this.cccd = cccd;
    }

    public String getNgheNghiep() {
        return ngheNghiep;
    }

    public void setNgheNghiep(String ngheNghiep) {
        this.ngheNghiep = ngheNghiep;
    }

    public String getTenNguoiLienHe() {
        return tenNguoiLienHe;
    }

    public void setTenNguoiLienHe(String tenNguoiLienHe) {
        this.tenNguoiLienHe = tenNguoiLienHe;
    }

    public String getSdtNguoiLienHe() {
        return sdtNguoiLienHe;
    }

    public void setSdtNguoiLienHe(String sdtNguoiLienHe) {
        this.sdtNguoiLienHe = sdtNguoiLienHe;
    }

    public String getDiUng() {
        return diUng;
    }

    public void setDiUng(String diUng) {
        this.diUng = diUng;
    }

    public String getGhiChu() {
        return ghiChu;
    }

    public void setGhiChu(String ghiChu) {
        this.ghiChu = ghiChu;
    }

    public LocalDateTime getNgayTao() {
        return ngayTao;
    }

    public void setNgayTao(LocalDateTime ngayTao) {
        this.ngayTao = ngayTao;
    }

    @Override
    public String toString() { return hoTen == null ? "" : hoTen; }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        BenhNhan other = (BenhNhan) obj;
        return maBN != null && Objects.equals(maBN, other.maBN);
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
    public String layTienSuBenh() { return tienSuBenh; }
    public void datTienSuBenh(String v) { tienSuBenh = v; }
    public String layCccd() { return cccd; }
    public void datCccd(String v) { cccd = v; }
    public String layNgheNghiep() { return ngheNghiep; }
    public void datNgheNghiep(String v) { ngheNghiep = v; }
    public String layTenNguoiLienHe() { return tenNguoiLienHe; }
    public void datTenNguoiLienHe(String v) { tenNguoiLienHe = v; }
    public String laySdtNguoiLienHe() { return sdtNguoiLienHe; }
    public void datSdtNguoiLienHe(String v) { sdtNguoiLienHe = v; }
    public String layDiUng() { return diUng; }
    public void datDiUng(String v) { diUng = v; }
    public String layGhiChu() { return ghiChu; }
    public void datGhiChu(String v) { ghiChu = v; }
    public LocalDateTime layNgayTao() { return ngayTao; }
    public void datNgayTao(LocalDateTime v) { ngayTao = v; }


    // Các phương thức tương thích với biểu mẫu, sử dụng dữ liệu Entity mới.
    public String layMaBN() { return util.MaSo.chuoi(maBN); }
    public void datMaBN(String v) { maBN = util.MaSo.doc(v); }


    // Các phương thức tương thích với biểu mẫu, sử dụng dữ liệu Entity mới.
    public static final String HOAT_DONG = "Hoạt động", NGUNG_HOAT_DONG = "Ngừng hoạt động";
    public BenhNhan(String ma, String ten, LocalDate ngay, gioitinh gt, String sdt, String email, String dc, String ts, trangthaidieutri tt) {
        this(util.MaSo.doc(ma), ten, ngay, gt, sdt, email, dc, ts, tt, HOAT_DONG, null, null, null, null, null, null, null);
    }
    public Integer layMaBNSo() { return maBN; }
    public void datMaBN(Integer v) { maBN = v; }
    public String layHoTen() { return hoTen; }
    public void datHoTen(String v) { hoTen = v; }
    public LocalDate layNgaySinh() { return ngaySinh; }
    public void datNgaySinh(LocalDate v) { ngaySinh = v; }
    public String layDiaChi() { return diaChi; }
    public void datDiaChi(String v) { diaChi = v; }
    public String layTiensubenh() { return tienSuBenh; }
    public trangthaidieutri layTrangthai() { return trangThai; }
    public String layTrangThai() { return trangThaiHoSo; }
    public void datTrangThai(String v) { trangThaiHoSo = v; }
    public String getSoDienThoai() { return sdt; }
    public void setSoDienThoai(String v) { sdt = v; }
    public String laySoDienThoai() { return sdt; }
    public void datSoDienThoai(String v) { sdt = v; }
    public String layGioiTinh() { return gioiTinh == null ? null : switch (gioiTinh) { case NAM -> "Nam"; case NU -> "Nữ"; case KHAC -> "Khác"; }; }
    public void datGioiTinh(String s) { gioiTinh = s == null || s.isBlank() ? null : switch (s.trim().toUpperCase(java.util.Locale.ROOT)) { case "NAM" -> gioitinh.NAM; case "NU", "NỮ" -> gioitinh.NU; case "KHAC", "KHÁC" -> gioitinh.KHAC; default -> throw new IllegalArgumentException("Giới tính không hợp lệ: " + s); }; }
    public int layTuoi() { return ngaySinh == null ? 0 : java.time.Period.between(ngaySinh, LocalDate.now()).getYears(); }
    public Integer getTuoi() { return ngaySinh == null ? null : layTuoi(); }
    public String getMaBenhNhanHienThi() { return maBN == null ? "" : String.format("BN%03d", maBN); }

    public boolean dangHoatDong() { return trangThaiHoSo == null || HOAT_DONG.equals(trangThaiHoSo); }
    public BenhNhan(Integer ma, String ten, LocalDate ngay, String gt, String sdt, String dc) {
        this.maBN = ma; this.hoTen = ten; this.ngaySinh = ngay; this.sdt = sdt; this.diaChi = dc; datGioiTinh(gt); this.trangThaiHoSo = HOAT_DONG;
    }

}
