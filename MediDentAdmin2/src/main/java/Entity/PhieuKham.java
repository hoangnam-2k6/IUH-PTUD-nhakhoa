package Entity;

import java.time.LocalDate;
import java.util.Objects;

public class PhieuKham {

    private Integer maPK;
    private BenhNhan benhNhan;
    private PhongKham phongKham;
    private LichHen lichHen;
    private LocalDate ngayKham;
    private Integer soThuTu;
    private String trangThai;
    private String ghiChu;

    public PhieuKham() {
    }

    public PhieuKham(Integer maPK, BenhNhan benhNhan, PhongKham phongKham, LichHen lichHen, LocalDate ngayKham, Integer soThuTu, String trangThai, String ghiChu) {
        this.maPK = maPK;
        this.benhNhan = benhNhan;
        this.phongKham = phongKham;
        this.lichHen = lichHen;
        this.ngayKham = ngayKham;
        this.soThuTu = soThuTu;
        this.trangThai = trangThai;
        this.ghiChu = ghiChu;
    }

    public Integer getMaPK() {
        return maPK;
    }

    public void setMaPK(Integer maPK) {
        this.maPK = maPK;
    }

    public BenhNhan getBenhNhan() {
        return benhNhan;
    }

    public void setBenhNhan(BenhNhan benhNhan) {
        this.benhNhan = benhNhan;
    }

    public PhongKham getPhongKham() {
        return phongKham;
    }

    public void setPhongKham(PhongKham phongKham) {
        this.phongKham = phongKham;
    }

    public LichHen getLichHen() {
        return lichHen;
    }

    public void setLichHen(LichHen lichHen) {
        this.lichHen = lichHen;
    }

    public LocalDate getNgayKham() {
        return ngayKham;
    }

    public void setNgayKham(LocalDate ngayKham) {
        this.ngayKham = ngayKham;
    }

    public Integer getSoThuTu() {
        return soThuTu;
    }

    public void setSoThuTu(Integer soThuTu) {
        this.soThuTu = soThuTu;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }

    public String getGhiChu() {
        return ghiChu;
    }

    public void setGhiChu(String ghiChu) {
        this.ghiChu = ghiChu;
    }

    @Override
    public String toString() {
        return "PhieuKham [" +
                "maPK=" + maPK + ", " +
                "benhNhan=" + (benhNhan == null ? null : benhNhan.getMaBN()) + ", " +
                "phongKham=" + (phongKham == null ? null : phongKham.getMaPhong()) + ", " +
                "lichHen=" + (lichHen == null ? null : lichHen.getMaLH()) + ", " +
                "ngayKham=" + ngayKham + ", " +
                "soThuTu=" + soThuTu + ", " +
                "trangThai=" + trangThai + ", " +
                "ghiChu=" + ghiChu + "]";
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        PhieuKham other = (PhieuKham) obj;
        return maPK != null && Objects.equals(maPK, other.maPK);
    }

    @Override
    public int hashCode() {
        // Hash code ổn định theo loại Entity; equals dựa trên khóa chính.
        return getClass().hashCode();
    }
}
