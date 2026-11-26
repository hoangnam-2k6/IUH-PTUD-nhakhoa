package UI.LeTan;

import DAO.LeTanBenhNhanDao;
import DAO.LeTanLichHenDao;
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
    private final LeTanBenhNhanDao benhNhanDao = new LeTanBenhNhanDao();
    private final LeTanLichHenDao lichHenDao = new LeTanLichHenDao();

    private List<PhieuKham> dsPhieu = new ArrayList<>();

    private final JLabel soTongBN = new JLabel("0");
    private final JLabel soChoKham = new JLabel("0");
    private final JLabel soHoanThanh = new JLabel("0");
    private final JLabel soLichHen = new JLabel("0");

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
            "Tất cả", "Mã phiếu", "Mã BN", "Bệnh nhân", "Phòng khám", "Trạng thái"
    });
    private final JTextField oTimKiem = new JTextField();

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
        p.add(tieuDeTrang("Tổng quan & khám điều trị",
                "Xin chào, " + taiKhoan.layHoTen() + "  ·  Hôm nay " + LocalDate.now().format(NGAY)),
                BorderLayout.WEST);
        return p;
    }

    private JPanel taoHangThongKe() {
        JPanel hang = new JPanel(new GridLayout(1, 4, 12, 0));
        hang.setOpaque(false);
        hang.add(taoTheThongKe("Tổng bệnh nhân", soTongBN, MAU_CHINH));
        hang.add(taoTheThongKe("Chờ khám hôm nay", soChoKham, CANH_BAO));
        hang.add(taoTheThongKe("Đã hoàn thành hôm nay", soHoanThanh, THANH_CONG));
        hang.add(taoTheThongKe("Lịch hẹn hôm nay", soLichHen, Color.decode("#8B5CF6")));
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
        oTimKiem.setToolTipText("Nhập nội dung cần tìm theo tiêu chí đã chọn");
        oTimKiem.setFont(font(Font.PLAIN, 13));
        oTimKiem.setPreferredSize(new Dimension(220, 38));
        oTimKiem.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(VIEN),
                BorderFactory.createEmptyBorder(0, 10, 0, 10)));
        GiaoDien.kieuCombo(cbTruongLoc);
        cbTruongLoc.setPreferredSize(new Dimension(170, 38));
        oTimKiem.addActionListener(e -> locBang());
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
            oTimKiem.setText("");
            locBang();
        });

        JButton nutLamMoi = nut("Làm mới", false);
        nutLamMoi.setToolTipText("Tải lại danh sách từ cơ sở dữ liệu");
        nutLamMoi.addActionListener(e -> taiDuLieu());

        JPanel khungLoc = thanhLoc();
        khungLoc.add(nhanLoc("Lọc theo:"));
        khungLoc.add(cbTruongLoc);
        khungLoc.add(nhanLoc("Tìm kiếm:"));
        khungLoc.add(oTimKiem);
        khungLoc.add(nutTim);
        khungLoc.add(nutXoaLoc);
        khungLoc.add(nutLamMoi);

        JPanel giua = new JPanel(new BorderLayout(0, 10));
        giua.setOpaque(false);
        giua.add(khungLoc, BorderLayout.NORTH);
        giua.add(taoKhungBang(bangPhieu), BorderLayout.CENTER);
        return giua;
    }

    // ===================== Dữ liệu =====================

    public void taiDuLieu() {
        int tongBN;
        int lichHenHomNay;
        try {
            dsPhieu = phieuKhamDao.findHomNay();
            tongBN = benhNhanDao.demDangHoatDong();
            lichHenHomNay = lichHenDao.findTheoNgay(LocalDate.now()).size();
        } catch (Exception e) {
            GiaoDien.baoLoi(this, e);
            return;
        }

        modelPhieu.setRowCount(0);
        int choKham = 0;
        int hoanThanh = 0;
        for (PhieuKham pk : dsPhieu) {
            modelPhieu.addRow(new Object[]{pk.getSoThuTu(), String.format("PK%03d", pk.getMaPK()),
                    String.format("BN%03d", pk.getMaBN()), pk.getTenBenhNhan(),
                    pk.getTenPhong() == null ? "" : pk.getTenPhong(), pk.layTrangThai(),
                    pk.getGhiChu() == null ? "" : pk.getGhiChu()});
            if (LeTanPhieuKhamDao.CHO_KHAM.equals(pk.layTrangThai())) choKham++;
            if (LeTanPhieuKhamDao.HOAN_THANH.equals(pk.layTrangThai())) hoanThanh++;
        }
        soTongBN.setText(String.valueOf(tongBN));
        soChoKham.setText(String.valueOf(choKham));
        soHoanThanh.setText(String.valueOf(hoanThanh));
        soLichHen.setText(String.valueOf(lichHenHomNay));
        locBang();
    }

    private int cotTheoTruong(String truong) {
        if ("Mã phiếu".equals(truong)) return 1;
        if ("Mã BN".equals(truong)) return 2;
        if ("Bệnh nhân".equals(truong)) return 3;
        if ("Phòng khám".equals(truong)) return 4;
        if ("Trạng thái".equals(truong)) return 5;
        return -1;
    }

    private void locBang() {
        String truong = (String) cbTruongLoc.getSelectedItem();
        String tuKhoa = oTimKiem.getText() == null ? "" : oTimKiem.getText().trim();
        int cot = cotTheoTruong(truong);
        if (tuKhoa.isEmpty()) {
            boLoc.setRowFilter(null);
        } else if (cot < 0) {
            boLoc.setRowFilter(RowFilter.regexFilter("(?i)" + Pattern.quote(tuKhoa)));
        } else {
            boLoc.setRowFilter(RowFilter.regexFilter("(?i)" + Pattern.quote(tuKhoa), cot));
        }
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
