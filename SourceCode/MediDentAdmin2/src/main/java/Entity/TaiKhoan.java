package Entity;

import java.time.LocalDateTime;
import java.util.Objects;

public class TaiKhoan {

    private Integer maTK;
    private String tenDangNhap;
    private String matKhau;
    private String trangThai;
    private LocalDateTime ngayTao;
    private LocalDateTime ngayDangNhapCuoi;
    private Boolean phaiDoiMatKhau;
    private VaiTro vaiTro;

    public TaiKhoan() {
    }

    public TaiKhoan(Integer maTK, String tenDangNhap, String matKhau, String trangThai, LocalDateTime ngayTao, LocalDateTime ngayDangNhapCuoi, Boolean phaiDoiMatKhau, VaiTro vaiTro) {
        this.maTK = maTK;
        this.tenDangNhap = tenDangNhap;
        this.matKhau = matKhau;
        this.trangThai = trangThai;
        this.ngayTao = ngayTao;
        this.ngayDangNhapCuoi = ngayDangNhapCuoi;
        this.phaiDoiMatKhau = phaiDoiMatKhau;
        this.vaiTro = vaiTro;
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

    public String getMatKhau() {
        return matKhau;
    }

    public void setMatKhau(String matKhau) {
        this.matKhau = matKhau;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }

    public LocalDateTime getNgayTao() {
        return ngayTao;
    }

    public void setNgayTao(LocalDateTime ngayTao) {
        this.ngayTao = ngayTao;
    }

    public LocalDateTime getNgayDangNhapCuoi() {
        return ngayDangNhapCuoi;
    }

    public void setNgayDangNhapCuoi(LocalDateTime ngayDangNhapCuoi) {
        this.ngayDangNhapCuoi = ngayDangNhapCuoi;
    }

    public Boolean getPhaiDoiMatKhau() {
        return phaiDoiMatKhau;
    }

    public void setPhaiDoiMatKhau(Boolean phaiDoiMatKhau) {
        this.phaiDoiMatKhau = phaiDoiMatKhau;
    }

    public VaiTro getVaiTro() {
        return vaiTro;
    }

    public void setVaiTro(VaiTro vaiTro) {
        this.vaiTro = vaiTro;
    }

    @Override
    public String toString() {
        return "TaiKhoan [" +
                "maTK=" + maTK + ", " +
                "tenDangNhap=" + tenDangNhap + ", " +
                "matKhau=" + "[HIDDEN]" + ", " +
                "trangThai=" + trangThai + ", " +
                "ngayTao=" + ngayTao + ", " +
                "ngayDangNhapCuoi=" + ngayDangNhapCuoi + ", " +
                "phaiDoiMatKhau=" + phaiDoiMatKhau + ", " +
                "vaiTro=" + (vaiTro == null ? null : vaiTro.getMaVaiTro()) + "]";
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        TaiKhoan other = (TaiKhoan) obj;
        return maTK != null && Objects.equals(maTK, other.maTK);
    }

    @Override
    public int hashCode() {
        // Hash code ổn định theo loại Entity; equals dựa trên khóa chính.
        return getClass().hashCode();
    }

    // Các phương thức tương thích với biểu mẫu, sử dụng dữ liệu Entity mới.
    private transient NhanVien nhanVien;
    public NhanVien getNhanVien() { return nhanVien; }
    public void setNhanVien(NhanVien v) { nhanVien = v; }
    public String getHoTen() { return nhanVien == null ? tenDangNhap : nhanVien.getHoTen(); }
    public String getEmail() { return nhanVien == null ? "" : nhanVien.getEmail(); }
    public String getTenVaiTro() { return vaiTro == null ? "" : vaiTro.getTenVaiTro(); }
    public int getVaiTroId() { return vaiTro == null || vaiTro.getMaVaiTro() == null ? 0 : vaiTro.getMaVaiTro(); }
    public String getNgayTaoHienThi() { return ngayTao == null ? "" : ngayTao.format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")); }
    public TaiKhoan(int ma, String user, String ten, String email, int role, String tenRole, String tt, boolean doi) {
        this(ma, user, null, tt, null, null, doi, new VaiTro(role, tenRole, null, (Integer)null));
        nhanVien = new NhanVien(); nhanVien.setHoTen(ten); nhanVien.setEmail(email);
    }
    public TaiKhoan(int ma, String user, String ten, String email, int role, String tenRole, String tt) { this(ma,user,ten,email,role,tenRole,tt,false); }

    public Integer layMaTK() { return maTK; }
    public String layHoTen() { return getHoTen(); }

}
