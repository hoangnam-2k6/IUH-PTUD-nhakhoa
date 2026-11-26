package enums;

public enum TrangThaiLichLamViec {
    HOAT_DONG("Hoạt động"), NGHI_PHEP("Nghỉ phép"), DA_HUY("Đã hủy");
    private final String nhan;
    TrangThaiLichLamViec(String nhan) { this.nhan = nhan; }
    @Override public String toString() { return nhan; }
    public static TrangThaiLichLamViec tuDb(String s) {
        if (s == null) return null;
        for (var v : values()) if (v.name().equalsIgnoreCase(s.trim()) || v.toString().equalsIgnoreCase(s.trim())) return v;
        throw new IllegalArgumentException("Trạng thái không hợp lệ: " + s);
    }
}
