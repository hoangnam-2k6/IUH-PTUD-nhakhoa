package validation;
import Entity.LichHen;
/** Kiểm tra dữ liệu theo Entity và bảng LichHen hiện tại. */
public final class Regex_LichHen {
    private Regex_LichHen() {}
    public static void kiemTra(LichHen l) {
        if (l == null || l.getBenhNhan() == null || l.getBacSi() == null
                || l.getBenhNhan().getMaBN() == null || l.getBenhNhan().getMaBN() <= 0 || l.getBacSi().getMaNV() == null || l.getBacSi().getMaNV() <= 0 || l.getNgayGio() == null)
            throw new IllegalArgumentException("Phải chọn bệnh nhân, bác sĩ và ngày giờ hẹn.");
    }
}
