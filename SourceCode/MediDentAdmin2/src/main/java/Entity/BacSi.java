package Entity;

import enums.trangthai_bacsi;
import java.util.Objects;

public class BacSi {

    private Integer maBS;
    private String hoTen;
    private String chuyenKhoa;
    private trangthai_bacsi trangThai;

    public BacSi() {
    }

    public BacSi(Integer maBS, String hoTen, String chuyenKhoa, trangthai_bacsi trangThai) {
        this.maBS = maBS;
        this.hoTen = hoTen;
        this.chuyenKhoa = chuyenKhoa;
        this.trangThai = trangThai;
    }

    public Integer getMaBS() {
        return maBS;
    }

    public void setMaBS(Integer maBS) {
        this.maBS = maBS;
    }

    public String getHoTen() {
        return hoTen;
    }

    public void setHoTen(String hoTen) {
        this.hoTen = hoTen;
    }

    public String getChuyenKhoa() {
        return chuyenKhoa;
    }

    public void setChuyenKhoa(String chuyenKhoa) {
        this.chuyenKhoa = chuyenKhoa;
    }

    public trangthai_bacsi getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(trangthai_bacsi trangThai) {
        this.trangThai = trangThai;
    }

    @Override
    public String toString() { return hoTen == null ? "" : hoTen; }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        BacSi other = (BacSi) obj;
        return maBS != null && Objects.equals(maBS, other.maBS);
    }

    @Override
    public int hashCode() {
        // Hash code ổn định theo loại Entity; equals dựa trên khóa chính.
        return getClass().hashCode();
    }

    // Các phương thức tương thích với biểu mẫu, sử dụng dữ liệu Entity mới.
    public Integer layMaBS() { return maBS; }
    public void datMaBS(Integer v) { maBS = v; }
    public String layHoTen() { return hoTen; }
    public void datHoTen(String v) { hoTen = v; }
    public String layChuyenKhoa() { return chuyenKhoa; }
    public void datChuyenKhoa(String v) { chuyenKhoa = v; }


    // Các phương thức tương thích với biểu mẫu, sử dụng dữ liệu Entity mới.
    public static final String HOAT_DONG = "Hoạt động", NGUNG_HOAT_DONG = "Ngừng hoạt động";
    public String layTrangThai() { return trangThai == null ? null : trangThai.toString(); }
    public void datTrangThai(String v) { trangThai = enums.trangthai_bacsi.tuDb(v); }

    public boolean dangHoatDong() { return trangThai == enums.trangthai_bacsi.HOAT_DONG; }

}
