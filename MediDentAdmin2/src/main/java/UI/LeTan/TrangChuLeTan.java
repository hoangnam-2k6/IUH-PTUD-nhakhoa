package UI.LeTan;

import DAO.LeTanPhieuKhamDao;
import Entity.PhieuKham;
import Entity.TaiKhoan;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import static UI.LeTan.GiaoDien.*;

public class TrangChuLeTan extends JPanel {
    private final TaiKhoan taiKhoan;
    private final LeTanPhieuKhamDao phieuKhamDao = new LeTanPhieuKhamDao();

    private List<PhieuKham> dsPhieu = new ArrayList<>();

    private final JLabel soChoKham = new JLabel("0");
    private final JLabel soHoanThanh = new JLabel("0");

    private final DefaultTableModel modelPhieu = new DefaultTableModel(
            new String[]{"STT", "Mã phiếu", "Mã BN", "Bệnh nhân", "Phòng khám", "Trạng thái", "Ghi chú"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false; // trang chủ chỉ để xem, thao tác phiếu nằm ở màn Khám bệnh
        }
    };
    private final JTable bangPhieu = GiaoDien.taoBang(modelPhieu);
    private final TableRowSorter<DefaultTableModel> boLoc = new TableRowSorter<>(modelPhieu);
    private final JComboBox<String> cbTruongLoc = new JComboBox<>(new String[]{
            "Tất cả", "STT", "Mã phiếu", "Mã BN", "Bệnh nhân", "Phòng khám"
    });
    private final JComboBox<String> cbTrangThai = new JComboBox<>(new String[]{
            "Tất cả", LeTanPhieuKhamDao.CHO_KHAM, LeTanPhieuKhamDao.DANG_KHAM,
            LeTanPhieuKhamDao.HOAN_THANH, LeTanPhieuKhamDao.DA_HUY
    });
    private final GiaoDien.OTimKiem oTimKiem = new GiaoDien.OTimKiem();

    public TrangChuLeTan(TaiKhoan taiKhoan) {
        this.taiKhoan = taiKhoan;
        setLayout(new BorderLayout(0, 12));
        setBackground(NEN_APP);
        setBorder(BorderFactory.createEmptyBorder(18, 26, 22, 26));

        JPanel phanTren = new JPanel(new BorderLayout(0, 12));
        phanTren.setOpaque(false);
        phanTren.add(taoDauTrang(), BorderLayout.NORTH);
        phanTren.add(taoHangThongKe(), BorderLayout.CENTER);

        add(phanTren, BorderLayout.NORTH);
        add(taoKhamVaDieuTri(), BorderLayout.CENTER);

        // Nạp dữ liệu ngay khi panel được hiển thị lần đầu hoặc mở lại.
        addHierarchyListener(e -> {
            if ((e.getChangeFlags() & java.awt.event.HierarchyEvent.SHOWING_CHANGED) != 0
                    && isShowing()) taiDuLieu();
        });
}

    // ===================== Xây dựng giao diện =====================

    private JPanel taoDauTrang() {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        JPanel tieuDe = tieuDeTrang("TỔNG QUAN & KHÁM ĐIỀU TRỊ",
                "Xin chào, " + DAO.TaiKhoanDAO.hoSo(taiKhoan).getHoTen() + "  ·  Hôm nay " + LocalDate.now().format(NGAY));
        tieuDe.getComponent(0).setForeground(CHU_CHINH); // tiêu đề chữ đen như thiết kế
        p.add(tieuDe, BorderLayout.WEST);
        return p;
    }

    private JPanel taoHangThongKe() {
        JPanel hang = new JPanel(new GridLayout(1, 2, 16, 0));
        hang.setOpaque(false);
        hang.add(taoTheThongKe("Chờ khám hôm nay", soChoKham, CANH_BAO));
        hang.add(taoTheThongKe("Đã hoàn thành hôm nay", soHoanThanh, THANH_CONG));
        return hang;
    }

    private JPanel taoTheThongKe(String nhan, JLabel so, Color mau) {
        JPanel the = new JPanel(new BorderLayout(0, 2));
        the.setBackground(NEN_THE);
        the.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(VIEN),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 4, 0, 0, mau),
                        BorderFactory.createEmptyBorder(8, 14, 8, 14))));

        JLabel tenThe = new JLabel(nhan);
        tenThe.setFont(font(Font.PLAIN, 13));
        tenThe.setForeground(CHU_PHU);
        so.setFont(font(Font.BOLD, 26));
        so.setForeground(CHU_CHINH);

        the.add(tenThe, BorderLayout.NORTH);
        the.add(so, BorderLayout.CENTER);
        return the;
    }

    private JPanel taoKhamVaDieuTri() {
        cbTruongLoc.setToolTipText("Chọn tiêu chí cần lọc");
        oTimKiem.datGoiY("Nhập STT, mã phiếu, mã/tên BN, phòng khám...");
        oTimKiem.setPreferredSize(new Dimension(320, 38));
        GiaoDien.kieuCombo(cbTruongLoc);
        cbTruongLoc.setPreferredSize(new Dimension(130, 38));
        GiaoDien.kieuCombo(cbTrangThai);
        cbTrangThai.setPreferredSize(new Dimension(150, 38));
        cbTrangThai.setSelectedItem(LeTanPhieuKhamDao.CHO_KHAM); // mặc định xem phiếu đang chờ khám
        oTimKiem.addActionListener(e -> locBang());
        cbTrangThai.addActionListener(e -> locBang());
        bangPhieu.setRowSorter(boLoc);
        int[] doRong = {45, 75, 70, 175, 90, 100, 150};
        for (int i = 0; i < doRong.length; i++) {
            bangPhieu.getColumnModel().getColumn(i).setPreferredWidth(doRong[i]);
        }
        bangPhieu.getColumnModel().getColumn(5).setCellRenderer(new TrangThaiRenderer());

        JButton nutTim = nut("Tìm kiếm", false);
        nutTim.addActionListener(e -> locBang());
        JButton nutXoaLoc = nut("Xóa lọc", false);
        nutXoaLoc.addActionListener(e -> {
            cbTruongLoc.setSelectedIndex(0);
            cbTrangThai.setSelectedIndex(0);
            oTimKiem.setText("");
            locBang();
        });

        JPanel khungLoc = thanhLoc();
        khungLoc.add(nhanLoc("Lọc theo:"));
        khungLoc.add(cbTruongLoc);
        khungLoc.add(nhanLoc("Tìm kiếm:"));
        khungLoc.add(oTimKiem);
        khungLoc.add(nutTim);
        khungLoc.add(nhanLoc("Trạng thái:"));
        khungLoc.add(cbTrangThai);
        khungLoc.add(nutXoaLoc);

        JPanel giua = new JPanel(new BorderLayout(0, 10));
        giua.setOpaque(false);
        giua.add(khungLoc, BorderLayout.NORTH);
        giua.add(taoKhungBang(bangPhieu), BorderLayout.CENTER);
        return giua;
    }

    // ===================== Dữ liệu =====================

    public void taiDuLieu() {
        try {
            dsPhieu = phieuKhamDao.findHomNay();
        } catch (Exception e) {
            GiaoDien.baoLoi(this, e);
            return;
        }

        modelPhieu.setRowCount(0);
        int choKham = 0;
        int hoanThanh = 0;
        for (PhieuKham pk : dsPhieu) {
            modelPhieu.addRow(new Object[]{pk.getSoThuTu(), String.format("PK%03d", pk.getMaPK()),
                    String.format("BN%03d", pk.getBenhNhan().getMaBN()), pk.getBenhNhan().getHoTen(),
                    (pk.getPhongKham() == null || pk.getPhongKham().getTenPhong() == null) ? "" : pk.getPhongKham().getTenPhong(), pk.getTrangThai(),
                    pk.getGhiChu() == null ? "" : pk.getGhiChu()});
            if (LeTanPhieuKhamDao.CHO_KHAM.equals(pk.getTrangThai())) choKham++;
            if (LeTanPhieuKhamDao.HOAN_THANH.equals(pk.getTrangThai())) hoanThanh++;
        }
        soChoKham.setText(String.valueOf(choKham));
        soHoanThanh.setText(String.valueOf(hoanThanh));
        locBang();
    }

    private int cotTheoTruong(String truong) {
        if ("STT".equals(truong)) return 0;
        if ("Mã phiếu".equals(truong)) return 1;
        if ("Mã BN".equals(truong)) return 2;
        if ("Bệnh nhân".equals(truong)) return 3;
        if ("Phòng khám".equals(truong)) return 4;
        return -1;
    }

    // Kết hợp ô tìm kiếm (theo tiêu chí "Lọc theo") với bộ lọc trạng thái.
    private void locBang() {
        String truong = (String) cbTruongLoc.getSelectedItem();
        String trangThai = (String) cbTrangThai.getSelectedItem();
        String tuKhoa = oTimKiem.getText() == null ? "" : oTimKiem.getText().trim();
        int cot = cotTheoTruong(truong);

        List<RowFilter<DefaultTableModel, Integer>> dieuKien = new ArrayList<>();
        if (!tuKhoa.isEmpty()) {
            String mau = "(?i)" + Pattern.quote(tuKhoa);
            dieuKien.add(cot < 0
                    ? RowFilter.regexFilter(mau, 0, 1, 2, 3, 4)
                    : RowFilter.regexFilter(mau, cot));
        }
        if (trangThai != null && !"Tất cả".equals(trangThai)) {
            dieuKien.add(RowFilter.regexFilter("^" + Pattern.quote(trangThai) + "$", 5));
        }
        boLoc.setRowFilter(dieuKien.isEmpty() ? null : RowFilter.andFilter(dieuKien));
    }

    private static final class TrangThaiRenderer extends GiaoDien.OCoBanRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            String tt = value == null ? "" : value.toString();
            if (!isSelected) {
                if (LeTanPhieuKhamDao.CHO_KHAM.equals(tt)) c.setForeground(Color.decode("#B45309"));
                else if (LeTanPhieuKhamDao.DANG_KHAM.equals(tt)) c.setForeground(MAU_CHINH);
                else if (LeTanPhieuKhamDao.HOAN_THANH.equals(tt)) c.setForeground(Color.decode("#047857"));
                else if (LeTanPhieuKhamDao.DA_HUY.equals(tt)) c.setForeground(Color.decode("#B91C1C"));
            }
            return c;
        }
    }
}