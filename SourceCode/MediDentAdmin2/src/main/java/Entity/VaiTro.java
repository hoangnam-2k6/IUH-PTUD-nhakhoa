package Entity;

import java.util.Objects;

public class VaiTro {

    private Integer maVaiTro;
    private String tenVaiTro;
    private String moTa;
    private Integer capBacHoTro;

    public VaiTro() {
    }

    public VaiTro(Integer maVaiTro, String tenVaiTro, String moTa, Integer capBacHoTro) {
        this.maVaiTro = maVaiTro;
        this.tenVaiTro = tenVaiTro;
        this.moTa = moTa;
        this.capBacHoTro = capBacHoTro;
    }

    public Integer getMaVaiTro() {
        return maVaiTro;
    }

    public void setMaVaiTro(Integer maVaiTro) {
        this.maVaiTro = maVaiTro;
    }

    public String getTenVaiTro() {
        return tenVaiTro;
    }

    public void setTenVaiTro(String tenVaiTro) {
        this.tenVaiTro = tenVaiTro;
    }

    public String getMoTa() {
        return moTa;
    }

    public void setMoTa(String moTa) {
        this.moTa = moTa;
    }

    public Integer getCapBacHoTro() {
        return capBacHoTro;
    }

    public void setCapBacHoTro(Integer capBacHoTro) {
        this.capBacHoTro = capBacHoTro;
    }

    @Override
    public String toString() { return tenVaiTro == null ? "" : tenVaiTro; }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        VaiTro other = (VaiTro) obj;
        return maVaiTro != null && Objects.equals(maVaiTro, other.maVaiTro);
    }

    @Override
    public int hashCode() {
        // Hash code ổn định theo loại Entity; equals dựa trên khóa chính.
        return getClass().hashCode();
    }

    // Các phương thức tương thích với biểu mẫu, sử dụng dữ liệu Entity mới.
    private transient boolean[] quyen = new boolean[0];
    public VaiTro(int ma, String ten, String moTa, boolean[] quyen) { this(ma, ten, moTa, (Integer)null); this.quyen = quyen; }
    public boolean[] getQuyen() { return quyen; }

}
