package util;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;

import java.awt.image.BufferedImage;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;








public final class MaQRThanhToan {
    private MaQRThanhToan() {
    }


    public static List<String> dongThongTin(String maHoaDon, BigDecimal soTien) {
        if (maHoaDon == null || maHoaDon.isBlank()) {
            throw new IllegalArgumentException("Không có mã hóa đơn để tạo mã QR.");
        }
        if (soTien == null) throw new IllegalArgumentException("Không có số tiền để tạo mã QR.");
        List<String> dong = new ArrayList<>();
        dong.add("MediDent · Thanh toán chuyển khoản");
        dong.add("Nội dung chuyển khoản: " + maHoaDon);
        dong.add("Số tiền: " + String.format("%,.0f", soTien) + " VNĐ");
        return dong;
    }


    public static String noiDung(String maHoaDon, BigDecimal soTien) {
        return String.join("\n", dongThongTin(maHoaDon, soTien));
    }


    public static BufferedImage taoAnh(String noiDung, int rong, int cao) throws WriterException {
        if (noiDung == null || noiDung.isBlank()) {
            throw new IllegalArgumentException("Không có nội dung để tạo mã QR.");
        }
        Map<EncodeHintType, Object> goiY = new EnumMap<>(EncodeHintType.class);
        goiY.put(EncodeHintType.CHARACTER_SET, "UTF-8");
        goiY.put(EncodeHintType.MARGIN, 2);
        BitMatrix ma = new QRCodeWriter().encode(noiDung, BarcodeFormat.QR_CODE, rong, cao, goiY);
        // Tự vẽ ảnh từ ma trận để chỉ cần zxing "core" (không cần thư viện "javase")
        BufferedImage anh = new BufferedImage(ma.getWidth(), ma.getHeight(), BufferedImage.TYPE_INT_RGB);
        for (int y = 0; y < ma.getHeight(); y++) {
            for (int x = 0; x < ma.getWidth(); x++) {
                anh.setRGB(x, y, ma.get(x, y) ? 0x000000 : 0xFFFFFF);
            }
        }
        return anh;
    }
}