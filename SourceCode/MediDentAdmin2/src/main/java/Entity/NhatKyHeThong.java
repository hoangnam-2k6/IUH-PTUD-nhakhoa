package Entity;

import java.time.LocalDateTime;
import java.util.Objects;

public class NhatKyHeThong {

    private Long maNK;
    private LocalDateTime thoiGian;
    private String hanhDong;
    private String doiTuong;
    private String moTa;

    public NhatKyHeThong() {
    }

    public NhatKyHeThong(Long maNK, LocalDateTime thoiGian, String hanhDong, String doiTuong, String moTa) {
        this.maNK = maNK;
        this.thoiGian = thoiGian;
        this.hanhDong = hanhDong;
        this.doiTuong = doiTuong;
        this.moTa = moTa;
    }

    public Long getMaNK() {
        return maNK;
    }

    public void setMaNK(Long maNK) {
        this.maNK = maNK;
    }

    public LocalDateTime getThoiGian() {
        return thoiGian;
    }

    public void setThoiGian(LocalDateTime thoiGian) {
        this.thoiGian = thoiGian;
    }

    public String getHanhDong() {
        return hanhDong;
    }

    public void setHanhDong(String hanhDong) {
        this.hanhDong = hanhDong;
    }

    public String getDoiTuong() {
        return doiTuong;
    }

    public void setDoiTuong(String doiTuong) {
        this.doiTuong = doiTuong;
    }

    public String getMoTa() {
        return moTa;
    }

    public void setMoTa(String moTa) {
        this.moTa = moTa;
    }

    @Override
    public String toString() {
        return "NhatKyHeThong [" +
                "maNK=" + maNK + ", " +
                "thoiGian=" + thoiGian + ", " +
                "hanhDong=" + hanhDong + ", " +
                "doiTuong=" + doiTuong + ", " +
                "moTa=" + moTa + "]";
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        NhatKyHeThong other = (NhatKyHeThong) obj;
        return maNK != null && Objects.equals(maNK, other.maNK);
    }

    @Override
    public int hashCode() {
        // Hash code ổn định theo loại Entity; equals dựa trên khóa chính.
        return getClass().hashCode();
    }
}
