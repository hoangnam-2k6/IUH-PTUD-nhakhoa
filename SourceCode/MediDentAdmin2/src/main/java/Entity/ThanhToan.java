package Entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

public class ThanhToan {

    private Integer maTT;
    private PhieuKham phieuKham;
    private LocalDateTime ngayThanhToan;
    private BigDecimal soTien;
    private String phuongThuc;
    private String trangThai;
    private String maGiaoDich;

    public ThanhToan() {
    }

    public ThanhToan(Integer maTT, PhieuKham phieuKham, LocalDateTime ngayThanhToan, BigDecimal soTien, String phuongThuc, String trangThai, String maGiaoDich) {
        this.maTT = maTT;
        this.phieuKham = phieuKham;
        this.ngayThanhToan = ngayThanhToan;
        this.soTien = soTien;
        this.phuongThuc = phuongThuc;
        this.trangThai = trangThai;
        this.maGiaoDich = maGiaoDich;
    }

    public Integer getMaTT() {
        return maTT;
    }

    public void setMaTT(Integer maTT) {
        this.maTT = maTT;
    }

    public PhieuKham getPhieuKham() {
        return phieuKham;
    }

    public void setPhieuKham(PhieuKham phieuKham) {
        this.phieuKham = phieuKham;
    }

    public LocalDateTime getNgayThanhToan() {
        return ngayThanhToan;
    }

    public void setNgayThanhToan(LocalDateTime ngayThanhToan) {
        this.ngayThanhToan = ngayThanhToan;
    }

    public BigDecimal getSoTien() {
        return soTien;
    }

    public void setSoTien(BigDecimal soTien) {
        this.soTien = soTien;
    }

    public String getPhuongThuc() {
        return phuongThuc;
    }

    public void setPhuongThuc(String phuongThuc) {
        this.phuongThuc = phuongThuc;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }

    public String getMaGiaoDich() {
        return maGiaoDich;
    }

    public void setMaGiaoDich(String maGiaoDich) {
        this.maGiaoDich = maGiaoDich;
    }

    @Override
    public String toString() {
        return "ThanhToan [" +
                "maTT=" + maTT + ", " +
                "phieuKham=" + (phieuKham == null ? null : phieuKham.getMaPK()) + ", " +
                "ngayThanhToan=" + ngayThanhToan + ", " +
                "soTien=" + soTien + ", " +
                "phuongThuc=" + phuongThuc + ", " +
                "trangThai=" + trangThai + ", " +
                "maGiaoDich=" + maGiaoDich + "]";
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        ThanhToan other = (ThanhToan) obj;
        return maTT != null && Objects.equals(maTT, other.maTT);
    }

    @Override
    public int hashCode() {
        // Hash code ổn định theo loại Entity; equals dựa trên khóa chính.
        return getClass().hashCode();
    }

    // Các phương thức tương thích với biểu mẫu, sử dụng dữ liệu Entity mới.
    public static final class Phieu {
        public final int maPK, maHD; public final String benhNhan, trangThai; public final BigDecimal tongGoc;
        public Phieu(int pk,int hd,String bn,String tt,BigDecimal goc) { maPK=pk; maHD=hd; benhNhan=bn; trangThai=tt; tongGoc=goc; }
        public Phieu(int pk,String bn,String tt,BigDecimal goc) { this(pk,0,bn,tt,goc); }
    }
    public static final class ChiTiet {
        public final String dichVu; public final int soLuong; public final BigDecimal donGia, thanhTien;
        public ChiTiet(String dv,int sl,BigDecimal gia,BigDecimal tong) { dichVu=dv; soLuong=sl; donGia=gia; thanhTien=tong; }
    }
    public static final class DuToan {
        public final Phieu phieu; public final KhuyenMai khuyenMai; public final BigDecimal giam, phaiThu;
        public DuToan(Phieu p,KhuyenMai km,BigDecimal g) { phieu=p; khuyenMai=km; giam=g; phaiThu=p.tongGoc.subtract(g); }
    }
    public static final class HoaDon {
        public final int maHD,maPK; public final String benhNhan,ngayLap,phuongThuc,trangThai,maKM; public final BigDecimal tienGoc,tienGiam,phaiThu;
        public HoaDon(int hd,int pk,String bn,String ngay,String pt,String tt,String km,BigDecimal goc,BigDecimal giam,BigDecimal thu) { maHD=hd; maPK=pk; benhNhan=bn; ngayLap=ngay; phuongThuc=pt; trangThai=tt; maKM=km; tienGoc=goc; tienGiam=giam; phaiThu=thu; }
    }
    public static final class KetQua {
        public final int maHD,maTT; public final DuToan duToan; public final BigDecimal tienThua;
        public KetQua(int hd,int tt,DuToan d,BigDecimal thua) { maHD=hd; maTT=tt; duToan=d; tienThua=thua; }
    }
    public static final class NganHang {
        public final String bin,soTaiKhoan,chuTaiKhoan;
        public NganHang(String b,String so,String ten) { bin=b; soTaiKhoan=so; chuTaiKhoan=ten; }
    }

}
