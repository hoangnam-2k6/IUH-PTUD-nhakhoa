package UI.LeTan;

import DAO.LeTanBacSiDao;
import DAO.LeTanBenhNhanDao;
import DAO.LeTanLichHenDao;
import Entity.BacSi;
import Entity.BenhNhan;
import Entity.TaiKhoan;
import util.DanhMucDiaChi;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

import static UI.LeTan.GiaoDien.*;

/**
 * Hộp thoại tạo lịch hẹn mới.
 * Bệnh nhân mới: nhập đầy đủ hồ sơ, hồ sơ được lưu vào danh sách bệnh nhân rồi tạo lịch hẹn.
 * Bệnh nhân cũ: nhập số CCCD, hồ sơ hiện ra đầy đủ và không cho chỉnh sửa.
 */
public class TaoLichHenDialog extends JDialog {
    private static final String CHON_TINH = "-- Chọn tỉnh/thành phố --";
    private static final String CHON_XA = "-- Chọn phường/xã/đặc khu --";
    private static final DateTimeFormatter GIO = DateTimeFormatter.ofPattern("HH:mm");

    private final LeTanLichHenDao lichHenDao = new LeTanLichHenDao();
    private final LeTanBenhNhanDao benhNhanDao = new LeTanBenhNhanDao();
    private final LeTanBacSiDao bacSiDao = new LeTanBacSiDao();
    private final Integer maTK;
    private boolean daLuu;

    /** Bệnh nhân cũ đã tìm thấy theo CCCD, hoặc hồ sơ vừa tạo trong lần lưu trước (tránh tạo trùng khi thử lại). */
    private BenhNhan benhNhanDaCo;

    private final JRadioButton rdMoi = new JRadioButton("Bệnh nhân mới", true);
    private final JRadioButton rdCu = new JRadioButton("Bệnh nhân cũ");

    // Thông tin bệnh nhân
    private final JTextField oCccd = taoOText();
    private final JButton nutTim = nut("Tìm hồ sơ", false);
    private final JTextField oTen = taoOText();
    private final ONgay oNgaySinh = new ONgay();
    private final JComboBox<String> cbGioiTinh = new JComboBox<>(new String[]{"Nam", "Nữ"});
    private final JTextField oSdt = taoOText();
    private final JTextField oEmail = taoOText();
    private final JComboBox<String> cbTinh = new JComboBox<>();
    private final JComboBox<String> cbXa = new JComboBox<>();
    private final JTextField oDiaChi = taoOText();
    private final JTextField oTenLienHe = taoOText();
    private final JTextField oSdtLienHe = taoOText();
    private final JTextArea oGhiChuBN = taoOVanBan(3);

    // Thông tin lịch hẹn
    private final JComboBox<BacSi> cbBacSi = new JComboBox<>();
    private final ONgay oNgayHen = new ONgay();
    private final JComboBox<String> cbGio = new JComboBox<>();
    private final JTextArea oGhiChuLH = taoOVanBan(3);

    private TaoLichHenDialog(Component cha, TaiKhoan taiKhoan) {
        super(cha == null ? null : SwingUtilities.getWindowAncestor(cha), "Tạo lịch hẹn mới",
                ModalityType.APPLICATION_MODAL);
        this.maTK = taiKhoan == null ? null : taiKhoan.getMaTK();

        setLayout(new BorderLayout());
        getContentPane().setBackground(NEN_THE);
        cbGioiTinh.setFont(font(Font.PLAIN, 14));
        cbTinh.addItem(CHON_TINH);
        for (String tinh : DanhMucDiaChi.danhSachTinh()) cbTinh.addItem(tinh);
        cbXa.addItem(CHON_XA);
        kieuCombo(cbTinh);
        kieuCombo(cbXa);
        kieuCombo(cbBacSi);
        cbBacSi.setFont(font(Font.PLAIN, 14));
        kieuCombo(cbGio);
        cbTinh.addActionListener(e -> napXa());
        chiNhapChu(oTen);
        chiNhapChu(oTenLienHe);
        hienThiTen(cbBacSi, bs -> "BS" + bs.getMaNV() + " — " + bs.getHoTen());
        for (int h = 7; h <= 20; h++) {
            cbGio.addItem(String.format("%02d:00", h));
            cbGio.addItem(String.format("%02d:30", h));
        }
        cbGio.setSelectedItem("09:00");
        oNgayHen.datNgay(LocalDate.now().plusDays(1));

        add(taoNoiDung(), BorderLayout.CENTER);
        add(taoChan(), BorderLayout.SOUTH);
        napBacSi();
        datCheDo(false);

        // Nhỏ gọn hơn, vừa màn hình và luôn nằm giữa màn hình.
        Dimension man = Toolkit.getDefaultToolkit().getScreenSize();
        setSize(Math.min(700, man.width - 80), Math.min(720, man.height - 120));
        setMinimumSize(new Dimension(560, 520));
        setLocationRelativeTo(null);
    }

    public static boolean hienThi(Component cha, TaiKhoan taiKhoan) {
        TaoLichHenDialog d = new TaoLichHenDialog(cha, taiKhoan);
        d.setVisible(true);
        return d.daLuu;
    }

    // ===================== Giao diện =====================

    private JComponent taoNoiDung() {
        JPanel noi = new JPanel();
        noi.setLayout(new BoxLayout(noi, BoxLayout.Y_AXIS));
        noi.setBackground(NEN_APP);
        noi.setBorder(BorderFactory.createEmptyBorder(16, 18, 12, 18));

        // Chọn loại bệnh nhân
        ButtonGroup nhom = new ButtonGroup();
        nhom.add(rdMoi);
        nhom.add(rdCu);
        for (JRadioButton r : new JRadioButton[]{rdMoi, rdCu}) {
            r.setOpaque(false);
            r.setFont(font(Font.BOLD, 14));
            r.setForeground(CHU_CHINH);
            r.setFocusPainted(false);
        }
        rdMoi.addActionListener(e -> datCheDo(false));
        rdCu.addActionListener(e -> datCheDo(true));
        JPanel loai = new JPanel(new FlowLayout(FlowLayout.LEFT, 24, 0));
        loai.setOpaque(false);
        loai.add(rdMoi);
        loai.add(rdCu);

        nutTim.addActionListener(e -> timTheoCccd());
        oCccd.addActionListener(e -> {
            if (rdCu.isSelected()) timTheoCccd();
        });
        JPanel hangCccd = new JPanel(new BorderLayout(8, 0));
        hangCccd.setOpaque(false);
        hangCccd.add(oCccd, BorderLayout.CENTER);
        hangCccd.add(nutTim, BorderLayout.EAST);

        JPanel caNhan = new JPanel(new GridLayout(0, 1, 0, 8));
        caNhan.setOpaque(false);
        caNhan.add(loai);
        caNhan.add(hai(truong("CMND/CCCD *", hangCccd), truong("Họ và tên *", oTen)));
        caNhan.add(hai(truong("Ngày sinh * (dd/MM/yyyy)", oNgaySinh), truong("Giới tính", cbGioiTinh)));
        noi.add(taoThe("Thông tin bệnh nhân", caNhan));
        noi.add(Box.createVerticalStrut(12));

        JPanel lienHe = new JPanel(new GridLayout(0, 1, 0, 8));
        lienHe.setOpaque(false);
        lienHe.add(hai(truong("Số điện thoại *", oSdt), truong("Email", oEmail)));
        lienHe.add(hai(truong("Tỉnh/Thành phố *", cbTinh), truong("Phường/Xã/Đặc khu *", cbXa)));
        lienHe.add(truong("Số nhà/đường", oDiaChi));
        lienHe.add(hai(truong("Người liên hệ khẩn cấp", oTenLienHe), truong("SĐT người liên hệ", oSdtLienHe)));
        // Ô ghi chú nhiều dòng để riêng, kẻo GridLayout kéo cao tất cả các ô nhập còn lại.
        JPanel lienHeThe = new JPanel(new BorderLayout(0, 8));
        lienHeThe.setOpaque(false);
        lienHeThe.add(lienHe, BorderLayout.NORTH);
        lienHeThe.add(truong("Ghi chú hồ sơ", boc(oGhiChuBN)), BorderLayout.CENTER);
        noi.add(taoThe("Thông tin liên hệ", lienHeThe));
        noi.add(Box.createVerticalStrut(12));

        JPanel lich = new JPanel(new GridLayout(0, 1, 0, 8));
        lich.setOpaque(false);
        lich.add(truong("Bác sĩ *", cbBacSi));
        lich.add(hai(truong("Ngày hẹn * (dd/MM/yyyy)", oNgayHen), truong("Giờ hẹn *", cbGio)));
        JPanel lichThe = new JPanel(new BorderLayout(0, 8));
        lichThe.setOpaque(false);
        lichThe.add(lich, BorderLayout.NORTH);
        lichThe.add(truong("Ghi chú lịch hẹn", boc(oGhiChuLH)), BorderLayout.CENTER);
        noi.add(taoThe("Thông tin lịch hẹn", lichThe));

        JScrollPane cuon = new JScrollPane(noi);
        cuon.setBorder(null);
        cuon.getVerticalScrollBar().setUnitIncrement(18);
        return cuon;
    }

    private JPanel taoThe(String tieuDe, JComponent noiDung) {
        JPanel the = new JPanel(new BorderLayout(0, 10));
        the.setBackground(NEN_THE);
        the.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(VIEN),
                BorderFactory.createEmptyBorder(14, 16, 10, 16)));
        JLabel l = new JLabel(tieuDe);
        l.setFont(font(Font.BOLD, 16));
        l.setForeground(MAU_CHINH);
        the.add(l, BorderLayout.NORTH);
        the.add(noiDung, BorderLayout.CENTER);
        the.setAlignmentX(Component.LEFT_ALIGNMENT);
        return the;
    }

    private JPanel hai(JComponent trai, JComponent phai) {
        JPanel p = new JPanel(new GridLayout(1, 2, 14, 0));
        p.setOpaque(false);
        p.add(trai);
        p.add(phai);
        return p;
    }

    private JPanel taoChan() {
        JButton huy = nut("Hủy", true);
        JButton luu = nut("Tạo lịch hẹn", true);
        huy.addActionListener(e -> dispose());
        luu.addActionListener(e -> luu());
        JPanel p = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        p.setBackground(NEN_THE);
        p.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, VIEN));
        p.add(huy);
        p.add(luu);
        getRootPane().setDefaultButton(luu);
        return p;
    }

    // ===================== Chế độ bệnh nhân mới / cũ =====================

    /** Bệnh nhân cũ: chỉ ô CCCD được nhập, các ô còn lại hiện hồ sơ và bị khóa. */
    private void datCheDo(boolean cu) {
        benhNhanDaCo = null;
        xoaThongTin();
        oCccd.setText("");
        nutTim.setVisible(cu);
        khoaThongTin(cu);
        GiaoDien.focus(oCccd);
    }

    private void khoaThongTin(boolean khoa) {
        for (JTextField o : new JTextField[]{oTen, oSdt, oEmail, oDiaChi, oTenLienHe, oSdtLienHe}) {
            o.setEditable(!khoa);
        }
        oGhiChuBN.setEditable(!khoa);
        oNgaySinh.setEnabled(!khoa);
        cbGioiTinh.setEnabled(!khoa);
        cbTinh.setEnabled(!khoa);
        cbXa.setEnabled(!khoa);
        oCccd.setEditable(true);
    }

    private void xoaThongTin() {
        oTen.setText("");
        oNgaySinh.setText("");
        cbGioiTinh.setSelectedIndex(0);
        oSdt.setText("");
        oEmail.setText("");
        cbTinh.setSelectedIndex(0);
        oDiaChi.setText("");
        oTenLienHe.setText("");
        oSdtLienHe.setText("");
        oGhiChuBN.setText("");
    }

    private void napXa() {
        String tinh = (String) cbTinh.getSelectedItem();
        cbXa.removeAllItems();
        cbXa.addItem(CHON_XA);
        if (tinh == null || CHON_TINH.equals(tinh)) return;
        for (String xa : DanhMucDiaChi.danhSachXa(tinh)) cbXa.addItem(xa);
    }

    private void timTheoCccd() {
        String cccd = oCccd.getText().trim();
        if (cccd.isEmpty()) {
            sai(this, oCccd, "Vui lòng nhập số CMND/CCCD của bệnh nhân cũ.");
            return;
        }
        if (!kiemTraCccd(cccd)) {
            sai(this, oCccd, "CMND/CCCD phải gồm 9 chữ số (CMND cũ) hoặc 12 chữ số (CCCD).");
            return;
        }
        try {
            BenhNhan bn = benhNhanDao.findByCccd(cccd);
            if (bn == null) {
                benhNhanDaCo = null;
                xoaThongTin();
                sai(this, oCccd, "Không tìm thấy bệnh nhân có CMND/CCCD này.\n"
                        + "Nếu là bệnh nhân mới, hãy chọn \"Bệnh nhân mới\" và nhập đầy đủ thông tin.");
                return;
            }
            if (bn.getTrangThaiHoSo() != null && !LeTanBenhNhanDao.HOAT_DONG.equals(bn.getTrangThaiHoSo())) {
                benhNhanDaCo = null;
                xoaThongTin();
                sai(this, oCccd, "Hồ sơ bệnh nhân này đang ở trạng thái \"" + bn.getTrangThaiHoSo()
                        + "\", không thể tạo lịch hẹn.");
                return;
            }
            benhNhanDaCo = bn;
            hienHoSo(bn);
        } catch (Exception e) {
            baoLoi(this, e);
        }
    }

    private void hienHoSo(BenhNhan bn) {
        oTen.setText(nz(bn.getHoTen()));
        oNgaySinh.datNgay(bn.getNgaySinh());
        if (bn.getGioiTinh() != null) cbGioiTinh.setSelectedItem(bn.getGioiTinh().getNhan());
        oSdt.setText(nz(bn.getSdt()));
        oEmail.setText(nz(bn.getEmail()));
        String diaChi = nz(bn.getDiaChi());
        String tinh = DanhMucDiaChi.timTinh(diaChi);
        String xa = DanhMucDiaChi.timXa(diaChi, tinh);
        cbTinh.setSelectedIndex(0);
        if (!tinh.isEmpty()) cbTinh.setSelectedItem(tinh);
        if (!xa.isEmpty()) cbXa.setSelectedItem(xa);
        oDiaChi.setText(DanhMucDiaChi.phanChiTiet(diaChi, tinh, xa));
        oTenLienHe.setText(nz(bn.getTenNguoiLienHe()));
        oSdtLienHe.setText(nz(bn.getSdtNguoiLienHe()));
        oGhiChuBN.setText(nz(bn.getGhiChu()));
    }

    private static String nz(String s) {
        return s == null ? "" : s;
    }

    private void napBacSi() {
        try {
            for (BacSi bs : bacSiDao.findAll()) {
                if (LeTanBacSiDao.HOAT_DONG.equals(bs.getTrangThaiBacSi())) cbBacSi.addItem(bs);
            }
            if (cbBacSi.getItemCount() == 0) {
                JOptionPane.showMessageDialog(this, "Cần có ít nhất một bác sĩ đang hoạt động.",
                        "Thiếu dữ liệu", JOptionPane.WARNING_MESSAGE);
            }
        } catch (Exception e) {
            baoLoi(this, e);
        }
    }

    // ===================== Lưu =====================

    private void luu() {
        boolean cu = rdCu.isSelected();
        BenhNhan bn;
        if (cu) {
            if (benhNhanDaCo == null) {
                sai(this, oCccd, "Vui lòng nhập CMND/CCCD và bấm \"Tìm hồ sơ\" để chọn bệnh nhân cũ.");
                return;
            }
            bn = benhNhanDaCo;
        } else {
            bn = docBenhNhanMoi();
            if (bn == null) return;
        }

        BacSi bs = (BacSi) cbBacSi.getSelectedItem();
        if (bs == null) {
            sai(this, cbBacSi, "Vui lòng chọn bác sĩ cho lịch hẹn.");
            return;
        }
        if (!batBuoc(this, oNgayHen, "ngày hẹn")) return;
        LocalDate ngay;
        try {
            ngay = oNgayHen.layNgay();
        } catch (DateTimeParseException e) {
            sai(this, oNgayHen, "Ngày hẹn không đúng định dạng dd/MM/yyyy.");
            return;
        }
        String gioChu = (String) cbGio.getSelectedItem();
        if (gioChu == null || gioChu.isBlank()) {
            sai(this, cbGio, "Vui lòng chọn giờ hẹn.");
            return;
        }
        LocalDateTime ngayGio = ngay.atTime(LocalTime.parse(gioChu, GIO));
        if (ngayGio.isBefore(LocalDateTime.now())) {
            sai(this, oNgayHen, "Ngày giờ hẹn phải ở tương lai.");
            return;
        }

        try {
            if (!cu && bn.getMaBN() == null || !cu && bn.getMaBN() <= 0) {
                // Bệnh nhân mới: lưu hồ sơ vào danh sách bệnh nhân trước khi tạo lịch hẹn
                bn.setMaBN(benhNhanDao.them(bn));
                benhNhanDaCo = bn;
            }
            lichHenDao.tao(bn.getMaBN(), bs.getMaNV(), ngayGio, oGhiChuLH.getText().trim(), maTK);
            thongBao(this, "Đã tạo lịch hẹn cho " + bn.getHoTen() + " lúc " + ngayGio.format(NGAY_GIO) + ".");
            daLuu = true;
            dispose();
        } catch (Exception e) {
            baoLoi(this, e);
        }
    }

    /** Đọc và kiểm tra form hồ sơ bệnh nhân mới; trả về null nếu có lỗi (đã báo). */
    private BenhNhan docBenhNhanMoi() {
        // Nếu lần lưu trước đã tạo hồ sơ nhưng tạo lịch lỗi thì dùng lại hồ sơ đó
        if (benhNhanDaCo != null && benhNhanDaCo.getMaBN() != null && benhNhanDaCo.getMaBN() > 0) {
            return benhNhanDaCo;
        }
        if (!batBuoc(this, oTen, "họ và tên bệnh nhân")) return null;
        if (!batBuoc(this, oNgaySinh, "ngày sinh")) return null;
        if (!batBuoc(this, oSdt, "số điện thoại")) return null;
        if (!kiemTraHoTen(oTen.getText())) {
            sai(this, oTen, "Họ và tên chỉ được gồm chữ cái, không được chứa số hoặc ký hiệu.");
            return null;
        }
        LocalDate ngaySinh;
        try {
            ngaySinh = oNgaySinh.layNgay();
        } catch (DateTimeParseException e) {
            sai(this, oNgaySinh, "Ngày sinh không đúng định dạng dd/MM/yyyy.");
            return null;
        }
        if (!kiemTraNgaySinh(ngaySinh)) {
            sai(this, oNgaySinh, "Ngày sinh phải là một ngày trong quá khứ (sau 01/01/1900).");
            return null;
        }
        String sdt = oSdt.getText().trim();
        if (!kiemTraSoDienThoai(sdt)) {
            sai(this, oSdt, "Số điện thoại phải bắt đầu bằng 0 và gồm 10 hoặc 11 chữ số.");
            return null;
        }
        if (!batBuoc(this, oCccd, "số CMND/CCCD")) return null;
        String cccd = oCccd.getText().trim();
        if (!kiemTraCccd(cccd)) {
            sai(this, oCccd, "CMND/CCCD phải gồm 9 chữ số (CMND cũ) hoặc 12 chữ số (CCCD).");
            return null;
        }
        String sdtLh = oSdtLienHe.getText().trim();
        if (!sdtLh.isEmpty() && !kiemTraSoDienThoai(sdtLh)) {
            sai(this, oSdtLienHe, "Số điện thoại người liên hệ phải bắt đầu bằng 0 và gồm 10 hoặc 11 chữ số.");
            return null;
        }
        if (cbTinh.getSelectedIndex() <= 0) {
            sai(this, cbTinh, "Vui lòng chọn tỉnh/thành phố.");
            return null;
        }
        if (cbXa.getSelectedIndex() <= 0) {
            sai(this, cbXa, "Vui lòng chọn phường/xã/đặc khu.");
            return null;
        }

        BenhNhan bn = new BenhNhan();
        bn.setNgaySinh(ngaySinh);
        bn.setHoTen(oTen.getText().trim());
        bn.setGioiTinh(enums.gioitinh.tuDb((String) cbGioiTinh.getSelectedItem()));
        bn.setSdt(sdt);
        bn.setCccd(cccd);
        bn.setEmail(oEmail.getText().trim());
        bn.setDiaChi(DanhMucDiaChi.thanhChuoi((String) cbTinh.getSelectedItem(),
                (String) cbXa.getSelectedItem(), oDiaChi.getText()));
        bn.setTenNguoiLienHe(oTenLienHe.getText().trim());
        bn.setSdtNguoiLienHe(sdtLh);
        bn.setDiUng("");
        bn.setTienSuBenh("");
        bn.setGhiChu(oGhiChuBN.getText().trim());
        return bn;
    }
}