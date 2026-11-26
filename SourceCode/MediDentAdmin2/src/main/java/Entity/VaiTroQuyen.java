package Entity;

import java.util.Objects;

public class VaiTroQuyen {

    private VaiTro vaiTro;
    private Quyen quyen;

    public VaiTroQuyen() {
    }

    public VaiTroQuyen(VaiTro vaiTro, Quyen quyen) {
        this.vaiTro = vaiTro;
        this.quyen = quyen;
    }

    public VaiTro getVaiTro() {
        return vaiTro;
    }

    public void setVaiTro(VaiTro vaiTro) {
        this.vaiTro = vaiTro;
    }

    public Quyen getQuyen() {
        return quyen;
    }

    public void setQuyen(Quyen quyen) {
        this.quyen = quyen;
    }

    @Override
    public String toString() {
        return "VaiTroQuyen [" +
                "vaiTro=" + (vaiTro == null ? null : vaiTro.getMaVaiTro()) + ", " +
                "quyen=" + (quyen == null ? null : quyen.getMaQuyen()) + "]";
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        VaiTroQuyen other = (VaiTroQuyen) obj;
        return vaiTro != null && Objects.equals(vaiTro, other.vaiTro) && quyen != null && Objects.equals(quyen, other.quyen);
    }

    @Override
    public int hashCode() {
        // Hash code ổn định theo loại Entity; equals dựa trên khóa chính.
        return getClass().hashCode();
    }
}
