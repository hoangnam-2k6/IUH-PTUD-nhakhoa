
package UI.Chung;

import DAO.KhuyenMaiDAO;
import DAO.TaiKhoanDAO;
import DAO.ThanhToanDAO;
import Entity.TaiKhoan;
import Entity.VaiTro;
import UI.LeTan.*;
import UI.QuanLy.*;
import UI.QuanTriVien.*;
import java.awt.*;
import java.util.*;
import java.util.List;
import java.util.function.Supplier;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/** Một JFrame chung cho Quản trị viên, Quản lý và Lễ tân. */
public final class KhungChinh extends JFrame {
    private final TaiKhoan taiKhoan;
    private final TaiKhoanDAO dao;
    private final JPanel menu = new JPanel();
    private final CardLayout boCuc = new CardLayout();
    private final JPanel vungTrang = new JPanel(boCuc);
    private final JLabel tieuDeTrang = new JLabel("Trang chủ");
    private final Map<String, Trang> cacTrang = new LinkedHashMap<>();
    private final Map<String, JButton> nutMenu = new LinkedHashMap<>();
    private final Set<String> quyen = new HashSet<>();
    private String maDangMo = "HOME";
    private QuanLyPanel quanLyNhanVien, quanLyBenhNhan, quanLyDichVu;

    // Lưu Panel để không tạo lại mỗi lần chuyển menu.
    private static final class Trang {
        final String ten;
        final Supplier<JPanel> taoPanel;
        JPanel panel;

        Trang(String ten, Supplier<JPanel> taoPanel) {
            this.ten = ten;
            this.taoPanel = taoPanel;
        }
    }

    public KhungChinh(TaiKhoan taiKhoan, TaiKhoanDAO dao) {
        if (taiKhoan == null || dao == null)
            throw new IllegalArgumentException("Thiếu thông tin đăng nhập.");

        if (!Set.of("Quản trị viên", "Quản lý phòng khám",
                "Lễ tân").contains(taiKhoan.getTenVaiTro()))
            throw new IllegalArgumentException("Vai trò không được hỗ trợ.");

        this.taiKhoan = taiKhoan;
        this.dao = dao;
        GiaoDienThongNhat.caiDat();

        setTitle("MEDIDENT - " + taiKhoan.getTenVaiTro());
        setSize(1220, 790);
        setMinimumSize(new Dimension(950, 620));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel goc = new JPanel(new BorderLayout());
        setContentPane(goc);

        // Dùng lại sidebar duy nhất đã có trong UI.Chung.
        goc.add(ThanhSidebar.tao(taiKhoan, dao, menu, this),
                BorderLayout.WEST);

        JPanel benPhai = new JPanel(new BorderLayout());
        benPhai.setBackground(GiaoDienThongNhat.NEN);
        benPhai.add(taoHeader(), BorderLayout.NORTH);

        vungTrang.setBackground(GiaoDienThongNhat.NEN);
        benPhai.add(vungTrang, BorderLayout.CENTER);
        goc.add(benPhai, BorderLayout.CENTER);

        // Hiển thị trang chủ, sau đó tải quyền từ SQL.
        dangKyTrangChu();
        moTrang("HOME");
        taiQuyen();
    }

    // Header dùng chung cho tất cả vai trò.
    private JPanel taoHeader() {
        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setBackground(Color.WHITE);
        header.setPreferredSize(new Dimension(0, 72));
        header.setBorder(new EmptyBorder(12, 24, 12, 24));

        tieuDeTrang.setFont(
                GiaoDienThongNhat.font(Font.BOLD, 21));
        tieuDeTrang.setForeground(GiaoDienThongNhat.CHU);
        header.add(tieuDeTrang, BorderLayout.WEST);

        JPanel benPhai = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 12, 2));
        benPhai.setOpaque(false);

        JButton taiLai = GiaoDienThongNhat.nut("Tải lại", false);
        taiLai.addActionListener(e -> taiLaiTrang());

        JLabel nguoiDung = new JLabel(taiKhoan.getHoTen() == null
                ? taiKhoan.getTenDangNhap() : taiKhoan.getHoTen());
        nguoiDung.setFont(
                GiaoDienThongNhat.font(Font.BOLD, 13));
        nguoiDung.setForeground(GiaoDienThongNhat.CHU_PHU);

        benPhai.add(taiLai);
        benPhai.add(nguoiDung);
        header.add(benPhai, BorderLayout.EAST);
        return header;
    }

    // Tải quyền theo vai trò thật của tài khoản đăng nhập.
    private void taiQuyen() {
        new SwingWorker<List<VaiTro>, Void>() {
            @Override
            protected List<VaiTro> doInBackground() throws Exception {
                return dao.vaiTro();
            }

            @Override
            protected void done() {
                try {
                    quyen.clear();
                    String[] dsMa = TaiKhoanDAO.cacQuyen();

                    for (VaiTro vaiTro : get()) {
                        if (vaiTro.getMaVaiTro() != taiKhoan.getVaiTroId()) continue;

                        for (int i = 0;
                                i < dsMa.length && i < vaiTro.getQuyen().length;
                                i++) {
                            if (vaiTro.getQuyen()[i]) quyen.add(dsMa[i]);
                        }
                    }

                    // Giữ chế độ tài khoản kiểm thử full hiện có.
                    if (laTaiKhoanFull())
                        quyen.addAll(Arrays.asList(dsMa));

                    hienThiMenu();
                } catch (Exception ex) {
                    GiaoDienThongNhat.baoLoi(KhungChinh.this, ex);
                }
            }
        }.execute();
    }

    private boolean laTaiKhoanFull() {
        return "full".equals(taiKhoan.getTenDangNhap())
                && "Quản trị viên".equals(taiKhoan.getTenVaiTro())
                && "Hoạt động".equals(taiKhoan.getTrangThai());
    }

    // Mỗi vai trò có trang chủ riêng, nhưng cùng một khung.
    private void dangKyTrangChu() {
        Supplier<JPanel> tao = switch (taiKhoan.getTenVaiTro()) {
            case "Quản trị viên" ->
                () -> new TrangChuQuanTriVien(dao, taiKhoan);
            case "Quản lý phòng khám" ->
                TrangChuQuanLyPanel::new;
            case "Lễ tân" ->
                () -> new TrangChuLeTan(taiKhoan);
            default ->
                throw new IllegalStateException("Vai trò không hợp lệ.");
        };

        cacTrang.put("HOME", new Trang("Trang chủ", tao));
    }

    // Chức năng chỉ được đăng ký khi có quyền tương ứng.
    private void dangKy(String ma, String ten, Supplier<JPanel> tao) {
        if (quyen.contains(ma))
            cacTrang.put(ma, new Trang(ten, tao));
    }

    // Đăng ký toàn bộ chức năng của ba vai trò ở một nơi.
    private void hienThiMenu() {
        cacTrang.keySet().removeIf(ma -> !"HOME".equals(ma));

        // Chức năng Quản trị viên.
        dangKy("TAIKHOAN", "Quản lý tài khoản",
                () -> new QuanLyTaiKhoan(dao, taiKhoan));

        dangKy("PHANQUYEN", "Phân quyền tài khoản",
                () -> new QuanLyPhanQuyen(dao, taiKhoan));

        // Chức năng Quản lý.
        dangKy("QL_NHANVIEN", "Quản lý nhân viên",
                this::taoNhanVien);

        dangKy("QL_BENHNHAN", "Quản lý bệnh nhân",
                this::taoBenhNhan);

        dangKy("QL_DICHVU", "Quản lý dịch vụ",
                this::taoDichVu);

        dangKy("QL_LICHHEN", "Quản lý lịch hẹn",
                () -> new QuanLyLichHenLeTan(taiKhoan));

        dangKy("QL_THANHTOAN", "Quản lý hóa đơn",
                QuanLyHoaDonPanel::new);

        dangKy("QL_KHUYENMAI", "Quản lý khuyến mãi",
                () -> new QuanLyKhuyenMaiPanel(
                        new KhuyenMaiDAO(
                                ConnectDB.ConnectDB::getConnection),
                        taiKhoan.getMaTK()));

        dangKy("QL_BAOCAO", "Báo cáo thống kê",
                BaoCaoThongKePanel::new);

        // Chức năng Lễ tân.
        dangKy("LT_TRACUU", "Tra cứu bệnh nhân",
                () -> new TraCuuThongTin(taiKhoan));

        dangKy("LT_LICHHEN", "Lịch hẹn (Lễ tân)",
                () -> new QuanLyLichHenLeTan(taiKhoan));

        dangKy("LT_TIEPNHAN", "Tiếp nhận bệnh nhân",
                this::taoTiepNhan);

        dangKy("LT_KHAM", "Khám và điều trị",
                () -> new KhamBenhLeTan(taiKhoan));

        dangKy("LT_THANHTOAN", "Thanh toán và hóa đơn",
                () -> new ThanhToanPanel(
                        new ThanhToanDAO(
                                ConnectDB.ConnectDB::getConnection),
                        taiKhoan.getMaTK()));

        // Hỗ trợ dùng chung.
        dangKy("HOTRO", "Hỗ trợ",
                () -> new HoTroPage(taiKhoan));

        // Giữ các trang tổng quan của tài khoản full.
        if (laTaiKhoanFull()) {
            cacTrang.put("ADMIN_HOME", new Trang(
                    "Tổng quan quản trị",
                    () -> new TrangChuQuanTriVien(dao, taiKhoan)));

            cacTrang.put("QL_HOME", new Trang(
                    "Tổng quan phòng khám",
                    TrangChuQuanLyPanel::new));

            cacTrang.put("LT_HOME", new Trang(
                    "Tổng quan lễ tân",
                    () -> new TrangChuLeTan(taiKhoan)));
        }

        // Vẽ lại phần menu trong sidebar chung.
        menu.removeAll();

        JLabel nhan = new JLabel("CHỨC NĂNG HỆ THỐNG");
        nhan.setFont(GiaoDienThongNhat.font(Font.BOLD, 11));
        nhan.setForeground(GiaoDienThongNhat.CHU_PHU);
        nhan.setAlignmentX(Component.LEFT_ALIGNMENT);

        menu.add(nhan);
        menu.add(Box.createVerticalStrut(15));
        nutMenu.clear();

        for (Map.Entry<String, Trang> muc : cacTrang.entrySet()) {
            String ma = muc.getKey();
            JButton nut = new JButton(muc.getValue().ten);

            GiaoDienThongNhat.dinhDangMenu(nut);
            nut.setAlignmentX(Component.LEFT_ALIGNMENT);
            nut.setBackground(Color.WHITE);
            nut.setForeground(GiaoDienThongNhat.CHU_PHU);
            nut.addActionListener(e -> moTrang(ma));

            nutMenu.put(ma, nut);
            menu.add(nut);
            menu.add(Box.createVerticalStrut(7));
        }

        menu.revalidate();
        menu.repaint();
        capNhatNutDangChon();
    }

    // Chuyển JPanel bằng CardLayout, không mở JFrame mới.
    private void moTrang(String ma) {
        Trang trang = cacTrang.get(ma);

        if (trang == null) {
            JOptionPane.showMessageDialog(this,
                    "Bạn không có quyền mở chức năng này.");
            return;
        }

        try {
            if (trang.panel == null) {
                JPanel panel = trang.taoPanel.get();

                if (panel == null)
                    throw new IllegalStateException(
                            "Chức năng chưa tạo JPanel.");

                if (!ma.endsWith("HOME") && !"HOME".equals(ma))
                    ChiTietBang.tuDongGan(panel);

                GiaoDienThongNhat.chuanHoaPanel(panel);
                trang.panel = panel;
                vungTrang.add(panel, ma);
            }

            boCuc.show(vungTrang, ma);
            maDangMo = ma;
            tieuDeTrang.setText(trang.ten);
            capNhatNutDangChon();
        } catch (RuntimeException ex) {
            GiaoDienThongNhat.baoLoi(this, ex);
        }
    }

    // Đồng bộ màu menu đang được chọn.
    private void capNhatNutDangChon() {
        for (Map.Entry<String, JButton> item : nutMenu.entrySet()) {
            boolean chon = item.getKey().equals(maDangMo);
            item.getValue().setBackground(chon
                    ? GiaoDienThongNhat.XANH_DAM : Color.WHITE);
            item.getValue().setForeground(chon
                    ? Color.WHITE : GiaoDienThongNhat.CHU_PHU);
        }
    }

    // Ưu tiên gọi nút tải dữ liệu có sẵn của JPanel.
    private void taiLaiTrang() {
        Trang trang = cacTrang.get(maDangMo);
        if (trang == null || trang.panel == null) return;

        JButton nut = TaiLaiTrang.timNutTaiLai(trang.panel);
        if (nut != null) {
            nut.doClick();
            return;
        }

        // Chỉ tạo lại Panel khi người dùng đồng ý.
        if (!GiaoDienThongNhat.xacNhan(this,
                "Trang này chưa có hàm tải lại riêng. "
                + "Tạo lại trang và bỏ dữ liệu chưa lưu?"))
            return;

        vungTrang.remove(trang.panel);
        trang.panel = null;
        moTrang(maDangMo);
        vungTrang.revalidate();
        vungTrang.repaint();
    }

    // Giữ nguyên xử lý danh sách và form nhân viên.
    private JPanel taoNhanVien() {
        JPanel khung = new JPanel(new BorderLayout());

        QuanLyNhanVienPanel ds = new QuanLyNhanVienPanel(
                () -> quanLyNhanVien.hienThi(
                        new ThemNhanVienPanel(
                                quanLyNhanVien::hienThiDanhSach)),
                id -> quanLyNhanVien.hienThi(
                        new SuaNhanVienPanel(
                                id, quanLyNhanVien::hienThiDanhSach)));

        quanLyNhanVien = new QuanLyPanel(
                khung, ds, ds::taiNhanvien);
        return khung;
    }

    // Giữ nguyên xử lý danh sách và form bệnh nhân.
    private JPanel taoBenhNhan() {
        JPanel khung = new JPanel(new BorderLayout());

        QuanLyBenhNhanPanel ds = new QuanLyBenhNhanPanel(
                () -> quanLyBenhNhan.hienThi(
                        new ThemBenhNhanPanel(
                                quanLyBenhNhan::hienThiDanhSach)),
                id -> quanLyBenhNhan.hienThi(
                        new SuaBenhNhanPanel(
                                id, quanLyBenhNhan::hienThiDanhSach)));

        quanLyBenhNhan = new QuanLyPanel(khung, ds, () -> {
            try {
                ds.taiBenhnhan();
            } catch (java.sql.SQLException ex) {
                throw new IllegalStateException(ex);
            }
        });
        return khung;
    }

    // Giữ nguyên xử lý danh sách và form dịch vụ.
    private JPanel taoDichVu() {
        JPanel khung = new JPanel(new BorderLayout());

        QuanLyDichVuPanel ds = new QuanLyDichVuPanel(
                () -> quanLyDichVu.hienThi(
                        new ThemDichVuPanel(
                                quanLyDichVu::hienThiDanhSach)),
                id -> quanLyDichVu.hienThi(
                        new SuaDichVuPanel(
                                id, quanLyDichVu::hienThiDanhSach)));

        quanLyDichVu = new QuanLyPanel(
                khung, ds, ds::taiDichvu);
        return khung;
    }

    // Tiếp nhận bệnh nhân bằng JDialog, không mở JFrame khác.
    private JPanel taoTiepNhan() {
        JPanel panel = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 20, 20));
        panel.setBackground(GiaoDienThongNhat.NEN);

        JButton nut = GiaoDienThongNhat.nut(
                "Tiếp nhận bệnh nhân", true);

        nut.addActionListener(e ->
                BenhNhanDialog.hienThi(this, null));

        panel.add(nut);
        return panel;
    }
}
