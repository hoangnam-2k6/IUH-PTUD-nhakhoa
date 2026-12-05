package UI.Chung;

import java.awt.*;
import java.math.BigDecimal;
import java.util.*;
import javax.swing.*;
import javax.swing.table.TableModel;

/** Biểu đồ cột dùng dữ liệu đúng từ bảng báo cáo, không cần thư viện ngoài. */
public final class BieuDoThongKe extends JPanel {
    private final java.util.List<String> nhan = new ArrayList<>();
    private final java.util.List<Double> soLieu = new ArrayList<>();
    private String ten = "Biểu đồ thống kê";

    public BieuDoThongKe() { setBackground(Color.WHITE); setPreferredSize(new Dimension(400, 220)); }
    public void capNhat(TableModel model, String loai) {
        nhan.clear(); soLieu.clear(); ten = "Biểu đồ " + loai.toLowerCase(java.util.Locale.ROOT);
        int col = model.getColumnCount() - 1;
        if (col < 0) { repaint(); return; }
        for (int r = 0; r < model.getRowCount(); r++) {
            Object v = model.getValueAt(r, col);
            if (v instanceof Number n) {
                nhan.add(String.valueOf(model.getValueAt(r, Math.min(1, col))));
                soLieu.add(Math.max(0d, n.doubleValue()));
            }
        }
        repaint();
    }
    @Override protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w=getWidth(), h=getHeight(), left=68, right=22, top=35, bottom=48;
            g.setColor(GiaoDienThongNhat.CHU); g.setFont(new Font("Segoe UI",Font.BOLD,13));g.drawString(ten,16,20);
            g.setColor(GiaoDienThongNhat.VIEN);g.drawLine(left,h-bottom,w-right,h-bottom);
            if (soLieu.isEmpty()) {g.setColor(GiaoDienThongNhat.CHU_PHU);g.drawString("Không có dữ liệu để vẽ biểu đồ",left+20,h/2);return;}
            double max=soLieu.stream().mapToDouble(Double::doubleValue).max().orElse(0);
            if(max<=0) max=1;
            int n=soLieu.size(), span=Math.max(1,w-left-right), plot=Math.max(1,h-top-bottom);
            int step=Math.max(1,span/n), bar=Math.max(3,Math.min(48,step-8));
            for(int i=0;i<n;i++) {
                int bh=(int)Math.round(plot*soLieu.get(i)/max);
                int x=left+i*step+(step-bar)/2;
                g.setColor(GiaoDienThongNhat.XANH); g.fillRoundRect(x,h-bottom-bh,bar,bh,6,6);
                g.setColor(GiaoDienThongNhat.CHU_PHU);g.setFont(new Font("Segoe UI",Font.PLAIN,10));
                String label=nhan.get(i); if(label.length()>12) label=label.substring(0,11)+"…";
                if(step>=32)g.drawString(label,x,h-bottom+16);
            }
            g.setColor(GiaoDienThongNhat.CHU_PHU);g.drawString(String.format(java.util.Locale.US,"%.0f",max),8,top+6);
            g.drawString("0",48,h-bottom+5);
        } finally {g.dispose();}
    }
}
