package UI.QuanLy;

import DAO.ThongKeMoRongDAO;
import java.awt.*;
import java.io.File;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.Locale;
import java.util.Objects;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/** Bảng báo cáo thống kê, không có biểu đồ; chỉ xuất Word DOCX. */
public class BaoCaoThongKePanel extends JPanel {
    private final ChucNangThongKe chucNang = new ChucNangThongKe();
    private final ChonKhoangNgay khoangNgay = new ChonKhoangNgay();
    private final JComboBox<String> loaiBaoCao = new JComboBox<>(new String[]{"Doanh thu", "Lượt khám"});
    private final JButton apDung = GiaoDienChung.nut("Áp dụng", true);
    private final JButton taiLai = GiaoDienChung.nut("Tải lại", false);
//    private final JButton xuatWord = GiaoDienChung.nut("Xuất Word", false);
    private final DefaultTableModel model = new DefaultTableModel(new String[]{
            "STT", "Kỳ báo cáo", "Hóa đơn đã thu", "Hóa đơn chờ", "Doanh thu (VNĐ)"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable bang = new JTable(model);
    private final NumberFormat dinhDang = NumberFormat.getNumberInstance(Locale.forLanguageTag("vi-VN"));
    private String loaiDaLoc;
    private LocalDate tuDaLoc, denDaLoc;
    private boolean dangTai;

    public BaoCaoThongKePanel() {
        setLayout(new BorderLayout(9, 12));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(14, 15, 14, 15));
        JPanel tren = new JPanel(new BorderLayout(0, 12));
        tren.setOpaque(false);
        tren.add(GiaoDienChung.tieuDe("BÁO CÁO - THỐNG KÊ"), BorderLayout.NORTH);
        khoangNgay.setPreferredSize(new Dimension(235, 32));
        loaiBaoCao.setPreferredSize(new Dimension(130, 32));
        JPanel congCu = GiaoDienChung.thanhCongCu(new JLabel("Thời gian:"), khoangNgay, new JLabel("Loại báo cáo:"), loaiBaoCao,apDung,  taiLai);
        tren.add(congCu, BorderLayout.CENTER);
        add(tren, BorderLayout.NORTH);
        GiaoDienChung.bang(bang);
        bang.setAutoCreateRowSorter(false);
        bang.setRowSorter(null);
        JScrollPane cuon = new JScrollPane(bang);
        cuon.setBorder(BorderFactory.createLineBorder(GiaoDienChung.VIEN));
        add(cuon, BorderLayout.CENTER);
        // Chỉ giữ bảng; không có biểu đồ, chân trang hoặc chi tiết dưới bảng.
        putClientProperty("medident.khongChiTiet", true);
        dinhDang.setMaximumFractionDigits(0);
        datNutXuat(false);
        apDung.addActionListener(e -> taiBaoCao());
        taiLai.addActionListener(e -> taiBaoCao());
//        xuatWord.addActionListener(e -> xuatWord());

        khoangNgay.datKhiThayDoi(() -> datNutXuat(false));
        loaiBaoCao.addActionListener(e -> datNutXuat(false));
        addHierarchyListener(e -> {
            if ((e.getChangeFlags() & java.awt.event.HierarchyEvent.SHOWING_CHANGED) != 0 && isShowing()) taiBaoCao();
        });
    }

    private void datNutXuat(boolean choPhep) {
//        xuatWord.setEnabled(choPhep);

    }

    public void taiBaoCao() {
        if (dangTai) return;
        String loai = (String) loaiBaoCao.getSelectedItem();
        LocalDate tu, den;
        try {
            tu = khoangNgay.layTuNgay();
            den = khoangNgay.layDenNgay();
        } catch (Exception ex) {
            GiaoDienChung.baoLoi(this, ex);
            return;
        }
        dangTai = true;
        datNutXuat(false);
        apDung.setEnabled(false);
        taiLai.setEnabled(false);
        khoangNgay.setEnabled(false);
        loaiBaoCao.setEnabled(false);

        new SwingWorker<ChucNangThongKe.BaoCao, Void>() {
            @Override protected ChucNangThongKe.BaoCao doInBackground() throws Exception {
                return chucNang.tai(loai, tu, den);
            }
            @Override protected void done() {
                try {
                    ChucNangThongKe.BaoCao ketQua = get();
                    model.setColumnIdentifiers(ketQua.bang().cot());
                    model.setRowCount(0);
                    for (Object[] dong : ketQua.bang().dong()) model.addRow(dong);
                    dinhDangBang();
                    loaiDaLoc = loai;
                    tuDaLoc = tu;
                    denDaLoc = den;
                    datNutXuat(model.getRowCount() > 0);
                } catch (Exception ex) {
                    loaiDaLoc = null;
                    model.setRowCount(0);
                    GiaoDienChung.baoLoi(BaoCaoThongKePanel.this, ex);
                } finally {
                    dangTai = false;
                    apDung.setEnabled(true);
                    taiLai.setEnabled(true);
                    khoangNgay.setEnabled(true);
                    loaiBaoCao.setEnabled(true);
                }
            }
        }.execute();
    }

    private void dinhDangBang() {
        GiaoDienChung.bang(bang);
        bang.setAutoCreateRowSorter(false);
        bang.setRowSorter(null);
        DefaultTableCellRenderer canLe = new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean selected, boolean focus, int hang, int cot) {
                super.getTableCellRendererComponent(table, value, selected, focus, hang, cot);
                setText(value instanceof Number ? dinhDang.format(value) : Objects.toString(value, ""));
                setHorizontalAlignment(cot == 0 ? SwingConstants.CENTER :
                        value instanceof Number ? SwingConstants.RIGHT : SwingConstants.LEFT);
                setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                setToolTipText(Objects.toString(value, ""));
                return this;
            }
        };
        for (int i = 0; i < bang.getColumnCount(); i++) bang.getColumnModel().getColumn(i).setCellRenderer(canLe);
        if (bang.getColumnCount() > 0) bang.getColumnModel().getColumn(0).setPreferredWidth(50);
    }

    // Chỉ xuất dữ liệu báo cáo đã được áp dụng bộ lọc.
//    private void xuatWord() {
//        try {
//            if (dangTai || loaiDaLoc == null || model.getRowCount() == 0
//                    || !Objects.equals(loaiDaLoc, loaiBaoCao.getSelectedItem())
//                    || !Objects.equals(tuDaLoc, khoangNgay.layTuNgay())
//                    || !Objects.equals(denDaLoc, khoangNgay.layDenNgay())) {
//                JOptionPane.showMessageDialog(this, "Hãy nhấn Áp dụng trước khi xuất Word.");
//                return;
//            }
//            JFileChooser chon = new JFileChooser();
//            chon.setDialogTitle("Xuất báo cáo Word");
//            chon.setFileFilter(new FileNameExtensionFilter("Word (*.docx)", "docx"));
//            chon.setSelectedFile(new File("BaoCao_MediDent_" + loaiDaLoc.replace(' ', '_') + ".docx"));
//            if (chon.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
//
//            File tep = chon.getSelectedFile();
//            if (!tep.getName().toLowerCase(Locale.ROOT).endsWith(".docx"))
//                tep = new File(tep.getAbsolutePath() + ".docx");
//            if (tep.exists() && JOptionPane.showConfirmDialog(this, "Ghi đè file đã tồn tại?",
//                    "Xác nhận", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_NO_OPTION) return;
//
//            XuatBaoCaoVanBan.xuatWord(tep.toPath(), loaiDaLoc, tuDaLoc, denDaLoc, model);
//            JOptionPane.showMessageDialog(this, "Đã xuất báo cáo Word:\n" + tep.getAbsolutePath());
//        } catch (Exception e) {
//            GiaoDienChung.baoLoi(this, e);
//        }
//    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame f = new JFrame("MediDent - Báo cáo thống kê");
            f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            f.setContentPane(new BaoCaoThongKePanel());
            f.setSize(1150, 720);
            f.setLocationRelativeTo(null);
            f.setVisible(true);
        });
    }
}