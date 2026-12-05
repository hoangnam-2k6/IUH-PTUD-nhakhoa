
package UI.QuanLy;

import UI.Chung.GiaoDienThongNhat;
import java.awt.*;
import java.util.Locale;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableModel;
import javax.swing.table.TableRowSorter;

/** Các hàm giao diện dùng chung cho các Panel Quản lý. */
public final class GiaoDienChung {

    // Sử dụng màu và font từ bộ giao diện chung MediDent.
    public static final Color XANH = GiaoDienThongNhat.XANH;
    public static final Color NEN = GiaoDienThongNhat.NEN;
    public static final Color VIEN = GiaoDienThongNhat.VIEN;
    public static final Color CHU = GiaoDienThongNhat.CHU;
    private static final Font FONT = GiaoDienThongNhat.font(Font.PLAIN, 13);

    private GiaoDienChung() {}

    // Đối tượng hiển thị trong JComboBox.
    public static final class MucChon {
        public final String ma, ten;

        public MucChon(String ma, String ten) {
            this.ma = ma;
            this.ten = ten;
        }

        @Override
        public String toString() {
            return ma + " - " + ten;
        }
    }

    // Tạo JComboBox chứa mã và tên đối tượng.
    public static JComboBox<MucChon> danhSach(java.util.List<String[]> ds, String maDaChon) {
        JComboBox<MucChon> box = new JComboBox<>();
        box.setFont(FONT);
        box.setBackground(Color.WHITE);

        if (ds == null) return box;

        for (String[] dong : ds) {
            if (dong == null || dong.length < 2) continue;

            MucChon muc = new MucChon(dong[0], dong[1]);
            box.addItem(muc);

            if (java.util.Objects.equals(dong[0], maDaChon)) {
                box.setSelectedItem(muc);
            }
        }

        return box;
    }

    // Tạo nút phụ.
    public static JButton nut(String noiDung) {
        return nut(noiDung, false);
    }

    // Tạo nút chính hoặc phụ bằng giao diện chung.
    public static JButton nut(String noiDung, boolean chinh) {
        return GiaoDienThongNhat.nut(noiDung, chinh);
    }

    // Định dạng nút đã được tạo từ trước.
    public static void trangTriNut(JButton nut) {
        if (nut.getClientProperty("medident.kieuNut") == null) {
            GiaoDienThongNhat.dinhDangNut(nut, false);
        }
    }

    // Tạo hàng chứa các thành phần.
    public static JPanel hang() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        p.setOpaque(false);
        return p;
    }

    // Tạo khung JPanel cho nội dung.
    public static JPanel khung(String tieuDe) {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBackground(Color.WHITE);
        p.setBorder(new EmptyBorder(14, 15, 14, 15));
        return p;
    }

    // Tạo tiêu đề thống nhất.
    public static JLabel tieuDe(String ten) {
        JLabel label = new JLabel(ten);
        label.setForeground(XANH);
        label.setFont(GiaoDienThongNhat.font(Font.BOLD, 21));
        return label;
    }

    // Định dạng JTable chung, giữ nguyên chức năng lọc và sắp xếp.
    public static void bang(JTable bang) {
        GiaoDienThongNhat.dinhDangBang(bang);

        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable table, Object value, boolean selected,
                    boolean focus, int row, int column) {

                super.getTableCellRendererComponent(table, value, selected, focus, row, column);

                String tenCot = table.getColumnName(column).toLowerCase(Locale.ROOT);
                setToolTipText(value == null ? null : value.toString());

                if (tenCot.equals("stt") || tenCot.startsWith("mã")) {
                    setHorizontalAlignment(SwingConstants.CENTER);
                } else if (value instanceof Number) {
                    setHorizontalAlignment(SwingConstants.RIGHT);
                } else {
                    setHorizontalAlignment(SwingConstants.LEFT);
                }

                setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 6));
                return this;
            }
        };

        // Không ghi đè renderer riêng của các cột đặc biệt.
        for (int i = 0; i < bang.getColumnCount(); i++) {
            if (bang.getColumnModel().getColumn(i).getCellRenderer() == null) {
                bang.getColumnModel().getColumn(i).setCellRenderer(renderer);
            }
        }

        // Giữ RowSorter hiện tại để tránh mất bộ lọc.
        TableRowSorter<?> sorter = null;

        if (bang.getRowSorter() instanceof TableRowSorter<?>) {
            sorter = (TableRowSorter<?>) bang.getRowSorter();
        } else if (bang.getRowSorter() == null) {
            TableRowSorter<TableModel> moi = new TableRowSorter<>(bang.getModel());
            bang.setRowSorter(moi);
            sorter = moi;
        }

        // Thống nhất cách so sánh cột STT và mã.
        if (sorter != null) {
            for (int i = 0; i < bang.getColumnCount(); i++) {
                String ten = bang.getColumnName(i).toLowerCase(Locale.ROOT);

                if (ten.equals("stt") || ten.startsWith("mã")) {
                    sorter.setComparator(bang.convertColumnIndexToModel(i), GiaoDienChung::soSanhMa);
                }
            }
        }
    }

    // So sánh mã, không phân biệt chữ hoa và chữ thường.
    private static int soSanhMa(Object a, Object b) {
        if (a == null) return b == null ? 0 : -1;
        if (b == null) return 1;

        String x = a.toString().trim().toLowerCase(Locale.ROOT);
        String y = b.toString().trim().toLowerCase(Locale.ROOT);
        return x.compareTo(y);
    }

    // Tạo thanh công cụ chứa ô tìm kiếm và các nút.
    public static JPanel thanhCongCu(Component... thanhPhan) {
        JPanel p = new JPanel(new GridBagLayout());
        p.setOpaque(false);

        GridBagConstraints c = new GridBagConstraints();
        c.gridy = 0;
        c.anchor = GridBagConstraints.WEST;
        c.insets = new Insets(0, 0, 0, 8);

        for (int i = 0; i < thanhPhan.length; i++) {
            c.gridx = i;
            c.weightx = thanhPhan[i] instanceof JTextField ? 1 : 0;
            c.fill = thanhPhan[i] instanceof JTextField
                    ? GridBagConstraints.HORIZONTAL : GridBagConstraints.NONE;

            p.add(thanhPhan[i], c);
        }

        return p;
    }

    // Đồng bộ giao diện cho các thành phần trong JPanel.
    public static void dongBo(Component goc) {
        if (goc instanceof JButton nut) {
            trangTriNut(nut);
        }

        if (goc instanceof JTextField o) {
            o.setFont(FONT);
            o.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(VIEN, 1, true),
                    BorderFactory.createEmptyBorder(9, 10, 9, 10)));
        }

        if (goc instanceof JComboBox<?> box) {
            box.setFont(FONT);
        }

        if (goc instanceof JTextArea o) {
            o.setFont(FONT);
        }

        if (goc instanceof JTable bang) {
            bang(bang);
        }

        if (goc instanceof Container con) {
            for (Component thanhPhan : con.getComponents()) {
                dongBo(thanhPhan);
            }
        }
    }

    // Lấy dòng dữ liệu chính xác sau khi sắp xếp hoặc lọc.
    public static int dongDuocChon(JTable bang) {
        return GiaoDienThongNhat.dongModel(bang);
    }

    // Hiển thị thông báo lỗi theo giao diện chung.
    public static void baoLoi(Component cha, Exception loi) {
        GiaoDienThongNhat.baoLoi(cha, loi);
    }

    // Hiển thị thông báo thành công.
    public static void baoThanhCong(Component cha, String noiDung) {
        GiaoDienThongNhat.baoThanhCong(cha, noiDung);
    }

    // Xác nhận trước khi xóa hoặc hủy.
    public static boolean xacNhan(Component cha, String noiDung) {
        return GiaoDienThongNhat.xacNhan(cha, noiDung);
    }
}
