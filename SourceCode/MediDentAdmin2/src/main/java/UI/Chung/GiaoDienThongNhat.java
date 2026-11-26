
package UI.Chung;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.plaf.basic.BasicButtonUI;

public final class GiaoDienThongNhat {
    public static final Color XANH = new Color(0x0284C7);
    public static final Color XANH_DAM = new Color(0x0369A1);
    public static final Color NEN = new Color(0xF8FAFC);
    public static final Color VIEN = new Color(0xE2E8F0);
    public static final Color CHU = new Color(0x0F172A);
    public static final Color CHU_PHU = new Color(0x64748B);
    public static final Color DO = new Color(0xEF4444);
    public static final Color THANH_CONG = new Color(0x10B981);
    public static final int BO_GOC_NUT = 10;

    private GiaoDienThongNhat() {}

    public static Font font(int kieu, int coChu) {
        return new Font("Segoe UI", kieu, coChu);
    }

    // Cài đặt font và màu mặc định cho toàn bộ Swing.
    public static void caiDat() {
        Font f = font(Font.PLAIN, 13);
        for (Object key : UIManager.getDefaults().keySet()) {
            if (key instanceof String ten && ten.endsWith(".font"))
                UIManager.put(ten, f);
        }
        UIManager.put("Table.selectionBackground", new Color(0xDBEAFE));
        UIManager.put("Table.selectionForeground", CHU);
        UIManager.put("Table.gridColor", VIEN);
        UIManager.put("TextField.selectionBackground", new Color(0xBAE6FD));
    }

    public static void dinhDangSidebar(JPanel sidebar) {
        sidebar.setPreferredSize(new Dimension(258, 0));
        sidebar.setBackground(Color.WHITE);
        sidebar.setBorder(new MatteBorder(0, 0, 0, 1, VIEN));
    }

    public static void dinhDangMenu(JButton nut) {
        nut.putClientProperty("medident.giuKieu", true);
        nut.setFont(font(Font.BOLD, 13));
        nut.setFocusPainted(false);
        nut.setContentAreaFilled(true);
        nut.setOpaque(true);
        nut.setBorder(new CompoundBorder(
                new LineBorder(VIEN, 1, true),
                new EmptyBorder(11, 12, 11, 10)));
        nut.setMaximumSize(new Dimension(236, 46));
        nut.setPreferredSize(new Dimension(220, 46));
        nut.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        nut.setHorizontalAlignment(SwingConstants.LEFT);
    }

    public static JButton nut(String chu, boolean chinh) {
        JButton nut = new JButton(chu);
        dinhDangNut(nut, chinh);
        return nut;
    }

    // Xác định kiểu nút theo chức năng.
    public static void dinhDangNut(JButton nut, boolean chinh) {
        if (Boolean.TRUE.equals(nut.getClientProperty("medident.giuKieu"))) return;

        String chu = nut.getText() == null ? "" : nut.getText().trim();
        boolean nguyHiem = chu.startsWith("Xóa")
                || chu.startsWith("Hủy lịch") || chu.startsWith("Hủy ca");
        boolean coNen = chinh || nguyHiem;

        nut.putClientProperty("medident.kieuNut",
                nguyHiem ? "nguyHiem" : chinh ? "chinh" : "phu");
        nut.setFont(font(Font.BOLD, 13));
        nut.setForeground(coNen ? Color.WHITE : CHU);
        nut.setBackground(nguyHiem ? DO : chinh ? XANH : Color.WHITE);
        nut.setPreferredSize(new Dimension(
                Math.max(96, nut.getPreferredSize().width), 40));
        nut.setBorder(new EmptyBorder(10, 14, 10, 14));
        nut.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        nut.setFocusPainted(false);
        nut.setOpaque(false);
        nut.setContentAreaFilled(false);

        // Vẽ nút bo góc và thay đổi màu khi rê chuột.
        nut.setUI(new BasicButtonUI() {
            @Override
            public void paint(Graphics g, JComponent c) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);

                boolean hover = Boolean.TRUE.equals(
                        nut.getClientProperty("medident.hover"));
                Color hoverNen = nguyHiem ? new Color(0xDC2626)
                        : chinh ? XANH_DAM : NEN;
                Color nen = !nut.isEnabled() ? VIEN
                        : hover ? hoverNen : nut.getBackground();

                g2.setColor(nen);
                g2.fillRoundRect(0, 0, c.getWidth() - 1,
                        c.getHeight() - 1, BO_GOC_NUT, BO_GOC_NUT);
                g2.setColor(coNen ? nen : VIEN);
                g2.drawRoundRect(0, 0, c.getWidth() - 1,
                        c.getHeight() - 1, BO_GOC_NUT, BO_GOC_NUT);
                g2.dispose();
                super.paint(g, c);
            }
        });

        // Chỉ thêm một MouseListener, tránh trùng khi mở lại Panel.
        if (nut.getClientProperty("medident.daGanHover") == null) {
            nut.putClientProperty("medident.daGanHover", true);
            nut.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    nut.putClientProperty("medident.hover", true);
                    nut.repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    nut.putClientProperty("medident.hover", false);
                    nut.repaint();
                }
            });
        }
    }

    public static JTextField taoOText(int soCot) {
        JTextField o = new JTextField(soCot);
        o.setFont(font(Font.PLAIN, 13));
        o.setForeground(CHU);
        o.setBackground(Color.WHITE);
        o.setBorder(new CompoundBorder(
                new LineBorder(VIEN, 1, true),
                new EmptyBorder(9, 10, 9, 10)));
        return o;
    }

    // Giữ các renderer và RowSorter riêng của nghiệp vụ.
    public static void dinhDangBang(JTable bang) {
        bang.setFont(font(Font.PLAIN, 13));
        bang.setForeground(CHU);
        bang.setBackground(Color.WHITE);
        bang.setGridColor(VIEN);
        bang.setRowHeight(36);
        bang.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        bang.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        bang.setFillsViewportHeight(true);
        bang.setSelectionBackground(new Color(0xDBEAFE));
        bang.setSelectionForeground(CHU);
        bang.getTableHeader().setFont(font(Font.BOLD, 12));
        bang.getTableHeader().setBackground(NEN);
        bang.getTableHeader().setForeground(CHU);
        bang.getTableHeader().setReorderingAllowed(false);
    }

    public static void chuanHoaNutPanel(Container panel) {
        chuanHoaPanel(panel);
    }

    // Chuẩn hóa thành phần mà không xóa các ActionListener.
    public static void chuanHoaPanel(Container panel) {
        for (Component c : panel.getComponents()) {
            if (c instanceof JButton nut
                    && !Boolean.TRUE.equals(nut.getClientProperty("medident.giuKieu"))) {
                if (nut.getClientProperty("medident.kieuNut") == null)
                    dinhDangNut(nut, false);
            } else if (c instanceof JLabel nhan) {
                Font cu = nhan.getFont();
                if (cu != null)
                    nhan.setFont(font(cu.getStyle(),
                            cu.getSize() >= 18 ? cu.getSize() : 13));
            } else if (c instanceof JTable bang) {
                dinhDangBang(bang);
            } else if (c instanceof JTextField o) {
                o.setFont(font(Font.PLAIN, 13));
            } else if (c instanceof JComboBox<?> cb) {
                cb.setFont(font(Font.PLAIN, 13));
            } else if (c instanceof JTextArea o) {
                o.setFont(font(Font.PLAIN, 13));
            }

            if (c instanceof Container con) chuanHoaPanel(con);
        }
    }

    // Trả về dòng của TableModel, không phải dòng sau khi sắp xếp.
    public static int dongModel(JTable bang) {
        int dong = bang.getSelectedRow();
        return dong < 0 ? -1 : bang.convertRowIndexToModel(dong);
    }

    public static boolean xacNhan(Component cha, String noiDung) {
        return JOptionPane.showConfirmDialog(cha, noiDung,
                "MediDent - Xác nhận", JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }

    public static void baoThanhCong(Component cha, String noiDung) {
        JOptionPane.showMessageDialog(cha, noiDung,
                "MediDent - Thành công", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void baoLoi(Component cha, Exception loi) {
        loi.printStackTrace();
        Throwable goc = loi;
        while (goc.getCause() != null && goc.getCause() != goc)
            goc = goc.getCause();

        String noiDung = goc.getMessage();
        JOptionPane.showMessageDialog(cha,
                noiDung == null ? "Không thể thực hiện thao tác." : noiDung,
                "MediDent - Có lỗi", JOptionPane.ERROR_MESSAGE);
    }
}
