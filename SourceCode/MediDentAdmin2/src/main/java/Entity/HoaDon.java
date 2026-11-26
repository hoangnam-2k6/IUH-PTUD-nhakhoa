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
    public Integer getMaTT() { return thanhToan == null ? null : thanhToan.getMaTT(); }
    public void setMaTT(Integer v) {
        if (v == null) { thanhToan = null; return; }
        if (thanhToan == null) thanhToan = new ThanhToan();
        thanhToan.setMaTT(v);
    }
    public Integer layMaTT() { return getMaTT(); }
    public void datMaTT(Integer v) { setMaTT(v); }


    // Các phương thức tương thích với biểu mẫu, sử dụng dữ liệu Entity mới.
    public Integer layMaHD() { return maHD; }
    public void datMaHD(Integer v) { maHD = v; }
    public LocalDateTime layNgayLap() { return ngayLap; }
    public void datNgayLap(LocalDateTime v) { ngayLap = v; }
    public String layPhuongThucTT() { return phuongThucTT; }
    public void datPhuongThucTT(String v) { phuongThucTT = v; }
    public String layGhiChu() { return ghiChu; }
    public void datGhiChu(String v) { ghiChu = v; }
    public String layLyDoHuy() { return lyDoHuy; }
    public void datLyDoHuy(String v) { lyDoHuy = v; }
    public BigDecimal layTienKhachDua() { return tienKhachDua; }
    public void datTienKhachDua(BigDecimal v) { tienKhachDua = v; }
    public BigDecimal layTienThua() { return tienThua; }
    public void datTienThua(BigDecimal v) { tienThua = v; }


    // Các phương thức tương thích với biểu mẫu, sử dụng dữ liệu Entity mới.
    public static final String CHUA_THANH_TOAN = "Chưa thanh toán", DA_THANH_TOAN = "Đã thanh toán", DA_HUY = "Đã hủy";
    private transient java.util.List<ChiTietHoaDon> chiTiet = new java.util.ArrayList<>();
    private transient String tenNguoiLap;
    private PhieuKham phieu() { if (phieuKham == null) phieuKham = new PhieuKham(); return phieuKham; }
    public String layTrangThai() { return trangThai == null ? null : trangThai.toString(); }
    public void datTrangThai(String v) { trangThai = TrangThaiHoaDon.tuDb(v); }
    public String getTenBenhNhan() { return phieuKham == null ? null : phieuKham.getTenBenhNhan(); }
    public void setTenBenhNhan(String v) { phieu().setTenBenhNhan(v); }
    public String layTenBenhNhan() { return getTenBenhNhan(); }
    public void datTenBenhNhan(String v) { setTenBenhNhan(v); }
    public String getTenPhong() { return phieuKham == null ? null : phieuKham.getTenPhong(); }
    public void setTenPhong(String v) { phieu().setTenPhong(v); }
    public String layTenPhong() { return getTenPhong(); }
    public void datTenPhong(String v) { setTenPhong(v); }
    public String layTenBacSi() { return phieuKham == null || phieuKham.getLichHen() == null ? null : phieuKham.getLichHen().getTenBacSi(); }
    public void datTenBacSi(String v) { if (phieu().getLichHen() == null) phieu().setLichHen(new LichHen()); phieu().getLichHen().setTenBacSi(v); }
    public void datTenNguoiLap(String v) { tenNguoiLap = v; }
    public String layTenNguoiLap() { return tenNguoiLap; }
    public Integer getSoThuTu() { return phieuKham == null ? null : phieuKham.getSoThuTu(); }
    public void datSoThuTu(Integer v) { phieu().setSoThuTu(v); }
    public java.time.LocalDate getNgayKham() { return phieuKham == null ? null : phieuKham.getNgayKham(); }
    public java.time.LocalDate layNgayKham() { return getNgayKham(); }
    public void setNgayKham(java.time.LocalDate v) { phieu().setNgayKham(v); }
    public void datNgayKham(java.time.LocalDate v) { setNgayKham(v); }
    public void datBenhNhan(BenhNhan v) { phieu().setBenhNhan(v); }
    public BenhNhan layBenhNhan() { return phieuKham == null ? null : phieuKham.getBenhNhan(); }
    public java.util.List<ChiTietHoaDon> getChiTiet() { return chiTiet; }
    public java.util.List<ChiTietHoaDon> layChiTiet() { return chiTiet; }
    public void setChiTiet(java.util.List<ChiTietHoaDon> v) { chiTiet = v == null ? new java.util.ArrayList<>() : v; for (ChiTietHoaDon c : chiTiet) c.setHoaDon(this); }
    public void datChiTiet(java.util.List<ChiTietHoaDon> v) { setChiTiet(v); }
    public BigDecimal getTamTinh() { return tienGoc == null ? BigDecimal.ZERO : tienGoc; }
    public BigDecimal layTamTinh() { return getTamTinh(); }
    public void datTamTinh(BigDecimal v) { tienGoc = v; }
    public BigDecimal getGiamGia() { return tienGiam == null ? BigDecimal.ZERO : tienGiam; }
    public BigDecimal layGiamGia() { return getGiamGia(); }
    public void setGiamGia(BigDecimal v) { tienGiam = v; }
    public void datGiamGia(BigDecimal v) { tienGiam = v; }
    public BigDecimal getTongTien() { return tongtien == null ? getTamTinh().subtract(getGiamGia()) : tongtien; }
    public BigDecimal layTongTien() { return getTongTien(); }
    public void datTongTien(BigDecimal v) { tongtien = v; }
    public String getMaGiam() { return khuyenMai == null ? null : khuyenMai.getMaKM(); }
    public void setMaGiam(String v) { if (v == null || v.isBlank()) khuyenMai = null; else { if (khuyenMai == null) khuyenMai = new KhuyenMai(); khuyenMai.setMaKM(v); } }

    public Integer laySoThuTu() { return getSoThuTu(); }
    public java.time.LocalDateTime layNgayThanhToan() { return thanhToan == null ? null : thanhToan.getNgayThanhToan(); }
    public boolean daThanhToan() { return trangThai == TrangThaiHoaDon.DA_THANH_TOAN; }
    public boolean chuaThanhToan() { return trangThai == TrangThaiHoaDon.CHO_THANH_TOAN || trangThai == TrangThaiHoaDon.CHUA_THANH_TOAN; }

}
