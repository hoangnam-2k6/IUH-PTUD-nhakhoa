package UI.LeTan;

import DAO.LeTanBacSiDao;
import DAO.LeTanBenhNhanDao;
import DAO.LeTanLichHenDao;
import Entity.BacSi;
import Entity.BenhNhan;
import Entity.LichHen;
import Entity.TaiKhoan;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

import static UI.LeTan.GiaoDien.*;

/** Hộp thoại tạo mới / chỉnh sửa lịch hẹn. */
public class LichHenDialog extends JDialog {
    private final LeTanLichHenDao lichHenDao = new LeTanLichHenDao();
    private final LeTanBenhNhanDao benhNhanDao = new LeTanBenhNhanDao();
    private final LeTanBacSiDao bacSiDao = new LeTanBacSiDao();

    private final LichHen lichHen;      // null = tạo mới
    private final Integer maTK;
    private boolean daLuu;

    private static final DateTimeFormatter GIO = DateTimeFormatter.ofPattern("HH:mm");

    private final JComboBox<BenhNhan> cbBenhNhan = new JComboBox<>();
    private final JComboBox<BacSi> cbBacSi = new JComboBox<>();
    private final ONgay oNgay = new ONgay();
    private final JComboBox<String> cbGio = new JComboBox<>();
    private final JTextArea oGhiChu = taoOVanBan(3);

    private LichHenDialog(Component cha, LichHen lichHen, TaiKhoan taiKhoan) {
        super(cha == null ? null : SwingUtilities.getWindowAncestor(cha),
                lichHen == null ? "Tạo lịch hẹn mới" : "Sửa lịch hẹn " + String.format("LH%03d", lichHen.getMaLH()),
                ModalityType.APPLICATION_MODAL);
        this.lichHen = lichHen;
        this.maTK = taiKhoan == null ? null : taiKhoan.getMaTK();

        for (int h = 7; h <= 20; h++) {
            cbGio.addItem(String.format("%02d:00", h));
            cbGio.addItem(String.format("%02d:30", h));
        }
        kieuCombo(cbGio);
        setLayout(new BorderLayout());
        getContentPane().setBackground(NEN_THE);
        add(taoNoiDung(), BorderLayout.CENTER);
        add(taoChan(), BorderLayout.SOUTH);
        napDuLieu();
        setSize(620, 640);
        setMinimumSize(new Dimension(540, 580));
        setResizable(true);
        setLocationRelativeTo(cha);
    }

    public static boolean taoMoi(Component cha, TaiKhoan taiKhoan) {
        // Tạo mới dùng form riêng: bệnh nhân mới nhập hồ sơ đầy đủ, bệnh nhân cũ tìm theo CCCD.
        return TaoLichHenDialog.hienThi(cha, taiKhoan);
    }

    public static boolean sua(Component cha, LichHen lichHen) {
        if (lichHen == null) return false;
        LichHenDialog d = new LichHenDialog(cha, lichHen, null);
        d.setVisible(true);
        return d.daLuu;
    }

    private JComponent taoNoiDung() {
        JPanel noi = new JPanel(new GridBagLayout());
        noi.setBackground(NEN_THE);
        noi.setBorder(BorderFactory.createEmptyBorder(16, 20, 12, 20));

        // Đồng bộ kích thước các ô nhập.
        cbBenhNhan.setPreferredSize(new Dimension(200, 38));
        cbBacSi.setPreferredSize(new Dimension(200, 38));
        oNgay.setPreferredSize(new Dimension(200, 38));

        cbBenhNhan.setMinimumSize(new Dimension(0, 38));
        cbBacSi.setMinimumSize(new Dimension(0, 38));
        oNgay.setMinimumSize(new Dimension(0, 38));

        hienThiTen(cbBenhNhan, bn -> "BN" + bn.getMaBN() + " — " + bn.getHoTen());
        hienThiTen(cbBacSi, bs -> "BS" + bs.getMaNV() + " — " + bs.getHoTen());
        cbBenhNhan.setMaximumRowCount(8);
        cbBacSi.setMaximumRowCount(8);

        oNgay.setToolTipText("dd/MM/yyyy HH:mm");

        // Chỉ cuộn bên trong ô ghi chú khi nội dung quá dài.
        oGhiChu.setRows(3);
        oGhiChu.setLineWrap(true);
        oGhiChu.setWrapStyleWord(true);

        JScrollPane cuonGhiChu = new JScrollPane(oGhiChu);
        cuonGhiChu.setPreferredSize(new Dimension(200, 92));
        cuonGhiChu.setMinimumSize(new Dimension(0, 92));
        cuonGhiChu.setHorizontalScrollBarPolicy(
            ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER
        );

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = 0;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.NORTHWEST;

        // Tiêu đề nằm bên trái.
        JLabel tieuDe = new JLabel("THÔNG TIN LỊCH HẸN");
        tieuDe.setForeground(MAU_CHINH);

        c.insets = new Insets(0, 0, 18, 0);
        noi.add(tieuDe, c);

        String[] tenTruong = {
            "Bệnh nhân *",
            "Bác sĩ *",
            "Ngày hẹn * (dd/MM/yyyy)",
            "Giờ hẹn *",
            "Ghi chú"
        };

        JComponent[] oNhap = {
            cbBenhNhan,
            cbBacSi,
            oNgay,
            cbGio,
            cuonGhiChu
        };

        // Tạo các dòng nhập liệu cùng chiều rộng.
        for (int i = 0; i < tenTruong.length; i++) {
            JLabel nhan = new JLabel(tenTruong[i]);

            c.gridy++;
            c.insets = new Insets(0, 0, 6, 0);
            noi.add(nhan, c);

            c.gridy++;
            c.insets = new Insets(0, 0, 13, 0);
            noi.add(oNhap[i], c);
        }

        // Gợi ý bên dưới, tự động xuống dòng.
        JTextArea goiY = new JTextArea(
            "Bác sĩ cần cách lịch hẹn trước đó ít nhất 30 phút. "
            + "Lịch mới tạo ở trạng thái \"Chờ xác nhận\"."
        );

        goiY.setForeground(new Color(100, 116, 139));
        goiY.setBackground(NEN_THE);
        goiY.setEditable(false);
        goiY.setFocusable(false);
        goiY.setLineWrap(true);
        goiY.setWrapStyleWord(true);
        goiY.setRows(2);

        c.gridy++;
        c.insets = new Insets(2, 0, 0, 0);
        noi.add(goiY, c);

        // Đẩy toàn bộ nội dung lên phía trên.
        c.gridy++;
        c.weighty = 1;
        c.fill = GridBagConstraints.BOTH;
        noi.add(Box.createVerticalGlue(), c);
        return noi;
    }

    private JPanel hai(JComponent trai, JComponent phai) {
        JPanel p = new JPanel(new GridLayout(1, 2, 12, 0));
        p.setOpaque(false);
        p.add(trai);
        p.add(phai);
        return p;
    }

    private JPanel taoChan() {
        JButton huy = nut("Hủy", true);
        JButton luu = nut(lichHen == null ? "Tạo lịch hẹn" : "Lưu thay đổi", true);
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

    private void napDuLieu() {
        try {
            List<BenhNhan> dsBenhNhan = new ArrayList<>();
            for (BenhNhan bn : benhNhanDao.findAll()) {
                if (DAO.LeTanBenhNhanDao.HOAT_DONG.equals(bn.getTrangThaiHoSo()) || (lichHen != null && java.util.Objects.equals(bn.getMaBN(), lichHen.getBenhNhan().getMaBN()))) {
                    dsBenhNhan.add(bn);
                }
            }
            for (BenhNhan bn : dsBenhNhan) cbBenhNhan.addItem(bn);

            List<BacSi> dsBacSi = new ArrayList<>();
            for (BacSi bs : bacSiDao.findAll()) {
                if (DAO.LeTanBacSiDao.HOAT_DONG.equals(bs.getTrangThaiBacSi()) || (lichHen != null && java.util.Objects.equals(bs.getMaNV(), lichHen.getBacSi().getMaNV()))) {
                    dsBacSi.add(bs);
                }
            }
            for (BacSi bs : dsBacSi) cbBacSi.addItem(bs);

            if (dsBenhNhan.isEmpty() || dsBacSi.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Cần có ít nhất một bệnh nhân đang hoạt động và một bác sĩ đang hoạt động.",
                        "Thiếu dữ liệu", JOptionPane.WARNING_MESSAGE);
            }
        } catch (Exception e) {
            baoLoi(this, e);
        }

        if (lichHen == null) {
            oNgay.datNgay(LocalDate.now().plusDays(1));
            cbGio.setSelectedItem("09:00");
            return;
        }

        // Khi sửa, không cho đổi bệnh nhân của lịch hẹn.
        cbBenhNhan.setEnabled(false);

        LocalDateTime ngayGio = lichHen.getNgayGio();
        if (ngayGio != null) {
            oNgay.datNgay(ngayGio.toLocalDate());
            chonGio(ngayGio.toLocalTime());
        }
        oGhiChu.setText(lichHen.getGhiChu() == null ? "" : lichHen.getGhiChu());
        for (int i = 0; i < cbBenhNhan.getItemCount(); i++) {
            if (java.util.Objects.equals(cbBenhNhan.getItemAt(i).getMaBN(), lichHen.getBenhNhan().getMaBN())) {
                cbBenhNhan.setSelectedIndex(i);
                break;
            }
        }
        for (int i = 0; i < cbBacSi.getItemCount(); i++) {
            if (java.util.Objects.equals(cbBacSi.getItemAt(i).getMaNV(), lichHen.getBacSi().getMaNV())) {
                cbBacSi.setSelectedIndex(i);
                break;
            }
        }
    }

    /** Chọn giờ có sẵn trong combobox; nếu chưa có (dữ liệu cũ) thì thêm vào. */
    private void chonGio(LocalTime gio) {
        String chu = gio.format(GIO);
        for (int i = 0; i < cbGio.getItemCount(); i++) {
            if (chu.equals(cbGio.getItemAt(i))) {
                cbGio.setSelectedIndex(i);
                return;
            }
        }
        cbGio.addItem(chu);
        cbGio.setSelectedItem(chu);
    }

    private void luu() {
        BenhNhan bn = (BenhNhan) cbBenhNhan.getSelectedItem();
        BacSi bs = (BacSi) cbBacSi.getSelectedItem();
        if (bn == null) {
            sai(this, cbBenhNhan, "Vui lòng chọn bệnh nhân cho lịch hẹn.");
            return;
        }
        if (bs == null) {
            sai(this, cbBacSi, "Vui lòng chọn bác sĩ cho lịch hẹn.");
            return;
        }
        if (!batBuoc(this, oNgay, "ngày hẹn")) return;

        LocalDate ngay;
        try {
            ngay = oNgay.layNgay();
        } catch (DateTimeParseException e) {
            sai(this, oNgay, "Ngày hẹn không đúng định dạng dd/MM/yyyy.");
            return;
        }
        String gioChu = (String) cbGio.getSelectedItem();
        if (gioChu == null || gioChu.isBlank()) {
            sai(this, cbGio, "Vui lòng chọn giờ hẹn.");
            return;
        }
        LocalDateTime ngayGio = ngay.atTime(LocalTime.parse(gioChu, GIO));
        if (ngayGio.isBefore(LocalDateTime.now())) {
            sai(this, oNgay, "Ngày giờ hẹn phải ở tương lai.");
            return;
        }

        try {
            if (lichHen == null) {
                lichHenDao.tao(bn.getMaBN(), bs.getMaNV(), ngayGio, oGhiChu.getText().trim(), maTK);
                thongBao(this, "Đã tạo lịch hẹn cho " + bn.getHoTen()
                        + " lúc " + ngayGio.format(NGAY_GIO) + ".");
            } else {
                // Giữ nguyên bệnh nhân gốc của lịch hẹn khi sửa.
                lichHenDao.capNhat(lichHen.getMaLH(), lichHen.getBenhNhan().getMaBN(), bs.getMaNV(), ngayGio,
                        oGhiChu.getText().trim());
                thongBao(this, "Đã cập nhật lịch hẹn.");
            }
            daLuu = true;
            dispose();
        } catch (Exception e) {
            baoLoi(this, e);
        }
    }
}