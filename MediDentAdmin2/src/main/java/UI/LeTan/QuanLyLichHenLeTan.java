package UI.LeTan;

import DAO.LeTanBenhNhanDao;
import DAO.LeTanLichHenDao;
import DAO.LeTanPhieuKhamDao;
import Entity.BenhNhan;
import Entity.LichHen;
import Entity.PhieuKham;
import Entity.TaiKhoan;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.LinkedHashSet;

import static UI.LeTan.GiaoDien.*;

/** Màn hình "Lịch hẹn": lọc, tạo/sửa, xác nhận và check-in bệnh nhân. */
public class QuanLyLichHenLeTan extends JPanel {
    private final TaiKhoan taiKhoan;
    private final LeTanLichHenDao lichHenDao = new LeTanLichHenDao();
    private final LeTanPhieuKhamDao phieuKhamDao = new LeTanPhieuKhamDao();
    private final LeTanBenhNhanDao benhNhanDao = new LeTanBenhNhanDao();

    private List<LichHen> dsTatCa = new ArrayList<>();
    private List<LichHen> dsHienThi = new ArrayList<>();

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Mã LH", "Bệnh nhân", "Ngày giờ", "Bác sĩ", "Trạng thái", "Ghi chú"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable bang = GiaoDien.taoBang(model);
    private final JLabel soLuong = new JLabel("0 lịch hẹn");

    private final JComboBox<String> cbTruongLoc = new JComboBox<>(new String[]{
            "Tất cả", "Mã lịch hẹn", "Bệnh nhân", "Bác sĩ", "Ngày hẹn", "Trạng thái", "Ghi chú"
    });
    private final JTextField oTimKiem = taoOText();

    public QuanLyLichHenLeTan(TaiKhoan taiKhoan) {
        this.taiKhoan = taiKhoan;
        setLayout(new BorderLayout());
        setBackground(NEN_APP);
        setBorder(BorderFactory.createEmptyBorder(18, 26, 22, 26));

        bang.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        int[] doRong = {70, 190, 130, 160, 120, 230};
        for (int i = 0; i < doRong.length; i++) {
            bang.getColumnModel().getColumn(i).setPreferredWidth(doRong[i]);
        }
        bang.getColumnModel().getColumn(4).setCellRenderer(new TrangThaiRenderer());
        bang.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) suaLichHen();
            }
        });
        soLuong.setFont(font(Font.BOLD, 12));
        soLuong.setForeground(MAU_CHINH);
        JButton nutTao = nut("Tạo lịch hẹn", true);
        JButton nutSua = nut("Sửa", true);
        JButton nutHuy = nut("Hủy lịch", true);

        nutTao.addActionListener(e -> taoLichHen());
        nutSua.addActionListener(e -> suaLichHen());
        nutHuy.addActionListener(e -> huyLich());

        JPanel nut = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        nut.setOpaque(false);
        nut.add(nutTao);
        nut.add(nutSua);
        nut.add(nutHuy);

        JPanel chan = new JPanel(new BorderLayout(10, 0));
        chan.setOpaque(false);
        chan.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        chan.add(soLuong, BorderLayout.WEST);
        chan.add(nut, BorderLayout.CENTER);

        JPanel noiDung = new JPanel(new BorderLayout(0, 10));
        noiDung.setOpaque(false);
        noiDung.add(taoBoLoc(), BorderLayout.NORTH);
        noiDung.add(taoKhungBang(bang), BorderLayout.CENTER);
        noiDung.add(chan, BorderLayout.SOUTH);

        JPanel trang = new JPanel(new BorderLayout());
        trang.setOpaque(false);
        trang.add(tieuDeTrang("Quản lý lịch hẹn",
                "Xác nhận lịch và check-in khi bệnh nhân đến phòng khám."), BorderLayout.NORTH);
        trang.add(noiDung, BorderLayout.CENTER);
        add(trang, BorderLayout.CENTER);
    
        // Nạp dữ liệu ngay khi panel được hiển thị lần đầu hoặc mở lại.
        addHierarchyListener(e -> {
            if ((e.getChangeFlags() & java.awt.event.HierarchyEvent.SHOWING_CHANGED) != 0
                    && isShowing()) taiDuLieu();
        });
}

    private JPanel taoBoLoc() {
        cbTruongLoc.setToolTipText("Chọn tiêu chí cần lọc");
        oTimKiem.setToolTipText("Nhập nội dung cần tìm theo tiêu chí đã chọn");
        oTimKiem.setFont(font(Font.PLAIN, 13));
        oTimKiem.setPreferredSize(new Dimension(240, 38));
        oTimKiem.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(VIEN),
                BorderFactory.createEmptyBorder(0, 10, 0, 10)));
        cbTruongLoc.setPreferredSize(new Dimension(180, 38));

        JButton nutTim = nut("Tìm kiếm", false);
        nutTim.addActionListener(e -> apDungLoc());
        oTimKiem.addActionListener(e -> apDungLoc());
        JButton nutXoaLoc = nut("Xóa lọc", false);
        nutXoaLoc.addActionListener(e -> xoaLoc());

        // Ô tìm kiếm ở giữa tự kéo dài hết chiều ngang còn lại của thanh lọc
        JPanel trai = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 9));
        trai.setOpaque(false);
        trai.add(nhanLoc("Lọc theo:"));
        trai.add(cbTruongLoc);
        trai.add(nhanLoc("Tìm kiếm:"));
        JPanel giua = new JPanel(new GridBagLayout());
        giua.setOpaque(false);
        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.weightx = 1;
        giua.add(oTimKiem, gc);
        JPanel phai = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 9));
        phai.setOpaque(false);
        phai.add(nutTim);
        phai.add(nutXoaLoc);

        JPanel khungLoc = new JPanel(new BorderLayout(0, 0));
        khungLoc.setBackground(NEN_THE);
        khungLoc.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(VIEN),
                BorderFactory.createEmptyBorder(0, 6, 0, 6)));
        khungLoc.add(trai, BorderLayout.WEST);
        khungLoc.add(giua, BorderLayout.CENTER);
        khungLoc.add(phai, BorderLayout.EAST);
        return khungLoc;
    }

    public void taiDuLieu() {
        try {
            dsTatCa = lichHenDao.findAll();
        } catch (Exception e) {
            baoLoi(this, e);
            return;
        }
        apDungLoc();
    }

    private String giaTriTheoTruong(LichHen lh, String truong) {
        if ("Mã lịch hẹn".equals(truong)) return String.format("LH%03d", lh.getMaLH());
        if ("Bệnh nhân".equals(truong)) return lh.getBenhNhan().getHoTen();
        if ("Bác sĩ".equals(truong)) return lh.getBacSi().getHoTen();
        if ("Ngày hẹn".equals(truong)) return lh.getNgayGio() == null ? "" : lh.getNgayGio().toLocalDate().format(NGAY);
        if ("Trạng thái".equals(truong)) return lh.getTrangThai().toString();
        if ("Ghi chú".equals(truong)) return lh.getGhiChu();
        return null;
    }

    private void apDungLoc() {
        LichHen daChon = lichDangChon();
        Integer maDangChon = daChon == null ? null : daChon.getMaLH();
        String truong = (String) cbTruongLoc.getSelectedItem();
        String tuKhoa = oTimKiem.getText() == null ? "" : oTimKiem.getText().trim().toLowerCase(Locale.ROOT);
        dsHienThi = new ArrayList<>();
        int dongChon = -1;
        for (LichHen lh : dsTatCa) {
            String value = giaTriTheoTruong(lh, truong);
            boolean hopLe;
            if (tuKhoa.isEmpty()) {
                // Chưa tìm kiếm: chỉ hiện lịch hẹn của ngày hôm nay
                hopLe = lh.getNgayGio() != null && lh.getNgayGio().toLocalDate().equals(java.time.LocalDate.now());
            } else if ("Tất cả".equals(truong)) {
                String noiDung = String.join(" ",
                        String.format("LH%03d", lh.getMaLH()),
                        lh.getBenhNhan().getHoTen() == null ? "" : lh.getBenhNhan().getHoTen(),
                        lh.getBacSi().getHoTen() == null ? "" : lh.getBacSi().getHoTen(),
                        lh.getNgayGio() == null ? "" : lh.getNgayGio().format(NGAY_GIO),
                        lh.getTrangThai() == null ? "" : lh.getTrangThai().toString(),
                        lh.getGhiChu() == null ? "" : lh.getGhiChu());
                hopLe = noiDung.toLowerCase(Locale.ROOT).contains(tuKhoa);
            } else {
                hopLe = value != null && value.toLowerCase(Locale.ROOT).contains(tuKhoa);
            }
            if (hopLe) {
                if (maDangChon != null && java.util.Objects.equals(maDangChon, lh.getMaLH())) dongChon = dsHienThi.size();
                dsHienThi.add(lh);
            }
        }

        model.setRowCount(0);
        for (LichHen lh : dsHienThi) {
            model.addRow(new Object[]{
                    String.format("LH%03d", lh.getMaLH()),
                    lh.getBenhNhan().getHoTen(),
                    lh.getNgayGio() == null ? "" : lh.getNgayGio().format(NGAY_GIO),
                    lh.getBacSi().getHoTen(),
                    lh.getTrangThai().toString(),
                    lh.getGhiChu() == null ? "" : lh.getGhiChu()
            });
        }
        soLuong.setText(tuKhoa.isEmpty() ? dsHienThi.size() + " lịch hẹn hôm nay"
                : dsHienThi.size() + " / " + dsTatCa.size() + " lịch hẹn");
        if (dongChon >= 0) {
            int dongView = bang.convertRowIndexToView(dongChon);
            if (dongView >= 0) bang.setRowSelectionInterval(dongView, dongView);
        } else if (!dsHienThi.isEmpty()) {
            bang.setRowSelectionInterval(0, 0);
        }
    }

    private void xoaLoc() {
        cbTruongLoc.setSelectedIndex(0);
        oTimKiem.setText("");
        apDungLoc();
    }

    private LichHen lichDangChon() {
    	 int dong = UI.Chung.GiaoDienThongNhat.dongModel(bang);
    	    if (dong < 0 || dong >= dsHienThi.size()) return null;
    	    return dsHienThi.get(dong);
    }

    private LichHen yeuCauChon(String thongBao) {
        LichHen lh = lichDangChon();
        if (lh == null) {
            JOptionPane.showMessageDialog(this, thongBao, "Thông báo", JOptionPane.INFORMATION_MESSAGE);
        }
        return lh;
    }

    private void taoLichHen() {
        if (LichHenDialog.taoMoi(this, taiKhoan)) {
            taiDuLieu();
        }
    }

    private void suaLichHen() {
        LichHen lh = yeuCauChon("Vui lòng chọn một lịch hẹn để sửa.");
        if (lh == null) return;
        if (DAO.LeTanLichHenDao.daKetThuc(lh)) {
            JOptionPane.showMessageDialog(this, "Lịch hẹn đã kết thúc, không thể sửa.",
                    "Thông báo", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        if (LichHenDialog.sua(this, lh)) {
            taiDuLieu();
        }
    }

    private void xacNhanLich() {
        LichHen lh = yeuCauChon("Vui lòng chọn một lịch hẹn để xác nhận.");
        if (lh == null) return;
        if (!LeTanLichHenDao.CHO_XAC_NHAN.equals(lh.getTrangThai().toString())) {
            JOptionPane.showMessageDialog(this,
                    "Chỉ xác nhận được lịch đang ở trạng thái \"" + LeTanLichHenDao.CHO_XAC_NHAN + "\".",
                    "Thông báo", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        try {
            lichHenDao.xacNhan(lh.getMaLH());
            thongBao(this, "Đã xác nhận lịch hẹn của " + lh.getBenhNhan().getHoTen() + ".");
            taiDuLieu();
        } catch (Exception e) {
            baoLoi(this, e);
        }
    }

    private void checkIn() {
        LichHen lh = yeuCauChon("Vui lòng chọn lịch hẹn cần check-in.");
        if (lh == null) return;
        if (DAO.LeTanLichHenDao.daKetThuc(lh)) {
            JOptionPane.showMessageDialog(this, "Lịch hẹn đã kết thúc, không thể check-in.",
                    "Thông báo", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
    }

    private void huyLich() {
        LichHen lh = yeuCauChon("Vui lòng chọn lịch hẹn cần hủy.");
        if (lh == null) return;
        if (DAO.LeTanLichHenDao.daKetThuc(lh)) {
            JOptionPane.showMessageDialog(this, "Lịch hẹn đã kết thúc.",
                    "Thông báo", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        if (!xacNhan(this, "Hủy lịch hẹn của " + lh.getBenhNhan().getHoTen() + " lúc "
                + lh.getNgayGio().format(NGAY_GIO) + "?", "Hủy lịch hẹn")) {
            return;
        }
        String lyDo = JOptionPane.showInputDialog(this, "Lý do hủy:", "Hủy lịch hẹn",
                JOptionPane.QUESTION_MESSAGE);
        if (lyDo == null) return;
        try {
            lichHenDao.huy(lh.getMaLH(), lyDo);
            thongBao(this, "Đã hủy lịch hẹn.");
            taiDuLieu();
        } catch (Exception e) {
            baoLoi(this, e);
        }
    }

    private static final class TrangThaiRenderer extends GiaoDien.OCoBanRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            String tt = value == null ? "" : value.toString();
            if (!isSelected) {
                if (LeTanLichHenDao.CHO_XAC_NHAN.equals(tt)) c.setForeground(Color.decode("#B45309"));
                else if (LeTanLichHenDao.DA_XAC_NHAN.equals(tt)) c.setForeground(MAU_CHINH);
                else if (LeTanLichHenDao.DA_DEN.equals(tt)) c.setForeground(Color.decode("#7C3AED"));
                else if (LeTanLichHenDao.HOAN_THANH.equals(tt)) c.setForeground(Color.decode("#047857"));
                else if (LeTanLichHenDao.DA_HUY.equals(tt)) c.setForeground(Color.decode("#B91C1C"));
            }
            return c;
        }
    }
}