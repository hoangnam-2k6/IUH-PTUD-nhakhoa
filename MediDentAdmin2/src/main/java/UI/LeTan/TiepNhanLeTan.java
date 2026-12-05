package UI.LeTan;

import DAO.LeTanBenhNhanDao;
import DAO.LeTanLichHenDao;
import DAO.LeTanPhieuKhamDao;
import DAO.LeTanPhongKhamDao;
import Entity.BenhNhan;
import Entity.LichHen;
import Entity.PhieuKham;
import Entity.PhongKham;
import Entity.TaiKhoan;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static UI.LeTan.GiaoDien.*;

/** Trang "Tiếp Nhận": chọn hồ sơ bệnh nhân có sẵn, chọn phòng (bác sĩ cố định theo phòng), nhập lý do, cấp số thứ tự. */
public class TiepNhanLeTan extends JPanel {
    private final LeTanBenhNhanDao benhNhanDao = new LeTanBenhNhanDao();
    private final LeTanPhongKhamDao phongDao = new LeTanPhongKhamDao();
    private final LeTanPhieuKhamDao phieuKhamDao = new LeTanPhieuKhamDao();
    private final LeTanLichHenDao lichHenDao = new LeTanLichHenDao();

    private final GiaoDien.OTimKiem oTim = new GiaoDien.OTimKiem();
    private final JLabel lblKetQuaTim = new JLabel("Chưa hiển thị bệnh nhân.", SwingConstants.CENTER);
    private final DefaultListModel<BenhNhan> modelBN = new DefaultListModel<>();
    private final JList<BenhNhan> listBN = new JList<>(modelBN);
    private final JLabel lblBenhNhan = new JLabel("Chưa chọn bệnh nhân.");
    private final JLabel lblCanhBao = new JLabel(" ");
    private final JComboBox<PhongKham> cbPhong = new JComboBox<>();
    private final JTextField oBacSi = taoOText();
    private final JTextArea oLyDo = taoOVanBan(6);
    private final JTextArea oGhiChu = taoOVanBan(6);
    private final JButton nutTiepNhan = nut("Tiếp nhận", true);
    private final JButton nutLamMoi = nut("Làm mới", false);
    private final JButton nutXem = nut("Xem phiếu tiếp nhận", false);
    private final JButton nutIn = nut("In phiếu tiếp nhận", false);

    private final Map<Integer, Integer> soBNTheoPhong = new HashMap<>();
    private boolean dangNap;              // tránh sự kiện combo khi đang nạp lại danh sách phòng
    private String[] bacSiPhong;          // {MaBS, HoTen} của phòng đang chọn
    private PhieuKham phieuVuaTao;        // dùng cho Xem / In
    private BenhNhan benhNhanVuaTao;
    private String lyDoVuaTao;
    private String bacSiVuaTao;

    public TiepNhanLeTan(TaiKhoan taiKhoan) {
        setLayout(new BorderLayout(0, 8));
        setBackground(NEN_APP);
        setBorder(BorderFactory.createEmptyBorder(18, 26, 22, 26));

        JPanel tieuDe = tieuDeTrang("TIẾP NHẬN BỆNH NHÂN");
        tieuDe.getComponent(0).setForeground(CHU_CHINH);
        add(tieuDe, BorderLayout.NORTH);

        JSplitPane chia = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, taoCotTrai(), taoCotPhai());
        chia.setDividerLocation(460);
        chia.setBorder(BorderFactory.createLineBorder(VIEN));
        add(chia, BorderLayout.CENTER);

        taoLaiDanhSachPhong();
        capNhatNut();
    }

    // ===================== Giao diện =====================

    private JPanel taoCotTrai() {
        JPanel p = new JPanel(new BorderLayout(0, 10));
        p.setBackground(NEN_THE);
        p.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        JLabel tieuDe = new JLabel("1. Chọn bệnh nhân");
        tieuDe.setFont(font(Font.BOLD, 17));
        tieuDe.setForeground(CHU_CHINH);

        oTim.datGoiY("BN003 / Nguyễn Văn A / SĐT");
        oTim.setPreferredSize(new Dimension(230, 40));
        oTim.addActionListener(e -> timBenhNhan());
        JButton nutTim = nut("Tìm kiếm bệnh nhân", true);
        nutTim.addActionListener(e -> timBenhNhan());
        JButton nutThem = nut("Thêm bệnh nhân", false);
        nutThem.setToolTipText("Tạo hồ sơ bệnh nhân mới rồi tiếp nhận luôn hồ sơ đó.");
        nutThem.addActionListener(e -> themBenhNhan());

        // Hàng 1: ô tìm kiếm co giãn + nút tìm; hàng 2: nút thêm bệnh nhân (không bị cắt khi cột hẹp)
        JPanel hang1 = new JPanel(new BorderLayout(8, 0));
        hang1.setOpaque(false);
        hang1.add(oTim, BorderLayout.CENTER);
        hang1.add(nutTim, BorderLayout.EAST);
        nutThem.setPreferredSize(new Dimension(nutThem.getPreferredSize().width, 40));
        JPanel hang2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        hang2.setOpaque(false);
        hang2.add(nutThem);
        JPanel hangTim = new JPanel(new BorderLayout(0, 8));
        hangTim.setOpaque(false);
        hangTim.add(hang1, BorderLayout.NORTH);
        hangTim.add(hang2, BorderLayout.CENTER);

        lblKetQuaTim.setFont(font(Font.PLAIN, 12));
        lblKetQuaTim.setForeground(CHU_PHU);

        listBN.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listBN.setFixedCellHeight(46);
        listBN.setCellRenderer((l, bn, i, chon, focus) -> {
            JPanel o = new JPanel(new GridLayout(2, 1));
            o.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
            o.setBackground(chon ? MAU_CHINH_NHAT : NEN_THE);
            JLabel d1 = new JLabel(bn.getHoTen());
            d1.setFont(font(Font.BOLD, 13));
            d1.setForeground(CHU_CHINH);
            JLabel d2 = new JLabel(String.format("BN%03d%s%s", bn.getMaBN(),
                    bn.getSdt() == null || bn.getSdt().isBlank() ? "" : "  ·  " + bn.getSdt(),
                    bn.getNgaySinh() == null ? "" : "  ·  " + bn.getNgaySinh().format(NGAY)));
            d2.setFont(font(Font.PLAIN, 11));
            d2.setForeground(CHU_PHU);
            o.add(d1);
            o.add(d2);
            return o;
        });
        listBN.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) khiChonBenhNhan();
        });
        JScrollPane cuon = new JScrollPane(listBN);
        cuon.setBorder(BorderFactory.createLineBorder(VIEN));

        JPanel tren = new JPanel(new BorderLayout(0, 6));
        tren.setOpaque(false);
        tren.add(tieuDe, BorderLayout.NORTH);
        tren.add(hangTim, BorderLayout.CENTER);
        tren.add(lblKetQuaTim, BorderLayout.SOUTH);
        p.add(tren, BorderLayout.NORTH);
        p.add(cuon, BorderLayout.CENTER);
        return p;
    }

    private JPanel taoCotPhai() {
        JPanel p = new JPanel(new BorderLayout(0, 10));
        p.setBackground(NEN_THE);
        p.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        JLabel tieuDe = new JLabel("2. Thông tin tiếp nhận");
        tieuDe.setFont(font(Font.BOLD, 17));
        tieuDe.setForeground(CHU_CHINH);
        p.add(tieuDe, BorderLayout.NORTH);

        lblBenhNhan.setFont(font(Font.PLAIN, 13));
        lblBenhNhan.setForeground(CHU_PHU);
        lblBenhNhan.setBorder(BorderFactory.createEmptyBorder(10, 12, 4, 12));
        lblBenhNhan.setOpaque(true);
        lblBenhNhan.setBackground(NEN_APP);
        lblCanhBao.setFont(font(Font.BOLD, 11));
        lblCanhBao.setBorder(BorderFactory.createEmptyBorder(0, 12, 8, 12));
        lblCanhBao.setOpaque(true);
        lblCanhBao.setBackground(NEN_APP);
        JPanel thongTin = new JPanel(new BorderLayout());
        thongTin.setOpaque(false);
        thongTin.add(lblBenhNhan, BorderLayout.NORTH);
        thongTin.add(lblCanhBao, BorderLayout.CENTER);

        GiaoDien.kieuCombo(cbPhong);
        cbPhong.setRenderer((l, v, i, chon, focus) -> {
            JLabel o = new JLabel(v == null ? "— Chọn phòng khám —" : tenPhongKemSoLuong(v));
            o.setOpaque(true);
            o.setFont(font(Font.PLAIN, 13));
            o.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
            o.setForeground(v == null ? CHU_PHU : CHU_CHINH);
            o.setBackground(chon ? MAU_CHINH_NHAT : NEN_THE);
            return o;
        });
        cbPhong.addActionListener(e -> {
            if (!dangNap) khiChonPhong();
        });
        oBacSi.setEditable(false);
        oBacSi.setBackground(NEN_APP);

        JPanel hangPhong = new JPanel(new GridLayout(1, 2, 16, 0));
        hangPhong.setOpaque(false);
        hangPhong.add(truong("Phòng khám *", cbPhong));
        hangPhong.add(truong("Bác sĩ phụ trách (cố định) *", oBacSi));

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0; g.fill = GridBagConstraints.BOTH; g.weightx = 1; g.insets = new Insets(0, 0, 10, 0);
        g.gridy = 0; g.weighty = 0; form.add(thongTin, g);
        g.gridy = 1; form.add(hangPhong, g);
        g.gridy = 2; g.weighty = 1; form.add(truong("Lý do đến khám *", boc(oLyDo)), g);
        g.gridy = 3; form.add(truong("Ghi chú tiếp nhận", boc(oGhiChu)), g);
        p.add(form, BorderLayout.CENTER);

        nutTiepNhan.addActionListener(e -> tiepNhan());
        nutLamMoi.addActionListener(e -> lamMoi());
        nutXem.addActionListener(e -> xemPhieu());
        nutIn.addActionListener(e -> inPhieu());
        JPanel chan = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        chan.setOpaque(false);
        chan.add(nutTiepNhan);
        chan.add(nutLamMoi);
        chan.add(nutXem);
        chan.add(nutIn);
        p.add(chan, BorderLayout.SOUTH);
        return p;
    }

    private String tenPhongKemSoLuong(PhongKham ph) {
        int daDung = soBNTheoPhong.getOrDefault(ph.getMaPhong(), 0);
        int sucChua = ph.getSucChua() == null || ph.getSucChua() <= 0
                ? LeTanPhieuKhamDao.TOI_DA_MOI_PHONG : ph.getSucChua();
        return ph.getTenPhong() + " (" + daDung + "/" + sucChua + ")";
    }

    // ===================== Xử lý =====================

    /** Nạp lại danh sách phòng kèm số bệnh nhân đã nhận hôm nay. */
    private void taoLaiDanhSachPhong() {
        dangNap = true;
        try {
            soBNTheoPhong.clear();
            cbPhong.removeAllItems();
            cbPhong.addItem(null);
            for (PhongKham ph : phongDao.findDangHoatDong()) {
                soBNTheoPhong.put(ph.getMaPhong(), phongDao.demBenhNhanTrongPhong(ph.getMaPhong(), LocalDate.now()));
                cbPhong.addItem(ph);
            }
        } catch (Exception e) {
            GiaoDien.baoLoi(this, e);
        } finally {
            dangNap = false;
        }
        khiChonPhong();
    }

    /** Mở form thêm hồ sơ; lưu xong thì chọn luôn hồ sơ vừa tạo để tiếp nhận. */
    private void themBenhNhan() {
        if (!BenhNhanDialog.hienThi(this, null)) return;
        try {
            BenhNhan moiNhat = null;   // hồ sơ vừa tạo có mã lớn nhất
            for (BenhNhan bn : benhNhanDao.findAll()) {
                if (moiNhat == null || bn.getMaBN() > moiNhat.getMaBN()) moiNhat = bn;
            }
            if (moiNhat == null) return;
            oTim.setText("");
            modelBN.clear();
            modelBN.addElement(moiNhat);
            listBN.setSelectedValue(moiNhat, true);
            lblKetQuaTim.setText(String.format("Đã thêm hồ sơ BN%03d - %s. Sẵn sàng tiếp nhận.",
                    moiNhat.getMaBN(), moiNhat.getHoTen()));
        } catch (Exception e) {
            GiaoDien.baoLoi(this, e);
        }
    }

    /** Tìm hồ sơ đang hoạt động; ẩn những hồ sơ đã có phiếu hôm nay (hệ thống chỉ cấp một số mỗi ngày). */
    private void timBenhNhan() {
        try {
            Set<Integer> daCoPhieu = new HashSet<>();
            for (PhieuKham pk : phieuKhamDao.findTheoNgay(LocalDate.now())) {
                if (!LeTanPhieuKhamDao.DA_HUY.equals(pk.getTrangThai())) daCoPhieu.add(pk.getBenhNhan().getMaBN());
            }
            modelBN.clear();
            int an = 0;
            for (BenhNhan bn : benhNhanDao.search(oTim.getText())) {
                if (!LeTanBenhNhanDao.HOAT_DONG.equals(bn.getTrangThaiHoSo())) continue;
                if (daCoPhieu.contains(bn.getMaBN())) { an++; continue; }
                modelBN.addElement(bn);
            }
            String ketQua = modelBN.isEmpty() ? "Không tìm thấy hồ sơ nào có thể tiếp nhận."
                    : "Tìm thấy " + modelBN.size() + " hồ sơ có thể tiếp nhận.";
            if (an > 0) ketQua += " (" + an + " hồ sơ đã có phiếu hôm nay nên được ẩn)";
            lblKetQuaTim.setText(ketQua);
        } catch (Exception e) {
            GiaoDien.baoLoi(this, e);
        }
    }

    private BenhNhan benhNhanDangChon;   // để biết khi nào người dùng chuyển sang bệnh nhân khác

    private void khiChonBenhNhan() {
        BenhNhan bn = listBN.getSelectedValue();
        // Chuyển sang bệnh nhân khác (hoặc bỏ chọn): xóa thông tin tiếp nhận đã nhập cho bệnh nhân trước
        if (bn != benhNhanDangChon) {
            benhNhanDangChon = bn;
            cbPhong.setSelectedIndex(0);
            oLyDo.setText("");
            oGhiChu.setText("");
        }
        if (bn == null) {
            lblBenhNhan.setText("Chưa chọn bệnh nhân.");
            lblCanhBao.setText(" ");
        } else {
            Integer tuoi = LeTanBenhNhanDao.tuoi(bn);
            String diUng = bn.getDiUng() == null || bn.getDiUng().isBlank() ? "" : "  ·  Dị ứng: " + bn.getDiUng();
            lblBenhNhan.setText(String.format("BN%03d  ·  %s%s%s%s", bn.getMaBN(), bn.getHoTen(),
                    tuoi == null ? "" : "  ·  " + tuoi + " tuổi",
                    bn.getSdt() == null || bn.getSdt().isBlank() ? "" : "  ·  " + bn.getSdt(), diUng));
            String loi = loiLichHen(bn);
            lblCanhBao.setForeground(loi == null ? THANH_CONG : CANH_BAO);
            lblCanhBao.setText(loi == null ? "Sẵn sàng tiếp nhận." : loi);
            if (cbPhong.getSelectedItem() == null) chonPhongItNhat();
        }
        capNhatNut();
    }

    /** Tự chọn phòng đang có ít bệnh nhân nhất. */
    private void chonPhongItNhat() {
        PhongKham itNhat = null;
        int soItNhat = Integer.MAX_VALUE;
        for (int i = 1; i < cbPhong.getItemCount(); i++) {
            PhongKham ph = cbPhong.getItemAt(i);
            int so = soBNTheoPhong.getOrDefault(ph.getMaPhong(), 0);
            if (so < soItNhat) { soItNhat = so; itNhat = ph; }
        }
        if (itNhat != null) cbPhong.setSelectedItem(itNhat);
    }

    /** Có lịch hẹn còn hiệu lực ở ngày khác (không phải hôm nay) thì không tiếp nhận hôm nay. */
    private String loiLichHen(BenhNhan bn) {
        try {
            LocalDate homNay = LocalDate.now();
            LichHen ganNhat = null;
            for (LichHen lh : lichHenDao.findByBenhNhan(bn.getMaBN())) {
                if (lh.getNgayGio() == null || lh.getTrangThai() == null) continue;
                String tt = lh.getTrangThai().toString();
                if (!LeTanLichHenDao.CHO_XAC_NHAN.equals(tt) && !LeTanLichHenDao.DA_XAC_NHAN.equals(tt)) continue;
                if (homNay.equals(lh.getNgayGio().toLocalDate())) return null;
                if (ganNhat == null || Math.abs(ChronoUnit.DAYS.between(homNay, lh.getNgayGio().toLocalDate()))
                        < Math.abs(ChronoUnit.DAYS.between(homNay, ganNhat.getNgayGio().toLocalDate()))) {
                    ganNhat = lh;
                }
            }
            return ganNhat == null ? null : "Bệnh nhân có lịch hẹn " + ganNhat.getNgayGio().format(NGAY_GIO)
                    + ". Chỉ tiếp nhận đúng ngày có lịch hẹn.";
        } catch (Exception e) {
            return null;
        }
    }

    private void khiChonPhong() {
        PhongKham ph = (PhongKham) cbPhong.getSelectedItem();
        bacSiPhong = null;
        oBacSi.setText("");
        if (ph != null) {
            try {
                bacSiPhong = phongDao.bacSiCuaPhong(ph.getMaPhong());
            } catch (Exception e) {
                GiaoDien.baoLoi(this, e);
            }
            oBacSi.setText(bacSiPhong == null ? "— Chưa có bác sĩ cố định —" : bacSiPhong[1]);
        }
    }

    private void tiepNhan() {
        BenhNhan bn = listBN.getSelectedValue();
        PhongKham ph = (PhongKham) cbPhong.getSelectedItem();
        String lyDo = oLyDo.getText().trim();
        if (bn == null) { GiaoDien.thongBao(this, "Vui lòng chọn hồ sơ bệnh nhân có sẵn."); return; }
        if (ph == null) { GiaoDien.thongBao(this, "Vui lòng chọn phòng khám."); return; }
        if (bacSiPhong == null) { GiaoDien.thongBao(this, "Phòng này chưa có bác sĩ cố định. Hãy chọn phòng khác."); return; }
        if (lyDo.isEmpty()) { GiaoDien.thongBao(this, "Vui lòng nhập lý do đến khám."); oLyDo.requestFocusInWindow(); return; }
        String loi = loiLichHen(bn);
        if (loi != null) { GiaoDien.thongBao(this, loi); return; }

        try {
            PhieuKham pk = phieuKhamDao.tiepNhan(bn.getMaBN(), ph.getMaPhong(),
                    Integer.parseInt(bacSiPhong[0]), lyDo, oGhiChu.getText().trim());
            phieuVuaTao = phieuKhamDao.findById(pk.getMaPK());
            benhNhanVuaTao = bn;
            lyDoVuaTao = lyDo;
            bacSiVuaTao = bacSiPhong[1];
            GiaoDien.thongBao(this, String.format("Tiếp nhận thành công!%nMã phiếu: PK%03d%nSố thứ tự: %d%nBệnh nhân: BN%03d - %s%nPhòng: %s%nBác sĩ: %s",
                    pk.getMaPK(), pk.getSoThuTu(), bn.getMaBN(), bn.getHoTen(), ph.getTenPhong(), bacSiVuaTao));
            modelBN.removeElement(bn);        // hồ sơ đã có phiếu hôm nay nên ẩn khỏi danh sách
            xoaForm();
            taoLaiDanhSachPhong();            // cập nhật số bệnh nhân trong phòng
            inPhieu();                        // tiếp nhận xong in phiếu tiếp nhận ngay
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Không thể tiếp nhận", JOptionPane.WARNING_MESSAGE);
        } catch (Exception e) {
            GiaoDien.baoLoi(this, e);
        }
        capNhatNut();
    }

    private void xemPhieu() {
        if (phieuVuaTao == null) return;
        PhieuKham pk = phieuVuaTao;
        BenhNhan bn = benhNhanVuaTao;
        JPanel luoi = new JPanel(new GridBagLayout());
        luoi.setBackground(NEN_THE);
        luoi.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));
        String[][] dong = {
                {"THÔNG TIN BỆNH NHÂN", null},
                {"Mã bệnh nhân", String.format("BN%03d", bn.getMaBN())},
                {"Họ và tên", bn.getHoTen()},
                {"Ngày sinh", bn.getNgaySinh() == null ? "—" : bn.getNgaySinh().format(NGAY)},
                {"Số điện thoại", bn.getSdt() == null || bn.getSdt().isBlank() ? "—" : bn.getSdt()},
                {"Địa chỉ", bn.getDiaChi() == null || bn.getDiaChi().isBlank() ? "—" : bn.getDiaChi()},
                {"THÔNG TIN TIẾP NHẬN", null},
                {"Mã phiếu / Số thứ tự", String.format("PK%03d  /  %d", pk.getMaPK(), pk.getSoThuTu())},
                {"Ngày tiếp nhận", pk.getNgayKham() == null ? "—" : pk.getNgayKham().format(NGAY)},
                {"Phòng khám", pk.getPhongKham() == null ? "—" : pk.getPhongKham().getTenPhong()},
                {"Bác sĩ phụ trách", bacSiVuaTao},
                {"Trạng thái", pk.getTrangThai()},
                {"Lý do đến khám", lyDoVuaTao},
                {"Ghi chú", pk.getGhiChu() == null || pk.getGhiChu().isBlank() ? "—" : pk.getGhiChu()}
        };
        GridBagConstraints g = new GridBagConstraints();
        g.anchor = GridBagConstraints.NORTHWEST;
        g.insets = new Insets(3, 0, 3, 14);
        for (int i = 0; i < dong.length; i++) {
            g.gridy = i;
            if (dong[i][1] == null) {
                JLabel muc = new JLabel(dong[i][0]);
                muc.setFont(font(Font.BOLD, 12));
                muc.setForeground(MAU_CHINH_DAM);
                g.gridx = 0; g.gridwidth = 2; g.insets = new Insets(i == 0 ? 0 : 12, 0, 4, 0);
                luoi.add(muc, g);
                g.gridwidth = 1; g.insets = new Insets(3, 0, 3, 14);
                continue;
            }
            JLabel nhan = new JLabel(dong[i][0]);
            nhan.setFont(font(Font.BOLD, 12));
            nhan.setForeground(CHU_PHU);
            JLabel giaTri = new JLabel("<html><div style='width:300px'>" + dong[i][1].replace("&", "&amp;")
                    .replace("<", "&lt;").replace("\n", "<br>") + "</div></html>");
            giaTri.setFont(font(Font.PLAIN, 13));
            giaTri.setForeground(CHU_CHINH);
            g.gridx = 0; luoi.add(nhan, g);
            g.gridx = 1; luoi.add(giaTri, g);
        }
        JOptionPane.showMessageDialog(this, new JScrollPane(luoi), "Phiếu tiếp nhận " + String.format("PK%03d", pk.getMaPK()),
                JOptionPane.PLAIN_MESSAGE);
    }

    private void inPhieu() {
        if (phieuVuaTao == null) return;
        try {
            XuatWordLeTan.xuatPhieuTiepNhan(this, phieuVuaTao, benhNhanDao.findById(benhNhanVuaTao.getMaBN()),
                    lyDoVuaTao, bacSiVuaTao);
        } catch (Exception e) {
            GiaoDien.baoLoi(this, e);
        }
    }

    private void xoaForm() {
        listBN.clearSelection();
        cbPhong.setSelectedIndex(0);
        oLyDo.setText("");
        oGhiChu.setText("");
        lblCanhBao.setText(" ");
    }

    /** Đưa trang về trạng thái ban đầu (cũng là việc của nút "Tải lại" trên thanh trên). */
    private void lamMoi() {
        oTim.setText("");
        modelBN.clear();
        lblKetQuaTim.setText("Chưa hiển thị bệnh nhân.");
        xoaForm();
        taoLaiDanhSachPhong();
        phieuVuaTao = null;
        benhNhanVuaTao = null;
        lyDoVuaTao = null;
        bacSiVuaTao = null;
        capNhatNut();
    }

    private void capNhatNut() {
        nutXem.setEnabled(phieuVuaTao != null);
        nutIn.setEnabled(phieuVuaTao != null);
        // Chưa chọn bệnh nhân thì phần "Thông tin tiếp nhận" bị khóa, chưa nhập được.
        boolean coBenhNhan = listBN.getSelectedValue() != null;
        cbPhong.setEnabled(coBenhNhan);
        oLyDo.setEnabled(coBenhNhan);
        oGhiChu.setEnabled(coBenhNhan);
        oLyDo.setBackground(coBenhNhan ? Color.WHITE : NEN_APP);
        oGhiChu.setBackground(coBenhNhan ? Color.WHITE : NEN_APP);
        nutTiepNhan.setEnabled(coBenhNhan);
    }
}