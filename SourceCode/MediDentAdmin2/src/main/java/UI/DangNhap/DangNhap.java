
package UI.DangNhap;

import DAO.TaiKhoanDAO;
import Entity.TaiKhoan;
import UI.Chung.GiaoDienThongNhat;
import UI.Chung.KhungChinh;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.concurrent.ExecutionException;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableColumn;

/** Màn hình đăng nhập chung cho cả ba vai trò. */
public final class DangNhap extends JFrame {

    /** Hiển thị ảnh phòng khám đúng tỷ lệ. */
    private static final class AnhPhongKham extends JPanel {
        private final BufferedImage anh;

        AnhPhongKham() {
            BufferedImage taiNguyen = null;
            try {
                URL duongDan = getClass().getResource("/Image/phong_kham_dang_nhap.jpg");
                if (duongDan != null) taiNguyen = ImageIO.read(duongDan);
            } catch (IOException ignored) {
                // Không dừng ứng dụng nếu thiếu ảnh.
            }

            anh = taiNguyen;
            setBackground(GiaoDienDangNhap.PRIMARY);
            setLayout(new BorderLayout());

            JPanel khoiChu = new JPanel();
            khoiChu.setOpaque(false);
            khoiChu.setBorder(new EmptyBorder(18, 34, 34, 32));
            khoiChu.setLayout(new BoxLayout(khoiChu, BoxLayout.Y_AXIS));

            JLabel tieuDe = GiaoDienDangNhap.taoNhan("Chăm sóc nụ cười,", 27, true);
            tieuDe.setForeground(Color.WHITE);
            JLabel phuDe = GiaoDienDangNhap.taoNhan("kết nối sự tin tưởng.", 27, true);
            phuDe.setForeground(Color.WHITE);
            JLabel moTa = GiaoDienDangNhap.taoNhan("MEDIDENT  |  Quản lý phòng khám nha khoa", 12, false);
            moTa.setForeground(new Color(0xE0F2FE));

            khoiChu.add(tieuDe);
            khoiChu.add(Box.createVerticalStrut(4));
            khoiChu.add(phuDe);
            khoiChu.add(Box.createVerticalStrut(16));
            khoiChu.add(moTa);
            add(khoiChu, BorderLayout.SOUTH);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);

            if (anh != null) {
                double scale = Math.max((double) getWidth() / anh.getWidth(), (double) getHeight() / anh.getHeight());
                int rong = (int) Math.ceil(anh.getWidth() * scale);
                int cao = (int) Math.ceil(anh.getHeight() * scale);
                g.drawImage(anh, (getWidth() - rong) / 2, (getHeight() - cao) / 2, rong, cao, null);
            }

            GradientPaint phuAnh = new GradientPaint(0, getHeight() / 2f,
                    new Color(15, 23, 42, 0), 0, getHeight(), new Color(15, 23, 42, 209));
            g.setPaint(phuAnh);
            g.fillRect(0, 0, getWidth(), getHeight());
            g.dispose();
        }
    }

    public DangNhap(TaiKhoanDAO db) {
        setTitle("MEDIDENT | Đăng nhập");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        GiaoDienThongNhat.caiDat();
        setSize(1030, 660);
        setMinimumSize(new Dimension(850, 570));
        setLocationRelativeTo(null);

        JPanel noiDung = new JPanel(new GridLayout(1, 2));
        setContentPane(noiDung);
        noiDung.add(new AnhPhongKham());

        JPanel benPhai = new JPanel(new GridBagLayout());
        benPhai.setBackground(GiaoDienDangNhap.WHITE);
        benPhai.setBorder(new EmptyBorder(32, 45, 32, 45));
        noiDung.add(benPhai);

        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setPreferredSize(new Dimension(370, 490));

        // Logo và tên ứng dụng.
        JPanel nhanHieu = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        nhanHieu.setOpaque(false);
        nhanHieu.setAlignmentX(LEFT_ALIGNMENT);
        nhanHieu.add(new JLabel(GiaoDienDangNhap.logo(67, 67)));

        JPanel vanBan = new JPanel();
        vanBan.setOpaque(false);
        vanBan.setLayout(new BoxLayout(vanBan, BoxLayout.Y_AXIS));
        JLabel logoChu = GiaoDienDangNhap.taoNhan("MEDIDENT", 26, true);
        logoChu.setForeground(GiaoDienDangNhap.PRIMARY);
        vanBan.add(logoChu);
        vanBan.add(GiaoDienDangNhap.taoNhan("HỆ THỐNG QUẢN LÝ NHA KHOA", 10, false));
        nhanHieu.add(vanBan);
        form.add(nhanHieu);
        form.add(Box.createVerticalStrut(31));

        form.add(GiaoDienDangNhap.taoNhan("Đăng nhập hệ thống", 23, true));
        form.add(Box.createVerticalStrut(8));
        form.add(GiaoDienDangNhap.taoNhan("Nhập tài khoản được quản trị viên cấp để tiếp tục.", 12, false));
        form.add(Box.createVerticalStrut(31));

        // Ô tên đăng nhập.
        form.add(GiaoDienDangNhap.taoNhan("Tên đăng nhập", 12, true));
        form.add(Box.createVerticalStrut(8));
        JTextField taiKhoan = GiaoDienDangNhap.taoOChu("");
        taiKhoan.setToolTipText("Tên đăng nhập do hệ thống cấp, ví dụ nv1");
        taiKhoan.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        form.add(taiKhoan);

        JLabel loiTaiKhoan = new JLabel("");
        loiTaiKhoan.setForeground(new Color(0xDC2626));
        loiTaiKhoan.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        form.add(loiTaiKhoan);
        form.add(Box.createVerticalStrut(9));

        // Ô mật khẩu.
        JPanel hangMatKhau = new JPanel(new BorderLayout(8, 0));
        hangMatKhau.setOpaque(false);
        hangMatKhau.setAlignmentX(LEFT_ALIGNMENT);
        hangMatKhau.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));
        hangMatKhau.add(GiaoDienDangNhap.taoNhan("Mật khẩu", 12, true), BorderLayout.WEST);
        form.add(hangMatKhau);
        form.add(Box.createVerticalStrut(8));

        JPasswordField matKhau = new JPasswordField();
        matKhau.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        matKhau.setBorder(new CompoundBorder(new LineBorder(GiaoDienDangNhap.BORDER),
                new EmptyBorder(10, 11, 10, 11)));
        form.add(matKhau);

        JLabel loiMatKhau = new JLabel("");
        loiMatKhau.setForeground(new Color(0xDC2626));
        loiMatKhau.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        form.add(loiMatKhau);
        form.add(Box.createVerticalStrut(12));

        // Kiểm tra dữ liệu nhập.
        Runnable kiemTraTaiKhoan = () -> loiTaiKhoan.setText(
                taiKhoan.getText().trim().isEmpty() || taiKhoan.getText().trim().length() > 60
                        ? "Tên đăng nhập phải có từ 1 đến 60 ký tự." : "");

        Runnable kiemTraMatKhau = () -> loiMatKhau.setText(
                matKhau.getPassword().length == 0 ? "Vui lòng nhập mật khẩu." : "");

        taiKhoan.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusLost(java.awt.event.FocusEvent e) {
                kiemTraTaiKhoan.run();
            }
        });

        matKhau.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusLost(java.awt.event.FocusEvent e) {
                kiemTraMatKhau.run();
            }
        });

        taiKhoan.addActionListener(e -> matKhau.requestFocusInWindow());

        form.setFocusable(true);
        java.awt.event.MouseAdapter roiO = new java.awt.event.MouseAdapter() {
            @Override
            public void mousePressed(java.awt.event.MouseEvent e) {
                form.requestFocusInWindow();
            }
        };

        form.addMouseListener(roiO);
        for (Component component : form.getComponents()) {
            if (component instanceof JLabel) component.addMouseListener(roiO);
        }
        for (Component component : hangMatKhau.getComponents()) {
            if (component instanceof JLabel) component.addMouseListener(roiO);
        }

        // Nút đăng nhập.
        JButton dangNhap = GiaoDienDangNhap.nut("Đăng nhập", true);
        dangNhap.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        dangNhap.setAlignmentX(LEFT_ALIGNMENT);
        form.add(dangNhap);
        form.add(Box.createVerticalStrut(10));

        JButton quenMatKhau = new JButton("Quên mật khẩu?");
        quenMatKhau.setAlignmentX(LEFT_ALIGNMENT);
        quenMatKhau.setForeground(GiaoDienDangNhap.PRIMARY);
        quenMatKhau.setBackground(Color.WHITE);
        quenMatKhau.setBorder(new EmptyBorder(6, 0, 6, 0));
        quenMatKhau.setFocusPainted(false);
        form.add(quenMatKhau);
        form.add(Box.createVerticalStrut(16));

        // Quên mật khẩu bằng tên đăng nhập và ngày sinh.
        quenMatKhau.addActionListener(e -> {
            JTextField tenCanLayLai = new JTextField(taiKhoan.getText().trim(), 23);
            UI.Chung.NgayChon ngaySinh = new UI.Chung.NgayChon();
            JLabel loiQuen = new JLabel(" ");
            loiQuen.setForeground(new Color(0xDC2626));

            JPanel khungQuen = new JPanel(new GridLayout(0, 1, 4, 5));
            khungQuen.add(new JLabel("Tên đăng nhập"));
            khungQuen.add(tenCanLayLai);
            khungQuen.add(new JLabel("Ngày sinh"));
            khungQuen.add(ngaySinh);
            khungQuen.add(loiQuen);

            Runnable kiemTra = () -> {
                if (tenCanLayLai.getText().trim().isEmpty()) {
                    loiQuen.setText("Hãy nhập tên đăng nhập.");
                } else if (ngaySinh.layNgay() == null) {
                    loiQuen.setText("Vui lòng chọn ngày sinh.");
                } else {
                    loiQuen.setText(" ");
                }
            };

            tenCanLayLai.addFocusListener(new java.awt.event.FocusAdapter() {
                @Override
                public void focusLost(java.awt.event.FocusEvent ev) {
                    kiemTra.run();
                }
            });
            ngaySinh.addPropertyChangeListener("ngay", e2 -> kiemTra.run());

            while (JOptionPane.showConfirmDialog(this, khungQuen, "Quên mật khẩu",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
                kiemTra.run();
                if (!loiQuen.getText().trim().isEmpty()) continue;

                try {
                    java.time.LocalDate ngay = ngaySinh.layNgay();
                    String matKhauTam = db.tuDatLaiMatKhau(tenCanLayLai.getText().trim(), ngay);

                    if (matKhauTam == null) {
                        loiQuen.setText("Tài khoản hoặc ngày sinh không đúng.");
                        continue;
                    }

                    JTextField hienMatKhau = new JTextField(matKhauTam, 23);
                    hienMatKhau.setEditable(false);
                    JPanel thongBao = new JPanel(new GridLayout(0, 1, 5, 5));
                    thongBao.add(new JLabel("Mật khẩu tạm của bạn:"));
                    thongBao.add(hienMatKhau);
                    thongBao.add(new JLabel("Đăng nhập lại và đổi mật khẩu mới."));

                    JOptionPane.showMessageDialog(this, thongBao, "Đã đặt lại mật khẩu",
                            JOptionPane.INFORMATION_MESSAGE);
                    break;
                } catch (SQLException ex) {
                    GiaoDienDangNhap.loi(this, ex);
                    break;
                }
            }
        });

        benPhai.add(form);

        // Xử lý đăng nhập trên SwingWorker để giao diện không bị treo.
        Runnable thucHienDangNhap = () -> {
            String ten = taiKhoan.getText().trim();
            char[] kyTu = matKhau.getPassword();
            kiemTraTaiKhoan.run();
            kiemTraMatKhau.run();

            if (!loiTaiKhoan.getText().isEmpty() || !loiMatKhau.getText().isEmpty()) {
                Arrays.fill(kyTu, '\0');
                return;
            }

            String biMat = new String(kyTu);
            Arrays.fill(kyTu, '\0');
            dangNhap.setEnabled(false);
            dangNhap.setText("Đang xác thực...");

            new SwingWorker<TaiKhoan, Void>() {
                @Override
                protected TaiKhoan doInBackground() throws Exception {
                    return db.dangNhap(ten, biMat);
                }

                @Override
                protected void done() {
                    dangNhap.setEnabled(true);
                    dangNhap.setText("Đăng nhập");
                    matKhau.setText("");

                    try {
                        TaiKhoan nguoiDung = get();

                        if (nguoiDung == null) {
                            loiMatKhau.setText("Tên đăng nhập hoặc mật khẩu không đúng.");
                            return;
                        }

                        if (nguoiDung.getPhaiDoiMatKhau()
                                && !DoiMatKhauBatBuoc.thucHien(DangNhap.this, db, nguoiDung)) return;

                        KhungChinh khung = new KhungChinh(nguoiDung, db);
                        khung.setVisible(true);
                        dispose();

                    } catch (RuntimeException ex) {
                        GiaoDienDangNhap.loi(DangNhap.this, ex);
                    } catch (InterruptedException ex) {
                        Thread.currentThread().interrupt();
                    } catch (ExecutionException ex) {
                        GiaoDienDangNhap.loi(DangNhap.this,
                                ex.getCause() instanceof Exception ? (Exception) ex.getCause() : ex);
                    }
                }
            }.execute();
        };

        dangNhap.addActionListener(event -> thucHienDangNhap.run());
        matKhau.addActionListener(event -> thucHienDangNhap.run());
        getRootPane().setDefaultButton(dangNhap);
    }

    /** Chạy trực tiếp bằng Eclipse. */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new DangNhap(new TaiKhoanDAO()).setVisible(true));
    }
}

/** Các thành phần phụ của giao diện đăng nhập. */
final class GiaoDienDangNhap {

    public static final Color PRIMARY = GiaoDienThongNhat.XANH;
    public static final Color HOVER = GiaoDienThongNhat.XANH_DAM;
    public static final Color BG = GiaoDienThongNhat.NEN;
    public static final Color WHITE = Color.WHITE;
    public static final Color BORDER = GiaoDienThongNhat.VIEN;
    public static final Color TEXT = GiaoDienThongNhat.CHU;
    public static final Color MUTED = GiaoDienThongNhat.CHU_PHU;
    public static final Color GREEN = GiaoDienThongNhat.THANH_CONG;
    public static final Color WARN = new Color(0xF59E0B);
    public static final Color RED = GiaoDienThongNhat.DO;

    private GiaoDienDangNhap() {}

    public static JLabel taoNhan(String text, int fontSize, boolean bold) {
        JLabel result = new JLabel(text);
        result.setFont(GiaoDienThongNhat.font(bold ? Font.BOLD : Font.PLAIN, fontSize));
        result.setForeground(bold ? TEXT : MUTED);
        result.setAlignmentX(Component.LEFT_ALIGNMENT);
        return result;
    }

    public static JButton nut(String title, boolean primary) {
        return GiaoDienThongNhat.nut(title, primary);
    }

    // Khung trắng với viền bo góc.
    public static JPanel taoThe(LayoutManager layout) {
        JPanel panel = new JPanel(layout) {
            @Override
            protected void paintComponent(Graphics graphics) {
                Graphics2D g = (Graphics2D) graphics.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g.setColor(WHITE);
                g.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
                g.setColor(BORDER);
                g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
                g.dispose();
                super.paintComponent(graphics);
            }

            @Override
            public Dimension getMaximumSize() {
                return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
            }
        };

        panel.setOpaque(false);
        panel.setBackground(WHITE);
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.setBorder(new EmptyBorder(20, 22, 20, 22));
        return panel;
    }

    // Nội dung chỉ cuộn dọc.
    private static final class CotNoiDung extends JPanel implements Scrollable {
        CotNoiDung() {
            setOpaque(false);
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        }

        @Override
        protected void addImpl(Component child, Object constraints, int index) {
            if (child instanceof JComponent) {
                ((JComponent) child).setAlignmentX(Component.LEFT_ALIGNMENT);
            }
            super.addImpl(child, constraints, index);
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return new Dimension(750, 560);
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle rect, int orientation, int direction) {
            return 18;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle rect, int orientation, int direction) {
            return Math.max(40, rect.height - 50);
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }

    public static JPanel trang(String title, String description) {
        JPanel page = new CotNoiDung();
        page.setBorder(new EmptyBorder(26, 28, 44, 28));
        page.add(taoNhan("Tổng quan   ›   " + title, 11, false));
        page.add(Box.createVerticalStrut(18));
        page.add(taoNhan(title, 24, true));
        page.add(Box.createVerticalStrut(7));
        page.add(taoNhan(description, 12, false));
        page.add(Box.createVerticalStrut(23));
        return page;
    }

    public static JScrollPane cuon(JPanel page) {
        JScrollPane scroll = new JScrollPane(page);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(BG);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(22);
        scroll.getVerticalScrollBar().setBlockIncrement(90);
        return scroll;
    }

    // Logo có thể đọc từ nhiều tên tài nguyên khác nhau.
    public static ImageIcon logo(int kichThuoc) {
        return logo(kichThuoc, kichThuoc);
    }

    public static ImageIcon logo(int rong, int cao) {
        if (rong < 1 || cao < 1) {
            throw new IllegalArgumentException("Kích thước logo phải lớn hơn 0.");
        }

        BufferedImage canvas = new BufferedImage(rong, cao, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = canvas.createGraphics();

        try {
            graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);

            String[] tenAnh = {
                "/Image/medident_logo.png",
                "/Image/logo(1024x884).png",
                "/Image/logo.png",
                "/Image/logo_ai.png"
            };

            for (String path : tenAnh) {
                URL url = GiaoDienDangNhap.class.getResource(path);
                if (url == null) continue;

                try {
                    BufferedImage source = ImageIO.read(url);
                    if (source == null) continue;

                    double tyLe = Math.min(rong / (double) source.getWidth(),
                            cao / (double) source.getHeight());
                    int displayWidth = Math.max(1, (int) Math.round(source.getWidth() * tyLe));
                    int displayHeight = Math.max(1, (int) Math.round(source.getHeight() * tyLe));
                    int left = (rong - displayWidth) / 2;
                    int top = (cao - displayHeight) / 2;

                    graphics.drawImage(source, left, top, displayWidth, displayHeight, null);
                    return new ImageIcon(canvas);
                } catch (IOException ex) {
                    System.err.println("Không đọc được ảnh " + path + ": " + ex.getMessage());
                }
            }

            // Logo dự phòng khi không tìm thấy ảnh.
            graphics.setColor(PRIMARY);
            graphics.fillRoundRect(1, 1, rong - 2, cao - 2, 14, 14);
            graphics.setColor(WHITE);
            graphics.setFont(new Font("Segoe UI", Font.BOLD, Math.max(10, cao / 2)));

            String text = "M";
            int textX = (rong - graphics.getFontMetrics().stringWidth(text)) / 2;
            int textY = (cao + graphics.getFontMetrics().getAscent()) / 2 - 3;
            graphics.drawString(text, textX, textY);
            return new ImageIcon(canvas);
        } finally {
            graphics.dispose();
        }
    }

    public static void loi(Component owner, Exception exception) {
        String thongBao = exception.getMessage();

        if (thongBao != null && (thongBao.contains("Invalid column name")
                || thongBao.contains("Invalid object name"))) {
            GiaoDienThongNhat.baoLoi(owner,
                    new IllegalStateException("Dữ liệu hệ thống chưa được cập nhật."));
        } else {
            GiaoDienThongNhat.baoLoi(owner, exception);
        }
    }

    public static JTextField taoOChu(String value) {
        JTextField field = GiaoDienThongNhat.taoOText(23);
        field.setText(value == null ? "" : value);
        return field;
    }

    public static JPanel hang() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0)) {
            @Override
            public Dimension getMaximumSize() {
                return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
            }
        };
        panel.setOpaque(false);
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        return panel;
    }

    // Hiển thị STT theo thứ tự của JTable.
    public static void cotSoThuTu(JTable table) {
        if (table.getColumnCount() == 0 || !"STT".equals(table.getColumnName(0))) return;

        TableColumn column = table.getColumnModel().getColumn(0);
        column.setMinWidth(45);
        column.setMaxWidth(65);
        column.setPreferredWidth(52);

        column.setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable source, Object value,
                    boolean selected, boolean focused, int row, int columnIndex) {
                JLabel result = (JLabel) super.getTableCellRendererComponent(
                        source, row + 1, selected, focused, row, columnIndex);
                result.setHorizontalAlignment(SwingConstants.CENTER);
                return result;
            }
        });
    }

    public static JComponent bocBang(JTable table) {
        GiaoDienThongNhat.dinhDangBang(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        table.setFont(GiaoDienThongNhat.font(Font.PLAIN, 13));
        table.setGridColor(BORDER);
        table.setFillsViewportHeight(true);
        if (table.getRowSorter() == null) table.setAutoCreateRowSorter(true);

        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setFont(GiaoDienThongNhat.font(Font.BOLD, 12));
        table.getTableHeader().setBackground(BG);
        table.setSelectionBackground(new Color(0xE0F2FE));

        if (table.getColumnCount() >= 5) {
            table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

            for (int i = 0; i < table.getColumnCount(); i++) {
                String column = table.getColumnName(i).toLowerCase();
                int width;

                if (column.equals("stt")) width = 52;
                else if (column.contains("email")) width = 190;
                else if (column.contains("họ tên")) width = 165;
                else if (column.contains("đăng nhập")) width = 130;
                else if (column.contains("vai trò")) width = 170;
                else if (column.contains("trạng thái")) width = 120;
                else width = 115;

                table.getColumnModel().getColumn(i).setPreferredWidth(width);
            }
        } else {
            table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        }

        cotSoThuTu(table);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(null);
        return scroll;
    }
}
