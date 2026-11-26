package UI.QuanLy;

import DAO.KhuyenMaiDAO;
import Entity.KhuyenMai;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.RowFilter;
import javax.swing.SwingWorker;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

/** Quản lý mã khuyến mãi: mã được SQL tự cấp, lọc danh sách tại giao diện. */
public final class QuanLyKhuyenMaiPanel extends JPanel {
    private static final Color BLUE=new Color(2,132,199), BG=new Color(248,250,252),LINE=new Color(226,232,240);
    private final KhuyenMaiDAO dao;
    private final int actor;
    private final DefaultTableModel model=new DefaultTableModel(
            new String[]{"Mã KM","Tên khuyến mãi","Kiểu","Giá trị","Bắt đầu","Kết thúc","Hiệu lực"},0){
        @Override public boolean isCellEditable(int r,int c){return false;}
    };
    private final JTable bang=new JTable(model);
    private final TableRowSorter<DefaultTableModel> sapXep=new TableRowSorter<>(model);
    private final JTextField tim=new JTextField(23),ma=new JTextField(),ten=new JTextField(),giaTri=new JTextField();
    private final ChonNgayKhuyenMai batDau=new ChonNgayKhuyenMai(),ketThuc=new ChonNgayKhuyenMai();
    private final JComboBox<String> boLoc=new JComboBox<>(new String[]{"Tất cả","Đang áp dụng","Tạm dừng","Chưa bắt đầu","Đã hết hạn"});
    private final JComboBox<String> loai=new JComboBox<>(new String[]{"PHAN_TRAM","SO_TIEN"});
    private final JCheckBox bat=new JCheckBox("Bật áp dụng",true);
    private final JButton luu=taoNut("Lưu khuyến mãi");
    private final JLabel loiTen=new JLabel(" "),loiGiaTri=new JLabel(" "),
            loiBatDau=new JLabel(" "),loiKetThuc=new JLabel(" ");
    private List<KhuyenMai> ds=new ArrayList<>();
    private boolean taoMoi=true;
    private final CardLayout trang = new CardLayout();
    private final JPanel cacTrang = new JPanel(trang);
    private static final String DANH_SACH = "danhSach", NHAP = "nhap";

    public QuanLyKhuyenMaiPanel(KhuyenMaiDAO dao,int maTK){
        this.dao=dao;this.actor=maTK;
        setLayout(new BorderLayout(12,14));setBackground(BG);
        setBorder(BorderFactory.createEmptyBorder(20,24,20,24));
        JLabel title=new JLabel("Quản lý mã khuyến mãi");title.setFont(new Font("Segoe UI",Font.BOLD,25));
        JLabel note=new JLabel("Mã được cấp tự động · ưu đãi chỉ áp dụng khi được bật và còn thời hạn");
        note.setForeground(new Color(71,85,105));
        JPanel titles=new JPanel(new java.awt.GridLayout(2,1,0,5));titles.setOpaque(false);
        titles.add(title);titles.add(note);
        JPanel top=new JPanel(new BorderLayout(0,14));top.setOpaque(false);top.add(titles,BorderLayout.NORTH);
        JPanel toolbar=new JPanel(new FlowLayout(FlowLayout.LEFT,10,0));toolbar.setOpaque(false);
        JButton moi=taoNut("+ Thêm mới");
        JButton sua=taoNut("Sửa đã chọn");
        JButton xoa=taoNut("Xóa đã chọn");
        JButton timKiem=taoNut("Tìm kiếm");
        JButton lamMoi=taoNut("Làm mới");
        moi.addActionListener(e->{lamMoiForm();trang.show(cacTrang,NHAP);});
        sua.addActionListener(e->{
            if(bang.getSelectedRow()<0){JOptionPane.showMessageDialog(this,"Hãy chọn mã khuyến mãi cần sửa.");return;}
            chon();trang.show(cacTrang,NHAP);
        });
        xoa.addActionListener(e->xoa());
        timKiem.addActionListener(e->loc());
        lamMoi.addActionListener(e->{tim.setText("");boLoc.setSelectedIndex(0);loc();taiDuLieu();});
        toolbar.add(moi);toolbar.add(sua);toolbar.add(xoa);toolbar.add(new JLabel("Tìm kiếm:"));
        tim.setPreferredSize(new Dimension(220,34));toolbar.add(tim);
        toolbar.add(boLoc);toolbar.add(timKiem);toolbar.add(lamMoi);
        top.add(toolbar,BorderLayout.SOUTH);
        JPanel danhSach=new JPanel(new BorderLayout(0,12));danhSach.setOpaque(false);
        danhSach.add(top,BorderLayout.NORTH);
        bang.setRowHeight(34);bang.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        bang.setRowSorter(sapXep);
        JPanel bangWrap=taoNhom();bangWrap.add(new JScrollPane(bang),BorderLayout.CENTER);
        danhSach.add(bangWrap,BorderLayout.CENTER);
        JPanel form=taoNhom();
        JPanel fields=new JPanel();fields.setBackground(Color.WHITE);
        fields.setLayout(new BoxLayout(fields,BoxLayout.Y_AXIS));
        themTruong(fields,"Mã khuyến mãi (tự cấp khi lưu)",ma);
        themTruong(fields,"Tên khuyến mãi",ten,loiTen);
        themTruong(fields,"Loại giảm: PHAN_TRAM / SO_TIEN",loai);
        themTruong(fields,"Giá trị (%, hoặc VND)",giaTri,loiGiaTri);
        themTruong(fields,"Ngày bắt đầu",batDau,loiBatDau);
        themTruong(fields,"Ngày kết thúc",ketThuc,loiKetThuc);
        bat.setBackground(Color.WHITE);fields.add(bat);
        JLabel hint=new JLabel("Ngừng áp dụng thay vì xóa để giữ lịch sử hóa đơn.");
        hint.setForeground(new Color(100,116,139));fields.add(hint);
        form.add(new JScrollPane(fields),BorderLayout.CENTER);
        JButton quayLai=taoNut("Quay lại danh sách");
        quayLai.addActionListener(e->trang.show(cacTrang,DANH_SACH));
        luu.addActionListener(e->luu());
        JPanel nutForm=new JPanel(new FlowLayout(FlowLayout.RIGHT,10,0));nutForm.setOpaque(false);
        nutForm.add(quayLai);nutForm.add(luu);
        form.add(nutForm,BorderLayout.SOUTH);
        JPanel nhap=new JPanel(new BorderLayout(0,12));nhap.setOpaque(false);
        JLabel tieuDeForm=new JLabel("Thông tin khuyến mãi");
        tieuDeForm.setFont(new Font("Segoe UI",Font.BOLD,23));
        nhap.add(tieuDeForm,BorderLayout.NORTH);nhap.add(form,BorderLayout.CENTER);
        cacTrang.setOpaque(false);
        cacTrang.add(danhSach,DANH_SACH);cacTrang.add(nhap,NHAP);
        add(cacTrang,BorderLayout.CENTER);
        for(JTextField f:new JTextField[]{ten,giaTri}) {
            f.getDocument().addDocumentListener(new DocumentListener(){
                public void insertUpdate(DocumentEvent e){kiemTraForm(false);}
                public void removeUpdate(DocumentEvent e){kiemTraForm(false);}
                public void changedUpdate(DocumentEvent e){kiemTraForm(false);}
            });
            f.addFocusListener(new java.awt.event.FocusAdapter(){
                @Override public void focusLost(java.awt.event.FocusEvent e){kiemTraForm(false);}
            });
        }
        batDau.addPropertyChangeListener("ngay", e->kiemTraForm(false));
        ketThuc.addPropertyChangeListener("ngay", e->kiemTraForm(false));
        loai.addActionListener(e->kiemTraForm(false));
        lamMoiForm();taiDuLieu();
    }
    private static JButton taoNut(String text){JButton b=new JButton(text);b.setBackground(BLUE);
        b.setForeground(Color.WHITE);b.setFont(new Font("Segoe UI",Font.BOLD,12));b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(10,12,10,12));return b;}
    private static JPanel taoNhom(){JPanel p=new JPanel(new BorderLayout(8,8));p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(LINE),
                BorderFactory.createEmptyBorder(16,16,16,16)));return p;}
    private static void themTruong(JPanel p,String label,javax.swing.JComponent field){
        JLabel l=new JLabel(label);l.setFont(new Font("Segoe UI",Font.PLAIN,12));
        l.setAlignmentX(LEFT_ALIGNMENT);field.setAlignmentX(LEFT_ALIGNMENT);
        field.setMaximumSize(new Dimension(999,33));
        p.add(l);p.add(Box.createVerticalStrut(3));p.add(field);p.add(Box.createVerticalStrut(11));
    }
    private static void themTruong(JPanel p,String label,javax.swing.JComponent field,JLabel loi){
        JLabel l=new JLabel(label);l.setFont(new Font("Segoe UI",Font.PLAIN,12));
        l.setAlignmentX(LEFT_ALIGNMENT);field.setAlignmentX(LEFT_ALIGNMENT);
        field.setMaximumSize(new Dimension(999,33));
        loi.setForeground(new Color(220,38,38));loi.setFont(new Font("Segoe UI",Font.PLAIN,11));
        loi.setAlignmentX(LEFT_ALIGNMENT);loi.setMaximumSize(new Dimension(999,32));
        p.add(l);p.add(Box.createVerticalStrut(3));p.add(field);
        p.add(Box.createVerticalStrut(3));p.add(loi);p.add(Box.createVerticalStrut(5));
    }
    private static void hienLoi(JLabel label,String message){
        label.setText(message==null?" ":message);
    }
    /** Thông báo lỗi trực tiếp ngay dưới từng ô, không hiện lỗi nhập liệu ở cuối form. */
    private boolean kiemTraForm(boolean khiLuu){
        boolean hopLe=true;
        String t=ten.getText().trim();
        boolean saiTen=t.isEmpty()||t.length()>120;
        hienLoi(loiTen,saiTen&&(khiLuu||!t.isEmpty())?
                "Tên phải có từ 1 đến 120 ký tự.":null);
        hopLe &=!saiTen;
        String g=giaTri.getText().trim();
        String msgGia=null;
        if(!g.isEmpty()||khiLuu){
            try{
                BigDecimal v=new BigDecimal(g);
                if(v.signum()<=0)msgGia="Giá trị phải lớn hơn 0.";
                else if("PHAN_TRAM".equals(loai.getSelectedItem())&&v.compareTo(new BigDecimal("100"))>0)
                    msgGia="Phần trăm không được vượt quá 100.";
                else if(v.scale()>2)msgGia="Tối đa 2 chữ số sau dấu thập phân.";
            }catch(NumberFormatException e){msgGia="Chỉ nhập số, ví dụ 10 hoặc 300000.";}
        }
        hienLoi(loiGiaTri,msgGia);hopLe &=!g.isEmpty()&&msgGia==null;
        LocalDate tu=null,den=null;
        String loiTu=null,loiDen=null;
        tu=batDau.layNgay();den=ketThuc.layNgay();
        if(tu==null && khiLuu)loiTu="Hãy chọn ngày bắt đầu.";
        if(den==null && khiLuu)loiDen="Hãy chọn ngày kết thúc.";
        if(tu!=null&&den!=null&&den.isBefore(tu))loiDen="Ngày kết thúc phải từ ngày bắt đầu trở đi.";
        hienLoi(loiBatDau,loiTu);hienLoi(loiKetThuc,loiDen);
        hopLe &=tu!=null&&den!=null&&loiDen==null;
        return hopLe;
    }
    private static String hieuLuc(KhuyenMai k){
        if(!k.getTrangThai())return "Tạm dừng";
        LocalDate today=LocalDate.now();
        if(today.isBefore(k.getNgayBatDau()))return "Chưa bắt đầu";
        if(today.isAfter(k.getNgayKetThuc()))return "Đã hết hạn";
        return "Đang áp dụng";
    }
    private void loc(){
        String q=tim.getText().trim();String trangThai=(String)boLoc.getSelectedItem();
        List<RowFilter<Object,Object>> filters=new ArrayList<>();
        if(!q.isEmpty())filters.add(RowFilter.regexFilter("(?iu)"+Pattern.quote(q),0,1));
        if(!"Tất cả".equals(trangThai))filters.add(RowFilter.regexFilter("^"+Pattern.quote(trangThai)+"$",6));
        sapXep.setRowFilter(filters.isEmpty()?null:RowFilter.andFilter(filters));
    }
    private void lamMoiForm(){
        taoMoi=true;ma.setEditable(false);ma.setText("(Tự sinh khi lưu)");
        ten.setText("");giaTri.setText("");loai.setSelectedIndex(0);
        batDau.datNgay(LocalDate.now());
        ketThuc.datNgay(LocalDate.now().plusMonths(1));bat.setSelected(true);
        bang.clearSelection();kiemTraForm(false);
    }
    private void taiDuLieu(){
        new SwingWorker<List<KhuyenMai>,Void>() {
            @Override protected List<KhuyenMai> doInBackground() throws Exception {return dao.danhSachKhuyenMai(actor);}
            @Override protected void done(){
                try{ds=get();model.setRowCount(0);
                    for(KhuyenMai k:ds)model.addRow(new Object[]{k.getMaKM(),k.getTenKM(),k.getLoaiGiam(),k.getGiaTri().toPlainString(),
                        k.getNgayBatDau(),k.getNgayKetThuc(),hieuLuc(k)});
                }catch(Exception ex){JOptionPane.showMessageDialog(QuanLyKhuyenMaiPanel.this,
                    ex.getCause()==null?ex.getMessage():ex.getCause().getMessage(),
                    "Không thể tải khuyến mãi",JOptionPane.ERROR_MESSAGE);}
            }
        }.execute();
    }
    private void chon(){
        int row=bang.getSelectedRow();if(row<0)return;
        int index=bang.convertRowIndexToModel(row);if(index>=ds.size())return;
        KhuyenMai k=ds.get(index);taoMoi=false;
        ma.setText(k.getMaKM());ma.setEditable(false);ten.setText(k.getTenKM());loai.setSelectedItem(k.getLoaiGiam());
        giaTri.setText(k.getGiaTri().toPlainString());batDau.datNgay(k.getNgayBatDau());
        ketThuc.datNgay(k.getNgayKetThuc());bat.setSelected(k.getTrangThai());kiemTraForm(false);
    }
    private void xoa(){
        int row=bang.getSelectedRow();
        if(row<0){JOptionPane.showMessageDialog(this,"Hãy chọn mã khuyến mãi cần xóa.");return;}
        String maKM=String.valueOf(model.getValueAt(bang.convertRowIndexToModel(row),0));
        if(JOptionPane.showConfirmDialog(this,"Xóa khuyến mãi "+maKM+"?", "Xác nhận xóa",
                JOptionPane.YES_NO_OPTION,JOptionPane.WARNING_MESSAGE)!=JOptionPane.YES_OPTION)return;
        new SwingWorker<Void,Void>(){
            @Override protected Void doInBackground() throws Exception {dao.xoaKhuyenMai(maKM,actor);return null;}
            @Override protected void done(){
                try{get();taiDuLieu();JOptionPane.showMessageDialog(QuanLyKhuyenMaiPanel.this,"Đã xóa khuyến mãi "+maKM);}
                catch(Exception ex){JOptionPane.showMessageDialog(QuanLyKhuyenMaiPanel.this,
                        ex.getCause()==null?ex.getMessage():ex.getCause().getMessage(),
                        "Không xóa được khuyến mãi",JOptionPane.ERROR_MESSAGE);}
            }
        }.execute();
    }
    private void luu(){
        if(!kiemTraForm(true))return;
        final KhuyenMai k;
        try{k=new KhuyenMai(taoMoi?"":ma.getText().trim(),ten.getText().trim(),
                (String)loai.getSelectedItem(),new BigDecimal(giaTri.getText().trim()),
                batDau.layNgay(),ketThuc.layNgay(),bat.isSelected());
        }catch(NumberFormatException e){
            JOptionPane.showMessageDialog(this,"Kiểm tra giá trị giảm.",
                "Dữ liệu không hợp lệ",JOptionPane.ERROR_MESSAGE);return;
        }
        final boolean moi=taoMoi;luu.setEnabled(false);
        new SwingWorker<String,Void>(){
            @Override protected String doInBackground() throws Exception {return dao.luuKhuyenMai(k,moi,actor);}
            @Override protected void done(){
                luu.setEnabled(true);
                try{String maMoi=get();ma.setText(maMoi);taoMoi=false;
                    JOptionPane.showMessageDialog(QuanLyKhuyenMaiPanel.this,
                    "Đã lưu mã khuyến mãi: "+maMoi);taiDuLieu();
                }catch(Exception ex){JOptionPane.showMessageDialog(QuanLyKhuyenMaiPanel.this,
                    ex.getCause()==null?ex.getMessage():ex.getCause().getMessage(),
                    "Không lưu được khuyến mãi",JOptionPane.ERROR_MESSAGE);}
            }
        }.execute();
    }
}
