package enums;

public enum TrangThaiLichHen {
    CHO_XAC_NHAN("Chờ xác nhận"), DA_XAC_NHAN("Đã xác nhận"), DA_KHAM("Đã khám"), DA_DEN("Đã đến"), HOAN_THANH("Hoàn thành"), DA_HUY("Đã hủy");
    private final String nhan;
    TrangThaiLichHen(String nhan) { this.nhan = nhan; }
    @Override public String toString() { return nhan; }
    public static TrangThaiLichHen tuDb(String s) {
        if (s == null) return null;
        for (var v : values()) if (v.name().equalsIgnoreCase(s.trim()) || v.toString().equalsIgnoreCase(s.trim())) return v;
        throw new IllegalArgumentException("Trạng thái không hợp lệ: " + s);
    }
}
