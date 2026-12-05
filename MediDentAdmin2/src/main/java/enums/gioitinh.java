package enums;

public enum gioitinh {
    NAM("Nam"), NU("Nữ"), KHAC("Khác");

    private final String nhan;

    gioitinh(String nhan) {
        this.nhan = nhan;
    }

    public String getNhan() {
        return nhan;
    }

    public static gioitinh tuDb(String value) {
        if (value == null || value.isBlank()) return null;
        for (gioitinh gt : values()) {
            if (gt.name().equalsIgnoreCase(value.trim()) || gt.nhan.equalsIgnoreCase(value.trim()))
                return gt;
        }
        throw new IllegalArgumentException("Giới tính không hợp lệ: " + value);
    }
}
