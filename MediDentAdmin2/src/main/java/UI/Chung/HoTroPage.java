package UI.Chung;

import Entity.TaiKhoan;
import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.text.Normalizer;
import java.util.Locale;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/** Hỗ trợ nghiệp vụ nội bộ phòng khám; không tự gửi hoặc lưu yêu cầu. */
public final class HoTroPage extends JPanel {
    private static final Color NEN = GiaoDienThongNhat.NEN;
    private static final Color CHU = GiaoDienThongNhat.CHU;
    private static final Color PHU = GiaoDienThongNhat.CHU_PHU;
    private static final String[] NHOM = {
        "Tất cả", "Tiếp nhận & bệnh nhân", "Lịch hẹn", "Khám & điều trị",
        "Thanh toán & hóa đơn", "Tài khoản & hệ thống"
    };
    private static final String[][] HUONG_DAN = {
        {"Tiếp nhận & bệnh nhân", "Không tìm thấy bệnh nhân", "Vào Tra cứu bệnh nhân, bỏ bộ lọc và tải lại danh sách. Kiểm tra thông tin nhận diện với người bệnh trước khi thêm hồ sơ mới; tránh tạo hồ sơ trùng."},
        {"Tiếp nhận & bệnh nhân", "Thông tin bệnh nhân cần chỉnh sửa", "Đối chiếu lại thông tin với người bệnh. Chỉ chỉnh sửa ở màn hình được phân quyền; thông tin khám hoặc chẩn đoán phải do nhân sự chuyên môn xác nhận."},
        {"Lịch hẹn", "Đặt hoặc đổi lịch khám", "Kiểm tra đúng hồ sơ bệnh nhân, ngày giờ, bác sĩ và trạng thái lịch hẹn. Xác nhận lại giờ hẹn với người bệnh, tránh đặt trùng khung giờ."},
        {"Lịch hẹn", "Bảng lịch hẹn trống", "Bấm Tải lại, kiểm tra bộ lọc ngày và từ khóa. Nếu vẫn trống, báo người quản lý kiểm tra kết nối cơ sở dữ liệu và quyền truy cập."},
        {"Khám & điều trị", "Phiếu khám chưa đủ dữ liệu", "Kiểm tra trạng thái phiếu khám và các dịch vụ điều trị đã ghi nhận. Yêu cầu bác sĩ hoặc người được phân quyền hoàn thiện hồ sơ; không tự điền chẩn đoán hay chỉ định."},
        {"Khám & điều trị", "Người bệnh có dấu hiệu cần xử trí khẩn", "Báo ngay bác sĩ hoặc nhân viên y tế trực tại phòng khám để đánh giá. Lễ tân không tự chẩn đoán, kê đơn hay trì hoãn việc chuyển xử trí cấp cứu khi cần."},
        {"Thanh toán & hóa đơn", "Phiếu khám không xuất hiện ở hàng chờ", "Kiểm tra phiếu khám đã hoàn tất và đã có dịch vụ tính tiền. Tải lại bảng; nếu hóa đơn của phiếu đã hủy hoặc đã thu, không tự tạo giao dịch thu trùng."},
        {"Thanh toán & hóa đơn", "Hủy hóa đơn chờ thanh toán", "Chỉ hủy hóa đơn chưa thu tiền và xác nhận đúng mã hóa đơn. Sau khi hủy, tải lại hàng chờ; nếu dòng vẫn xuất hiện, báo người quản lý kiểm tra trạng thái hóa đơn."},
        {"Thanh toán & hóa đơn", "Lịch sử thanh toán không khớp", "Đối chiếu mã hóa đơn, số tiền, trạng thái giao dịch và xác nhận thực nhận. Với trạng thái Cần đối soát, chuyển người quản lý kiểm tra; không tự ghi nhận đã thu lần nữa."},
        {"Thanh toán & hóa đơn", "Khách thanh toán bằng mã QR", "Đối chiếu tên chủ tài khoản, số tài khoản và số tiền trước khi hướng dẫn chuyển khoản. Chỉ xác nhận thanh toán sau khi phòng khám kiểm tra đã nhận tiền."},
        {"Tài khoản & hệ thống", "Không thấy chức năng cần dùng", "Chức năng được hiển thị theo quyền tài khoản. Liên hệ quản trị viên để kiểm tra phân quyền; không dùng tài khoản của người khác."},
        {"Tài khoản & hệ thống", "Màn hình báo lỗi hoặc không tải dữ liệu", "Ghi lại tên màn hình, thời điểm và thông báo lỗi. Kiểm tra kết nối rồi thử Tải lại một lần; nếu lỗi tiếp diễn, chuyển thông tin cho người quản trị hệ thống."}
    };

    private final JTextField timKiem = new JTextField();
    private final JComboBox<String> nhom = new JComboBox<>(NHOM);
    private final JPanel danhSach = new JPanel();
    private final JLabel ketQua = new JLabel();

    public HoTroPage(TaiKhoan taiKhoan) {
        setLayout(new BorderLayout(0, 14));
        setBackground(NEN);
        setBorder(BorderFactory.createEmptyBorder(22, 26, 22, 26));
        JPanel dau = new JPanel(new GridLayout(2, 1, 0, 5));
        dau.setOpaque(false);
        dau.add(nhan("Trung tâm hỗ trợ phòng khám nha khoa", 23, true, CHU));
        String vaiTro = taiKhoan == null ? "nhân viên" : taiKhoan.getVaiTro().getTenVaiTro();
        dau.add(nhan("Tra cứu nghiệp vụ và hướng xử lý sự cố • " + vaiTro, 13, false, PHU));
        add(dau, BorderLayout.NORTH);

//        JTabbedPane tab = new JTabbedPane();
//        tab.setFont(new Font("Segoe UI", Font.BOLD, 13));
//        tab.addTab("Tra cứu hỗ trợ", taoTraCuu());
//        tab.addTab("Chuẩn bị báo sự cố", taoBaoSuCo(vaiTro));
//        add(tab, BorderLayout.CENTER);
        add(taoTraCuu());
        nhom.addActionListener(e -> locHuongDan());
        timKiem.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { locHuongDan(); }
            public void removeUpdate(DocumentEvent e) { locHuongDan(); }
            public void changedUpdate(DocumentEvent e) { locHuongDan(); }
        });
        locHuongDan();
    }

    private JPanel taoTraCuu() {
        JPanel trang = new JPanel(new BorderLayout(0, 12));
        trang.setBackground(NEN);
        JPanel loc = new JPanel(new BorderLayout(10, 8));
        loc.setOpaque(false);
        timKiem.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        timKiem.setToolTipText("Tìm theo vấn đề, nghiệp vụ hoặc cách xử lý");
        loc.add(timKiem, BorderLayout.CENTER);
        loc.add(nhom, BorderLayout.EAST);
        JPanel tren = new JPanel(new BorderLayout(0, 8));
        tren.setOpaque(false);
        tren.add(nhan("Nhập vấn đề cần hỗ trợ hoặc chọn nhóm nghiệp vụ", 13, true, CHU), BorderLayout.NORTH);
        tren.add(loc, BorderLayout.CENTER);
        tren.add(ketQua, BorderLayout.SOUTH);
        trang.add(tren, BorderLayout.NORTH);
        danhSach.setLayout(new BoxLayout(danhSach, BoxLayout.Y_AXIS));
        danhSach.setBackground(NEN);
        JScrollPane cuon = new JScrollPane(danhSach);
        cuon.setBorder(null);
        cuon.getViewport().setBackground(NEN);
        cuon.getVerticalScrollBar().setUnitIncrement(18);
        trang.add(cuon, BorderLayout.CENTER);
        return trang;
    }

    private JScrollPane taoBaoSuCo(String vaiTro) {
        JPanel trang = new JPanel();
        trang.setLayout(new BoxLayout(trang, BoxLayout.Y_AXIS));
        trang.setBackground(NEN);
        trang.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        themDong(trang, "Ghi nhận thông tin để chuyển người phụ trách", 18, true);
        themDong(trang, "Trang này chỉ tạo nội dung để sao chép, KHÔNG tự gửi yêu cầu hoặc lưu lên máy chủ.", 13, false);
        trang.add(Box.createVerticalStrut(17));
        JComboBox<String> loai = new JComboBox<>(new String[]{
            "Tiếp nhận & bệnh nhân", "Lịch hẹn", "Khám & điều trị", "Thanh toán & hóa đơn", "Tài khoản & hệ thống"
        });
        loai.setAlignmentX(LEFT_ALIGNMENT);
        trang.add(nhan("Nhóm sự cố", 13, true, CHU));
        trang.add(Box.createVerticalStrut(6));
        trang.add(loai);
        trang.add(Box.createVerticalStrut(14));
        trang.add(nhan("Mô tả vấn đề, thời điểm và thông báo lỗi", 13, true, CHU));
        JTextArea moTa = new JTextArea(7, 45);
        moTa.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        moTa.setLineWrap(true);
        moTa.setWrapStyleWord(true);
        JScrollPane cuon = new JScrollPane(moTa);
        cuon.setAlignmentX(LEFT_ALIGNMENT);
        trang.add(Box.createVerticalStrut(6));
        trang.add(cuon);
        trang.add(Box.createVerticalStrut(12));
        themDong(trang, "Không nhập mật khẩu, số tài khoản hoặc thông tin nhận diện/sức khỏe bệnh nhân.", 12, false);
        trang.add(Box.createVerticalStrut(14));
        JButton saoChep = GiaoDienThongNhat.nut("Sao chép nội dung báo sự cố", true);
        saoChep.setBackground(GiaoDienThongNhat.XANH);
        saoChep.setForeground(Color.WHITE);
        saoChep.setAlignmentX(LEFT_ALIGNMENT);
        saoChep.addActionListener(e -> {
            String noiDung = moTa.getText().trim();
            if (noiDung.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Vui lòng mô tả sự cố trước khi sao chép.");
                return;
            }
            String baoCao = "HỖ TRỢ MEDIDENT\nVai trò: " + vaiTro + "\nNhóm: "
                    + loai.getSelectedItem() + "\nVấn đề: " + noiDung;
            Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(baoCao), null);
            JOptionPane.showMessageDialog(this, "Đã sao chép. Hãy chuyển nội dung cho người phụ trách của phòng khám.");
        });
        trang.add(saoChep);
        JPanel khung = new JPanel(new BorderLayout());
        khung.setBackground(NEN);
        khung.add(trang, BorderLayout.NORTH);
        JScrollPane cuonTrang = new JScrollPane(khung);
        cuonTrang.setBorder(null);
        cuonTrang.getViewport().setBackground(NEN);
        cuonTrang.getVerticalScrollBar().setUnitIncrement(18);
        return cuonTrang;
    }

    private void locHuongDan() {
        danhSach.removeAll();
        String tu = chuanHoa(timKiem.getText());
        String chon = (String) nhom.getSelectedItem();
        int so = 0;
        for (String[] muc : HUONG_DAN) {
            if (!"Tất cả".equals(chon) && !muc[0].equals(chon)) continue;
            if (!chuanHoa(muc[0] + " " + muc[1] + " " + muc[2]).contains(tu)) continue;
            JPanel the = new JPanel();
            the.setLayout(new BoxLayout(the, BoxLayout.Y_AXIS));
            the.setBackground(Color.WHITE);
            the.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(GiaoDienThongNhat.VIEN),
                    BorderFactory.createEmptyBorder(13, 18, 15, 18)));
            the.setAlignmentX(LEFT_ALIGNMENT);
            the.add(nhan(muc[0] + "  •  " + muc[1], 15, true, CHU));
            the.add(Box.createVerticalStrut(7));
            JTextArea cachXuLy = new JTextArea(muc[2], 3, 50);
            cachXuLy.setLineWrap(true);
            cachXuLy.setWrapStyleWord(true);
            cachXuLy.setEditable(false);
            cachXuLy.setFocusable(false);
            cachXuLy.setOpaque(false);
            cachXuLy.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            cachXuLy.setForeground(PHU);
            the.add(cachXuLy);
            the.setMaximumSize(new Dimension(Integer.MAX_VALUE, the.getPreferredSize().height));
            danhSach.add(the);
            danhSach.add(Box.createVerticalStrut(10));
            so++;
        }
        if (so == 0) themDong(danhSach, "Không tìm thấy nội dung phù hợp. Hãy thử từ khóa khác hoặc chọn Tất cả.", 13, false);
        ketQua.setText(so + " hướng dẫn phù hợp");
        ketQua.setForeground(PHU);
        danhSach.revalidate();
        danhSach.repaint();
    }

    private static String chuanHoa(String s) {
        return Normalizer.normalize(s == null ? "" : s, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").replace('đ', 'd').replace('Đ', 'D')
                .toLowerCase(Locale.ROOT).trim();
    }

    private static JLabel nhan(String chu, int co, boolean dam, Color mau) {
        JLabel l = new JLabel(chu);
        l.setFont(new Font("Segoe UI", dam ? Font.BOLD : Font.PLAIN, co));
        l.setForeground(mau);
        l.setAlignmentX(LEFT_ALIGNMENT);
        return l;
    }

    private static void themDong(JPanel p, String chu, int co, boolean dam) {
        p.add(nhan(chu, co, dam, dam ? CHU : PHU));
    }
}
