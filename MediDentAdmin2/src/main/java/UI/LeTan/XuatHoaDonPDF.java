package UI.LeTan;

import Entity.ChiTietHoaDon;
import Entity.HoaDon;
import DAO.HoaDonLeTanDAO;
import java.awt.Component;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.List;
import java.util.Locale;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.filechooser.FileNameExtensionFilter;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.graphics.image.LosslessFactory;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;

/** Chỉ định dạng và xuất PDF; không can thiệp nghiệp vụ thu tiền. */
public final class XuatHoaDonPDF {
    private XuatHoaDonPDF() {}

    public static void xuat(Component cha, HoaDon hoaDon, List<ChiTietHoaDon> dichVu) throws Exception {
        if (hoaDon == null) throw new IllegalArgumentException("Chưa chọn hóa đơn.");
        JFileChooser chon = new JFileChooser();
        chon.setDialogTitle("Lưu hóa đơn PDF");
        chon.setFileFilter(new FileNameExtensionFilter("PDF (*.pdf)", "pdf"));
        chon.setSelectedFile(new File("HoaDon_HD" + hoaDon.getMaHD() + ".pdf"));
        if (chon.showSaveDialog(cha) != JFileChooser.APPROVE_OPTION) return;
        File tep = chon.getSelectedFile();
        if (!tep.getName().toLowerCase(Locale.ROOT).endsWith(".pdf"))
            tep = new File(tep.getParentFile(), tep.getName() + ".pdf");
        if (tep.exists() && JOptionPane.showConfirmDialog(cha, "Ghi đè file đã có?", "Xuất PDF",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;

        String bacSi = "Chưa cập nhật";
        try {
            Entity.HoaDon chiTiet = new HoaDonLeTanDAO().timDayDu(hoaDon.getMaHD());
            if (chiTiet != null && DAO.HoaDonLeTanDAO.tenBacSi(chiTiet) != null && !DAO.HoaDonLeTanDAO.tenBacSi(chiTiet).isBlank())
                bacSi = DAO.HoaDonLeTanDAO.tenBacSi(chiTiet);
        } catch (java.sql.SQLException ex) {
            // Dữ liệu bác sĩ có thể chưa được nhập; không làm hỏng chứng từ thanh toán.
        }
        ghiPdf(VeHoaDon.ve(hoaDon, dichVu, bacSi), tep);
        JOptionPane.showMessageDialog(cha, "Đã lưu hóa đơn PDF:\n" + tep.getAbsolutePath());
    }

    /** Ghi các trang ảnh A4 thành một file PDF. */
    static void ghiPdf(List<BufferedImage> trang, File tep) throws java.io.IOException {
        try (PDDocument pdf = new PDDocument()) {
            for (BufferedImage anhTrang : trang) {
                PDPage page = new PDPage(PDRectangle.A4);
                pdf.addPage(page);
                PDImageXObject anh = LosslessFactory.createFromImage(pdf, anhTrang);
                try (PDPageContentStream noiDung = new PDPageContentStream(pdf, page)) {
                    noiDung.drawImage(anh, 0, 0, page.getMediaBox().getWidth(), page.getMediaBox().getHeight());
                }
            }
            pdf.save(tep);
        }
    }
}