package Entity;

import java.util.Objects;

public class PhongKham {

    private Integer maPhong;
    private String tenPhong;
    private Integer sucChua;
    private String trangThai;

    public PhongKham() {
    }

    public PhongKham(Integer maPhong, String tenPhong, Integer sucChua, String trangThai) {
        this.maPhong = maPhong;
        this.tenPhong = tenPhong;
        this.sucChua = sucChua;
        this.trangThai = trangThai;
    }

    public Integer getMaPhong() {
        return maPhong;
    }

    public void setMaPhong(Integer maPhong) {
        this.maPhong = maPhong;
    }

    public String getTenPhong() {
        return tenPhong;
    }

    public void setTenPhong(String tenPhong) {
        this.tenPhong = tenPhong;
    }

    public Integer getSucChua() {
        return sucChua;
    }

    public void setSucChua(Integer sucChua) {
        this.sucChua = sucChua;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }

    @Override
    public String toString() { return tenPhong == null ? "" : tenPhong; }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        PhongKham other = (PhongKham) obj;
        return maPhong != null && Objects.equals(maPhong, other.maPhong);
    }

    @Override
    public int hashCode() {
        // Hash code ổn định theo loại Entity; equals dựa trên khóa chính.
        return getClass().hashCode();
    }

    // Các phương thức tương thích với biểu mẫu, sử dụng dữ liệu Entity mới.
    public Integer layMaPhong() { return maPhong; }
    public void datMaPhong(Integer v) { maPhong = v; }
    public String layTenPhong() { return tenPhong; }
    public void datTenPhong(String v) { tenPhong = v; }
    public Integer laySucChua() { return sucChua; }
    public void datSucChua(Integer v) { sucChua = v; }
    public String layTrangThai() { return trangThai; }
    public void datTrangThai(String v) { trangThai = v; }


    // Các phương thức tương thích với biểu mẫu, sử dụng dữ liệu Entity mới.
    public static final String HOAT_DONG = "Hoạt động", NGUNG_HOAT_DONG = "Ngừng hoạt động";

}
