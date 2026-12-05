package UI.LeTan;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.zip.*;

/** Tạo DOCX thuần OOXML, không cần bổ sung thư viện ngoài. */
final class XuatDocx {
    static final String MAU_CHINH="0284C7",MAU_CHU_PHU="64748B",MAU_NEN_NHAN="EFF6FF",MAU_VIEN="CBD5E1";
    static final int RONG_NOI_DUNG=9638;
    /** Bề rộng vùng in thật của A4 (11906 - 2*850), dùng cho phiếu tiếp nhận và hóa đơn. */
    static final int RONG_A4=10206;
    private XuatDocx(){}
    private static String esc(String s){return (s==null?"":s).replace("&","&amp;").replace("<","&lt;").replace(">","&gt;").replace("\"","&quot;");}
    static String run(String text,boolean bold,boolean italic,int halfPt,String color){
        return "<w:r><w:rPr>"+(bold?"<w:b/>":"")+(italic?"<w:i/>":"")
            +"<w:sz w:val=\""+halfPt+"\"/>"+(color==null?"":"<w:color w:val=\""+color+"\"/>")
            +"</w:rPr><w:t xml:space=\"preserve\">"+esc(text)+"</w:t></w:r>";
    }
    static String doan(String runs,String align,int before,int after){return doan(runs,align,before,after,"");}
    static String doan(String runs,String align,int before,int after,String extra){
        return "<w:p><w:pPr><w:jc w:val=\""+align+"\"/><w:spacing w:before=\""+before
            +"\" w:after=\""+after+"\"/>"+extra+"</w:pPr>"+runs+"</w:p>";
    }
    static String vien(String side,String style,int size,String color){
        return "<w:"+side+" w:val=\""+style+"\" w:sz=\""+size+"\" w:color=\""+color+"\" w:space=\"0\"/>";
    }
    static String bangLuoi(){return vien("top","single",5,MAU_VIEN)+vien("left","single",5,MAU_VIEN)
        +vien("bottom","single",5,MAU_VIEN)+vien("right","single",5,MAU_VIEN)
        +vien("insideH","single",5,MAU_VIEN)+vien("insideV","single",5,MAU_VIEN);}
    static String khongVien(){return vien("top","nil",0,"auto")+vien("left","nil",0,"auto")
        +vien("bottom","nil",0,"auto")+vien("right","nil",0,"auto");}
    static String moBang(int[] widths,String borders){
        StringBuilder s=new StringBuilder("<w:tbl><w:tblPr><w:tblW w:w=\"9638\" w:type=\"dxa\"/><w:tblBorders>");
        s.append(borders).append("</w:tblBorders></w:tblPr><w:tblGrid>");
        for(int w:widths)s.append("<w:gridCol w:w=\"").append(w).append("\"/>");
        return s.append("</w:tblGrid>").toString();
    }
    /** Như moBang nhưng bảng rộng đúng tổng các cột, căn giữa và cố định cột để không lệch/giãn khung. */
    static String moBangDay(int[] widths,String borders){
        int tong=0;for(int w:widths)tong+=w;
        StringBuilder s=new StringBuilder("<w:tbl><w:tblPr><w:tblW w:w=\""+tong+"\" w:type=\"dxa\"/><w:jc w:val=\"center\"/><w:tblBorders>");
        s.append(borders).append("</w:tblBorders><w:tblLayout w:type=\"fixed\"/></w:tblPr><w:tblGrid>");
        for(int w:widths)s.append("<w:gridCol w:w=\"").append(w).append("\"/>");
        return s.append("</w:tblGrid>").toString();
    }
    static String o(int width,int span,String bg,String vertical,String paragraphs){
        return "<w:tc><w:tcPr><w:tcW w:w=\""+width+"\" w:type=\"dxa\"/>"
            +(span>1?"<w:gridSpan w:val=\""+span+"\"/>":"")
            +(bg==null?"":"<w:shd w:val=\"clear\" w:fill=\""+bg+"\"/>")
            +"<w:vAlign w:val=\""+vertical+"\"/></w:tcPr>"
            +(paragraphs==null||paragraphs.isEmpty()?"<w:p/>":paragraphs)+"</w:tc>";
    }
    static String hang(int minHeight,String cells){return "<w:tr>"+(minHeight>0?"<w:trPr><w:trHeight w:val=\""+minHeight+"\" w:hRule=\"atLeast\"/></w:trPr>":"")+cells+"</w:tr>";}
    static String khoangCach(int twips){return doan(run(" ",false,false,2,null),"left",twips,0);}
    static void ghi(File file,String body,String title)throws IOException {
        String document="<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
            +"<w:document xmlns:w=\"http://schemas.openxmlformats.org/wordprocessingml/2006/main\"><w:body>"
            +body+"<w:sectPr><w:pgSz w:w=\"11906\" w:h=\"16838\"/><w:pgMar w:top=\"900\" w:bottom=\"900\" w:left=\"850\" w:right=\"850\"/></w:sectPr></w:body></w:document>";
        try(ZipOutputStream zip=new ZipOutputStream(new FileOutputStream(file))){
            put(zip,"[Content_Types].xml","<?xml version=\"1.0\" encoding=\"UTF-8\"?><Types xmlns=\"http://schemas.openxmlformats.org/package/2006/content-types\"><Default Extension=\"rels\" ContentType=\"application/vnd.openxmlformats-package.relationships+xml\"/><Default Extension=\"xml\" ContentType=\"application/xml\"/><Override PartName=\"/word/document.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.wordprocessingml.document.main+xml\"/></Types>");
            put(zip,"_rels/.rels","<?xml version=\"1.0\" encoding=\"UTF-8\"?><Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\"><Relationship Id=\"rId1\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument\" Target=\"word/document.xml\"/></Relationships>");
            put(zip,"word/document.xml",document);
        }
    }
    private static void put(ZipOutputStream zip,String name,String value)throws IOException{
        zip.putNextEntry(new ZipEntry(name));zip.write(value.getBytes(StandardCharsets.UTF_8));zip.closeEntry();
    }
}