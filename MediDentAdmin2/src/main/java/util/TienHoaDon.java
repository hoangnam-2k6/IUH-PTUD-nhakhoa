package util;

import Entity.ChiTietHoaDon;
import java.math.BigDecimal;
import java.util.List;

/** Hàm tính và kiểm tra tiền dùng chung cho các DAO hóa đơn. */
public final class TienHoaDon {
    public static BigDecimal thanhTien(ChiTietHoaDon ct) {
        return ct.getDonGia().multiply(BigDecimal.valueOf(ct.getSoLuong()));
    }

    public static boolean chuaThanhToan(Entity.HoaDon hd) {
        return hd.getTrangThai() == enums.TrangThaiHoaDon.CHUA_THANH_TOAN
                || hd.getTrangThai() == enums.TrangThaiHoaDon.CHO_THANH_TOAN;
    }

    private TienHoaDon() {}

    public static BigDecimal tong(List<ChiTietHoaDon> ds) {
        BigDecimal tong = BigDecimal.ZERO;
        for (ChiTietHoaDon ct : ds) {
            tong = tong.add(util.TienHoaDon.thanhTien(ct));
        }
        return tong;
    }

    public static void kiemTra(List<ChiTietHoaDon> ds, BigDecimal giam) {
        if (ds == null || ds.isEmpty() || giam == null || giam.signum() < 0)
            throw new IllegalArgumentException("Dịch vụ hoặc số tiền giảm không hợp lệ.");
        for (ChiTietHoaDon ct : ds) {
            if (ct == null || ct.getSoLuong() == null || ct.getSoLuong() <= 0 || ct.getDonGia() == null || ct.getDonGia().signum() < 0)
                throw new IllegalArgumentException("Số lượng hoặc đơn giá dịch vụ không hợp lệ.");
        }
        if (giam.compareTo(tong(ds)) > 0)
            throw new IllegalArgumentException("Tiền giảm không được lớn hơn tổng tiền.");
    }
}
