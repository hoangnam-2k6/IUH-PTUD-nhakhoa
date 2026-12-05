package UI.QuanLy;

import UI.Chung.GiaoDienThongNhat;
import DAO.TaiKhoanDAO;
import Entity.TaiKhoan;
import Entity.VaiTro;
import java.awt.*;
import java.net.URL;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.*;
import javax.swing.border.*;

import UI.Chung.HoTroPage;
import UI.LeTan.ThanhToanPanel;

/** Frame riêng cho vai trò Quản lý phòng khám; menu lấy từ map quyền. */
public final class QuanLyGUI extends JFrame {

    private final TaiKhoan taiKhoan;
    private final TaiKhoanDAO dao;
    private final JPanel menu = new JPanel();
    private final JPanel noiDung = new JPanel(new BorderLayout());
    private final Map<String,Boolean> quyenMenu = new LinkedHashMap<>();
    private final Map<String,JButton> nutMenu = new LinkedHashMap<>();
    private String maDangChon = "HOME";
    private static final Color XANH = new Color(0x0284C7);
    private static final Color XANH_DAM = new Color(0x0369A1);
    private static final Color NEN = new Color(0xF8FAFC);
    private static final Color VIEN = new Color(0xE2E8F0);
    private static final Color CHU_PHU = new Color(0x64748B);

    public QuanLyGUI(TaiKhoan taiKhoan, TaiKhoanDAO dao) {
        if (taiKhoan == null || (!"Quản lý phòng khám".equals(taiKhoan.getVaiTro().getTenVaiTro())
                && !("full".equals(taiKhoan.getTenDangNhap()) && "Quản trị viên".equals(taiKhoan.getVaiTro().getTenVaiTro()))))
            throw new IllegalArgumentException("Tài khoản không thuộc vai trò Quản lý phòng khám.");
        GiaoDienThongNhat.caiDat();
        this.taiKhoan = taiKhoan;
        this.dao = dao;
        setTitle("MEDIDENT - " + taiKhoan.getVaiTro().getTenVaiTro());
        setSize(1220,790);
        setMinimumSize(new Dimension(950,620));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        JPanel khung = new JPanel(new BorderLayout());
        setContentPane(khung);
        khung.add(taoMenu(), BorderLayout.WEST);
        noiDung.setBackground(NEN);
        khung.add(noiDung, BorderLayout.CENTER);
        hienThiPanel(new TrangChuQuanLyPanel(), "HOME");
        taiQuyen();
    }

    private JPanel taoMenu() {
        return UI.Chung.ThanhSidebar.tao(taiKhoan, dao, menu, this);
    }

    // Read permissions from SQL. The account 'full' has a demo-only menu exception.
    private void taiQuyen() {
        new SwingWorker<List<VaiTro>,Void>() {
            @Override protected List<VaiTro> doInBackground() throws Exception { return dao.vaiTro(); }
            @Override protected void done() {
                try {
                    String[] dsMa = TaiKhoanDAO.cacQuyen();
                    for (VaiTro vt : get()) {
                        if (!"Quản lý phòng khám".equals(vt.getTenVaiTro())) continue;
                        for (int i=0; i<dsMa.length; i++)
                            quyenMenu.put(dsMa[i], DAO.TaiKhoanDAO.coQuyen(vt, dsMa[i]));
                    }
                    if ("full".equals(taiKhoan.getTenDangNhap())) {
                        for (String ma : dsMa) quyenMenu.put(ma,true);
                    }
                    hienThiMenu();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(QuanLyGUI.this,
                        "Không tải được phân quyền: " + ex.getMessage(), "Kết nối", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private JButton themNut(String ma, String ten) {
        JButton nut = new JButton(ten);
        nut.setHorizontalAlignment(SwingConstants.LEFT);
        nut.setFont(new Font("Segoe UI",Font.BOLD,12));
        nut.setBackground(Color.WHITE); nut.setForeground(CHU_PHU);
        nut.setFocusPainted(false);
        nut.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        nut.setBorder(new CompoundBorder(new LineBorder(VIEN,1,true),new EmptyBorder(12,13,12,8)));
        nut.setAlignmentX(LEFT_ALIGNMENT);
        GiaoDienThongNhat.dinhDangMenu(nut);
        nutMenu.put(ma,nut); menu.add(nut); menu.add(Box.createVerticalStrut(7));
        return nut;
    }

    private void hienThiPanel(JPanel panel, String ma) {
        noiDung.removeAll();
        boolean laTrangChu = "HOME".equals(ma);
        if (!laTrangChu) UI.Chung.ChiTietBang.tuDongGan(panel);
        GiaoDienThongNhat.chuanHoaPanel(panel);
        JPanel hienThi = laTrangChu ? panel : UI.Chung.TaiLaiTrang.bocTrang(panel, () -> {
            JButton nut = nutMenu.get(ma);
            if (nut != null && nut.isEnabled()) nut.doClick();
        });
        noiDung.add(hienThi, BorderLayout.CENTER);
        noiDung.revalidate(); noiDung.repaint();
        maDangChon = ma;
        for (Map.Entry<String,JButton> nut : nutMenu.entrySet()) {
            boolean chon = nut.getKey().equals(ma);
            nut.getValue().setBackground(chon ? XANH_DAM : Color.WHITE);
            nut.getValue().setForeground(chon ? Color.WHITE : CHU_PHU);
        }
    }

    private QuanLyPanel nhanVienManager, benhNhanManager, dichVuManager;
    private JPanel khungNhanVien,khungBenhNhan,khungDichVu;

    private void hienThiMenu() {
        while (menu.getComponentCount()>2) menu.remove(2);
        nutMenu.clear();
        themNut("HOME","Trang chủ").addActionListener(e ->
            hienThiPanel(new TrangChuQuanLyPanel(),"HOME"));
        if (quyenMenu.getOrDefault("QL_NHANVIEN",false))
            themNut("QL_NHANVIEN","Quản lý nhân viên").addActionListener(e -> {
                if (nhanVienManager==null) {
                    khungNhanVien=new JPanel(new BorderLayout());
                    QuanLyNhanVienPanel ds = new QuanLyNhanVienPanel(
                        () -> nhanVienManager.hienThi(new ThemNhanVienPanel(nhanVienManager::hienThiDanhSach)),
                        id -> nhanVienManager.hienThi(new SuaNhanVienPanel(id,nhanVienManager::hienThiDanhSach)));
                    nhanVienManager=new QuanLyPanel(khungNhanVien,ds,ds::taiNhanvien);
                }
                nhanVienManager.hienThiDanhSach(); hienThiPanel(khungNhanVien,"QL_NHANVIEN");
            });
        if (quyenMenu.getOrDefault("QL_BENHNHAN",false))
            themNut("QL_BENHNHAN","Quản lý bệnh nhân").addActionListener(e -> {
                if (benhNhanManager==null) {
                    khungBenhNhan=new JPanel(new BorderLayout());
                    QuanLyBenhNhanPanel ds=new QuanLyBenhNhanPanel(
                        () -> benhNhanManager.hienThi(new ThemBenhNhanPanel(benhNhanManager::hienThiDanhSach)),
                        id -> benhNhanManager.hienThi(new SuaBenhNhanPanel(id,benhNhanManager::hienThiDanhSach)));
                    benhNhanManager=new QuanLyPanel(khungBenhNhan,ds,() -> { try { ds.taiBenhnhan(); } catch (java.sql.SQLException ex) { throw new IllegalStateException(ex); } });
                }
                benhNhanManager.hienThiDanhSach(); hienThiPanel(khungBenhNhan,"QL_BENHNHAN");
            });
        if (quyenMenu.getOrDefault("QL_DICHVU",false))
            themNut("QL_DICHVU","Quản lý dịch vụ").addActionListener(e -> {
                if (dichVuManager==null) {
                    khungDichVu=new JPanel(new BorderLayout());
                    QuanLyDichVuPanel ds=new QuanLyDichVuPanel(
                        () -> dichVuManager.hienThi(new ThemDichVuPanel(dichVuManager::hienThiDanhSach)),
                        id -> dichVuManager.hienThi(new SuaDichVuPanel(id,dichVuManager::hienThiDanhSach)));
                    dichVuManager=new QuanLyPanel(khungDichVu,ds,ds::taiDichvu);
                }
                dichVuManager.hienThiDanhSach(); hienThiPanel(khungDichVu,"QL_DICHVU");
            });
        if (quyenMenu.getOrDefault("QL_LICHHEN",false))
            themNut("QL_LICHHEN","Quản lý lịch hẹn").addActionListener(e ->
                hienThiPanel(new UI.LeTan.QuanLyLichHenLeTan(taiKhoan),"QL_LICHHEN"));
        if (quyenMenu.getOrDefault("QL_THANHTOAN",false))
            themNut("QL_THANHTOAN","Quản lý hóa đơn").addActionListener(e ->
                hienThiPanel(new QuanLyHoaDonPanel(),"QL_THANHTOAN"));
        if (quyenMenu.getOrDefault("QL_KHUYENMAI",false))
            themNut("QL_KHUYENMAI","Quản lý khuyến mãi").addActionListener(e ->
                hienThiPanel(new QuanLyKhuyenMaiPanel(new DAO.KhuyenMaiDAO(ConnectDB.ConnectDB::getConnection),taiKhoan.getMaTK()),"QL_KHUYENMAI"));
        if (quyenMenu.getOrDefault("QL_BAOCAO",false))
            themNut("QL_BAOCAO","Báo cáo thống kê").addActionListener(e ->
                hienThiPanel(new BaoCaoThongKePanel(),"QL_BAOCAO"));
        // Quyền Lễ tân được Admin cấp bổ sung cho Quản lý: hiển thị đúng panel gốc.
        if (quyenMenu.getOrDefault("LT_TRACUU",false))
            themNut("LT_TRACUU","Tra cứu bệnh nhân").addActionListener(e ->
                hienThiPanel(new UI.LeTan.TraCuuThongTin(taiKhoan),"LT_TRACUU"));
        if (quyenMenu.getOrDefault("LT_LICHHEN",false))
            themNut("LT_LICHHEN","Lịch hẹn (Lễ tân)").addActionListener(e ->
                hienThiPanel(new UI.LeTan.QuanLyLichHenLeTan(taiKhoan),"LT_LICHHEN"));
        if (quyenMenu.getOrDefault("LT_TIEPNHAN",false))
            themNut("LT_TIEPNHAN","Tiếp nhận bệnh nhân").addActionListener(e ->
                hienThiPanel(new UI.LeTan.TrangChuLeTan(taiKhoan),"LT_TIEPNHAN"));
        if (quyenMenu.getOrDefault("LT_THANHTOAN",false))
            themNut("LT_THANHTOAN","Thanh toán (Lễ tân)").addActionListener(e ->
                hienThiPanel(new ThanhToanPanel(new DAO.ThanhToanDAO(ConnectDB.ConnectDB::getConnection),taiKhoan.getMaTK()),"LT_THANHTOAN"));
        if (quyenMenu.getOrDefault("HOTRO",false))
            themNut("HOTRO","Hỗ trợ").addActionListener(e ->
                hienThiPanel(new HoTroPage(taiKhoan),"HOTRO"));
        menu.revalidate(); menu.repaint();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            TaiKhoan taiKhoan = new DAO.TaiKhoanDAO.TaiKhoanNhanVien(0, "xemtruoc", null, "Hoạt động", null, null,
                    false, new Entity.VaiTro(0, "Quản lý phòng khám", null, null));
            DAO.TaiKhoanDAO.hoSo(taiKhoan).setHoTen("Xem trước giao diện");
            new QuanLyGUI(taiKhoan, new TaiKhoanDAO()).setVisible(true);
        }); // Run GUI independently for preview; DAO still checks real rights.
    }
}