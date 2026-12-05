package enums;

public enum TrangThaiHoaDon {
    CHO_THANH_TOAN("Chờ thanh toán"), CHUA_THANH_TOAN("Chưa thanh toán"), DA_THANH_TOAN("Đã thanh toán"), DA_HUY("Đã hủy"), CAN_DOI_SOAT("Cần đối soát");
    private final String nhan;
    TrangThaiHoaDon(String nhan) { this.nhan = nhan; }
    @Override public String toString() { return nhan; }
    public static TrangThaiHoaDon tuDb(String s) {
        if (s == null) return null;
        for (var v : values()) if (v.name().equalsIgnoreCase(s.trim()) || v.toString().equalsIgnoreCase(s.trim())) return v;
        throw new IllegalArgumentException("Trạng thái không hợp lệ: " + s);
    }
}
