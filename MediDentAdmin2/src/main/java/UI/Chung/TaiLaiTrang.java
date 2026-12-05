
package UI.Chung;

import java.awt.*;
import javax.swing.*;

public final class TaiLaiTrang {
    private TaiLaiTrang() {}

    public static JButton timNutTaiLai(Container goc) {
        for (Component c : goc.getComponents()) {
            if (c instanceof JButton nut) {
                String chu = nut.getText() == null
                        ? "" : nut.getText().trim();

                if (chu.equalsIgnoreCase("Tải lại")
                        || chu.equalsIgnoreCase("Làm mới")
                        || chu.equalsIgnoreCase("Tải lại dữ liệu"))
                    return nut;
            }

            if (c instanceof Container con) {
                JButton timThay = timNutTaiLai(con);
                if (timThay != null) return timThay;
            }
        }
        return null;
    }

    public static boolean coNutTaiLai(Container goc) {
        return timNutTaiLai(goc) != null;
    }

    // Giữ chữ ký cũ để những Panel đang gọi vẫn hoạt động.
    public static JPanel bocTrang(JPanel noiDung, Runnable taiLai) {
        if (coNutTaiLai(noiDung)) return noiDung;

        JPanel khung = new JPanel(new BorderLayout());
        khung.setBackground(GiaoDienThongNhat.NEN);

        JPanel congCu = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 10, 5));
        congCu.setOpaque(false);

        JButton nut = GiaoDienThongNhat.nut("Tải lại", false);
        nut.addActionListener(e -> taiLai.run());
        congCu.add(nut);

        khung.add(congCu, BorderLayout.NORTH);
        khung.add(noiDung, BorderLayout.CENTER);
        return khung;
    }
}
