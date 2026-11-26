package Entity;

import java.time.LocalDateTime;
import java.util.Objects;

public class LichSuDangNhap {

    private Long maLichSu;
    private Integer maTK;
    private String tenDangNhap;
    private String tenVaiTro;
    private LocalDateTime thoiGian;
    private String ketQua;

    public LichSuDangNhap() {
    }

    public LichSuDangNhap(Long maLichSu, Integer maTK, String tenDangNhap, String tenVaiTro, LocalDateTime thoiGian, String ketQua) {
        this.maLichSu = maLichSu;
        this.maTK = maTK;
        this.tenDangNhap = tenDangNhap;
        this.tenVaiTro = tenVaiTro;
        this.thoiGian = thoiGian;
        this.ketQua = ketQua;
    }

    public Long getMaLichSu() {
        return maLichSu;
    }

    public void setMaLichSu(Long maLichSu) {
        this.maLichSu = maLichSu;
    }

    public Integer getMaTK() {
        return maTK;
    }

    public void setMaTK(Integer maTK) {
        this.maTK = maTK;
    }

    public String getTenDangNhap() {
        return tenDangNhap;
    }

    public void setTenDangNhap(String tenDangNhap) {
        this.tenDangNhap = tenDangNhap;
    }

    public String getTenVaiTro() {
        return tenVaiTro;
    }

    public void setTenVaiTro(String tenVaiTro) {
        this.tenVaiTro = tenVaiTro;
    }

    public LocalDateTime getThoiGian() {
        return thoiGian;
    }

    public void setThoiGian(LocalDateTime thoiGian) {
        this.thoiGian = thoiGian;
    }

    public String getKetQua() {
        return ketQua;
    }

    public void setKetQua(String ketQua) {
        this.ketQua = ketQua;
    }

    @Override
    public String toString() {
        return "LichSuDangNhap [" +
                "maLichSu=" + maLichSu + ", " +
                "maTK=" + maTK + ", " +
                "tenDangNhap=" + tenDangNhap + ", " +
                "tenVaiTro=" + tenVaiTro + ", " +
                "thoiGian=" + thoiGian + ", " +
                "ketQua=" + ketQua + "]";
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        LichSuDangNhap other = (LichSuDangNhap) obj;
        return maLichSu != null && Objects.equals(maLichSu, other.maLichSu);
    }

    @Override
    public int hashCode() {
        // Hash code ổn định theo loại Entity; equals dựa trên khóa chính.
        return getClass().hashCode();
    }
}
