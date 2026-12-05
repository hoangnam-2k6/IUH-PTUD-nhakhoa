package UI.LeTan;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

/**
 * Bộ vẽ chung cho các chứng từ in khổ A4 (hóa đơn, phiếu tiếp nhận).
 * Toạ độ tính theo trang 1190 x 1684 (A4); ảnh thật được vẽ gấp đôi để chữ sắc nét khi in.
 * Mọi đoạn chữ đều được ngắt dòng theo bề rộng khung nên không bị tràn hay vỡ khung.
 */
final class VeTrang {
    static final int RONG = 1190, CAO = 1684, TL = 2;
    static final int TRAI = 80, PHAI = 1110, DONG_CHAN = 1590;

    static final Color XANH = new Color(0x0369A1);
    static final Color XANH_NHAT = new Color(0xE0F2FE);
    static final Color CHU = new Color(0x0F172A);
    static final Color CHU_PHU = new Color(0x64748B);
    static final Color VIEN = new Color(0xCBD5E1);
    static final Color NEN_XAM = new Color(0xF8FAFC);
    static final Color DO = new Color(0xB91C1C);
    static final Color NEN_DO = new Color(0xFEF2F2);

    private VeTrang() {}

    static Font f(int kieu, int co) {
        return new Font("Segoe UI", kieu, co);
    }

    static BufferedImage trangMoi() {
        return new BufferedImage(RONG * TL, CAO * TL, BufferedImage.TYPE_INT_RGB);
    }

    static Graphics2D g(BufferedImage anh) {
        Graphics2D g = anh.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_LCD_HRGB);
        g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, anh.getWidth(), anh.getHeight());
        g.scale(TL, TL);
        return g;
    }

    // ---------- Chữ ----------

    /** Ngắt chữ thành các dòng không vượt quá maxW (xử lý cả xuống dòng và từ quá dài). */
    static List<String> ngat(Graphics2D g, String s, int maxW) {
        List<String> ds = new ArrayList<>();
        if (s == null) s = "";
        FontMetrics fm = g.getFontMetrics();
        for (String doan : s.split("\\r?\\n", -1)) {
            StringBuilder dong = new StringBuilder();
            for (String tu : doan.trim().split("\\s+")) {
                if (tu.isEmpty()) continue;
                while (fm.stringWidth(tu) > maxW) {          // từ dài hơn cả dòng: cắt theo ký tự
                    int k = 1;
                    while (k < tu.length() && fm.stringWidth(tu.substring(0, k + 1)) <= maxW) k++;
                    if (dong.length() > 0) { ds.add(dong.toString()); dong.setLength(0); }
                    ds.add(tu.substring(0, k));
                    tu = tu.substring(k);
                }
                String thu = dong.length() == 0 ? tu : dong + " " + tu;
                if (dong.length() > 0 && fm.stringWidth(thu) > maxW) {
                    ds.add(dong.toString());
                    dong.setLength(0);
                    dong.append(tu);
                } else {
                    dong.setLength(0);
                    dong.append(thu);
                }
            }
            ds.add(dong.toString());
        }
        return ds;
    }

    /** Chiều cao một đoạn chữ sau khi ngắt dòng (font hiện tại của g). */
    static int caoDoan(Graphics2D g, String s, int w, int caoDong) {
        return ngat(g, s, w).size() * caoDong;
    }

    /** Vẽ đoạn chữ từ mép trên y, trả về chiều cao đã dùng. */
    static int veDoan(Graphics2D g, String s, int x, int y, int w, int caoDong) {
        FontMetrics fm = g.getFontMetrics();
        int goc = y + (caoDong + fm.getAscent() - fm.getDescent()) / 2;
        List<String> ds = ngat(g, s, w);
        for (int i = 0; i < ds.size(); i++) g.drawString(ds.get(i), x, goc + i * caoDong);
        return ds.size() * caoDong;
    }

    static void giua(Graphics2D g, String s, int x1, int x2, int yGoc) {
        g.drawString(s, x1 + (x2 - x1 - g.getFontMetrics().stringWidth(s)) / 2, yGoc);
    }

    static void phai(Graphics2D g, String s, int xPhai, int yGoc) {
        g.drawString(s, xPhai - g.getFontMetrics().stringWidth(s), yGoc);
    }

    /** Một dòng chữ nằm giữa khoảng cao [y, y+cao]. */
    static int goc(Graphics2D g, int y, int cao) {
        FontMetrics fm = g.getFontMetrics();
        return y + (cao + fm.getAscent() - fm.getDescent()) / 2;
    }

    // ---------- Khối ----------

    /** Đầu trang: tên phòng khám bên trái, hai dòng thông tin bên phải; trả về y dưới đường kẻ. */
    static int dauTrang(Graphics2D g, String phai1, String phai2) {
        g.setColor(XANH);
        g.setFont(f(Font.BOLD, 30));
        g.drawString(XuatHoaDon.TEN_PHONG_KHAM, TRAI, 100);
        g.setColor(CHU_PHU);
        g.setFont(f(Font.PLAIN, 17));
        g.drawString(XuatHoaDon.DIA_CHI, TRAI, 132);
        g.drawString(XuatHoaDon.LIEN_HE, TRAI, 158);
        g.setColor(CHU);
        g.setFont(f(Font.BOLD, 20));
        if (phai1 != null) phai(g, phai1, PHAI, 98);
        g.setColor(CHU_PHU);
        g.setFont(f(Font.PLAIN, 17));
        if (phai2 != null) phai(g, phai2, PHAI, 128);
        g.setColor(XANH);
        g.setStroke(new BasicStroke(3));
        g.drawLine(TRAI, 182, PHAI, 182);
        g.setStroke(new BasicStroke(1));
        return 182;
    }

    /** Tiêu đề mục: vạch xanh + chữ in hoa; trả về y dưới tiêu đề. */
    static int tieuMuc(Graphics2D g, int x, int y, int w, String chu) {
        g.setColor(XANH);
        g.fillRect(x, y + 4, 6, 26);
        g.setFont(f(Font.BOLD, 19));
        g.drawString(chu, x + 18, goc(g, y, 34));
        g.setColor(VIEN);
        g.drawLine(x + 18 + g.getFontMetrics().stringWidth(chu) + 14, y + 17, x + w, y + 17);
        return y + 44;
    }

    /**
     * Khung thông tin dạng lưới 2 cột: mỗi ô có nhãn xám nhỏ phía trên và giá trị đậm bên dưới.
     * Phần tử {nhãn, giá trị, "full"} chiếm cả hàng. Trả về y dưới khung.
     */
    static int luoiThongTin(Graphics2D g, int x, int y, int w, List<String[]> o) {
        final int dem = 18, caoNhan = 22, caoGt = 26, khe = 26;
        int cotW = (w - 2 * dem - khe) / 2;
        // Gom ô thành các hàng
        List<List<String[]>> hang = new ArrayList<>();
        List<String[]> dang = new ArrayList<>();
        for (String[] a : o) {
            boolean full = a.length > 2 && "full".equals(a[2]);
            if (full) {
                if (!dang.isEmpty()) { hang.add(dang); dang = new ArrayList<>(); }
                List<String[]> rieng = new ArrayList<>();
                rieng.add(a);
                hang.add(rieng);
            } else {
                dang.add(a);
                if (dang.size() == 2) { hang.add(dang); dang = new ArrayList<>(); }
            }
        }
        if (!dang.isEmpty()) hang.add(dang);

        g.setFont(f(Font.BOLD, 19));
        int[] cao = new int[hang.size()];
        int tong = 0;
        for (int i = 0; i < hang.size(); i++) {
            int lon = 0;
            for (String[] a : hang.get(i)) {
                boolean full = a.length > 2 && "full".equals(a[2]);
                lon = Math.max(lon, caoDoan(g, vanBan(a[1]), full ? w - 2 * dem : cotW, caoGt));
            }
            cao[i] = caoNhan + lon + 22;
            tong += cao[i];
        }
        tong += 2 * 6;

        g.setColor(Color.WHITE);
        g.fillRoundRect(x, y, w, tong, 14, 14);
        g.setColor(VIEN);
        g.setStroke(new BasicStroke(1.5f));
        g.drawRoundRect(x, y, w, tong, 14, 14);
        g.setStroke(new BasicStroke(1));

        int cy = y + 6;
        for (int i = 0; i < hang.size(); i++) {
            if (i > 0) {
                g.setColor(new Color(0xE2E8F0));
                g.drawLine(x + dem, cy, x + w - dem, cy);
            }
            List<String[]> r = hang.get(i);
            for (int k = 0; k < r.size(); k++) {
                String[] a = r.get(k);
                boolean full = a.length > 2 && "full".equals(a[2]);
                int cx = x + dem + k * (cotW + khe);
                g.setColor(CHU_PHU);
                g.setFont(f(Font.PLAIN, 15));
                g.drawString(a[0], cx, goc(g, cy + 8, caoNhan));
                g.setColor(CHU);
                g.setFont(f(Font.BOLD, 19));
                veDoan(g, vanBan(a[1]), cx, cy + 8 + caoNhan, full ? w - 2 * dem : cotW, caoGt);
            }
            cy += cao[i];
        }
        return y + tong;
    }

    static String vanBan(String s) {
        return s == null || s.isBlank() ? "—" : s.trim();
    }

    /** Chân trang: đường kẻ, lời cảm ơn và số trang. */
    static void chanTrang(Graphics2D g, int trang, int tong, String loiCam) {
        g.setColor(VIEN);
        g.drawLine(TRAI, DONG_CHAN, PHAI, DONG_CHAN);
        g.setColor(CHU_PHU);
        g.setFont(f(Font.ITALIC, 17));
        giua(g, loiCam, TRAI, PHAI, DONG_CHAN + 34);
        g.setFont(f(Font.PLAIN, 15));
        phai(g, "Trang " + trang + "/" + tong, PHAI, DONG_CHAN + 62);
    }

    /** Khối chữ ký hai bên; trả về y dưới khối. */
    static int chuKy(Graphics2D g, int y, String trai, String phai, String ngayThang) {
        int giuaTrai = TRAI + (PHAI - TRAI) / 4, giuaPhai = PHAI - (PHAI - TRAI) / 4;
        g.setColor(CHU_PHU);
        g.setFont(f(Font.ITALIC, 17));
        if (ngayThang != null) giua(g, ngayThang, giuaPhai - 200, giuaPhai + 200, y + 18);
        g.setColor(CHU);
        g.setFont(f(Font.BOLD, 20));
        giua(g, trai, giuaTrai - 200, giuaTrai + 200, y + 50);
        giua(g, phai, giuaPhai - 200, giuaPhai + 200, y + 50);
        g.setColor(CHU_PHU);
        g.setFont(f(Font.ITALIC, 16));
        giua(g, "(Ký, ghi rõ họ tên)", giuaTrai - 200, giuaTrai + 200, y + 76);
        giua(g, "(Ký, ghi rõ họ tên)", giuaPhai - 200, giuaPhai + 200, y + 76);
        return y + 76 + 130;
    }
}