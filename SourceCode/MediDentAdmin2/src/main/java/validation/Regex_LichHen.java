package validation;
import Entity.LichHen;
/** Kiểm tra dữ liệu theo Entity và bảng LichHen hiện tại. */
public final class Regex_LichHen {
    private Regex_LichHen() {}
    public static void kiemTra(LichHen l) {
        if (l == null || l.getMaBN() == null || l.getMaBN() <= 0 || l.getMaBS() == null || l.getMaBS() <= 0 || l.getNgayGio() == null)
            throw new IllegalArgumentException("Phải chọn bệnh nhân, bác sĩ và ngày giờ hẹn.");
    }
}
