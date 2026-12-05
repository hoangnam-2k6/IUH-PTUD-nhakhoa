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
    private trangthaidieutri trangThai;
    private String trangThaiHoSo;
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
    public String toString() {
        return "BenhNhan [" +
                "maBN=" + maBN + ", " +
                "hoTen=" + hoTen + ", " +
                "ngaySinh=" + ngaySinh + ", " +
                "gioiTinh=" + gioiTinh + ", " +
                "sdt=" + sdt + ", " +
                "email=" + email + ", " +
                "diaChi=" + diaChi + ", " +
                "tienSuBenh=" + tienSuBenh + ", " +
                "trangThai=" + trangThai + ", " +
                "trangThaiHoSo=" + trangThaiHoSo + ", " +
                "cccd=" + cccd + ", " +
                "ngheNghiep=" + ngheNghiep + ", " +
                "tenNguoiLienHe=" + tenNguoiLienHe + ", " +
                "sdtNguoiLienHe=" + sdtNguoiLienHe + ", " +
                "diUng=" + diUng + ", " +
                "ghiChu=" + ghiChu + ", " +
                "ngayTao=" + ngayTao + "]";
    }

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
}
