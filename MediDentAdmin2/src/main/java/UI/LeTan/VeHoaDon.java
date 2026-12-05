package UI.LeTan;

import Entity.ChiTietHoaDon;
import Entity.HoaDon;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import static UI.LeTan.VeTrang.*;

/** Vẽ hóa đơn thanh toán khổ A4 thành các trang ảnh (không phụ thuộc thư viện PDF). */
final class VeHoaDon {
    private static final NumberFormat TIEN = NumberFormat.getNumberInstance(Locale.forLanguageTag("vi-VN"));
    private static final DateTimeFormatter NGAY_GIO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    // Các cột bảng dịch vụ
    private static final int[] COT = {TRAI, 148, 640, 730, 915, PHAI};
    private static final int CAO_TIEU_DE_BANG = 46, CAO_DONG_TOI_THIEU = 48, CAO_CHU = 26;
    private static final int Y_TOI_DA = 1540;       // đáy vùng bảng ở mỗi trang
    private static final int CAO_KHOI_CUOI = 470;   // tổng kết + chữ ký

    private VeHoaDon() {}

    static List<BufferedImage> ve(HoaDon h, List<ChiTietHoaDon> ds, String bacSi) {
        List<ChiTietHoaDon> dv = ds == null ? Collections.emptyList() : ds;
        List<BufferedImage> anh = new ArrayList<>();
        List<Graphics2D> gs = new ArrayList<>();
        int chiSo = 0;
        boolean xongBang = false, xongKhoiCuoi = false;
        int trang = 0;
        while (!xongKhoiCuoi) {
            trang++;
            BufferedImage im = trangMoi();
            Graphics2D g = g(im);
            anh.add(im);
            gs.add(g);
            dauTrang(g, "Số HĐ: " + maHD(h), trang == 1 ? "Ngày lập: " + ngayLap(h) : "Tiếp theo trang trước");
            int y = 210;
            if (trang == 1) {
                g.setColor(CHU);
                g.setFont(f(Font.BOLD, 36));
                giua(g, "HÓA ĐƠN THANH TOÁN", 0, RONG, y + 38);
                y += 70;
                List<String[]> tt = new ArrayList<>();
                String ten = h.getPhieuKham() == null || h.getPhieuKham().getBenhNhan() == null ? null
                        : h.getPhieuKham().getBenhNhan().getHoTen();
                tt.add(new String[]{"Bệnh nhân", ten});
                tt.add(new String[]{"Số hóa đơn", maHD(h)});
                tt.add(new String[]{"Phiếu khám", h.getPhieuKham() == null ? null : String.format("PK%03d", h.getPhieuKham().getMaPK())});
                tt.add(new String[]{"Ngày lập", ngayLap(h)});
                tt.add(new String[]{"Bác sĩ khám", bacSi});
                tt.add(new String[]{"Phương thức thanh toán", h.getPhuongThucTT()});
                y = luoiThongTin(g, TRAI, y, PHAI - TRAI, tt) + 30;
            } else {
                y = 215;
            }

            if (!xongBang) {
                // Tiêu đề bảng
                int yBang = y;
                g.setColor(XANH);
                g.fillRoundRect(TRAI, y, PHAI - TRAI, CAO_TIEU_DE_BANG, 10, 10);
                g.fillRect(TRAI, y + 20, PHAI - TRAI, CAO_TIEU_DE_BANG - 20);
                g.setColor(Color.WHITE);
                g.setFont(f(Font.BOLD, 18));
                int gocTd = goc(g, y, CAO_TIEU_DE_BANG);
                giua(g, "STT", COT[0], COT[1], gocTd);
                g.drawString("DỊCH VỤ", COT[1] + 14, gocTd);
                giua(g, "SL", COT[2], COT[3], gocTd);
                giua(g, "ĐƠN GIÁ", COT[3], COT[4], gocTd);
                giua(g, "THÀNH TIỀN", COT[4], COT[5], gocTd);
                y += CAO_TIEU_DE_BANG;

                int dauDong = y;
                int soDongTrang = 0;
                g.setFont(f(Font.PLAIN, 19));
                while (chiSo < dv.size()) {
                    ChiTietHoaDon it = dv.get(chiSo);
                    String ten = it.getTenDichVu() == null || it.getTenDichVu().isBlank() ? "(Không ghi tên)" : it.getTenDichVu();
                    int cao = Math.max(CAO_DONG_TOI_THIEU, caoDoan(g, ten, COT[2] - COT[1] - 28, CAO_CHU) + 20);
                    if (soDongTrang > 0 && y + cao > Y_TOI_DA) break;
                    g.setColor(soDongTrang % 2 == 0 ? Color.WHITE : NEN_XAM);
                    g.fillRect(TRAI, y, PHAI - TRAI, cao);
                    g.setColor(CHU);
                    g.setFont(f(Font.PLAIN, 19));
                    giua(g, String.valueOf(chiSo + 1), COT[0], COT[1], goc(g, y, cao));
                    veDoan(g, ten, COT[1] + 14, y + (cao - caoDoan(g, ten, COT[2] - COT[1] - 28, CAO_CHU)) / 2,
                            COT[2] - COT[1] - 28, CAO_CHU);
                    giua(g, String.valueOf(it.getSoLuong()), COT[2], COT[3], goc(g, y, cao));
                    phai(g, tien(it.getDonGia()), COT[4] - 14, goc(g, y, cao));
                    phai(g, tien(util.TienHoaDon.thanhTien(it)), COT[5] - 14, goc(g, y, cao));
                    g.setColor(new Color(0xE2E8F0));
                    g.drawLine(TRAI, y + cao, PHAI, y + cao);
                    y += cao;
                    soDongTrang++;
                    chiSo++;
                }
                if (dv.isEmpty()) {
                    g.setColor(CHU_PHU);
                    g.setFont(f(Font.ITALIC, 18));
                    giua(g, "Hóa đơn chưa có dòng dịch vụ", TRAI, PHAI, goc(g, y, 60));
                    y += 60;
                }
                // Đường kẻ dọc và khung bao ngoài bảng
                g.setColor(new Color(0xE2E8F0));
                for (int k = 1; k < COT.length - 1; k++) g.drawLine(COT[k], dauDong, COT[k], y);
                g.setColor(VIEN);
                g.setStroke(new BasicStroke(1.5f));
                g.drawRoundRect(TRAI, yBang, PHAI - TRAI, y - yBang, 10, 10);
                g.setStroke(new BasicStroke(1));
                if (chiSo >= dv.size()) xongBang = true;
                else {
                    g.setColor(CHU_PHU);
                    g.setFont(f(Font.ITALIC, 17));
                    giua(g, "Danh sách dịch vụ còn tiếp ở trang sau", TRAI, PHAI, y + 34);
                }
                y += 30;
            }

            if (xongBang && y + CAO_KHOI_CUOI <= DONG_CHAN - 20) {
                veKhoiCuoi(g, h, bacSi, y);
                xongKhoiCuoi = true;
            }
        }
        for (int i = 0; i < gs.size(); i++) {
            chanTrang(gs.get(i), i + 1, gs.size(), "Cảm ơn quý khách đã sử dụng dịch vụ tại MediDent!");
            gs.get(i).dispose();
        }
        return anh;
    }

    /** Tổng kết tiền (bên phải), thông tin khuyến mãi / bằng chữ (bên trái) và chữ ký. */
    private static void veKhoiCuoi(Graphics2D g, HoaDon h, String bacSi, int y) {
        final int xTong = 620, wTong = PHAI - xTong;
        BigDecimal giam = h.getTienGiam() == null ? BigDecimal.ZERO : h.getTienGiam();
        g.setFont(f(Font.PLAIN, 20));
        int y0 = y;
        g.setColor(CHU_PHU);
        g.drawString("Tổng tiền dịch vụ", xTong, goc(g, y, 40));
        g.setColor(CHU);
        phai(g, tien(h.getTienGoc()), PHAI, goc(g, y, 40));
        y += 40;
        String maKM = h.getKhuyenMai() == null || h.getKhuyenMai().getMaKM() == null
                || h.getKhuyenMai().getMaKM().isBlank() ? null : h.getKhuyenMai().getMaKM();
        g.setColor(CHU_PHU);
        g.drawString(maKM == null ? "Giảm giá" : "Giảm giá (" + maKM + ")", xTong, goc(g, y, 40));
        g.setColor(giam.signum() > 0 ? DO : CHU);
        phai(g, (giam.signum() > 0 ? "- " : "") + tien(giam), PHAI, goc(g, y, 40));
        y += 40;
        g.setColor(VIEN);
        g.drawLine(xTong, y + 4, PHAI, y + 4);
        y += 14;
        boolean daTra = h.getTrangThai() != null && h.getTrangThai().toString().toLowerCase(Locale.ROOT).contains("đã");
        g.setColor(XANH_NHAT);
        g.fillRoundRect(xTong, y, wTong, 70, 12, 12);
        g.setColor(XANH);
        g.setStroke(new BasicStroke(1.5f));
        g.drawRoundRect(xTong, y, wTong, 70, 12, 12);
        g.setStroke(new BasicStroke(1));
        g.setFont(f(Font.BOLD, 20));
        g.drawString(daTra ? "ĐÃ THANH TOÁN" : "CẦN THANH TOÁN", xTong + 18, goc(g, y, 70));
        g.setFont(f(Font.BOLD, 30));
        phai(g, tien(h.getTongtien()), PHAI - 18, goc(g, y, 70));
        int yTrai = y;

        // Bên trái: bằng chữ
        g.setColor(CHU_PHU);
        g.setFont(f(Font.PLAIN, 17));
        g.drawString("Bằng chữ", TRAI, goc(g, y0, 30));
        g.setColor(CHU);
        g.setFont(f(Font.ITALIC, 19));
        String chu = "";
        try {
            chu = XuatHoaDon.docSoThanhChu(h.getTongtien());
        } catch (RuntimeException e) {
            chu = "";
        }
        if (!chu.isBlank()) veDoan(g, chu, TRAI, y0 + 32, xTong - TRAI - 40, 27);

        int yKy = Math.max(yTrai + 70, y0 + 190) + 30;
        String ngay = h.getNgayLap() == null ? null
                : "Ngày " + h.getNgayLap().getDayOfMonth() + " tháng " + h.getNgayLap().getMonthValue()
                + " năm " + h.getNgayLap().getYear();
        chuKy(g, yKy, "Khách hàng", "Người lập hóa đơn", ngay);
    }

    private static String maHD(HoaDon h) {
        if (h.getMaHD() == null || h.getMaHD() <= 0) return "—";
        return "HD" + (h.getNgayLap() == null ? "" : h.getNgayLap().getYear() + "-") + String.format("%04d", h.getMaHD());
    }

    private static String ngayLap(HoaDon h) {
        return h.getNgayLap() == null ? "—" : h.getNgayLap().format(NGAY_GIO);
    }

    private static String tien(BigDecimal n) {
        return TIEN.format(n == null ? BigDecimal.ZERO : n) + " đ";
    }
}