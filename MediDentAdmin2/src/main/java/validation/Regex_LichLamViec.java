package validation;
import Entity.LichLamViec;
public final class Regex_LichLamViec {
    private Regex_LichLamViec() {}
    public static void kiemTra(LichLamViec l) {
        if (l == null || l.getNhanVien() == null || l.getNhanVien().getMaNV() == null || l.getNhanVien().getMaNV() <= 0 || l.getNgayLamViec() == null || l.getGioBatDau() == null || l.getGioKetThuc() == null || l.getTrangThai() == null)
            throw new IllegalArgumentException("Thiếu thông tin ca làm việc.");
        if (!l.getGioBatDau().isBefore(l.getGioKetThuc())) throw new IllegalArgumentException("Giờ bắt đầu phải trước giờ kết thúc.");
        if (l.getGioBatDau().getMinute()%15 != 0 || l.getGioKetThuc().getMinute()%15 != 0 || l.getGioBatDau().getSecond()!=0 || l.getGioKetThuc().getSecond()!=0) throw new IllegalArgumentException("Giờ làm việc phải theo mốc 15 phút.");
    }
}
