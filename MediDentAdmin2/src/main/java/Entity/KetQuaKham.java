package Entity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

public class KetQuaKham {

    private PhieuKham phieuKham;
    private BacSi bacSi;
    private String trieuChung;
    private String ketQuaLamSang;
    private String chanDoan;
    private String huongDieuTri;
    private String donThuoc;
    private String ghiChu;
    private LocalDate ngayTaiKham;
    private LocalDateTime ngayCapNhat;

    public KetQuaKham() {
    }

    public KetQuaKham(PhieuKham phieuKham, BacSi bacSi, String trieuChung, String ketQuaLamSang, String chanDoan, String huongDieuTri, String donThuoc, String ghiChu, LocalDate ngayTaiKham, LocalDateTime ngayCapNhat) {
        this.phieuKham = phieuKham;
        this.bacSi = bacSi;
        this.trieuChung = trieuChung;
        this.ketQuaLamSang = ketQuaLamSang;
        this.chanDoan = chanDoan;
        this.huongDieuTri = huongDieuTri;
        this.donThuoc = donThuoc;
        this.ghiChu = ghiChu;
        this.ngayTaiKham = ngayTaiKham;
        this.ngayCapNhat = ngayCapNhat;
    }

    public PhieuKham getPhieuKham() {
        return phieuKham;
    }

    public void setPhieuKham(PhieuKham phieuKham) {
        this.phieuKham = phieuKham;
    }

    public BacSi getBacSi() {
        return bacSi;
    }

    public void setBacSi(BacSi bacSi) {
        this.bacSi = bacSi;
    }

    public String getTrieuChung() {
        return trieuChung;
    }

    public void setTrieuChung(String trieuChung) {
        this.trieuChung = trieuChung;
    }

    public String getKetQuaLamSang() {
        return ketQuaLamSang;
    }

    public void setKetQuaLamSang(String ketQuaLamSang) {
        this.ketQuaLamSang = ketQuaLamSang;
    }

    public String getChanDoan() {
        return chanDoan;
    }

    public void setChanDoan(String chanDoan) {
        this.chanDoan = chanDoan;
    }

    public String getHuongDieuTri() {
        return huongDieuTri;
    }

    public void setHuongDieuTri(String huongDieuTri) {
        this.huongDieuTri = huongDieuTri;
    }

    public String getDonThuoc() {
        return donThuoc;
    }

    public void setDonThuoc(String donThuoc) {
        this.donThuoc = donThuoc;
    }

    public String getGhiChu() {
        return ghiChu;
    }

    public void setGhiChu(String ghiChu) {
        this.ghiChu = ghiChu;
    }

    public LocalDate getNgayTaiKham() {
        return ngayTaiKham;
    }

    public void setNgayTaiKham(LocalDate ngayTaiKham) {
        this.ngayTaiKham = ngayTaiKham;
    }

    public LocalDateTime getNgayCapNhat() {
        return ngayCapNhat;
    }

    public void setNgayCapNhat(LocalDateTime ngayCapNhat) {
        this.ngayCapNhat = ngayCapNhat;
    }

    @Override
    public String toString() {
        return "KetQuaKham [" +
                "phieuKham=" + (phieuKham == null ? null : phieuKham.getMaPK()) + ", " +
                "bacSi=" + (bacSi == null ? null : bacSi.getMaNV()) + ", " +
                "trieuChung=" + trieuChung + ", " +
                "ketQuaLamSang=" + ketQuaLamSang + ", " +
                "chanDoan=" + chanDoan + ", " +
                "huongDieuTri=" + huongDieuTri + ", " +
                "donThuoc=" + donThuoc + ", " +
                "ghiChu=" + ghiChu + ", " +
                "ngayTaiKham=" + ngayTaiKham + ", " +
                "ngayCapNhat=" + ngayCapNhat + "]";
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        KetQuaKham other = (KetQuaKham) obj;
        return phieuKham != null && Objects.equals(phieuKham, other.phieuKham);
    }

    @Override
    public int hashCode() {
        // Hash code ổn định theo loại Entity; equals dựa trên khóa chính.
        return getClass().hashCode();
    }
}
