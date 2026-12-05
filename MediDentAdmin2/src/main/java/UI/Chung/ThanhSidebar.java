package UI.Chung;

import DAO.TaiKhoanDAO;
import Entity.TaiKhoan;
import java.awt.*;
import java.net.URL;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/** Một sidebar duy nhất dùng cho Quản trị viên, Quản lý và Lễ tân. */
public final class ThanhSidebar {
    private ThanhSidebar() {}
    public static JPanel tao(TaiKhoan taiKhoan, TaiKhoanDAO dao, JPanel menu, JFrame frame) {
        JPanel sidebar = new JPanel(new BorderLayout());
        GiaoDienThongNhat.dinhDangSidebar(sidebar);

        JPanel tren = new JPanel(new BorderLayout(12, 0));
        tren.setBackground(Color.WHITE);
        tren.setBorder(new EmptyBorder(18, 15, 18, 10));
        URL logo = ThanhSidebar.class.getResource("/Image/medident_logo.png");
        if (logo != null) {
            Image img = new ImageIcon(logo).getImage().getScaledInstance(42,42,Image.SCALE_SMOOTH);
            tren.add(new JLabel(new ImageIcon(img)),BorderLayout.WEST);
        }
        JPanel brand = new JPanel(new GridLayout(2,1)); brand.setOpaque(false);
        JLabel ten = new JLabel("MEDIDENT");
        ten.setFont(new Font("Segoe UI", Font.BOLD, 18));ten.setForeground(GiaoDienThongNhat.XANH);
        JLabel moTa = new JLabel("Quản lý nha khoa");
        moTa.setFont(new Font("Segoe UI",Font.PLAIN,12));moTa.setForeground(GiaoDienThongNhat.CHU_PHU);
        brand.add(ten);brand.add(moTa);tren.add(brand,BorderLayout.CENTER);
        sidebar.add(tren,BorderLayout.NORTH);

        menu.removeAll();menu.setLayout(new BoxLayout(menu,BoxLayout.Y_AXIS));
        menu.setBackground(Color.WHITE);menu.setBorder(new EmptyBorder(14,10,10,10));
        JLabel nhan = new JLabel("CHỨC NĂNG HỆ THỐNG");
        nhan.setFont(new Font("Segoe UI",Font.BOLD,11));nhan.setForeground(GiaoDienThongNhat.CHU_PHU);
        nhan.setAlignmentX(Component.LEFT_ALIGNMENT);
        menu.add(nhan);menu.add(Box.createVerticalStrut(16));
        JScrollPane cuon = new JScrollPane(menu);
        cuon.setBorder(null);cuon.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        cuon.getVerticalScrollBar().setUnitIncrement(20);
        cuon.getVerticalScrollBar().setPreferredSize(new Dimension(0,0));
        sidebar.add(cuon,BorderLayout.CENTER);

        JPanel duoi = new JPanel(); duoi.setLayout(new BoxLayout(duoi,BoxLayout.Y_AXIS));
        duoi.setBackground(Color.WHITE);duoi.setBorder(new EmptyBorder(12,15,18,15));
        JLabel nguoiDung = new JLabel(DAO.TaiKhoanDAO.hoSo(taiKhoan).getHoTen() == null ? taiKhoan.getTenDangNhap() : DAO.TaiKhoanDAO.hoSo(taiKhoan).getHoTen());
        nguoiDung.setFont(new Font("Segoe UI",Font.BOLD,13));nguoiDung.setForeground(GiaoDienThongNhat.CHU);
        JLabel vaiTro = new JLabel(taiKhoan.getVaiTro().getTenVaiTro());
        vaiTro.setFont(new Font("Segoe UI",Font.PLAIN,12));vaiTro.setForeground(GiaoDienThongNhat.CHU_PHU);
        JButton dangXuat = new JButton("Đăng xuất");
        GiaoDienThongNhat.dinhDangMenu(dangXuat);
        dangXuat.setBackground(Color.WHITE);dangXuat.setForeground(GiaoDienThongNhat.XANH);

        dangXuat.addActionListener(e -> {
        	if (!GiaoDienThongNhat.xacNhan(frame,"Bạn muốn đăng xuất khỏi hệ thống?")) 
        		return;
        	frame.dispose();
        	new UI.DangNhap.DangNhap(dao).setVisible(true);
        });
        nguoiDung.setAlignmentX(Component.LEFT_ALIGNMENT);vaiTro.setAlignmentX(Component.LEFT_ALIGNMENT);
        dangXuat.setAlignmentX(Component.LEFT_ALIGNMENT);
        duoi.add(nguoiDung);duoi.add(Box.createVerticalStrut(3));duoi.add(vaiTro);
        duoi.add(Box.createVerticalStrut(12));duoi.add(dangXuat);
        sidebar.add(duoi,BorderLayout.SOUTH);
        return sidebar;
    }
}
