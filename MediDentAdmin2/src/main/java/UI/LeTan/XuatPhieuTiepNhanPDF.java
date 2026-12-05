package UI.LeTan;

import Entity.BenhNhan;
import Entity.PhieuKham;

import java.awt.Component;
import java.awt.Desktop;
import java.io.File;
import java.util.Collections;
import javax.swing.JOptionPane;

/** Xuất phiếu tiếp nhận thành PDF A4 và mở ngay để in. */
public final class XuatPhieuTiepNhanPDF {
    private XuatPhieuTiepNhanPDF() {}

    public static void xuat(Component cha, PhieuKham pk, BenhNhan bn, String lyDo, String bacSi) {
        if (pk == null) {
            JOptionPane.showMessageDialog(cha, "Chưa có phiếu tiếp nhận để in.", "Thông báo",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        try {
            File thuMuc = new File(System.getProperty("java.io.tmpdir"), "MediDent");
            thuMuc.mkdirs();
            File tep = new File(thuMuc, String.format("PhieuTiepNhan_PK%03d.pdf", pk.getMaPK()));
            XuatHoaDonPDF.ghiPdf(Collections.singletonList(VePhieuTiepNhan.ve(pk, bn, lyDo, bacSi)), tep);
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.OPEN)) {
                Desktop.getDesktop().open(tep);
            } else {
                JOptionPane.showMessageDialog(cha, "Đã tạo phiếu tiếp nhận:\n" + tep.getAbsolutePath(),
                        "In phiếu tiếp nhận", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(cha, "Không tạo được phiếu tiếp nhận: " + ex.getMessage(),
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }
}