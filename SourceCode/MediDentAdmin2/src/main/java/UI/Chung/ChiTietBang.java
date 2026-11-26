package UI.Chung;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.table.TableModel;
import javax.swing.event.TableModelListener;
import javax.swing.border.EmptyBorder;

/**
 * Tự động gắn vùng hiển thị thông tin chi tiết bên dưới JTable.
 * Panel chứa JTable phải đặt JScrollPane ở BorderLayout.CENTER.
 */
public final class ChiTietBang {

	private static final Color NEN = Color.WHITE;
	private static final Color VIEN = GiaoDienThongNhat.VIEN;
	private static final Color XANH = GiaoDienThongNhat.XANH;
	private static final Color CHU = GiaoDienThongNhat.CHU;
	private static final Color CHU_PHU = GiaoDienThongNhat.CHU_PHU;

    private ChiTietBang() { }

    /** Tự tìm JTable bên trong container và gắn vùng thông tin chi tiết. */
    public static void tuDongGan(Container goc) {
        if (goc == null) return;

        if (goc instanceof JComponent c
                && Boolean.TRUE.equals(c.getClientProperty("medident.khongChiTiet"))) {
            return;
        }

        for (Component tp : goc.getComponents()) {
            if (tp instanceof JScrollPane cuon
                    && cuon.getViewport().getView() instanceof JTable bang
                    && goc.getLayout() instanceof BorderLayout boCuc
                    && BorderLayout.CENTER.equals(boCuc.getConstraints(cuon))) {

                if (Boolean.TRUE.equals(bang.getClientProperty("medident.chiTietDaGan"))) {
                    continue;
                }
                bang.putClientProperty("medident.chiTietDaGan", Boolean.TRUE);

                JPanel chiTiet = new JPanel(new BorderLayout(0, 12));
                chiTiet.setBackground(NEN);
                chiTiet.setBorder(new EmptyBorder(14, 18, 14, 18));
                chiTiet.setPreferredSize(new Dimension(0, 220));
                chiTiet.setMinimumSize(new Dimension(0, 155));

                // Tiêu đề và trạng thái chọn dòng.
                JPanel dauTrang = new JPanel(new BorderLayout(10, 0));
                dauTrang.setOpaque(false);

                JPanel tieuDe = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
                tieuDe.setOpaque(false);

                JPanel vachXanh = new JPanel();
                vachXanh.setBackground(XANH);
                vachXanh.setPreferredSize(new Dimension(4, 23));

                JLabel tenTieuDe = new JLabel("THÔNG TIN CHI TIẾT");
                tenTieuDe.setFont(new Font("Segoe UI", Font.BOLD, 15));
                tenTieuDe.setForeground(XANH);
                tieuDe.add(vachXanh);
                tieuDe.add(tenTieuDe);

                JLabel trangThai = new JLabel("Chưa chọn dòng");
                trangThai.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                trangThai.setForeground(CHU_PHU);

                dauTrang.add(tieuDe, BorderLayout.WEST);
                dauTrang.add(trangThai, BorderLayout.EAST);
                dauTrang.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, VIEN));
                chiTiet.add(dauTrang, BorderLayout.NORTH);

                // Khu vực chứa các trường lấy trực tiếp từ TableModel.
                JPanel noiDung = new JPanel(new GridLayout(0, 3, 18, 12));
                noiDung.setOpaque(false);
                noiDung.setBorder(new EmptyBorder(4, 2, 4, 2));

                JPanel trangRong = new JPanel(new GridBagLayout());
                trangRong.setOpaque(false);
                JLabel nhac = new JLabel("Chọn một dòng trong bảng để xem thông tin chi tiết.");
                nhac.setFont(new Font("Segoe UI", Font.ITALIC, 13));
                nhac.setForeground(CHU_PHU);
                trangRong.add(nhac);

                CardLayout card = new CardLayout();
                JPanel khuHienThi = new JPanel(card);
                khuHienThi.setOpaque(false);
                khuHienThi.add(trangRong, "RONG");
                khuHienThi.add(noiDung, "CHI_TIET");

                // Cho phép cuộn nếu bảng có nhiều cột.
                JScrollPane cuonChiTiet = new JScrollPane(khuHienThi);
                cuonChiTiet.setBorder(null);
                cuonChiTiet.setOpaque(false);
                cuonChiTiet.getViewport().setOpaque(false);
                cuonChiTiet.getVerticalScrollBar().setUnitIncrement(16);
                chiTiet.add(cuonChiTiet, BorderLayout.CENTER);

                Runnable capNhat = () -> {
                    noiDung.removeAll();

                    int hang = bang.getSelectedRow();
                    TableModel model = bang.getModel();

                    if (hang < 0) {
                        trangThai.setText("Chưa chọn dòng");
                        card.show(khuHienThi, "RONG");
                    } else {
                        int hangModel = bang.convertRowIndexToModel(hang);

                        if (hangModel >= 0 && hangModel < model.getRowCount()) {
                            trangThai.setText("Dòng " + (hang + 1) + " / " + bang.getRowCount());

                            for (int i = 0; i < model.getColumnCount(); i++) {
                                Object giaTri = model.getValueAt(hangModel, i);
                                String noiDungO = giaTri == null ? "—" : giaTri.toString();
                                noiDung.add(taoTruong(model.getColumnName(i), noiDungO));
                            }

                            card.show(khuHienThi, "CHI_TIET");
                        } else {
                            trangThai.setText("Chưa chọn dòng");
                            card.show(khuHienThi, "RONG");
                        }
                    }

                    noiDung.revalidate();
                    noiDung.repaint();
                    khuHienThi.revalidate();
                    khuHienThi.repaint();
                };

                // Cập nhật khi người dùng chọn hoặc bỏ chọn dòng.
                bang.getSelectionModel().addListSelectionListener(e -> {
                    if (!e.getValueIsAdjusting()) capNhat.run();
                });

                // Cập nhật khi dữ liệu trong TableModel thay đổi.
                TableModelListener ngheDuLieu = e -> capNhat.run();
                bang.getModel().addTableModelListener(ngheDuLieu);

                // Nếu JTable được gán một TableModel mới, chuyển listener sang model mới.
                bang.addPropertyChangeListener("model", e -> {
                    if (e.getOldValue() instanceof TableModel cu) {
                        cu.removeTableModelListener(ngheDuLieu);
                    }
                    if (e.getNewValue() instanceof TableModel moi) {
                        moi.addTableModelListener(ngheDuLieu);
                    }
                    capNhat.run();
                });

                capNhat.run();

                // Đặt bảng ở trên và thông tin chi tiết ở dưới.
                goc.remove(cuon);
                JSplitPane chia = new JSplitPane(JSplitPane.VERTICAL_SPLIT, cuon, chiTiet);
                chia.setBorder(null);
                chia.setDividerSize(5);
                chia.setContinuousLayout(true);
                chia.setResizeWeight(1.0);
                cuon.setMinimumSize(new Dimension(0, 150));
                goc.add(chia, BorderLayout.CENTER);

                chia.addComponentListener(new ComponentAdapter() {
                    private boolean daDat;

                    @Override
                    public void componentResized(ComponentEvent e) {
                        if (daDat || chia.getHeight() <= 0) return;
                        daDat = true;
                        int cao = Math.min(220, Math.max(155, chia.getHeight() - 155));
                        chia.setDividerLocation(chia.getHeight() - cao - chia.getDividerSize());
                    }
                });

                goc.revalidate();
                goc.repaint();
                return;
            }

            if (tp instanceof Container benTrong) {
                tuDongGan(benTrong);
            }
        }
    }

    /** Tạo một cặp nhãn - giá trị cho mỗi cột của JTable. */
    private static JPanel taoTruong(String tenTruong, String giaTri) {
        JPanel truong = new JPanel(new BorderLayout(0, 5));
        truong.setOpaque(false);
        truong.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, VIEN),
                new EmptyBorder(2, 2, 7, 2)
        ));

        JLabel nhan = new JLabel(tenTruong);
        nhan.setFont(new Font("Segoe UI", Font.BOLD, 12));
        nhan.setForeground(CHU_PHU);

        JTextArea giaTriO = new JTextArea(giaTri);
        giaTriO.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        giaTriO.setForeground(CHU);
        giaTriO.setEditable(false);
        giaTriO.setFocusable(false);
        giaTriO.setLineWrap(true);
        giaTriO.setWrapStyleWord(true);
        giaTriO.setOpaque(false);
        giaTriO.setBorder(null);
        giaTriO.setToolTipText(giaTri);

        truong.add(nhan, BorderLayout.NORTH);
        truong.add(giaTriO, BorderLayout.CENTER);
        return truong;
    }
}
