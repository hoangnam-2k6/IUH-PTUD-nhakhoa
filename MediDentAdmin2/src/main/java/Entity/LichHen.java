package Entity;

import enums.TrangThaiLichHen;
import java.time.LocalDateTime;
import java.util.Objects;

public class LichHen {

    private Integer maLH;
    private BenhNhan benhNhan;
    private BacSi bacSi;
    private TaiKhoan taiKhoan;
    private LocalDateTime ngayGio;
    private TrangThaiLichHen trangThai;
    private String ghiChu;
    private String yeuCau;
    private LocalDateTime ngayGioMoi;

    public LichHen() {
    }

    public LichHen(Integer maLH, BenhNhan benhNhan, BacSi bacSi, TaiKhoan taiKhoan, LocalDateTime ngayGio, TrangThaiLichHen trangThai, String ghiChu, String yeuCau, LocalDateTime ngayGioMoi) {
        this.maLH = maLH;
        this.benhNhan = benhNhan;
        this.bacSi = bacSi;
        this.taiKhoan = taiKhoan;
        this.ngayGio = ngayGio;
        this.trangThai = trangThai;
        this.ghiChu = ghiChu;
        this.yeuCau = yeuCau;
        this.ngayGioMoi = ngayGioMoi;
    }

    public Integer getMaLH() {
        return maLH;
    }

    public void setMaLH(Integer maLH) {
        this.maLH = maLH;
    }

    public BenhNhan getBenhNhan() {
        return benhNhan;
    }

    public void setBenhNhan(BenhNhan benhNhan) {
        this.benhNhan = benhNhan;
    }

    public BacSi getBacSi() {
        return bacSi;
    }

    public void setBacSi(BacSi bacSi) {
        this.bacSi = bacSi;
    }

    public TaiKhoan getTaiKhoan() {
        return taiKhoan;
    }

    public void setTaiKhoan(TaiKhoan taiKhoan) {
        this.taiKhoan = taiKhoan;
    }

    public LocalDateTime getNgayGio() {
        return ngayGio;
    }

    public void setNgayGio(LocalDateTime ngayGio) {
        this.ngayGio = ngayGio;
    }

    public TrangThaiLichHen getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(TrangThaiLichHen trangThai) {
        this.trangThai = trangThai;
    }

    public String getGhiChu() {
        return ghiChu;
    }

    public void setGhiChu(String ghiChu) {
        this.ghiChu = ghiChu;
    }

    public String getYeuCau() {
        return yeuCau;
    }

    public void setYeuCau(String yeuCau) {
        this.yeuCau = yeuCau;
    }

    public LocalDateTime getNgayGioMoi() {
        return ngayGioMoi;
    }

    public void setNgayGioMoi(LocalDateTime ngayGioMoi) {
        this.ngayGioMoi = ngayGioMoi;
    }

    @Override
    public String toString() {
        return "LichHen [" +
                "maLH=" + maLH + ", " +
                "benhNhan=" + (benhNhan == null ? null : benhNhan.getMaBN()) + ", " +
                "bacSi=" + (bacSi == null ? null : bacSi.getMaNV()) + ", " +
                "taiKhoan=" + (taiKhoan == null ? null : taiKhoan.getMaTK()) + ", " +
                "ngayGio=" + ngayGio + ", " +
                "trangThai=" + trangThai + ", " +
                "ghiChu=" + ghiChu + ", " +
                "yeuCau=" + yeuCau + ", " +
                "ngayGioMoi=" + ngayGioMoi + "]";
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        LichHen other = (LichHen) obj;
        return maLH != null && Objects.equals(maLH, other.maLH);
    }

    @Override
    public int hashCode() {
        // Hash code ổn định theo loại Entity; equals dựa trên khóa chính.
        return getClass().hashCode();
    }
}
