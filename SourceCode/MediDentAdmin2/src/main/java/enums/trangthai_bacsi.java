package enums;
public enum trangthai_bacsi {
    HOAT_DONG("Hoạt động"), NGUNG_HOAT_DONG("Ngừng hoạt động");
    private final String nhan;
    trangthai_bacsi(String nhan) { this.nhan = nhan; }
    @Override public String toString() { return nhan; }
    public static trangthai_bacsi tuDb(String s) {
        if (s == null) return null;
        for (var v : values()) if (v.name().equalsIgnoreCase(s.trim()) || v.nhan.equalsIgnoreCase(s.trim())) return v;
        throw new IllegalArgumentException("Trạng thái bác sĩ không hợp lệ: " + s);
    }
}
