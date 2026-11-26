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
                "bacSi=" + (bacSi == null ? null : bacSi.getMaBS()) + ", " +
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

    // Các phương thức tương thích với biểu mẫu, sử dụng dữ liệu Entity mới.
    public Integer getMaPK() { return phieuKham == null ? null : phieuKham.getMaPK(); }
    public void setMaPK(Integer v) {
        if (v == null) { phieuKham = null; return; }
        if (phieuKham == null) phieuKham = new PhieuKham();
        phieuKham.setMaPK(v);
    }
    public Integer layMaPK() { return getMaPK(); }
    public void datMaPK(Integer v) { setMaPK(v); }


    // Các phương thức tương thích với biểu mẫu, sử dụng dữ liệu Entity mới.
    public Integer getMaBS() { return bacSi == null ? null : bacSi.getMaBS(); }
    public void setMaBS(Integer v) {
        if (v == null) { bacSi = null; return; }
        if (bacSi == null) bacSi = new BacSi();
        bacSi.setMaBS(v);
    }
    public Integer layMaBS() { return getMaBS(); }
    public void datMaBS(Integer v) { setMaBS(v); }
    public String getTenBacSi() { return bacSi == null ? null : bacSi.getHoTen(); }
    public void setTenBacSi(String v) { if (bacSi == null) { if (v == null) return; bacSi = new BacSi(); } bacSi.setHoTen(v); }
    public String layTenBacSi() { return getTenBacSi(); }
    public void datTenBacSi(String v) { setTenBacSi(v); }


    // Các phương thức tương thích với biểu mẫu, sử dụng dữ liệu Entity mới.
    public String layTrieuChung() { return trieuChung; }
    public void datTrieuChung(String v) { trieuChung = v; }
    public String layKetQuaLamSang() { return ketQuaLamSang; }
    public void datKetQuaLamSang(String v) { ketQuaLamSang = v; }
    public String layChanDoan() { return chanDoan; }
    public void datChanDoan(String v) { chanDoan = v; }
    public String layHuongDieuTri() { return huongDieuTri; }
    public void datHuongDieuTri(String v) { huongDieuTri = v; }
    public String layDonThuoc() { return donThuoc; }
    public void datDonThuoc(String v) { donThuoc = v; }
    public String layGhiChu() { return ghiChu; }
    public void datGhiChu(String v) { ghiChu = v; }
    public LocalDate layNgayTaiKham() { return ngayTaiKham; }
    public void datNgayTaiKham(LocalDate v) { ngayTaiKham = v; }
    public LocalDateTime layNgayCapNhat() { return ngayCapNhat; }
    public void datNgayCapNhat(LocalDateTime v) { ngayCapNhat = v; }

}
