package DAO;

import ConnectDB.ConnectDB;
import Entity.PhieuKham;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class PhieuKhamDao {

    public static final String CHO_KHAM = PhieuKham.CHO_KHAM;
    public static final String DANG_KHAM = PhieuKham.DANG_KHAM;
    public static final String HOAN_THANH = PhieuKham.HOAN_THANH;
    public static final String DA_HUY = PhieuKham.DA_HUY;

    public static final String[] TRANG_THAI = {CHO_KHAM, DANG_KHAM, HOAN_THANH, DA_HUY};

    public static final int TOI_DA_MOI_PHONG = 20;

    private static final String SELECT = """
            SELECT pk.MaPK, pk.MaBN, pk.MaPhong, pk.MaLH, pk.NgayKham, pk.SoThuTu,
            pk.TrangThai, pk.GhiChu, bn.HoTen AS TenBN, p.TenPhong
            FROM PhieuKham pk
            JOIN BenhNhan bn ON bn.MaBN = pk.MaBN
            LEFT JOIN PhongKham p ON p.MaPhong = pk.MaPhong
            """;

    // 1. Lấy phiếu khám hôm nay
    public List<PhieuKham> timHomNay() throws SQLException {
        return timTheoNgay(LocalDate.now());
    }

    // 2. Lấy phiếu khám theo ngày
    public List<PhieuKham> timTheoNgay(LocalDate ngay) throws SQLException {
        List<PhieuKham> ds = new ArrayList<>();

        String sql = SELECT + " WHERE pk.NgayKham = ? ORDER BY pk.SoThuTu";

        try (Connection con = ConnectDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setDate(1, Date.valueOf(ngay));

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next())
                    ds.add(doc(rs));
            }
        }

        return ds;
    }

    // 3. Lấy lịch sử khám theo bệnh nhân
    public List<PhieuKham> timTheoBenhNhan(int maBN) throws SQLException {

        List<PhieuKham> ds = new ArrayList<>();

        String sql = SELECT + " WHERE pk.MaBN = ? ORDER BY pk.NgayKham DESC, pk.SoThuTu DESC";

        try (Connection con = ConnectDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, maBN);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next())
                    ds.add(doc(rs));
            }
        }

        return ds;
    }

    // 4. Tìm phiếu khám theo mã
    public PhieuKham timTheoMa(int maPK) throws SQLException {

        String sql = SELECT + " WHERE pk.MaPK = ?";

        try (Connection con = ConnectDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, maPK);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? doc(rs) : null;
            }
        }
    }

    // 5. Cấp số thứ tự không chỉ định phòng
    public PhieuKham capSoThuTu(int maBN) throws SQLException {
        return capSoThuTu(maBN, null, null);
    }

    // 6. Cấp số thứ tự có chỉ định phòng
    public PhieuKham capSoThuTu(int maBN, Integer maPhong) throws SQLException {
        return capSoThuTu(maBN, maPhong, null);
    }

    // 7. Cấp số thứ tự đầy đủ thông tin
    public PhieuKham capSoThuTu(int maBN, Integer maPhong, Integer maLH) throws SQLException {

        LocalDate homNay = LocalDate.now();

        try (Connection con = ConnectDB.getConnection()) {

            con.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
            con.setAutoCommit(false);

            try {
                String tenBN = layTenBenhNhan(con, maBN);

                // Kiểm tra lịch hẹn thuộc bệnh nhân không
                kiemTraLichHen(con, maBN, maLH);

                // Không cấp trùng phiếu khám trong ngày
                if (demPhieuChuaHuy(con, maBN, homNay) > 0)
                    throw new IllegalArgumentException("Bệnh nhân " + tenBN + " đã được cấp số thứ tự trong hôm nay.");

                // Kiểm tra sức chứa phòng khám
                if (maPhong != null)
                    kiemTraSucChuaPhong(con, maPhong, homNay);

                // Tạo số thứ tự tiếp theo trong ngày
                int soThuTu = layMaxSoThuTu(con, homNay) + 1;

                PhieuKham pk = new PhieuKham();

                pk.datMaBN(maBN);
                pk.datMaPhong(maPhong);
                pk.datMaLH(maLH);
                pk.datNgayKham(homNay);
                pk.datSoThuTu(soThuTu);
                pk.datTrangThai(CHO_KHAM);
                pk.datTenBenhNhan(tenBN);

                // Lưu phiếu khám và lấy mã vừa tạo
                pk.datMaPK(themMoi(con, pk));

                // Nếu tiếp nhận từ lịch hẹn thì chuyển sang đã đến
                if (maLH != null)
                    capNhatLichHen(con, maLH, LichHenLeTanDAO.DA_DEN);

                con.commit();

                return pk;

            } catch (SQLException | RuntimeException e) {
                rollback(con, e);
                throw e;
            }
        }
    }

    // 8. Chỉ định phòng khám
    public void chiDinhPhong(PhieuKham pk, int maPhong) throws SQLException {

        if (pk == null || pk.daKetThuc())
            throw new IllegalArgumentException("Phiếu khám đã kết thúc hoặc không hợp lệ.");

        try (Connection con = ConnectDB.getConnection()) {

            con.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
            con.setAutoCommit(false);

            try {
                PhieuKham hienTai = layVoiKhoa(con, pk.layMaPK());

                if (hienTai == null || hienTai.daKetThuc())
                    throw new IllegalArgumentException("Phiếu khám không thể chỉ định phòng.");

                if (!Integer.valueOf(maPhong).equals(hienTai.layMaPhong()))
                    kiemTraSucChuaPhong(con, maPhong, hienTai.layNgayKham());

                capNhat(con, pk.layMaPK(), maPhong, hienTai.layTrangThai(), hienTai.layGhiChu(), false);

                con.commit();

            } catch (SQLException | RuntimeException e) {
                rollback(con, e);
                throw e;
            }
        }

        pk.datMaPhong(maPhong);
    }

    // 9. Cập nhật phiếu khám không thay đổi ghi chú
    public void capNhat(PhieuKham pk, Integer maPhong, String trangThai) throws SQLException {
        capNhat(pk, maPhong, trangThai, pk.layGhiChu());
    }

    // 10. Cập nhật đầy đủ thông tin phiếu khám
    public void capNhat(PhieuKham pk, Integer maPhong, String trangThai, String ghiChu) throws SQLException {

        if (!Arrays.asList(TRANG_THAI).contains(trangThai))
            throw new IllegalArgumentException("Trạng thái phiếu khám không hợp lệ.");

        try (Connection con = ConnectDB.getConnection()) {

            con.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
            con.setAutoCommit(false);

            try {
                PhieuKham hienTai = layVoiKhoa(con, pk.layMaPK());

                if (hienTai == null)
                    throw new IllegalArgumentException("Không tìm thấy phiếu khám.");

                if (hienTai.daKetThuc() && !hienTai.layTrangThai().equals(trangThai))
                    throw new IllegalArgumentException("Phiếu khám đã kết thúc, không thể đổi trạng thái.");

                // Kiểm tra sức chứa nếu thay đổi phòng khám
                if (maPhong != null && !maPhong.equals(hienTai.layMaPhong()))
                    kiemTraSucChuaPhong(con, maPhong, hienTai.layNgayKham());

                capNhat(con, pk.layMaPK(), maPhong, trangThai, ghiChu, true);

                // Đồng bộ trạng thái với lịch hẹn
                if (hienTai.layMaLH() != null) {

                    if (HOAN_THANH.equals(trangThai)) {

                        capNhatLichHen(con, hienTai.layMaLH(), LichHenLeTanDAO.HOAN_THANH);

                    } else if (DA_HUY.equals(trangThai)) {

                        capNhatLichHenNeuDang(con, hienTai.layMaLH(), LichHenLeTanDAO.DA_DEN, LichHenLeTanDAO.DA_XAC_NHAN);
                    }
                }

                con.commit();

            } catch (SQLException | RuntimeException e) {
                rollback(con, e);
                throw e;
            }
        }

        pk.datMaPhong(maPhong);
        pk.datTrangThai(trangThai);
        pk.datGhiChu(ghiChu);
    }

    // 11. Bắt đầu khám
    public void batDauKham(int maPK) throws SQLException {

        PhieuKham pk = timTheoMa(maPK);

        if (pk == null)
            throw new IllegalArgumentException("Không tìm thấy phiếu khám.");

        if (!pk.choKham())
            throw new IllegalArgumentException("Chỉ có thể bắt đầu khám phiếu đang chờ khám.");

        capNhat(pk, pk.layMaPhong(), DANG_KHAM, pk.layGhiChu());
    }

    // 12. Hoàn thành phiếu khám
    public void hoanThanh(int maPK) throws SQLException {

        PhieuKham pk = timTheoMa(maPK);

        if (pk == null)
            throw new IllegalArgumentException("Không tìm thấy phiếu khám.");

        if (pk.daKetThuc())
            throw new IllegalArgumentException("Phiếu khám đã kết thúc.");

        capNhat(pk, pk.layMaPhong(), HOAN_THANH, pk.layGhiChu());
    }

    // 13. Hủy phiếu khám
    public void huy(int maPK, String lyDo) throws SQLException {

        PhieuKham pk = timTheoMa(maPK);

        if (pk == null)
            throw new IllegalArgumentException("Không tìm thấy phiếu khám.");

        if (pk.daKetThuc())
            throw new IllegalArgumentException("Phiếu khám đã kết thúc.");

        String ghiChu = lyDo == null || lyDo.isBlank() ? pk.layGhiChu() : lyDo.trim();

        capNhat(pk, pk.layMaPhong(), DA_HUY, ghiChu);
    }

    // 14. Đếm số phiếu khám theo phòng
    public int demTheoPhong(int maPhong, LocalDate ngay) throws SQLException {

        try (Connection con = ConnectDB.getConnection()) {
            return demPhieuTheoPhong(con, maPhong, ngay);
        }
    }

    // 15. Đếm số phiếu khám theo ngày
    public int demTheoNgay(LocalDate ngay) throws SQLException {

        String sql = "SELECT COUNT(*) FROM PhieuKham WHERE NgayKham = ? AND TrangThai <> ?";

        try (Connection con = ConnectDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setDate(1, Date.valueOf(ngay));
            ps.setString(2, DA_HUY);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    // 16. Kiểm tra lịch hẹn trước khi cấp số thứ tự
    private void kiemTraLichHen(Connection con, int maBN, Integer maLH) throws SQLException {

        if (maLH == null) return;

        String sql = "SELECT MaBN, TrangThai FROM LichHen WITH (UPDLOCK, HOLDLOCK) WHERE MaLH = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, maLH);

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next())
                    throw new IllegalArgumentException("Không tìm thấy lịch hẹn cần check-in.");

                if (rs.getInt("MaBN") != maBN)
                    throw new IllegalArgumentException("Lịch hẹn không thuộc bệnh nhân đang chọn.");

                String tt = rs.getString("TrangThai");

                if (!LichHenLeTanDAO.CHO_XAC_NHAN.equals(tt) && !LichHenLeTanDAO.DA_XAC_NHAN.equals(tt))
                    throw new IllegalArgumentException("Lịch hẹn đang ở trạng thái " + tt + ", không thể check-in.");
            }
        }

        sql = "SELECT COUNT(*) FROM PhieuKham WITH (UPDLOCK, HOLDLOCK) WHERE MaLH = ? AND TrangThai <> ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, maLH);
            ps.setString(2, DA_HUY);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next() && rs.getInt(1) > 0)
                    throw new IllegalArgumentException("Lịch hẹn này đã được check-in trước đó.");
            }
        }
    }

    // 17. Lấy tên bệnh nhân
    private String layTenBenhNhan(Connection con, int maBN) throws SQLException {

        String sql = "SELECT HoTen FROM BenhNhan WHERE MaBN = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, maBN);

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next())
                    throw new IllegalArgumentException("Không tìm thấy bệnh nhân.");

                return rs.getString(1);
            }
        }
    }

    // 18. Kiểm tra sức chứa phòng khám
    private void kiemTraSucChuaPhong(Connection con, int maPhong, LocalDate ngay) throws SQLException {

        int sucChua;
        String trangThai;

        String sql = "SELECT SucChua, TrangThai FROM PhongKham WITH (UPDLOCK, HOLDLOCK) WHERE MaPhong = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, maPhong);

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next())
                    throw new IllegalArgumentException("Không tìm thấy phòng khám.");

                sucChua = rs.getInt("SucChua");

                if (rs.wasNull())
                    sucChua = TOI_DA_MOI_PHONG;

                trangThai = rs.getString("TrangThai");
            }
        }

        if (PhongKhamDao.NGUNG_HOAT_DONG.equals(trangThai))
            throw new IllegalArgumentException("Phòng khám đang ngừng hoạt động.");

        int daCo = demPhieuTheoPhong(con, maPhong, ngay);

        if (daCo >= sucChua)
            throw new IllegalArgumentException("Phòng đã đủ " + sucChua + " bệnh nhân trong ngày.");
    }

    // 19. Lấy số thứ tự lớn nhất trong ngày
    private int layMaxSoThuTu(Connection con, LocalDate ngay) throws SQLException {

        String sql = "SELECT ISNULL(MAX(SoThuTu), 0) FROM PhieuKham WITH (UPDLOCK, HOLDLOCK) WHERE NgayKham = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setDate(1, Date.valueOf(ngay));

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    // 20. Đếm số phiếu khám trong phòng
    private int demPhieuTheoPhong(Connection con, int maPhong, LocalDate ngay) throws SQLException {

        String sql = "SELECT COUNT(*) FROM PhieuKham WHERE MaPhong = ? AND NgayKham = ? AND TrangThai <> ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, maPhong);
            ps.setDate(2, Date.valueOf(ngay));
            ps.setString(3, DA_HUY);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    // 21. Kiểm tra bệnh nhân đã có phiếu khám trong ngày chưa
    private int demPhieuChuaHuy(Connection con, int maBN, LocalDate ngay) throws SQLException {

        String sql = "SELECT COUNT(*) FROM PhieuKham WITH (UPDLOCK, HOLDLOCK) WHERE MaBN = ? AND NgayKham = ? AND TrangThai <> ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, maBN);
            ps.setDate(2, Date.valueOf(ngay));
            ps.setString(3, DA_HUY);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    // 22. Lấy phiếu khám và khóa dữ liệu khi cập nhật
    private PhieuKham layVoiKhoa(Connection con, int maPK) throws SQLException {

        String sql = SELECT.replace("FROM PhieuKham pk", "FROM PhieuKham pk WITH (UPDLOCK, HOLDLOCK)") + " WHERE pk.MaPK = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, maPK);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? doc(rs) : null;
            }
        }
    }

    // 23. Thêm mới phiếu khám
    private int themMoi(Connection con, PhieuKham pk) throws SQLException {

        String sql = "INSERT INTO PhieuKham (MaBN, MaPhong, MaLH, NgayKham, SoThuTu, TrangThai, GhiChu) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, pk.layMaBN());

            if (pk.layMaPhong() == null)
                ps.setNull(2, Types.INTEGER);
            else
                ps.setInt(2, pk.layMaPhong());

            if (pk.layMaLH() == null)
                ps.setNull(3, Types.INTEGER);
            else
                ps.setInt(3, pk.layMaLH());

            ps.setDate(4, Date.valueOf(pk.layNgayKham()));
            ps.setInt(5, pk.laySoThuTu());
            ps.setString(6, pk.layTrangThai());
            ps.setString(7, pk.layGhiChu());

            if (ps.executeUpdate() != 1)
                throw new SQLException("Không tạo được phiếu khám.");

            try (ResultSet rs = ps.getGeneratedKeys()) {

                if (!rs.next())
                    throw new SQLException("Không lấy được mã phiếu khám.");

                return rs.getInt(1);
            }
        }
    }

    // 24. Cập nhật phiếu khám trong transaction
    private int capNhat(Connection con, int maPK, Integer maPhong, String trangThai, String ghiChu, boolean capNhatGhiChu) throws SQLException {

        String sql = "UPDATE PhieuKham SET MaPhong = ?, TrangThai = ?" + (capNhatGhiChu ? ", GhiChu = ?" : "") + " WHERE MaPK = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            if (maPhong == null)
                ps.setNull(1, Types.INTEGER);
            else
                ps.setInt(1, maPhong);

            ps.setString(2, trangThai);

            int i = 3;

            if (capNhatGhiChu)
                ps.setString(i++, ghiChu);

            ps.setInt(i, maPK);

            int n = ps.executeUpdate();

            if (n != 1)
                throw new SQLException("Không cập nhật được phiếu khám.");

            return n;
        }
    }

    // 25. Cập nhật trạng thái lịch hẹn
    private void capNhatLichHen(Connection con, int maLH, String trangThai) throws SQLException {

        String sql = "UPDATE LichHen SET TrangThai = ? WHERE MaLH = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, trangThai);
            ps.setInt(2, maLH);

            if (ps.executeUpdate() != 1)
                throw new SQLException("Không cập nhật được lịch hẹn.");
        }
    }

    // 26. Cập nhật lịch hẹn khi đúng trạng thái hiện tại
    private void capNhatLichHenNeuDang(Connection con, int maLH, String dangLa, String trangThaiMoi) throws SQLException {

        String sql = "UPDATE LichHen SET TrangThai = ? WHERE MaLH = ? AND TrangThai = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, trangThaiMoi);
            ps.setInt(2, maLH);
            ps.setString(3, dangLa);

            ps.executeUpdate();
        }
    }

    // 27. Chuyển dữ liệu SQL thành đối tượng phiếu khám
    private PhieuKham doc(ResultSet rs) throws SQLException {

        PhieuKham pk = new PhieuKham();

        pk.datMaPK(rs.getInt("MaPK"));
        pk.datMaBN(rs.getInt("MaBN"));

        int maPhong = rs.getInt("MaPhong");
        pk.datMaPhong(rs.wasNull() ? null : maPhong);

        int maLH = rs.getInt("MaLH");
        pk.datMaLH(rs.wasNull() ? null : maLH);

        Date ngay = rs.getDate("NgayKham");
        pk.datNgayKham(ngay == null ? null : ngay.toLocalDate());

        pk.datSoThuTu(rs.getInt("SoThuTu"));
        pk.datTrangThai(rs.getString("TrangThai"));
        pk.datGhiChu(rs.getString("GhiChu"));
        pk.datTenBenhNhan(rs.getString("TenBN"));
        pk.datMaBenhNhanHienThi(String.format("BN%03d", pk.layMaBN()));
        pk.datTenPhong(rs.getString("TenPhong"));

        return pk;
    }

    // 28. Hoàn tác giao dịch
    private void rollback(Connection con, Exception e) {

        try {
            con.rollback();
        } catch (SQLException loi) {
            e.addSuppressed(loi);
        }
    }
}