package util;
public final class MaSo {
    private MaSo() {}
    public static Integer doc(String ma) {
        if (ma == null || ma.isBlank()) return null;
        String s = ma.trim().replaceFirst("(?i)^(BN|NV|DV|PK|LH|HD|BS|TK)", "");
        if (!s.matches("[0-9]+")) throw new IllegalArgumentException("Mã không hợp lệ: " + ma);
        return Integer.valueOf(s);
    }
    public static String chuoi(Integer ma) { return ma == null ? null : ma.toString(); }
}
