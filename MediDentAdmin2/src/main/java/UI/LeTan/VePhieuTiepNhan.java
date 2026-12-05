package UI.LeTan;

import Entity.BenhNhan;
import Entity.PhieuKham;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import static UI.LeTan.VeTrang.*;

/** Vẽ phiếu tiếp nhận bệnh nhân khổ A4 (một trang). */
final class VePhieuTiepNhan {
    private static final DateTimeFormatter NGAY = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter NGAY_GIO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private VePhieuTiepNhan() {}

    static BufferedImage ve(PhieuKham pk, BenhNhan bn, String lyDo, String bacSi) {
        BufferedImage im = trangMoi();
        Graphics2D g = g(im);
        try {
            String maPK = String.format("PK%03d", pk.getMaPK());
            dauTrang(g, "Số phiếu: " + maPK, "In lúc: " + LocalDateTime.now().format(NGAY_GIO));

            g.setColor(CHU);
            g.setFont(f(Font.BOLD, 38));
            giua(g, "PHIẾU TIẾP NHẬN BỆNH NHÂN", 0, RONG, 255);
            g.setColor(CHU_PHU);
            g.setFont(f(Font.ITALIC, 18));
            giua(g, "Vui lòng giữ phiếu và chờ gọi theo số thứ tự", 0, RONG, 290);

            // ---- Số thứ tự + nơi khám ----
            int y = 325, cao = 210, wStt = 330;
            g.setColor(XANH_NHAT);
            g.fillRoundRect(TRAI, y, wStt, cao, 18, 18);
            g.setColor(XANH);
            g.setStroke(new BasicStroke(2.5f));
            g.drawRoundRect(TRAI, y, wStt, cao, 18, 18);
            g.setStroke(new BasicStroke(1));
            g.setFont(f(Font.BOLD, 20));
            giua(g, "SỐ THỨ TỰ", TRAI, TRAI + wStt, y + 44);
            g.setFont(f(Font.BOLD, 112));
            giua(g, String.valueOf(pk.getSoThuTu()), TRAI, TRAI + wStt, y + 168);

            int xP = TRAI + wStt + 24, wP = PHAI - xP;
            g.setColor(Color.WHITE);
            g.fillRoundRect(xP, y, wP, cao, 18, 18);
            g.setColor(VIEN);
            g.setStroke(new BasicStroke(1.5f));
            g.drawRoundRect(xP, y, wP, cao, 18, 18);
            g.setStroke(new BasicStroke(1));
            String[][] noiKham = {
                    {"Phòng khám", pk.getPhongKham() == null ? null : pk.getPhongKham().getTenPhong()},
                    {"Bác sĩ phụ trách", bacSi},
                    {"Ngày tiếp nhận", pk.getNgayKham() == null ? null : pk.getNgayKham().format(NGAY)}};
            int cy = y + 14;
            for (int i = 0; i < noiKham.length; i++) {
                g.setColor(CHU_PHU);
                g.setFont(f(Font.PLAIN, 15));
                g.drawString(noiKham[i][0], xP + 24, goc(g, cy, 22));
                g.setColor(CHU);
                g.setFont(f(Font.BOLD, 23));
                int h = veDoan(g, vanBan(noiKham[i][1]), xP + 24, cy + 24, wP - 48, 30);
                cy += 24 + Math.max(h, 30) + 12;
                if (i < noiKham.length - 1) {
                    g.setColor(new Color(0xE2E8F0));
                    g.drawLine(xP + 24, cy - 6, xP + wP - 24, cy - 6);
                }
            }

            // ---- Thông tin bệnh nhân ----
            y = tieuMuc(g, TRAI, y + cao + 36, PHAI - TRAI, "THÔNG TIN BỆNH NHÂN");
            List<String[]> tt = new ArrayList<>();
            String ten = bn != null ? bn.getHoTen() : pk.getBenhNhan() == null ? null : pk.getBenhNhan().getHoTen();
            Integer maBN = bn != null ? bn.getMaBN() : pk.getBenhNhan() == null ? null : pk.getBenhNhan().getMaBN();
            tt.add(new String[]{"Họ và tên", ten});
            tt.add(new String[]{"Mã bệnh nhân", maBN == null ? null : String.format("BN%03d", maBN)});
            if (bn != null) {
                Integer tuoi = DAO.LeTanBenhNhanDao.tuoi(bn);
                tt.add(new String[]{"Ngày sinh", bn.getNgaySinh() == null ? null
                        : bn.getNgaySinh().format(NGAY) + (tuoi == null ? "" : " (" + tuoi + " tuổi)")});
                tt.add(new String[]{"Giới tính", bn.getGioiTinh() == null ? null : bn.getGioiTinh().getNhan()});
                tt.add(new String[]{"Số điện thoại", bn.getSdt()});
                tt.add(new String[]{"CMND/CCCD", bn.getCccd()});
                tt.add(new String[]{"Địa chỉ", bn.getDiaChi(), "full"});
            }
            y = luoiThongTin(g, TRAI, y, PHAI - TRAI, tt) + 22;

            if (bn != null && bn.getDiUng() != null && !bn.getDiUng().isBlank()) {
                g.setFont(f(Font.BOLD, 19));
                String chuDu = "CẢNH BÁO DỊ ỨNG: " + bn.getDiUng().trim();
                int hh = caoDoan(g, chuDu, PHAI - TRAI - 40, 27) + 28;
                g.setColor(NEN_DO);
                g.fillRoundRect(TRAI, y, PHAI - TRAI, hh, 12, 12);
                g.setColor(DO);
                g.setStroke(new BasicStroke(1.5f));
                g.drawRoundRect(TRAI, y, PHAI - TRAI, hh, 12, 12);
                g.setStroke(new BasicStroke(1));
                veDoan(g, chuDu, TRAI + 20, y + 14, PHAI - TRAI - 40, 27);
                y += hh + 22;
            }

            // ---- Thông tin tiếp nhận ----
            y = tieuMuc(g, TRAI, y + 8, PHAI - TRAI, "THÔNG TIN TIẾP NHẬN");
            List<String[]> tn = new ArrayList<>();
            tn.add(new String[]{"Lý do đến khám", lyDo, "full"});
            if (pk.getGhiChu() != null && !pk.getGhiChu().isBlank()) {
                tn.add(new String[]{"Ghi chú", pk.getGhiChu(), "full"});
            }
            tn.add(new String[]{"Trạng thái", pk.getTrangThai() == null ? "Chờ khám" : pk.getTrangThai()});
            y = luoiThongTin(g, TRAI, y, PHAI - TRAI, tn) + 30;

            // ---- Chữ ký ----
            int yKy = Math.max(y, 1290);
            chuKy(g, yKy, "Bệnh nhân / Người nhà", "Nhân viên tiếp nhận", null);

            chanTrang(g, 1, 1, "Vui lòng giữ phiếu này để đối chiếu khi khám và thanh toán.");
        } finally {
            g.dispose();
        }
        return im;
    }
}