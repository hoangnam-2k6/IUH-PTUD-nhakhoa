package UI.LeTan;

import DAO.HoaDonLeTanDAO;
import Entity.BenhNhan;
import Entity.ChiTietHoaDon;
import Entity.HoaDon;
import Entity.PhieuKham;

import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.Component;
import java.awt.Desktop;
import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Xuất phiếu tiếp nhận và hóa đơn ra file Word (.docx) khổ A4.
 * Dùng lại {@link XuatDocx} (OOXML thuần) như phiếu khám; không cần thư viện ngoài.
 */
public final class XuatWordLeTan {
    private static final DateTimeFormatter NGAY = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter NGAY_GIO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final NumberFormat TIEN = NumberFormat.getNumberInstance(Locale.forLanguageTag("vi-VN"));
    private static final String X = XuatDocx.MAU_CHINH, PHU = XuatDocx.MAU_CHU_PHU;

    private static File thuMucCuoi = new File(System.getProperty("user.home"));

    /** Bề rộng khung = vùng in thật của A4; mọi bảng giãn theo tỉ lệ cột cũ để lấp đủ bề rộng. */
    private static final int W = XuatDocx.RONG_A4;

    private static int[] gian(int... c) {
        int tong = 0;
        for (int v : c) tong += v;
        int[] r = new int[c.length];
        int dung = 0;
        for (int i = 0; i < c.length - 1; i++) {
            r[i] = Math.round((float) c[i] * W / tong);
            dung += r[i];
        }
        r[c.length - 1] = W - dung;
        return r;
    }

    private XuatWordLeTan() {
    }

    // ===================== Phiếu tiếp nhận =====================

    public static void xuatPhieuTiepNhan(Component cha, PhieuKham pk, BenhNhan bn, String lyDo, String bacSi) {
        if (pk == null) {
            JOptionPane.showMessageDialog(cha, "Chưa có phiếu tiếp nhận để in.", "Thông báo",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String ma = String.format("PK%03d", pk.getMaPK());
        File file = chonFile(cha, "Lưu phiếu tiếp nhận " + ma + " (Word)", "PhieuTiepNhan_" + ma + ".docx");
        if (file == null) return;
        try {
            XuatDocx.ghi(file, thanPhieuTiepNhan(pk, bn, lyDo, bacSi), "Phiếu tiếp nhận " + ma);
            baoDaLuu(cha, file, "phiếu tiếp nhận");
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(cha, "Không ghi được file: " + ex.getMessage(), "Lỗi",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    static String thanPhieuTiepNhan(PhieuKham pk, BenhNhan bn, String lyDo, String bacSi) {
        StringBuilder b = new StringBuilder(10000);
        b.append(dauPhieu("Số phiếu: ", String.format("PK%03d", pk.getMaPK()),
                "In lúc: " + LocalDateTime.now().format(NGAY_GIO)));
        b.append(XuatDocx.doan(XuatDocx.run("PHIẾU TIẾP NHẬN BỆNH NHÂN", true, false, 36, X), "center", 280, 30));
        b.append(XuatDocx.doan(XuatDocx.run("Vui lòng giữ phiếu và chờ gọi theo số thứ tự", false, true, 19, PHU),
                "center", 0, 200));

        // Số thứ tự (trái) + nơi khám (phải)
        int[] cotStt = gian(3000, 6638);
        b.append(XuatDocx.moBangDay(cotStt, XuatDocx.bangLuoi()));
        String stt = XuatDocx.doan(XuatDocx.run("SỐ THỨ TỰ", true, false, 20, X), "center", 120, 0)
                + XuatDocx.doan(XuatDocx.run(String.valueOf(pk.getSoThuTu()), true, false, 160, X), "center", 0, 120);
        String phong = pk.getPhongKham() == null ? null : pk.getPhongKham().getTenPhong();
        String ngayTN = pk.getNgayKham() == null ? null : pk.getNgayKham().format(NGAY);
        String noiKham = capNhanGiaTri("Phòng khám", phong) + capNhanGiaTri("Bác sĩ phụ trách", bacSi)
                + capNhanGiaTri("Ngày tiếp nhận", ngayTN);
        b.append(XuatDocx.hang(0, XuatDocx.o(cotStt[0], 1, XuatDocx.MAU_NEN_NHAN, "center", stt)
                + XuatDocx.o(cotStt[1], 1, null, "center", noiKham)));
        b.append("</w:tbl>");

        // I. Thông tin bệnh nhân
        b.append(tieuMuc("I. THÔNG TIN BỆNH NHÂN"));
        String ten = bn != null ? bn.getHoTen() : pk.getBenhNhan() == null ? null : pk.getBenhNhan().getHoTen();
        Integer maBN = bn != null ? bn.getMaBN() : pk.getBenhNhan() == null ? null : pk.getBenhNhan().getMaBN();
        int[] cot4 = gian(1650, 3169, 1650, 3169);
        b.append(XuatDocx.moBangDay(cot4, XuatDocx.bangLuoi()));
        b.append(hangDoi(cot4, "Họ và tên", ten, true, "Mã bệnh nhân",
                maBN == null ? null : String.format("BN%03d", maBN), false));
        if (bn != null) {
            Integer tuoi = DAO.LeTanBenhNhanDao.tuoi(bn);
            b.append(hangDoi(cot4, "Ngày sinh", bn.getNgaySinh() == null ? null
                            : bn.getNgaySinh().format(NGAY) + (tuoi == null ? "" : " (" + tuoi + " tuổi)"), false,
                    "Giới tính", bn.getGioiTinh() == null ? null : bn.getGioiTinh().getNhan(), false));
            b.append(hangDoi(cot4, "Số điện thoại", bn.getSdt(), false, "CMND/CCCD", bn.getCccd(), false));
            b.append(hangDai(cot4, "Địa chỉ", bn.getDiaChi()));
        }
        b.append("</w:tbl>");

        if (bn != null && bn.getDiUng() != null && !bn.getDiUng().isBlank()) {
            b.append(XuatDocx.khoangCach(100));
            int[] cot1 = {W};
            b.append(XuatDocx.moBangDay(cot1, XuatDocx.vien("top", "single", 8, "C00000")
                    + XuatDocx.vien("left", "single", 8, "C00000") + XuatDocx.vien("bottom", "single", 8, "C00000")
                    + XuatDocx.vien("right", "single", 8, "C00000")));
            b.append(XuatDocx.hang(0, XuatDocx.o(cot1[0], 1, "FDECEC", "center",
                    XuatDocx.doan(XuatDocx.run("CẢNH BÁO DỊ ỨNG: ", true, false, 20, "C00000")
                            + XuatDocx.run(bn.getDiUng().trim(), true, false, 20, "C00000"), "left", 20, 20))));
            b.append("</w:tbl>");
        }

        // II. Thông tin tiếp nhận
        b.append(tieuMuc("II. THÔNG TIN TIẾP NHẬN"));
        b.append(XuatDocx.moBangDay(cot4, XuatDocx.bangLuoi()));
        b.append(hangDai(cot4, "Lý do đến khám", lyDo));
        if (pk.getGhiChu() != null && !pk.getGhiChu().isBlank()) b.append(hangDai(cot4, "Ghi chú", pk.getGhiChu()));
        b.append(hangDai(cot4, "Trạng thái", pk.getTrangThai() == null ? "Chờ khám" : pk.getTrangThai()));
        b.append("</w:tbl>");

        b.append(chanTrang("Vui lòng giữ phiếu này để đối chiếu khi khám và thanh toán."));
        return b.toString();
    }

    // ===================== Hóa đơn =====================

    public static void xuatHoaDon(Component cha, HoaDon hoaDon, List<ChiTietHoaDon> dichVu) throws Exception {
        if (hoaDon == null) throw new IllegalArgumentException("Chưa chọn hóa đơn.");
        File file = chonFile(cha, "Lưu hóa đơn (Word)", "HoaDon_HD" + hoaDon.getMaHD() + ".docx");
        if (file == null) return;

        String bacSi = "Chưa cập nhật";
        try {
            HoaDon chiTiet = new HoaDonLeTanDAO().timDayDu(hoaDon.getMaHD());
            if (chiTiet != null && HoaDonLeTanDAO.tenBacSi(chiTiet) != null
                    && !HoaDonLeTanDAO.tenBacSi(chiTiet).isBlank()) bacSi = HoaDonLeTanDAO.tenBacSi(chiTiet);
        } catch (java.sql.SQLException ex) {
            // Chưa có dữ liệu bác sĩ thì vẫn in được hóa đơn.
        }
        XuatDocx.ghi(file, thanHoaDon(hoaDon, dichVu, bacSi), "Hóa đơn " + maHD(hoaDon));
        baoDaLuu(cha, file, "hóa đơn");
    }

    static String thanHoaDon(HoaDon h, List<ChiTietHoaDon> ds, String bacSi) {
        List<ChiTietHoaDon> dv = ds == null ? Collections.emptyList() : ds;
        StringBuilder b = new StringBuilder(12000);
        b.append(dauPhieu("Số HĐ: ", maHD(h), "Ngày lập: " + ngayLap(h)));
        b.append(XuatDocx.doan(XuatDocx.run("HÓA ĐƠN THANH TOÁN", true, false, 36, X), "center", 280, 200));

        String tenBN = h.getPhieuKham() == null || h.getPhieuKham().getBenhNhan() == null ? null
                : h.getPhieuKham().getBenhNhan().getHoTen();
        int[] cot4 = gian(1650, 3169, 1650, 3169);
        b.append(XuatDocx.moBangDay(cot4, XuatDocx.bangLuoi()));
        b.append(hangDoi(cot4, "Bệnh nhân", tenBN, true, "Số hóa đơn", maHD(h), false));
        b.append(hangDoi(cot4, "Phiếu khám", h.getPhieuKham() == null ? null
                : String.format("PK%03d", h.getPhieuKham().getMaPK()), false, "Ngày lập", ngayLap(h), false));
        b.append(hangDoi(cot4, "Bác sĩ khám", bacSi, false, "Thanh toán", h.getPhuongThucTT(), false));
        b.append("</w:tbl>");

        // Bảng dịch vụ
        b.append(XuatDocx.khoangCach(160));
        int[] cot = gian(700, 4338, 800, 1900, 1900);
        b.append(XuatDocx.moBangDay(cot, XuatDocx.bangLuoi()));
        b.append(XuatDocx.hang(0, oTieuDe(cot[0], "STT", "center") + oTieuDe(cot[1], "DỊCH VỤ", "left")
                + oTieuDe(cot[2], "SL", "center") + oTieuDe(cot[3], "ĐƠN GIÁ", "right")
                + oTieuDe(cot[4], "THÀNH TIỀN", "right")));
        int stt = 0;
        for (ChiTietHoaDon it : dv) {
            stt++;
            String ten = it.getTenDichVu() == null || it.getTenDichVu().isBlank() ? "(Không ghi tên)" : it.getTenDichVu();
            String nen = stt % 2 == 0 ? "F8FAFC" : null;
            b.append(XuatDocx.hang(0, oDong(cot[0], String.valueOf(stt), "center", nen) + oDong(cot[1], ten, "left", nen)
                    + oDong(cot[2], String.valueOf(it.getSoLuong()), "center", nen)
                    + oDong(cot[3], tien(it.getDonGia()), "right", nen)
                    + oDong(cot[4], tien(util.TienHoaDon.thanhTien(it)), "right", nen)));
        }
        if (dv.isEmpty()) {
            b.append(XuatDocx.hang(0, XuatDocx.o(W, 5, null, "center",
                    XuatDocx.doan(XuatDocx.run("Hóa đơn chưa có dòng dịch vụ", false, true, 19, PHU), "center", 60, 60))));
        }
        b.append("</w:tbl>");

        // Tổng kết
        BigDecimal giam = h.getTienGiam() == null ? BigDecimal.ZERO : h.getTienGiam();
        String maKM = h.getKhuyenMai() == null || h.getKhuyenMai().getMaKM() == null
                || h.getKhuyenMai().getMaKM().isBlank() ? null : h.getKhuyenMai().getMaKM();
        boolean daTra = h.getTrangThai() != null && h.getTrangThai().toString().toLowerCase(Locale.ROOT).contains("đã");
        int[] cotTong = gian(6138, 3500);
        b.append(XuatDocx.khoangCach(120));
        b.append(XuatDocx.moBangDay(cotTong, XuatDocx.vien("top", "nil", 0, "auto") + XuatDocx.vien("left", "nil", 0, "auto")
                + XuatDocx.vien("bottom", "nil", 0, "auto") + XuatDocx.vien("right", "nil", 0, "auto")
                + XuatDocx.vien("insideH", "single", 4, XuatDocx.MAU_VIEN) + XuatDocx.vien("insideV", "nil", 0, "auto")));
        b.append(hangTong(cotTong, "Tổng tiền dịch vụ", tien(h.getTienGoc()), false, null));
        b.append(hangTong(cotTong, maKM == null ? "Giảm giá" : "Giảm giá (" + maKM + ")",
                (giam.signum() > 0 ? "- " : "") + tien(giam), false, giam.signum() > 0 ? "C00000" : null));
        b.append(hangTong(cotTong, daTra ? "ĐÃ THANH TOÁN" : "CẦN THANH TOÁN", tien(h.getTongtien()), true, X));
        b.append("</w:tbl>");

        String chu = "";
        try {
            chu = XuatHoaDon.docSoThanhChu(h.getTongtien());
        } catch (RuntimeException e) {
            chu = "";
        }
        if (!chu.isBlank()) {
            b.append(XuatDocx.doan(XuatDocx.run("Bằng chữ: ", true, false, 20, PHU)
                    + XuatDocx.run(chu, false, true, 20, null), "left", 160, 0));
        }

        b.append(chanTrang("Cảm ơn quý khách đã sử dụng dịch vụ tại MediDent!"));
        return b.toString();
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

    // ===================== Chọn file / mở file =====================

    private static File chonFile(Component cha, String tieuDe, String tenGoiY) {
        JFileChooser chon = new JFileChooser(thuMucCuoi);
        chon.setDialogTitle(tieuDe);
        chon.setFileFilter(new FileNameExtensionFilter("Tài liệu Word (*.docx)", "docx"));
        chon.setSelectedFile(new File(thuMucCuoi, tenGoiY));
        if (chon.showSaveDialog(cha) != JFileChooser.APPROVE_OPTION) return null;
        File file = chon.getSelectedFile();
        if (!file.getName().toLowerCase(Locale.ROOT).endsWith(".docx"))
            file = new File(file.getParentFile(), file.getName() + ".docx");
        if (file.exists() && JOptionPane.showConfirmDialog(cha,
                "File \"" + file.getName() + "\" đã tồn tại. Ghi đè?", "Xác nhận",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return null;
        return file;
    }

    private static void baoDaLuu(Component cha, File file, String loai) {
        thuMucCuoi = file.getParentFile() == null ? thuMucCuoi : file.getParentFile();
        int mo = JOptionPane.showConfirmDialog(cha, "Đã lưu " + loai + ":\n" + file.getAbsolutePath()
                        + "\n\nMở bằng Word để in ngay bây giờ?", "Xuất Word thành công",
                JOptionPane.YES_NO_OPTION, JOptionPane.INFORMATION_MESSAGE);
        if (mo != JOptionPane.YES_OPTION) return;
        try {
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.OPEN)) {
                Desktop.getDesktop().open(file);
            } else {
                JOptionPane.showMessageDialog(cha, "Máy này không hỗ trợ mở file tự động. Hãy mở file thủ công.",
                        "Thông báo", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(cha, "Không mở được file: " + ex.getMessage(), "Lỗi",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    // ===================== Thành phần chung của tài liệu Word =====================

    /** Đầu phiếu: thông tin phòng khám (trái) + số phiếu và ngày (phải), kẻ chân đậm. */
    private static String dauPhieu(String nhanSo, String so, String dong2) {
        int[] cotDau = gian(6238, 3400);
        String vien = XuatDocx.vien("top", "nil", 0, "auto") + XuatDocx.vien("left", "nil", 0, "auto")
                + XuatDocx.vien("bottom", "single", 18, X) + XuatDocx.vien("right", "nil", 0, "auto")
                + XuatDocx.vien("insideH", "nil", 0, "auto") + XuatDocx.vien("insideV", "nil", 0, "auto");
        String trai = XuatDocx.doan(XuatDocx.run(XuatHoaDon.TEN_PHONG_KHAM.toUpperCase(Locale.ROOT), true, false, 26, X),
                "left", 0, 40)
                + XuatDocx.doan(XuatDocx.run(XuatHoaDon.DIA_CHI, false, false, 18, PHU), "left", 0, 20)
                + XuatDocx.doan(XuatDocx.run(XuatHoaDon.LIEN_HE, false, false, 18, PHU), "left", 0, 60);
        String phai = XuatDocx.doan(XuatDocx.run(nhanSo, false, false, 20, PHU) + XuatDocx.run(so, true, false, 22, X),
                "right", 0, 30)
                + XuatDocx.doan(XuatDocx.run(dong2, false, false, 20, PHU), "right", 0, 60);
        return XuatDocx.moBangDay(cotDau, vien)
                + XuatDocx.hang(0, XuatDocx.o(cotDau[0], 1, null, "top", trai) + XuatDocx.o(cotDau[1], 1, null, "top", phai))
                + "</w:tbl>";
    }

    /** Thanh tiêu đề mục: chữ trắng, nền xanh đậm. */
    private static String tieuMuc(String chu) {
        return XuatDocx.doan(XuatDocx.run("\u00A0\u00A0" + chu, true, false, 20, "FFFFFF"), "left", 200, 80,
                "<w:keepNext/><w:shd w:val=\"clear\" w:color=\"auto\" w:fill=\"" + X + "\"/>");
    }

    private static String oNhan(int rong, String chu) {
        return XuatDocx.o(rong, 1, XuatDocx.MAU_NEN_NHAN, "center",
                XuatDocx.doan(XuatDocx.run(chu, true, false, 19, X), "left", 0, 0));
    }

    private static String oGiaTri(int rong, int span, String chu, boolean dam) {
        String noi = chu == null || chu.isBlank() ? "—" : chu;
        return XuatDocx.o(rong, span, null, "center", XuatDocx.doan(XuatDocx.run(noi, dam, false, 20, null), "left", 0, 0));
    }

    /** Hàng 4 cột: nhãn | giá trị | nhãn | giá trị. */
    private static String hangDoi(int[] c, String n1, String v1, boolean dam1, String n2, String v2, boolean dam2) {
        return XuatDocx.hang(0, oNhan(c[0], n1) + oGiaTri(c[1], 1, v1, dam1) + oNhan(c[2], n2) + oGiaTri(c[3], 1, v2, dam2));
    }

    /** Hàng nhãn | giá trị trải hết 3 cột còn lại. */
    private static String hangDai(int[] c, String nhan, String giaTri) {
        return XuatDocx.hang(0, oNhan(c[0], nhan) + oGiaTri(c[1] + c[2] + c[3], 3, giaTri, false));
    }

    /** Nhãn nhỏ xám phía trên, giá trị đậm phía dưới (ô "nơi khám" của phiếu tiếp nhận). */
    private static String capNhanGiaTri(String nhan, String giaTri) {
        return XuatDocx.doan(XuatDocx.run(nhan, false, false, 18, PHU), "left", 80, 0)
                + XuatDocx.doan(XuatDocx.run(giaTri == null || giaTri.isBlank() ? "—" : giaTri, true, false, 24, null),
                "left", 0, 60);
    }

    private static String oTieuDe(int rong, String chu, String canh) {
        return XuatDocx.o(rong, 1, X, "center", XuatDocx.doan(XuatDocx.run(chu, true, false, 19, "FFFFFF"), canh, 40, 40));
    }

    private static String oDong(int rong, String chu, String canh, String nen) {
        return XuatDocx.o(rong, 1, nen, "center", XuatDocx.doan(XuatDocx.run(chu, false, false, 20, null), canh, 40, 40));
    }

    private static String hangTong(int[] c, String nhan, String giaTri, boolean noiBat, String mau) {
        String bg = noiBat ? XuatDocx.MAU_NEN_NHAN : null;
        int co = noiBat ? 24 : 20;
        return XuatDocx.hang(0, XuatDocx.o(c[0], 1, bg, "center",
                XuatDocx.doan(XuatDocx.run(nhan, noiBat, false, co, noiBat ? X : PHU), "right", 50, 50))
                + XuatDocx.o(c[1], 1, bg, "center",
                XuatDocx.doan(XuatDocx.run(giaTri, noiBat, false, co + (noiBat ? 4 : 0), mau), "right", 50, 50)));
    }

    private static String chanTrang(String chu) {
        return XuatDocx.doan(XuatDocx.run(chu, false, true, 18, PHU), "center", 240, 0,
                "<w:pBdr>" + XuatDocx.vien("top", "single", 4, XuatDocx.MAU_VIEN).replace("w:space=\"0\"", "w:space=\"6\"")
                        + "</w:pBdr>");
    }
}