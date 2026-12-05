package UI.LeTan;

import Entity.CauHinhChuyenKhoan;
import Entity.ChiTietHoaDon;
import Entity.HoaDon;
import Entity.PhieuKham;
import DAO.ThanhToanDAO;
import UI.Chung.MaQRChuyenKhoan;
import java.awt.print.PrinterJob;
import java.awt.print.Printable;
import java.awt.Graphics2D;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;

/** Thanh toán & hóa đơn: bộ lọc, thống kê nhanh, danh sách hóa đơn và khung chi tiết bên phải. */
public final class ThanhToanPanel extends JPanel {
    private static final Color XANH=new Color(0x0284C7), NEN=new Color(0xF8FAFC);
    private static final Color VIEN=new Color(0xE2E8F0), CHU=new Color(0x0F172A), PHU=new Color(0x64748B);
    private static final NumberFormat TIEN=NumberFormat.getInstance(Locale.forLanguageTag("vi-VN"));
    private static final DateTimeFormatter NGAY=DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
    private static final DateTimeFormatter NGAY_GIO=DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final String TAT_CA="Tất cả", CHUA="Chưa thanh toán", DA="Đã thanh toán", DOI_SOAT="Cần đối soát";

    private final ThanhToanDAO dao;
    private final int actor;
    private final DefaultTableModel modelBang=model("Mã HĐ","Bệnh nhân","Ngày lập","Tổng tiền (VND)","Phương thức","Trạng thái");
    private final JTable bang=new JTable(modelBang);
    private final JTextField oTim=oText(14),oTu=oText(8),oDen=oText(8);
    private final JButton nutThu=nut("Thu tiền"),nutIn=nut("In hóa đơn"),nutHuy=nut("Hủy hóa đơn");
    private final JLabel lblChua=new JLabel("0 hóa đơn"),lblDa=new JLabel("0 hóa đơn");
    private List<HoaDon> tatCa=new ArrayList<>(),dangHien=new ArrayList<>();
    private int lanTai=0;

    public ThanhToanPanel(ThanhToanDAO dao,int maTK){
        this.dao=dao;actor=maTK;
        setLayout(new BorderLayout(0,14));setBackground(NEN);
        // Trang tự có bảng riêng, không gắn thêm khung "Thông tin chi tiết" dùng chung.
        putClientProperty("medident.khongChiTiet",Boolean.TRUE);
        setBorder(BorderFactory.createEmptyBorder(20,24,20,24));

        JLabel tieuDe=new JLabel("THANH TOÁN & HÓA ĐƠN");
        tieuDe.setFont(new Font("Segoe UI",Font.BOLD,25));tieuDe.setForeground(CHU);
        add(tieuDe,BorderLayout.NORTH);

        JPanel the=new JPanel(new BorderLayout(0,10));the.setBackground(Color.WHITE);
        the.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(VIEN),
                BorderFactory.createEmptyBorder(14,18,14,18)));
        JPanel tren=new JPanel();tren.setOpaque(false);tren.setLayout(new BoxLayout(tren,BoxLayout.Y_AXIS));
        JPanel loc=taoThanhLoc();loc.setAlignmentX(LEFT_ALIGNMENT);
        JPanel thongKe=taoTheThongKe();thongKe.setAlignmentX(LEFT_ALIGNMENT);
        tren.add(loc);tren.add(Box.createVerticalStrut(8));tren.add(thongKe);
        the.add(tren,BorderLayout.NORTH);

        dinhDangBang(bang);bang.setRowSorter(null);bang.setRowHeight(45);
        int[] rong={130,190,140,120,110,120};
        for(int i=0;i<rong.length;i++)bang.getColumnModel().getColumn(i).setPreferredWidth(rong[i]);
        bang.getSelectionModel().addListSelectionListener(e->{
            if(!e.getValueIsAdjusting()){capNhatNut();}});
        bang.addMouseListener(new java.awt.event.MouseAdapter(){
            @Override public void mouseClicked(java.awt.event.MouseEvent e){if(e.getClickCount()==2)xuatHoaDon();}
        });
        JScrollPane cuonBang=new JScrollPane(bang);cuonBang.setBorder(BorderFactory.createLineBorder(VIEN));
        the.add(cuonBang,BorderLayout.CENTER);

        JPanel thaoTac=new JPanel(new FlowLayout(FlowLayout.LEFT,10,0));thaoTac.setOpaque(false);
        nutHuy.setBackground(new Color(0xEF4444));
        thaoTac.add(nutThu);thaoTac.add(nutIn);thaoTac.add(nutHuy);
        the.add(thaoTac,BorderLayout.SOUTH);
        add(the,BorderLayout.CENTER);

        nutThu.addActionListener(e->moThanhToan());
        nutIn.addActionListener(e->xuatHoaDon());
        nutHuy.addActionListener(e->huyHoaDon());
        capNhatNut();taiDuLieu();
    }

    // ===== Dựng giao diện =====
    private JPanel taoThanhLoc(){
        JPanel p=new JPanel(new FlowLayout(FlowLayout.LEFT,8,0));p.setOpaque(false);
        p.add(nhan("Tìm kiếm:"));oTim.setPreferredSize(new Dimension(300,40));p.add(oTim);
        p.add(nhan("Từ ngày:"));oTu.setPreferredSize(new Dimension(145,40));p.add(oTu);
        JButton lichTu=nutNhe("Lịch");lichTu.addActionListener(e->moLich(lichTu,oTu));p.add(lichTu);
        p.add(nhan("Đến ngày:"));oDen.setPreferredSize(new Dimension(145,40));p.add(oDen);
        JButton lichDen=nutNhe("Lịch");lichDen.addActionListener(e->moLich(lichDen,oDen));p.add(lichDen);
        JButton tim=new JButton("Tìm kiếm");tim.setFont(new Font("Segoe UI",Font.BOLD,13));
        tim.setBackground(Color.WHITE);tim.setForeground(CHU);tim.setFocusPainted(false);
        tim.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(VIEN),
                BorderFactory.createEmptyBorder(11,22,11,22)));
        JButton xoa=nut("Xóa bộ lọc");xoa.setBackground(new Color(0xEF4444));
        tim.addActionListener(e->apDungLoc());
        xoa.addActionListener(e->{oTim.setText("");oTu.setText("");oDen.setText("");apDungLoc();});
        oTim.addActionListener(e->apDungLoc());
        p.add(tim);p.add(xoa);
        return p;
    }
    private JPanel taoTheThongKe(){
        JPanel p=new JPanel(new GridLayout(1,1,12,0));p.setOpaque(false);
        p.add(theThongKe("Chưa thanh toán",lblChua,new Color(0xFEF3C7),new Color(0xB45309)));
        return p;
    }
    private static JPanel theThongKe(String tieuDe,JLabel so,Color nen,Color chu){
        JPanel p=new JPanel(new GridLayout(2,1,0,4));p.setBackground(nen);
        p.setBorder(BorderFactory.createEmptyBorder(12,16,12,16));
        JLabel t=new JLabel(tieuDe);t.setFont(new Font("Segoe UI",Font.BOLD,12));t.setForeground(chu);
        so.setFont(new Font("Segoe UI",Font.BOLD,22));so.setForeground(chu);
        p.add(t);p.add(so);return p;
    }
    private static JLabel nhan(String s){JLabel l=new JLabel(s);l.setFont(new Font("Segoe UI",Font.PLAIN,13));
        l.setForeground(PHU);return l;}
    private static JPanel dong(String ten,JLabel gia,boolean dam){
        JPanel p=new JPanel(new BorderLayout());p.setOpaque(false);
        JLabel t=new JLabel(ten);t.setFont(new Font("Segoe UI",dam?Font.BOLD:Font.PLAIN,dam?14:13));
        t.setForeground(dam?CHU:PHU);p.add(t,BorderLayout.WEST);p.add(gia,BorderLayout.EAST);
        if(dam)p.setBorder(BorderFactory.createMatteBorder(1,0,0,0,VIEN));
        return p;
    }
    private static JTextField oText(int cot){
        JTextField t=new JTextField(cot);t.setFont(new Font("Segoe UI",Font.PLAIN,13));
        t.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(VIEN),
                BorderFactory.createEmptyBorder(6,10,6,10)));
        return t;
    }
    private static JButton nutNhe(String s){
        JButton b=new JButton(s);b.setFont(new Font("Segoe UI",Font.BOLD,12));
        b.setBackground(new Color(0xE0F2FE));b.setForeground(XANH);b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(BorderFactory.createEmptyBorder(11,14,11,14));return b;
    }

    // ===== Lịch chọn ngày cho ô lọc =====
    private void moLich(JButton neo,JTextField o){
        LocalDate goc;
        try{goc=docNgay(o);}catch(RuntimeException ex){goc=null;}
        YearMonth[] thang={YearMonth.from(goc==null?LocalDate.now():goc)};
        JPopupMenu pop=new JPopupMenu();
        JPanel khung=new JPanel(new BorderLayout(0,6));khung.setBackground(Color.WHITE);
        khung.setBorder(BorderFactory.createEmptyBorder(8,8,8,8));
        pop.add(khung);veLich(pop,khung,thang,o);
        pop.show(neo,0,neo.getHeight());
    }
    private void veLich(JPopupMenu pop,JPanel khung,YearMonth[] t,JTextField o){
        khung.removeAll();
        JPanel dau=new JPanel(new BorderLayout());dau.setOpaque(false);
        JButton truoc=nutNhe("<"),sau=nutNhe(">");
        truoc.addActionListener(e->{t[0]=t[0].minusMonths(1);veLich(pop,khung,t,o);});
        sau.addActionListener(e->{t[0]=t[0].plusMonths(1);veLich(pop,khung,t,o);});
        JLabel ten=new JLabel("Tháng "+t[0].getMonthValue()+" / "+t[0].getYear(),SwingConstants.CENTER);
        ten.setFont(new Font("Segoe UI",Font.BOLD,13));
        dau.add(truoc,BorderLayout.WEST);dau.add(ten,BorderLayout.CENTER);dau.add(sau,BorderLayout.EAST);
        JPanel luoi=new JPanel(new GridLayout(0,7,2,2));luoi.setOpaque(false);
        for(String s:new String[]{"T2","T3","T4","T5","T6","T7","CN"}){
            JLabel l=new JLabel(s,SwingConstants.CENTER);l.setForeground(PHU);luoi.add(l);
        }
        for(int i=1;i<t[0].atDay(1).getDayOfWeek().getValue();i++)luoi.add(new JLabel());
        for(int d=1;d<=t[0].lengthOfMonth();d++){
            LocalDate ngay=t[0].atDay(d);
            JButton b=new JButton(String.valueOf(d));b.setFocusPainted(false);b.setBackground(Color.WHITE);
            b.setMargin(new Insets(4,2,4,2));b.setBorder(BorderFactory.createLineBorder(VIEN));
            b.addActionListener(e->{o.setText(ngay.format(NGAY));pop.setVisible(false);});
            luoi.add(b);
        }
        khung.add(dau,BorderLayout.NORTH);khung.add(luoi,BorderLayout.CENTER);
        khung.setPreferredSize(new Dimension(300,270));
        khung.revalidate();khung.repaint();pop.pack();
    }
    private static LocalDate docNgay(JTextField o){
        String s=o.getText().trim();if(s.isEmpty())return null;
        try{return LocalDate.parse(s,NGAY);}
        catch(java.time.format.DateTimeParseException ex){
            throw new IllegalArgumentException("Ngày \""+s+"\" không hợp lệ. Nhập theo dạng dd/MM/yyyy hoặc bấm nút Lịch.");
        }
    }

    // ===== Bảng, định dạng, dữ liệu =====
    private static DefaultTableModel model(String... cot){return new DefaultTableModel(cot,0){
        @Override public boolean isCellEditable(int r,int c){return false;}
    };}
    private static JButton nut(String s){JButton b=new JButton(s);b.setFont(new Font("Segoe UI",Font.BOLD,12));
        b.setBackground(XANH);b.setForeground(Color.WHITE);b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(BorderFactory.createEmptyBorder(12,18,12,18));return b;}
    private static JPanel the(JComponent content){JPanel p=new JPanel(new BorderLayout());p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(VIEN),
                BorderFactory.createEmptyBorder(14,14,14,14)));p.add(content);return p;}
    private static void dinhDangBang(JTable t){
        t.setFont(new Font("Segoe UI",Font.PLAIN,13));t.setForeground(CHU);
        t.setRowHeight(46);t.setFillsViewportHeight(true);
        t.setShowVerticalLines(false);t.setShowHorizontalLines(true);
        t.setGridColor(VIEN);t.setIntercellSpacing(new Dimension(0,1));
        t.setSelectionBackground(new Color(0xDBEAFE));t.setSelectionForeground(CHU);
        t.setAutoCreateRowSorter(true);t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.getTableHeader().setFont(new Font("Segoe UI",Font.BOLD,12));
        t.getTableHeader().setBackground(new Color(0xE0F2FE));
        t.getTableHeader().setForeground(CHU);
        t.getTableHeader().setPreferredSize(new Dimension(0,42));
        t.getTableHeader().setReorderingAllowed(false);
        t.setDefaultRenderer(Object.class,new DefaultTableCellRenderer(){
            @Override public Component getTableCellRendererComponent(JTable bang,Object giaTri,
                    boolean chon,boolean focus,int hang,int cot){
                super.getTableCellRendererComponent(bang,giaTri,chon,focus,hang,cot);
                setBorder(BorderFactory.createEmptyBorder(0,12,0,12));
                setBackground(chon?new Color(0xDBEAFE):hang%2==0?Color.WHITE:new Color(0xF8FAFC));
                setForeground(CHU);setHorizontalAlignment(SwingConstants.LEFT);
                String tenCot=bang.getColumnName(cot);
                if(tenCot.equals("Tổng dịch vụ")||tenCot.equals("Tiền gốc")||tenCot.equals("Giảm")
                        ||tenCot.equals("Thành tiền")||tenCot.equals("Tổng tiền (VND)")||tenCot.equals("Đơn giá")
                        ||tenCot.equals("SL"))setHorizontalAlignment(SwingConstants.RIGHT);
                if(tenCot.equals("Trạng thái")){
                    setFont(getFont().deriveFont(Font.BOLD));
                    setForeground(DA.equals(giaTri)?new Color(0x047857)
                            :DOI_SOAT.equals(giaTri)?new Color(0xB91C1C):new Color(0xB45309));
                }
                return this;
            }
        });
    }
    private static String vnd(BigDecimal n){return TIEN.format(n==null?BigDecimal.ZERO:n)+" đ";}
    private static String so(BigDecimal n){return TIEN.format(n==null?BigDecimal.ZERO:n);}
    private static String tt(HoaDon h){
        String s=h.getTrangThai()==null?CHUA:h.getTrangThai().toString();
        return "Chờ thanh toán".equals(s)?CHUA:s;
    }
    private static String ma(HoaDon h){
        if(h.getMaHD()!=null&&h.getMaHD()>0)
            return "HD"+(h.getNgayLap()==null?"":h.getNgayLap().getYear())+"-"+String.format("%04d",h.getMaHD());
        return "PK"+h.getPhieuKham().getMaPK();
    }
    private static String ten(HoaDon h){return h.getPhieuKham().getBenhNhan().getHoTen();}

    private HoaDon chon(){int r=bang.getSelectedRow();return r>=0&&r<dangHien.size()?dangHien.get(r):null;}
    private HoaDon phieuChon(){HoaDon h=chon();return h!=null&&CHUA.equals(tt(h))?h:null;}

    private void capNhatNut(){
        HoaDon h=chon();boolean chua=h!=null&&CHUA.equals(tt(h)),da=h!=null&&DA.equals(tt(h));
        trangThaiNut(nutThu,chua);trangThaiNut(nutIn,da);
        nutHuy.setVisible(chua&&h.getMaHD()!=null&&h.getMaHD()>0);nutHuy.setEnabled(nutHuy.isVisible());
    }
    private static void trangThaiNut(JButton b,boolean bat){
        b.setEnabled(bat);
        b.setBackground(bat?XANH:new Color(0xE2E8F0));
        b.setForeground(bat?Color.WHITE:new Color(0x94A3B8));
    }

    private void taiDuLieu(){
        int phien=++lanTai;
        new SwingWorker<List<HoaDon>,Void>(){
            @Override protected List<HoaDon> doInBackground() throws Exception {return dao.hoaDonTatCa(actor);}
            @Override protected void done(){
                if(phien!=lanTai)return;
                try{tatCa=get();apDungLoc();}catch(Exception ex){baoLoi(ex);}
            }
        }.execute();
    }

    /** Lọc danh sách đã tải theo trạng thái, từ khóa và khoảng ngày lập. */
    private void apDungLoc(){
        LocalDate tu,den;
        try{tu=docNgay(oTu);den=docNgay(oDen);}
        catch(IllegalArgumentException ex){thongBao(ex.getMessage());return;}
        if(tu!=null&&den!=null&&tu.isAfter(den)){thongBao("Ngày bắt đầu không được sau ngày kết thúc.");return;}
        String loai=CHUA; // chỉ hiện hóa đơn / phiếu chưa thanh toán
        String tuKhoa=oTim.getText().trim().toLowerCase(Locale.ROOT);
        dangHien=tatCa.stream().filter(h->{
            if(!TAT_CA.equals(loai)&&!tt(h).equals(loai))return false;
            if(!tuKhoa.isEmpty()&&!(ma(h).toLowerCase(Locale.ROOT).contains(tuKhoa)
                    ||("pk"+h.getPhieuKham().getMaPK()).contains(tuKhoa)
                    ||ten(h).toLowerCase(Locale.ROOT).contains(tuKhoa)))return false;
            LocalDate ngay=h.getNgayLap()==null?null:h.getNgayLap().toLocalDate();
            if(tu!=null&&(ngay==null||ngay.isBefore(tu)))return false;
            return den==null||(ngay!=null&&!ngay.isAfter(den));
        }).collect(Collectors.toList());
        modelBang.setRowCount(0);
        for(HoaDon h:dangHien){
            boolean coHD=h.getMaHD()!=null&&h.getMaHD()>0;
            modelBang.addRow(new Object[]{ma(h),ten(h),
                    h.getNgayLap()==null?"—":h.getNgayLap().format(coHD?NGAY_GIO:DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                    so(h.getTongtien()),
                    h.getPhuongThucTT()==null||h.getPhuongThucTT().isBlank()?"—":h.getPhuongThucTT(),tt(h)});
        }
        long chua=tatCa.stream().filter(h->CHUA.equals(tt(h))).count();
        long da=tatCa.stream().filter(h->DA.equals(tt(h))).count();
        long doi=tatCa.stream().filter(h->DOI_SOAT.equals(tt(h))).count();
        lblChua.setText(chua+" hóa đơn");
        lblDa.setText(da+" hóa đơn"+(doi>0?"  ·  "+doi+" cần đối soát":""));
        bang.clearSelection();capNhatNut();
    }

    private void moThanhToan(){
        HoaDon p=phieuChon();if(p==null)return;
        nutThu.setEnabled(false);
        new SwingWorker<Object[],Void>(){
            @Override protected Object[] doInBackground() throws Exception {
                return new Object[]{dao.xemDuToan(p.getPhieuKham().getMaPK(),actor),dao.chiTietDieuTri(p.getPhieuKham().getMaPK(),actor)};
            }
            @SuppressWarnings("unchecked") @Override protected void done(){
                capNhatNut();
                try {Object[] data=get();hienThiThanhToan(p,(HoaDon)data[0],(List<ChiTietHoaDon>)data[1]);}
                catch(Exception ex){baoLoi(ex);taiDuLieu();}
            }
        }.execute();
    }

    /** Mở hộp thoại thu tiền: chọn phương thức, nhập tiền khách đưa hoặc quét QR chuyển khoản. */
    private void hienThiThanhToan(HoaDon dong,HoaDon d,List<ChiTietHoaDon> chiTiet){
        new HopThuTien(dong,d,chiTiet).setVisible(true);
    }

    private static final Color XANH_DAM=new Color(0x0369A1),XANH_LA_NHAT=new Color(0xD1FAE5),DO_NHAT=new Color(0xFEE2E2);

    private static JToggleButton nutChon(String chu){
        JToggleButton nut=new JToggleButton(chu);
        nut.setFont(new Font("Segoe UI",Font.BOLD,13));nut.setFocusPainted(false);
        nut.setContentAreaFilled(false);nut.setOpaque(true);
        nut.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        Runnable ve=()->{
            boolean chon=nut.isSelected();
            nut.setBackground(chon?XANH:Color.WHITE);nut.setForeground(chon?Color.WHITE:CHU);
            nut.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(chon?XANH_DAM:VIEN),BorderFactory.createEmptyBorder(9,12,9,12)));
        };
        nut.addItemListener(e->ve.run());ve.run();return nut;
    }
    private static BigDecimal docTien(String s){
        String so=s==null?"":s.replaceAll("[^0-9]","");
        return so.isEmpty()?BigDecimal.ZERO:new BigDecimal(so);
    }
    private static List<BigDecimal> goiYTien(BigDecimal tong){
        List<BigDecimal> ds=new ArrayList<>();ds.add(tong);
        long can=tong.longValue();
        for(long menhGia:new long[]{10_000,50_000,100_000,200_000,500_000,1_000_000}){
            long lam=(can+menhGia-1)/menhGia*menhGia;BigDecimal bd=BigDecimal.valueOf(lam);
            if(lam>can&&!ds.contains(bd)&&ds.size()<5)ds.add(bd);
        }
        return ds;
    }
    private static String esc(String s){
        return s==null?"":s.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;");
    }
    private static JLabel nhomNho(String s){
        JLabel l=new JLabel(s);l.setFont(new Font("Segoe UI",Font.BOLD,13));l.setForeground(CHU);
        l.setBorder(BorderFactory.createEmptyBorder(10,0,6,0));l.setAlignmentX(LEFT_ALIGNMENT);return l;
    }

    /** Hộp thoại thu tiền: tiền mặt (có gợi ý mệnh giá, tiền thừa) hoặc chuyển khoản (QR ngay trong hộp thoại). */
    private final class HopThuTien extends JDialog {
        private final HoaDon dong,d;
        private final List<ChiTietHoaDon> chiTiet;
        private String phuongThuc="Tiền mặt";
        private final JTextField oKhach=new JTextField();
        private final JLabel lblNhanThua=new JLabel(),lblTienThua=new JLabel();
        private final JPanel theThua=new JPanel(),khuTienMat=new JPanel(),theQR=new JPanel();
        private final JLabel lblQR=new JLabel(),lblQRInfo=new JLabel();
        private final JButton nutInQR=nut("In mã QR"),nutXacNhan;
        private BufferedImage anhQR;private HoaDon duToanQR;private CauHinhChuyenKhoan nganHangQR;
        private int lanQR=0;

        HopThuTien(HoaDon dong,HoaDon d,List<ChiTietHoaDon> chiTiet){
            super(SwingUtilities.getWindowAncestor(ThanhToanPanel.this),"Thu tiền hóa đơn "+ma(dong),
                    Dialog.ModalityType.APPLICATION_MODAL);
            this.dong=dong;this.d=d;this.chiTiet=chiTiet;
            nutXacNhan=nut("Xác nhận đã thu "+so(d.getTongtien())+" đ");
            setLayout(new BorderLayout());getContentPane().setBackground(Color.WHITE);
            add(taoDau(),BorderLayout.NORTH);add(taoNoiDung(),BorderLayout.CENTER);add(taoChan(),BorderLayout.SOUTH);
            // Cỡ cửa sổ vừa đủ hiện hết nội dung của cả hai cách thanh toán, không cần cuộn
            khuTienMat.setVisible(true);theQR.setVisible(true);nutInQR.setVisible(true);
            pack();
            Dimension vuaDu=getSize();
            chonPhuongThuc("Tiền mặt");
            Rectangle man=GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
            setSize(Math.max(640,vuaDu.width),Math.min(vuaDu.height,man.height));
            setMinimumSize(new Dimension(600,Math.min(vuaDu.height,man.height)));
            setLocationRelativeTo(ThanhToanPanel.this);
        }

        private JComponent taoDau(){
            JPanel dau=new JPanel(new BorderLayout(16,0));dau.setBackground(XANH_DAM);
            dau.setBorder(BorderFactory.createEmptyBorder(18,24,18,24));
            JLabel nho=new JLabel("THU TIỀN HÓA ĐƠN");nho.setFont(new Font("Segoe UI",Font.BOLD,11));
            nho.setForeground(new Color(0xBAE6FD));
            JLabel benhNhan=new JLabel(ten(dong));benhNhan.setFont(new Font("Segoe UI",Font.BOLD,20));
            benhNhan.setForeground(Color.WHITE);
            PhieuKham pk=dong.getPhieuKham();
            JLabel thongTin=new JLabel(ma(dong)+"  ·  PK"+pk.getMaPK()+"  ·  "
                    +(pk.getNgayKham()==null?"—":pk.getNgayKham().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")))
                    +"  ·  "+(pk.getPhongKham()==null?"Chưa phân phòng":pk.getPhongKham().getTenPhong()));
            thongTin.setFont(new Font("Segoe UI",Font.PLAIN,12));thongTin.setForeground(new Color(0xE0F2FE));
            JPanel trai=new JPanel(new GridLayout(0,1,0,4));trai.setOpaque(false);
            trai.add(nho);trai.add(benhNhan);trai.add(thongTin);dau.add(trai,BorderLayout.CENTER);
            return dau;
        }

        private JComponent taoNoiDung(){
            JPanel noi=new JPanel();noi.setLayout(new BoxLayout(noi,BoxLayout.Y_AXIS));noi.setBackground(Color.WHITE);
            noi.setBorder(BorderFactory.createEmptyBorder(8,24,8,24));

            noi.add(nhomNho("Dịch vụ trong hóa đơn"));
            DefaultTableModel m=model("Dịch vụ","SL","Đơn giá","Thành tiền");
            for(ChiTietHoaDon x:chiTiet)m.addRow(new Object[]{x.getTenDichVu(),x.getSoLuong(),so(x.getDonGia()),
                    so(util.TienHoaDon.thanhTien(x))});
            JTable b=new JTable(m);dinhDangBang(b);b.setRowSorter(null);b.setRowHeight(30);
            int[] rong={300,70,110,120};
            for(int i=0;i<rong.length;i++)b.getColumnModel().getColumn(i).setPreferredWidth(rong[i]);
            b.getColumnModel().getColumn(1).setMaxWidth(70);
            JScrollPane cuon=new JScrollPane(b);cuon.setBorder(BorderFactory.createLineBorder(VIEN));
            int soHang=Math.max(3,Math.min(chiTiet.size(),8));   // hiện đủ các dịch vụ (tối đa 8 dòng)
            cuon.setAlignmentX(LEFT_ALIGNMENT);cuon.setPreferredSize(new Dimension(100,30*soHang+32));
            cuon.setMaximumSize(new Dimension(Integer.MAX_VALUE,30*soHang+32));noi.add(cuon);
            noi.add(Box.createVerticalStrut(8));

            JPanel tong=new JPanel(new GridLayout(0,1,0,4));tong.setOpaque(false);tong.setAlignmentX(LEFT_ALIGNMENT);
            tong.add(dong("Tạm tính",new JLabel(so(d.getTienGoc())+" đ",SwingConstants.RIGHT),false));
            if(d.getTienGiam()!=null&&d.getTienGiam().signum()>0){
                JLabel giam=new JLabel("- "+so(d.getTienGiam())+" đ",SwingConstants.RIGHT);
                giam.setForeground(new Color(0xB91C1C));
                String maKM=d.getKhuyenMai()==null||d.getKhuyenMai().getMaKM()==null?"":" ("+d.getKhuyenMai().getMaKM()+")";
                tong.add(dong("Giảm giá"+maKM,giam,false));
            }
            tong.setMaximumSize(new Dimension(Integer.MAX_VALUE,tong.getPreferredSize().height));noi.add(tong);

            noi.add(nhomNho("Phương thức thanh toán"));
            JPanel hangPT=new JPanel(new GridLayout(1,2,8,0));hangPT.setOpaque(false);hangPT.setAlignmentX(LEFT_ALIGNMENT);
            hangPT.setMaximumSize(new Dimension(Integer.MAX_VALUE,40));
            JToggleButton nutTien=nutChon("Tiền mặt"),nutCK=nutChon("Chuyển khoản");
            ButtonGroup nhom=new ButtonGroup();nhom.add(nutTien);nhom.add(nutCK);
            nutTien.addActionListener(e->chonPhuongThuc("Tiền mặt"));
            nutCK.addActionListener(e->chonPhuongThuc("Chuyển khoản"));
            nutTien.setSelected(true);hangPT.add(nutTien);hangPT.add(nutCK);noi.add(hangPT);
            noi.add(Box.createVerticalStrut(10));

            theQR.setLayout(new BorderLayout(12,8));theQR.setBackground(Color.WHITE);
            theQR.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(VIEN),
                    BorderFactory.createEmptyBorder(12,14,12,14)));
            theQR.setAlignmentX(LEFT_ALIGNMENT);theQR.setMaximumSize(new Dimension(Integer.MAX_VALUE,260));
            lblQR.setHorizontalAlignment(SwingConstants.CENTER);lblQRInfo.setFont(new Font("Segoe UI",Font.PLAIN,12));
            theQR.add(lblQR,BorderLayout.WEST);theQR.add(lblQRInfo,BorderLayout.CENTER);theQR.setVisible(false);
            noi.add(theQR);

            khuTienMat.setLayout(new BoxLayout(khuTienMat,BoxLayout.Y_AXIS));khuTienMat.setOpaque(false);
            khuTienMat.setAlignmentX(LEFT_ALIGNMENT);
            khuTienMat.add(nhomNho("Tiền khách đưa (VNĐ)"));
            oKhach.setFont(new Font("Segoe UI",Font.BOLD,18));oKhach.setPreferredSize(new Dimension(100,42));
            oKhach.setAlignmentX(LEFT_ALIGNMENT);oKhach.setMaximumSize(new Dimension(Integer.MAX_VALUE,42));
            oKhach.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(VIEN),
                    BorderFactory.createEmptyBorder(4,10,4,10)));
            ((AbstractDocument)oKhach.getDocument()).setDocumentFilter(new DocumentFilter(){
                @Override public void replace(FilterBypass fb,int offset,int length,String text,AttributeSet a)
                        throws BadLocationException {
                    if(text==null||text.matches("[0-9.,\\s]*"))super.replace(fb,offset,length,text,a);
                }
                @Override public void insertString(FilterBypass fb,int offset,String str,AttributeSet a)
                        throws BadLocationException {replace(fb,offset,0,str,a);}
            });
            oKhach.getDocument().addDocumentListener(new javax.swing.event.DocumentListener(){
                public void insertUpdate(javax.swing.event.DocumentEvent e){capNhatTien();}
                public void removeUpdate(javax.swing.event.DocumentEvent e){capNhatTien();}
                public void changedUpdate(javax.swing.event.DocumentEvent e){capNhatTien();}
            });
            khuTienMat.add(oKhach);khuTienMat.add(Box.createVerticalStrut(8));
            JPanel hangGoiY=new JPanel(new FlowLayout(FlowLayout.LEFT,0,0));hangGoiY.setOpaque(false);
            hangGoiY.setAlignmentX(LEFT_ALIGNMENT);
            for(BigDecimal soTien:goiYTien(d.getTongtien())){
                boolean duTien=soTien.compareTo(d.getTongtien())==0;
                JButton g=nutNhe(duTien?"Vừa đủ":so(soTien));
                g.addActionListener(e->oKhach.setText(so(soTien)));
                JPanel boc=new JPanel(new BorderLayout());boc.setOpaque(false);
                boc.setBorder(BorderFactory.createEmptyBorder(0,0,0,8));boc.add(g);hangGoiY.add(boc);
            }
            hangGoiY.setMaximumSize(new Dimension(Integer.MAX_VALUE,hangGoiY.getPreferredSize().height));
            khuTienMat.add(hangGoiY);khuTienMat.add(Box.createVerticalStrut(12));
            lblNhanThua.setFont(new Font("Segoe UI",Font.BOLD,12));lblTienThua.setFont(new Font("Segoe UI",Font.BOLD,20));
            lblTienThua.setHorizontalAlignment(SwingConstants.RIGHT);
            theThua.setLayout(new BorderLayout(10,0));theThua.setBorder(BorderFactory.createEmptyBorder(10,16,10,16));
            theThua.setAlignmentX(LEFT_ALIGNMENT);theThua.add(lblNhanThua,BorderLayout.WEST);
            theThua.add(lblTienThua,BorderLayout.EAST);theThua.setMaximumSize(new Dimension(Integer.MAX_VALUE,50));
            khuTienMat.add(theThua);
            khuTienMat.setMaximumSize(new Dimension(Integer.MAX_VALUE,khuTienMat.getPreferredSize().height));
            noi.add(khuTienMat);
            oKhach.setText(so(d.getTongtien()));

            return noi;
        }

        private JComponent taoChan(){
            JButton huy=nut("Hủy");huy.setBackground(new Color(0x64748B));
            nutXacNhan.setFont(new Font("Segoe UI",Font.BOLD,14));
            huy.addActionListener(e->dispose());nutXacNhan.addActionListener(e->xacNhan());
            nutInQR.addActionListener(e->{if(anhQR!=null)inMaQR(anhQR,duToanQR,nganHangQR);});
            nutInQR.setVisible(false);
            JPanel p=new JPanel(new FlowLayout(FlowLayout.RIGHT,10,12));p.setBackground(NEN);
            p.setBorder(BorderFactory.createMatteBorder(1,0,0,0,VIEN));
            p.add(huy);p.add(nutInQR);p.add(nutXacNhan);getRootPane().setDefaultButton(nutXacNhan);return p;
        }

        private void chonPhuongThuc(String pt){
            phuongThuc=pt;boolean tienMat="Tiền mặt".equals(pt);
            khuTienMat.setVisible(tienMat);theQR.setVisible(!tienMat);nutInQR.setVisible(!tienMat);
            if(tienMat){trangThaiNut(nutInQR,false);nutXacNhan.setEnabled(true);lanQR++;capNhatTien();}
            else taiQR();
            revalidate();repaint();
        }

        private void capNhatTien(){
            BigDecimal tong=d.getTongtien(),thua=docTien(oKhach.getText()).subtract(tong);
            boolean thieu=thua.signum()<0;
            lblNhanThua.setText(thieu?"Còn thiếu":"Tiền thừa trả khách");
            lblTienThua.setText(so(thieu?thua.negate():thua)+" đ");
            Color chu=thieu?new Color(0xB91C1C):new Color(0x047857);
            lblNhanThua.setForeground(chu);lblTienThua.setForeground(chu);
            theThua.setBackground(thieu?DO_NHAT:XANH_LA_NHAT);
        }

        /** Tạo mã QR theo dự toán mới nhất ở nền; chỉ cho xác nhận khi QR đã sẵn sàng. */
        private void taiQR(){
            int phien=++lanQR;anhQR=null;
            nutXacNhan.setEnabled(false);trangThaiNut(nutInQR,false);
            lblQR.setIcon(null);lblQR.setText("Đang tạo mã QR...");lblQRInfo.setText(" ");
            new SwingWorker<Object[],Void>(){
                @Override protected Object[] doInBackground() throws Exception {
                    HoaDon duToan=dao.xemDuToan(d.getPhieuKham().getMaPK(),actor);
                    CauHinhChuyenKhoan nh=null;
                    // Chưa cấu hình ngân hàng thì dùng mã QR đơn giản (nội dung chuyển khoản + số tiền)
                    try{nh=dao.nganHang(actor);}catch(java.sql.SQLException ex){nh=null;}
                    return new Object[]{duToan,nh};
                }
                @Override protected void done(){
                    if(phien!=lanQR||!isDisplayable()||!"Chuyển khoản".equals(phuongThuc))return;
                    try{
                        Object[] k=get();HoaDon moi=(HoaDon)k[0];CauHinhChuyenKhoan nh=(CauHinhChuyenKhoan)k[1];
                        if(moi.getTongtien().compareTo(d.getTongtien())!=0)
                            throw new IllegalArgumentException("Số tiền đã thay đổi. Hãy đóng và tải lại phiếu khám.");
                        if(moi.getTongtien().signum()<=0)
                            throw new IllegalArgumentException("Hóa đơn 0 đồng không cần tạo mã QR ngân hàng.");
                        java.util.List<String> dongInfo=new java.util.ArrayList<>();
                        dongInfo.add("Bệnh nhân: "+moi.getPhieuKham().getBenhNhan().getHoTen());
                        dongInfo.add("Phiếu khám: PK"+moi.getPhieuKham().getMaPK());
                        if(nh!=null){
                            String noiDung=MaQRChuyenKhoan.noiDung(nh,moi.getTongtien(),moi.getPhieuKham().getMaPK(),
                                    moi.getPhieuKham().getBenhNhan().getHoTen());
                            anhQR=MaQRChuyenKhoan.anh(noiDung,210);
                            dongInfo.add("Đơn vị nhận tiền: "+nh.getChuTaiKhoan());
                            dongInfo.add("Ngân hàng (BIN): "+nh.getBinNganHang());
                            dongInfo.add("Số tài khoản: "+nh.getSoTaiKhoan());
                        }else{
                            String maThamChieu="PK"+moi.getPhieuKham().getMaPK();
                            anhQR=util.MaQRThanhToan.taoAnh(util.MaQRThanhToan.noiDung(maThamChieu,moi.getTongtien()),210,210);
                            dongInfo.add("Nội dung chuyển khoản: "+maThamChieu);
                            dongInfo.add("(Chưa cấu hình tài khoản ngân hàng: mã QR chỉ chứa nội dung và số tiền)");
                        }
                        duToanQR=moi;nganHangQR=nh;
                        lblQR.setText("");lblQR.setIcon(new ImageIcon(anhQR));
                        StringBuilder html=new StringBuilder("<html>");
                        dongInfo.add("Số tiền phải thu: "+vnd(moi.getTongtien()));
                        dongInfo.add("Chỉ xác nhận sau khi đã kiểm tra tiền vào tài khoản phòng khám.");
                        for(String dongTT:dongInfo)
                            html.append(esc(dongTT)).append("<br>");
                        lblQRInfo.setText(html.append("</html>").toString());
                        nutXacNhan.setEnabled(true);trangThaiNut(nutInQR,true);
                    }catch(Exception ex){
                        Throwable e=ex.getCause()==null?ex:ex.getCause();
                        lblQR.setIcon(null);lblQR.setText("Không tạo được mã QR.");
                        lblQRInfo.setText("<html>"+esc(e.getMessage())+"</html>");
                    }
                    theQR.revalidate();theQR.repaint();
                }
            }.execute();
        }

        private void xacNhan(){
            if("Tiền mặt".equals(phuongThuc)){
                BigDecimal nhan=docTien(oKhach.getText());
                if(nhan.compareTo(d.getTongtien())<0){
                    JOptionPane.showMessageDialog(this,"Tiền khách đưa chưa đủ. Cần tối thiểu "+vnd(d.getTongtien())+".",
                            "Cảnh báo",JOptionPane.WARNING_MESSAGE);
                    oKhach.requestFocusInWindow();return;
                }
                if(JOptionPane.showConfirmDialog(this,"Xác nhận đã thu "+vnd(nhan)+" tiền mặt của "+ten(dong)+"?",
                        "Xác nhận thanh toán",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION)return;
                nutXacNhan.setEnabled(false);luuThanhToan(d,"Tiền mặt",nhan,nutXacNhan,this);
            }else{
                if(duToanQR==null)return;
                if(JOptionPane.showConfirmDialog(this,"Phòng khám đã nhận đủ "+vnd(duToanQR.getTongtien())
                        +" chuyển khoản của "+ten(dong)+"?","Xác nhận thanh toán",
                        JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION)return;
                nutXacNhan.setEnabled(false);luuThanhToan(duToanQR,"Chuyển khoản",null,nutXacNhan,this);
            }
        }
    }

    private void luuThanhToan(HoaDon d,String phuongThuc,BigDecimal tienNhan,JButton nut,JDialog cuaSo){
        new SwingWorker<HoaDon,Void>(){
            @Override protected HoaDon doInBackground() throws Exception {
                return dao.thuTien(d.getPhieuKham().getMaPK(),actor,phuongThuc,tienNhan,null,true,null,d.getTongtien());
            }
            @Override protected void done(){
                try{
                    HoaDon k=get();cuaSo.dispose();taiDuLieu();
                    JOptionPane.showMessageDialog(ThanhToanPanel.this,
                            "Đã ghi nhận thanh toán hóa đơn HD"+k.getMaHD()+".\n\nHóa đơn sẽ được xuất ngay.",
                            "Thanh toán thành công",JOptionPane.INFORMATION_MESSAGE);
                    xuatHoaDon(k.getMaHD());
                }catch(Exception ex){nut.setEnabled(true);baoLoi(ex);}
            }
        }.execute();
    }

    private void inMaQR(BufferedImage anh,HoaDon d,CauHinhChuyenKhoan nh){
        PrinterJob job=PrinterJob.getPrinterJob();job.setJobName("MediDent QR PK"+d.getPhieuKham().getMaPK());
        job.setPrintable((graphics,page,index)->{
            if(index>0)return Printable.NO_SUCH_PAGE;
            Graphics2D g=(Graphics2D)graphics.create();
            try{
                g.translate(page.getImageableX(),page.getImageableY());
                double scale=Math.min(page.getImageableWidth()/390,page.getImageableHeight()/490);
                g.scale(scale,scale);g.setColor(Color.BLACK);
                g.setFont(new Font("SansSerif",Font.BOLD,17));g.drawString("MEDIDENT - THANH TOAN",34,30);
                g.drawImage(anh,55,45,280,280,null);
                g.setFont(new Font("SansSerif",Font.PLAIN,12));
                g.drawString("Benh nhan: "+d.getPhieuKham().getBenhNhan().getHoTen(),15,351);
                g.drawString("Ma phieu: PK"+d.getPhieuKham().getMaPK(),15,374);
                if(nh!=null){
                    g.drawString("Chu TK: "+nh.getChuTaiKhoan(),15,397);
                    g.drawString("BIN: "+nh.getBinNganHang()+" | STK: "+nh.getSoTaiKhoan(),15,420);
                }else g.drawString("Noi dung CK: PK"+d.getPhieuKham().getMaPK(),15,397);
                g.drawString("So tien: "+vnd(d.getTongtien()),15,443);
                g.drawString("Vui long kiem tra chu tai khoan truoc khi quet.",15,472);
                return Printable.PAGE_EXISTS;
            }finally{g.dispose();}
        });
        if(job.printDialog())try{job.print();}
        catch(java.awt.print.PrinterException ex){baoLoi(ex);}
    }

    private void huyHoaDon(){
        HoaDon p=phieuChon();if(p==null)return;
        if(p.getMaHD()==null||p.getMaHD()<=0)return; // Chỉ hủy hóa đơn đã lập và đang chờ thu.
        if(JOptionPane.showConfirmDialog(this,"Hủy hóa đơn "+ma(p)+" chưa thanh toán?",
                "Xác nhận hủy",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION)return;
        nutHuy.setEnabled(false);
        new SwingWorker<Void,Void>(){
            @Override protected Void doInBackground() throws Exception {dao.huyHoaDonCho(p.getMaHD(),actor);return null;}
            @Override protected void done(){try{get();thongBao("Đã hủy hóa đơn "+ma(p));}
                catch(Exception ex){baoLoi(ex);}finally{taiDuLieu();}}
        }.execute();
    }

    private void xuatHoaDon(){HoaDon h=chon();if(h!=null&&DA.equals(tt(h)))xuatHoaDon(h.getMaHD());}
    private void xuatHoaDon(int maHD){
        new SwingWorker<Object[],Void>(){
            @Override protected Object[] doInBackground() throws Exception {
                HoaDon hd=dao.hoaDonTheoMa(maHD,actor);
                if(hd==null)throw new IllegalArgumentException("Hóa đơn chưa được xác nhận thanh toán hợp lệ.");
                List<ChiTietHoaDon> ds;
                try{ds=dao.chiTietHoaDon(maHD,actor);}
                catch(java.sql.SQLException ex){
                    if(ex.getErrorCode()!=208)throw ex;
                    ds=new ArrayList<>();
                }
                if(ds.isEmpty())ds=dao.chiTietDieuTri(hd.getPhieuKham().getMaPK(),actor);
                return new Object[]{hd,ds};
            }
            @SuppressWarnings("unchecked") @Override protected void done(){
                try {Object[] r=get();XuatWordLeTan.xuatHoaDon(ThanhToanPanel.this,
                        (HoaDon)r[0],(List<ChiTietHoaDon>)r[1]);}
                catch(Exception ex){baoLoi(ex);}
            }
        }.execute();
    }
    private void thongBao(String s){JOptionPane.showMessageDialog(this,s);}
    private void baoLoi(Exception ex){Throwable e=ex.getCause()==null?ex:ex.getCause();
        JOptionPane.showMessageDialog(this,e.getMessage(),"Không thể thực hiện",JOptionPane.ERROR_MESSAGE);}

}