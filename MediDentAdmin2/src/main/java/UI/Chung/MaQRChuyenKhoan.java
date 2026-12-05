package UI.Chung;

import Entity.CauHinhChuyenKhoan;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;
import java.awt.image.BufferedImage;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.text.NumberFormat;
import java.util.Locale;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import javax.swing.BorderFactory;

/** VietQR chuyển tiền tài khoản (NAPAS QRIBFTTA). In trước khi nhận tiền, không xác nhận giao dịch. */
public final class MaQRChuyenKhoan {
    private MaQRChuyenKhoan() { }

    private static String truong(String id,String giaTri) {
        if (giaTri.length()>99) throw new IllegalArgumentException("Trường QR quá dài.");
        return id+String.format(Locale.ROOT,"%02d",giaTri.length())+giaTri;
    }

    public static String noiDung(CauHinhChuyenKhoan nh,BigDecimal tien,int maPK) {
        return noiDung(nh,tien,maPK,"");
    }

    public static String noiDung(CauHinhChuyenKhoan nh,BigDecimal tien,int maPK,String benhNhan) {
        if (nh==null || !nh.getBinNganHang().matches("[0-9]{6}") || !nh.getSoTaiKhoan().matches("[0-9]{6,19}"))
            throw new IllegalArgumentException("Thông tin ngân hàng không hợp lệ.");
        if(tien==null || tien.signum()<=0 || tien.stripTrailingZeros().scale()>0)
            throw new IllegalArgumentException("Số tiền QR phải là số VND nguyên dương.");
        String ten=benhNhan==null?"":benhNhan.trim();
        String soTien=NumberFormat.getNumberInstance(Locale.forLanguageTag("vi-VN")).format(tien);
        return "MEDIDENT - THONG TIN CHUYEN KHOAN\n"
                + "Ngan hang (BIN): " + nh.getBinNganHang() + "\n"
                + "So tai khoan: " + nh.getSoTaiKhoan() + "\n"
                + "Chu tai khoan: " + nh.getChuTaiKhoan() + "\n"
                + "So tien: " + soTien + " VND\n"
                + "Noi dung: MEDIDENT PK" + maPK + (ten.isEmpty()?"":" - " + ten);
    }

    public static BufferedImage anh(String noiDung,int kichThuoc) throws WriterException {
        BitMatrix matran=new QRCodeWriter().encode(noiDung,BarcodeFormat.QR_CODE,kichThuoc,kichThuoc);
        BufferedImage anh=new BufferedImage(matran.getWidth(),matran.getHeight(),BufferedImage.TYPE_INT_RGB);
        for(int y=0;y<matran.getHeight();y++)
            for(int x=0;x<matran.getWidth();x++)
                anh.setRGB(x,y,matran.get(x,y)?Color.BLACK.getRGB():Color.WHITE.getRGB());
        return anh;
    }

    /** Hiển thị và cho in mã QR trên máy in đã chọn. Không tự xác nhận đã thu tiền. */
    public static void hienThi(Component cha,CauHinhChuyenKhoan nh,BigDecimal tien,int maPK) throws Exception {
        BufferedImage anh=anh(noiDung(nh,tien,maPK),300);
        String soTien=NumberFormat.getNumberInstance(Locale.forLanguageTag("vi-VN")).format(tien)+" đ";
        JDialog dlg=new JDialog(SwingUtilities.getWindowAncestor(cha),"Mã QR chuyển khoản - PK"+maPK,
                JDialog.ModalityType.APPLICATION_MODAL);
        JPanel box=new JPanel(new BorderLayout(4,12));box.setBackground(Color.WHITE);
        box.setBorder(BorderFactory.createEmptyBorder(20,25,20,25));
        JLabel title=new JLabel("QUÉT QR ĐỂ XEM THÔNG TIN CHUYỂN KHOẢN",SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI",Font.BOLD,17));title.setForeground(new Color(2,132,199));
        box.add(title,BorderLayout.NORTH);
        JLabel image=new JLabel(new ImageIcon(anh),SwingConstants.CENTER);box.add(image,BorderLayout.CENTER);
        JPanel below=new JPanel(new java.awt.GridLayout(4,1,0,3));below.setBackground(Color.WHITE);
        for(String s:new String[]{"Ngân hàng (BIN): "+nh.getBinNganHang(),"Số tài khoản: "+nh.getSoTaiKhoan(),
                "Chủ tài khoản: "+nh.getChuTaiKhoan(),"Số tiền: "+soTien+" • Nội dung: MEDIDENT PK"+maPK}) {
            JLabel line=new JLabel(s,SwingConstants.CENTER);line.setFont(new Font("Segoe UI",Font.PLAIN,13));below.add(line);
        }
        JPanel footer=new JPanel(new BorderLayout(0,8));footer.setBackground(Color.WHITE);
        footer.add(below,BorderLayout.CENTER);
        JPanel actions=new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.CENTER,10,5));actions.setOpaque(false);
        JButton print=new JButton("In mã QR");JButton close=new JButton("Đóng");
        print.addActionListener(e->{
            PrinterJob job=PrinterJob.getPrinterJob();job.setJobName("MediDent QR PK"+maPK);
            job.setPrintable((graphics,format,index)->{
                if(index>0)return java.awt.print.Printable.NO_SUCH_PAGE;
                Graphics2D g=(Graphics2D)graphics.create();
                try {
                    g.translate(format.getImageableX(),format.getImageableY());
                    double scale=Math.min(format.getImageableWidth()/390,format.getImageableHeight()/460);
                    g.scale(scale,scale);g.setColor(Color.BLACK);
                    g.setFont(new Font("SansSerif",Font.BOLD,18));g.drawString("MEDIDENT - QR CHUYEN KHOAN",35,32);
                    g.drawImage(anh,45,50,300,300,null);
                    g.setFont(new Font("SansSerif",Font.PLAIN,13));
                    g.drawString("BIN: "+nh.getBinNganHang()+" | STK: "+nh.getSoTaiKhoan(),20,368);
                    g.drawString("Chu TK: "+nh.getChuTaiKhoan(),20,388);
                    g.drawString("So tien: "+soTien+" | MEDIDENT PK"+maPK,20,408);
                    g.drawString("Vui long kiem tra nguoi nhan truoc khi chuyen",20,436);
                    return java.awt.print.Printable.PAGE_EXISTS;
                }finally{g.dispose();}
            });
            if(job.printDialog())try{job.print();}catch(PrinterException ex){
                javax.swing.JOptionPane.showMessageDialog(dlg,"Lỗi in QR: "+ex.getMessage());
            }
        });
        close.addActionListener(e->dlg.dispose());actions.add(print);actions.add(close);
        footer.add(actions,BorderLayout.SOUTH);box.add(footer,BorderLayout.SOUTH);
        dlg.setContentPane(box);dlg.setSize(520,580);dlg.setLocationRelativeTo(cha);dlg.setVisible(true);
    }
}
