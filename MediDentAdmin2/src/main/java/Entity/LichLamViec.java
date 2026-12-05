package Entity;

import enums.TrangThaiLichLamViec;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Objects;

public class LichLamViec {

    private Integer maLLV;
    private NhanVien nhanVien;
    private LocalDate ngayLamViec;
    private LocalTime gioBatDau;
    private LocalTime gioKetThuc;
    private String phongKham;
    private TrangThaiLichLamViec trangThai;

    public LichLamViec() {
    }

    public LichLamViec(Integer maLLV, NhanVien nhanVien, LocalDate ngayLamViec, LocalTime gioBatDau, LocalTime gioKetThuc, String phongKham, TrangThaiLichLamViec trangThai) {
        this.maLLV = maLLV;
        this.nhanVien = nhanVien;
        this.ngayLamViec = ngayLamViec;
        this.gioBatDau = gioBatDau;
        this.gioKetThuc = gioKetThuc;
        this.phongKham = phongKham;
        this.trangThai = trangThai;
    }

    public Integer getMaLLV() {
        return maLLV;
    }

    public void setMaLLV(Integer maLLV) {
        this.maLLV = maLLV;
    }

    public NhanVien getNhanVien() {
        return nhanVien;
    }

    public void setNhanVien(NhanVien nhanVien) {
        this.nhanVien = nhanVien;
    }

    public LocalDate getNgayLamViec() {
        return ngayLamViec;
    }

    public void setNgayLamViec(LocalDate ngayLamViec) {
        this.ngayLamViec = ngayLamViec;
    }

    public LocalTime getGioBatDau() {
        return gioBatDau;
    }

    public void setGioBatDau(LocalTime gioBatDau) {
        this.gioBatDau = gioBatDau;
    }

    public LocalTime getGioKetThuc() {
        return gioKetThuc;
    }

    public void setGioKetThuc(LocalTime gioKetThuc) {
        this.gioKetThuc = gioKetThuc;
    }

    public String getPhongKham() {
        return phongKham;
    }

    public void setPhongKham(String phongKham) {
        this.phongKham = phongKham;
    }

    public TrangThaiLichLamViec getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(TrangThaiLichLamViec trangThai) {
        this.trangThai = trangThai;
    }

    @Override
    public String toString() {
        return "LichLamViec [" +
                "maLLV=" + maLLV + ", " +
                "nhanVien=" + (nhanVien == null ? null : nhanVien.getMaNV()) + ", " +
                "ngayLamViec=" + ngayLamViec + ", " +
                "gioBatDau=" + gioBatDau + ", " +
                "gioKetThuc=" + gioKetThuc + ", " +
                "phongKham=" + phongKham + ", " +
                "trangThai=" + trangThai + "]";
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        LichLamViec other = (LichLamViec) obj;
        return maLLV != null && Objects.equals(maLLV, other.maLLV);
    }

    @Override
    public int hashCode() {
        // Hash code ổn định theo loại Entity; equals dựa trên khóa chính.
        return getClass().hashCode();
    }
}
