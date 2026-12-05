package Entity;

import enums.TrangThaiHoaDon;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

public class HoaDon {

    private Integer maHD;
    private PhieuKham phieuKham;
    private ThanhToan thanhToan;
    private LocalDateTime ngayLap;
    private TrangThaiHoaDon trangThai;
    private KhuyenMai khuyenMai;
    private BigDecimal tienGoc;
    private BigDecimal tienGiam;
    private TaiKhoan nguoiLap;
    private String phuongThucTT;
    private BigDecimal tienKhachDua;
    private BigDecimal tienThua;
    private String ghiChu;
    private String lyDoHuy;
    private BigDecimal tongtien;
    
    public HoaDon() {
    	
    }

    public HoaDon(
            Integer maHD,
            PhieuKham phieuKham,
            ThanhToan thanhToan,
            LocalDateTime ngayLap,
            TrangThaiHoaDon trangThai,
            KhuyenMai khuyenMai,
            BigDecimal tienGoc,
            BigDecimal tienGiam,
            TaiKhoan nguoiLap,
            String phuongThucTT,
            BigDecimal tienKhachDua,
            BigDecimal tienThua,
            String ghiChu,
            String lyDoHuy
    ) {
        this.maHD = maHD;
        this.phieuKham = phieuKham;
        this.thanhToan = thanhToan;
        this.ngayLap = ngayLap;
        this.trangThai = trangThai;
        this.khuyenMai = khuyenMai;
        this.tienGoc = tienGoc;
        this.tienGiam = tienGiam;
        this.nguoiLap = nguoiLap;
        this.phuongThucTT = phuongThucTT;
        this.tienKhachDua = tienKhachDua;
        this.tienThua = tienThua;
        this.ghiChu = ghiChu;
        this.lyDoHuy = lyDoHuy;
    }

    public Integer getMaHD() {
        return maHD;
    }

    public void setMaHD(Integer maHD) {
        this.maHD = maHD;
    }

    public PhieuKham getPhieuKham() {
        return phieuKham;
    }

    public void setPhieuKham(PhieuKham phieuKham) {
        this.phieuKham = phieuKham;
    }

    public ThanhToan getThanhToan() {
        return thanhToan;
    }

    public void setThanhToan(ThanhToan thanhToan) {
        this.thanhToan = thanhToan;
    }

    public LocalDateTime getNgayLap() {
        return ngayLap;
    }

    public void setNgayLap(LocalDateTime ngayLap) {
        this.ngayLap = ngayLap;
    }

    public TrangThaiHoaDon getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(TrangThaiHoaDon trangThai) {
        this.trangThai = trangThai;
    }

    public KhuyenMai getKhuyenMai() {
        return khuyenMai;
    }

    public void setKhuyenMai(KhuyenMai khuyenMai) {
        this.khuyenMai = khuyenMai;
    }

    public BigDecimal getTienGoc() {
        return tienGoc;
    }

    public void setTienGoc(BigDecimal tienGoc) {
        this.tienGoc = tienGoc;
    }

    public BigDecimal getTienGiam() {
        return tienGiam;
    }

    public void setTienGiam(BigDecimal tienGiam) {
        this.tienGiam = tienGiam;
    }

    public TaiKhoan getNguoiLap() {
        return nguoiLap;
    }

    public void setNguoiLap(TaiKhoan nguoiLap) {
        this.nguoiLap = nguoiLap;
    }

    public String getPhuongThucTT() {
        return phuongThucTT;
    }

    public void setPhuongThucTT(String phuongThucTT) {
        this.phuongThucTT = phuongThucTT;
    }

    public BigDecimal getTienKhachDua() {
        return tienKhachDua;
    }

    public void setTienKhachDua(BigDecimal tienKhachDua) {
        this.tienKhachDua = tienKhachDua;
    }

    public BigDecimal getTienThua() {
        return tienThua;
    }

    public void setTienThua(BigDecimal tienThua) {
        this.tienThua = tienThua;
    }

    public String getGhiChu() {
        return ghiChu;
    }

    public void setGhiChu(String ghiChu) {
        this.ghiChu = ghiChu;
    }

    public String getLyDoHuy() {
        return lyDoHuy;
    }

    public void setLyDoHuy(String lyDoHuy) {
        this.lyDoHuy = lyDoHuy;
    }
    // làm theo phương án 2: để tính toán vào DAO
    public BigDecimal getTongtien() {
		return tongtien;
	}
    
	public void setTongtien(BigDecimal tongtien) {
		this.tongtien = tongtien;
	}

	@Override
    public String toString() {
        return "HoaDon [maHD=" + maHD
                + ", maPK=" + (phieuKham == null ? null : phieuKham.getMaPK())
                + ", maTT=" + (thanhToan == null ? null : thanhToan.getMaTT())
                + ", ngayLap=" + ngayLap
                + ", trangThai=" + trangThai
                + ", maKM=" + (khuyenMai == null ? null : khuyenMai.getMaKM())
                + ", tienGoc=" + tienGoc
                + ", tienGiam=" + tienGiam
                + ", nguoiLap=" + (nguoiLap == null ? null : nguoiLap.getMaTK())
                + ", phuongThucTT=" + phuongThucTT
                + ", tienKhachDua=" + tienKhachDua
                + ", tienThua=" + tienThua
                + ", ghiChu=" + ghiChu
                + ", lyDoHuy=" + lyDoHuy + "]";
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        HoaDon other = (HoaDon) obj;
        return maHD != null && Objects.equals(maHD, other.maHD);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
