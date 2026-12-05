package Entity;

import java.time.LocalDateTime;
import java.util.Objects;

public class YeuCauHuyPhieuThu {

    private Integer maYC;
    private ThanhToan thanhToan;
    private String lyDo;
    private String trangThai;
    private LocalDateTime ngayYeuCau;

    public YeuCauHuyPhieuThu() {
    }

    public YeuCauHuyPhieuThu(Integer maYC, ThanhToan thanhToan, String lyDo, String trangThai, LocalDateTime ngayYeuCau) {
        this.maYC = maYC;
        this.thanhToan = thanhToan;
        this.lyDo = lyDo;
        this.trangThai = trangThai;
        this.ngayYeuCau = ngayYeuCau;
    }

    public Integer getMaYC() {
        return maYC;
    }

    public void setMaYC(Integer maYC) {
        this.maYC = maYC;
    }

    public ThanhToan getThanhToan() {
        return thanhToan;
    }

    public void setThanhToan(ThanhToan thanhToan) {
        this.thanhToan = thanhToan;
    }

    public String getLyDo() {
        return lyDo;
    }

    public void setLyDo(String lyDo) {
        this.lyDo = lyDo;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }

    public LocalDateTime getNgayYeuCau() {
        return ngayYeuCau;
    }

    public void setNgayYeuCau(LocalDateTime ngayYeuCau) {
        this.ngayYeuCau = ngayYeuCau;
    }

    @Override
    public String toString() {
        return "YeuCauHuyPhieuThu [" +
                "maYC=" + maYC + ", " +
                "thanhToan=" + (thanhToan == null ? null : thanhToan.getMaTT()) + ", " +
                "lyDo=" + lyDo + ", " +
                "trangThai=" + trangThai + ", " +
                "ngayYeuCau=" + ngayYeuCau + "]";
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        YeuCauHuyPhieuThu other = (YeuCauHuyPhieuThu) obj;
        return maYC != null && Objects.equals(maYC, other.maYC);
    }

    @Override
    public int hashCode() {
        // Hash code ổn định theo loại Entity; equals dựa trên khóa chính.
        return getClass().hashCode();
    }
}
