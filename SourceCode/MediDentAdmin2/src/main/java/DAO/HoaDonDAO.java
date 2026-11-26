package DAO;

import ConnectDB.ConnectDB;
import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class HoaDonDAO {

    // Dữ liệu hóa đơn dùng để hiển thị lên JTable
    public static class DongHoaDon {
        public final int maHD;
        public final int maPK;
        public final int maTT;
        public final LocalDate ngayLap;
        public final BigDecimal soTien;
        public final String phuongThuc;
        public final String trangThai;

        public DongHoaDon(int maHD, int maPK, int maTT, LocalDate ngayLap, BigDecimal soTien, String phuongThuc, String trangThai) {
            this.maHD = maHD;
            this.maPK = maPK;
            this.maTT = maTT;
            this.ngayLap = ngayLap;
            this.soTien = soTien;
            this.phuongThuc = phuongThuc;
            this.trangThai = trangThai;
        }

        public int layMaHD() {
            return maHD;
        }

        public int layMaPK() {
            return maPK;
        }

        public int layMaTT() {
            return maTT;
        }

        public LocalDate layNgayLap() {
            return ngayLap;
        }

        public BigDecimal laySoTien() {
            return soTien;
        }

        public String layPhuongThuc() {
            return phuongThuc;
        }

        public String layTrangThai() {
            return trangThai;
        }
    }

    // Câu lệnh SELECT dùng chung cho các chức năng truy vấn hóa đơn
    private static final String SELECT = """
            SELECT h.maHD, h.maPK, h.maTT,
            CAST(h.ngayLap AS DATE) AS ngayLap,
            h.tongTien, h.trangThai, t.phuongThuc
            FROM dbo.HoaDon h
            LEFT JOIN dbo.ThanhToan t ON h.maTT = t.maTT
            """;

    // 1. Lấy tất cả hóa đơn
    public ArrayList<DongHoaDon> layTatCaHoadon() throws SQLException {
        return timHoaDon(null, null, null);
    }

    // 2. Giữ phương thức danhSach để tương thích giao diện cũ
    public List<DongHoaDon> danhSach(String tuKhoa, Integer thang, Integer nam) throws SQLException {
        return timHoaDon(tuKhoa, thang, nam);
    }

    // 3. Tìm kiếm hóa đơn theo tháng và năm
    public ArrayList<DongHoaDon> timHoaDon(String tuKhoa, Integer thang, Integer nam) throws SQLException {

        // Không được chọn riêng tháng hoặc riêng năm
        if ((thang == null) != (nam == null))
            throw new IllegalArgumentException("Phải chọn đồng thời cả tháng và năm.");

        // Không chọn ngày thì lấy toàn bộ dữ liệu
        if (thang == null)
            return new ArrayList<>(timHoaDonTheoNgay(tuKhoa, null, null));

        // Kiểm tra tháng và năm hợp lệ
        if (thang < 1 || thang > 12 || nam < 1 || nam > 9999)
            throw new IllegalArgumentException("Tháng hoặc năm không hợp lệ.");

        LocalDate tuNgay = LocalDate.of(nam, thang, 1);
        LocalDate denNgay = tuNgay.withDayOfMonth(tuNgay.lengthOfMonth());

        // Sử dụng lại hàm tìm theo khoảng ngày
        return new ArrayList<>(timHoaDonTheoNgay(tuKhoa, tuNgay, denNgay));
    }

    // 4. Tìm kiếm hóa đơn theo khoảng ngày
    public List<DongHoaDon> timHoaDonTheoNgay(String tuKhoa, LocalDate tuNgay, LocalDate denNgay) throws SQLException {

        // Kiểm tra khoảng ngày
        if ((tuNgay == null) != (denNgay == null) || (tuNgay != null && tuNgay.isAfter(denNgay)))
            throw new IllegalArgumentException("Khoảng ngày không hợp lệ.");

        List<DongHoaDon> ds = new ArrayList<>();

        StringBuilder sql = new StringBuilder(SELECT);

        // Không hiển thị hóa đơn đã hủy
        sql.append(" WHERE h.trangThai <> N'Đã hủy'");

        // Tìm theo mã hóa đơn hoặc mã phiếu khám
        sql.append(" AND (CAST(h.maHD AS NVARCHAR(20)) LIKE ? OR CAST(h.maPK AS NVARCHAR(20)) LIKE ?)");

        // Nếu có chọn ngày thì bổ sung điều kiện
        if (tuNgay != null)
            sql.append(" AND h.ngayLap >= ? AND h.ngayLap < DATEADD(DAY, 1, ?)");

        sql.append(" ORDER BY h.ngayLap DESC, h.maHD DESC");

        try (Connection con = ConnectDB.getConnection()) {

            kiemTraBang(con, false);

            try (PreparedStatement ps = con.prepareStatement(sql.toString())) {

                String mau = "%" + (tuKhoa == null ? "" : tuKhoa.trim()) + "%";

                ps.setString(1, mau);
                ps.setString(2, mau);

                if (tuNgay != null) {
                    ps.setDate(3, Date.valueOf(tuNgay));
                    ps.setDate(4, Date.valueOf(denNgay));
                }

                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        ds.add(doc(rs));
                    }
                }
            }
        }

        return ds;
    }

    // 5. Lấy phiếu khám đã hoàn thành và chưa lập hóa đơn
    public List<String[]> danhSachPhieuKhamChuaLap() throws SQLException {

        List<String[]> ds = new ArrayList<>();

        String sql = """
                SELECT p.maPK, p.maBN FROM dbo.PhieuKham p
                WHERE p.trangThai IN (N'Hoàn thành', N'Đã khám')
                AND EXISTS (SELECT 1 FROM %s c
                WHERE c.maPK = p.maPK
                GROUP BY c.maPK HAVING SUM(c.thanhTien) > 0)
                AND NOT EXISTS (SELECT 1 FROM dbo.HoaDon h
                WHERE h.maPK = p.maPK)
                ORDER BY p.maPK DESC
                """.formatted(ThanhToanDAO.NGUON_TIEN);

        try (Connection con = ConnectDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                ds.add(new String[]{
                    String.valueOf(rs.getInt("maPK")),
                    "Bệnh nhân " + rs.getString("maBN")
                });
            }
        }

        return ds;
    }

    // 6. Tính tổng tiền dịch vụ của phiếu khám
    public BigDecimal tongTienDichVu(int maPK) throws SQLException {

        String sql = "SELECT COALESCE(SUM(thanhTien), 0) FROM " + ThanhToanDAO.NGUON_TIEN + " c WHERE maPK = ?";

        try (Connection con = ConnectDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, maPK);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getBigDecimal(1) : BigDecimal.ZERO;
            }
        }
    }

    // 7. Tìm hóa đơn theo mã hóa đơn
    public DongHoaDon layHoaDonByMaHD(int maHD) throws SQLException {

        if (maHD <= 0)
            throw new IllegalArgumentException("Mã hóa đơn không hợp lệ.");

        String sql = SELECT + " WHERE h.maHD = ?";

        try (Connection con = ConnectDB.getConnection()) {

            kiemTraBang(con, false);

            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, maHD);

                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next() ? doc(rs) : null;
                }
            }
        }
    }

    // 8. Lập hóa đơn và tạo thanh toán
    public void tao(int maPK, BigDecimal soTien, String phuongThuc) throws SQLException {

        // Kiểm tra mã phiếu khám và số tiền
        if (maPK <= 0 || soTien == null || soTien.signum() <= 0)
            throw new IllegalArgumentException("Mã phiếu khám và số tiền phải hợp lệ.");

        // Kiểm tra phương thức thanh toán
        if (!"Tiền mặt".equals(phuongThuc) && !"Chuyển khoản".equals(phuongThuc))
            throw new IllegalArgumentException("Chọn phương thức thanh toán hợp lệ.");

        try (Connection con = ConnectDB.getConnection()) {

            kiemTraBang(con, false);

            // Hạn chế việc nhiều người cùng lập hóa đơn cho một phiếu khám
            con.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
            con.setAutoCommit(false);

            try {

                // Kiểm tra phiếu khám đã hoàn thành
                kiemTraPhieuKham(con, maPK);

                // Kiểm tra phiếu khám đã có hóa đơn chưa
                kiemTraTrungHoaDon(con, maPK);

                // Kiểm tra tổng tiền dịch vụ
                kiemTraTongTien(con, maPK, soTien);

                // Tạo thanh toán và lấy mã thanh toán
                int maTT = themThanhToan(con, maPK, soTien, phuongThuc);

                // Tạo hóa đơn liên kết với thanh toán
                themHoaDon(con, maTT, maPK, soTien);

                // Lưu toàn bộ dữ liệu khi thành công
                con.commit();

            } catch (SQLException | RuntimeException e) {

                // Hoàn tác nếu có bất kỳ thao tác nào thất bại
                rollback(con, e);
                throw e;
            }
        }
    }

    // 9. Kiểm tra trạng thái phiếu khám
    private void kiemTraPhieuKham(Connection con, int maPK) throws SQLException {

        String sql = "SELECT trangThai FROM dbo.PhieuKham WITH (UPDLOCK, HOLDLOCK) WHERE maPK = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, maPK);

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next())
                    throw new SQLException("Phiếu khám không tồn tại.");

                String trangThai = rs.getString("trangThai");

                if (!"Hoàn thành".equals(trangThai) && !"Đã khám".equals(trangThai))
                    throw new SQLException("Chỉ lập hóa đơn cho phiếu khám đã hoàn thành.");
            }
        }
    }

    // 10. Kiểm tra phiếu khám đã được lập hóa đơn chưa
    private void kiemTraTrungHoaDon(Connection con, int maPK) throws SQLException {

        String sql = "SELECT COUNT(*) FROM dbo.HoaDon WITH (UPDLOCK, HOLDLOCK) WHERE maPK = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, maPK);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next() && rs.getInt(1) > 0)
                    throw new SQLException("Phiếu khám đã có hóa đơn.");
            }
        }
    }

    // 11. Kiểm tra tổng tiền dịch vụ trước khi lập hóa đơn
    private void kiemTraTongTien(Connection con, int maPK, BigDecimal soTien) throws SQLException {

        String sql = "SELECT COUNT(*), COALESCE(SUM(thanhTien), 0) FROM " + ThanhToanDAO.NGUON_TIEN + " c WHERE maPK = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, maPK);

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next())
                    throw new SQLException("Không đọc được chi tiết phiếu khám.");

                if (rs.getInt(1) == 0)
                    throw new SQLException("Phiếu khám chưa có chi tiết dịch vụ.");

                BigDecimal tongTien = rs.getBigDecimal(2);

                if (tongTien == null || tongTien.signum() <= 0)
                    throw new SQLException("Tổng tiền dịch vụ phải lớn hơn 0.");

                if (tongTien.compareTo(soTien) != 0)
                    throw new SQLException("Số tiền phải bằng tổng dịch vụ: " + tongTien);
            }
        }
    }

    // 12. Thêm dữ liệu vào bảng ThanhToan
    private int themThanhToan(Connection con, int maPK, BigDecimal soTien, String phuongThuc) throws SQLException {

        String sql = "INSERT INTO dbo.ThanhToan (maPK, soTien, phuongThuc, trangThai) VALUES (?, ?, ?, N'Chờ xử lý')";

        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, maPK);
            ps.setBigDecimal(2, soTien);
            ps.setString(3, phuongThuc);

            if (ps.executeUpdate() != 1)
                throw new SQLException("Không tạo được thanh toán.");

            try (ResultSet rs = ps.getGeneratedKeys()) {

                if (!rs.next())
                    throw new SQLException("Không lấy được mã thanh toán.");

                return rs.getInt(1);
            }
        }
    }

    // 13. Thêm dữ liệu vào bảng HoaDon
    private void themHoaDon(Connection con, int maTT, int maPK, BigDecimal soTien) throws SQLException {

        String sql = "INSERT INTO dbo.HoaDon (maTT, maPK, tongTien, trangThai) VALUES (?, ?, ?, N'Chờ thanh toán')";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, maTT);
            ps.setInt(2, maPK);
            ps.setBigDecimal(3, soTien);

            if (ps.executeUpdate() != 1)
                throw new SQLException("Không lập được hóa đơn.");
        }
    }

    // 14. Xác nhận đã thu tiền
    public void xacNhanDaThu(int maHD) throws SQLException {

        if (maHD <= 0)
            throw new IllegalArgumentException("Mã hóa đơn không hợp lệ.");

        try (Connection con = ConnectDB.getConnection()) {

            kiemTraBang(con, false);
            con.setAutoCommit(false);

            try {

                // Lấy mã thanh toán từ hóa đơn đang chờ thanh toán
                int maTT = layMaThanhToan(con, maHD);

                // Cập nhật trạng thái thanh toán thành công
                String sql = "UPDATE dbo.ThanhToan SET trangThai = N'Thành công', ngayThanhToan = SYSDATETIME() WHERE maTT = ? AND trangThai = N'Chờ xử lý'";

                try (PreparedStatement ps = con.prepareStatement(sql)) {

                    ps.setInt(1, maTT);

                    if (ps.executeUpdate() != 1)
                        throw new SQLException("Phiếu thu đã được xử lý.");
                }

                // Cập nhật trạng thái hóa đơn
                sql = "UPDATE dbo.HoaDon SET trangThai = N'Đã thanh toán' WHERE maHD = ? AND trangThai = N'Chờ thanh toán'";

                try (PreparedStatement ps = con.prepareStatement(sql)) {

                    ps.setInt(1, maHD);

                    if (ps.executeUpdate() != 1)
                        throw new SQLException("Không cập nhật được hóa đơn.");
                }

                // Cả hai thao tác đều thành công mới lưu
                con.commit();

            } catch (SQLException | RuntimeException e) {
                rollback(con, e);
                throw e;
            }
        }
    }

    // 15. Lấy mã thanh toán của hóa đơn đang chờ thanh toán
    private int layMaThanhToan(Connection con, int maHD) throws SQLException {

        String sql = "SELECT maTT, trangThai FROM dbo.HoaDon WITH (UPDLOCK, HOLDLOCK) WHERE maHD = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, maHD);

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next())
                    throw new SQLException("Không tìm thấy hóa đơn.");

                if (!"Chờ thanh toán".equals(rs.getString("trangThai")))
                    throw new SQLException("Hóa đơn không còn chờ thanh toán.");

                int maTT = rs.getInt("maTT");

                if (rs.wasNull() || maTT <= 0)
                    throw new SQLException("Hóa đơn chưa có mã thanh toán hợp lệ.");

                return maTT;
            }
        }
    }

    // 16. Gửi yêu cầu hủy hóa đơn
    public void guiYeuCauHuy(int maHD, String lyDo) throws SQLException {

        if (maHD <= 0)
            throw new IllegalArgumentException("Mã hóa đơn không hợp lệ.");

        if (lyDo == null || lyDo.isBlank() || lyDo.trim().length() > 500)
            throw new IllegalArgumentException("Nhập lý do hủy từ 1 đến 500 ký tự.");

        String sql = """
                INSERT INTO dbo.YeuCauHuyPhieuThu (maTT, lyDo, trangThai)
                SELECT h.maTT, ?, N'Chờ duyệt'
                FROM dbo.HoaDon h
                JOIN dbo.ThanhToan t ON t.maTT = h.maTT AND t.maPK = h.maPK
                WHERE h.maHD = ?
                AND h.trangThai = N'Chờ thanh toán'
                AND t.trangThai = N'Chờ xử lý'
                AND NOT EXISTS (
                    SELECT 1 FROM dbo.YeuCauHuyPhieuThu y
                    WHERE y.maTT = h.maTT AND y.trangThai = N'Chờ duyệt'
                )
                """;

        try (Connection con = ConnectDB.getConnection()) {

            kiemTraBang(con, true);

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, lyDo.trim());
                ps.setInt(2, maHD);

                if (ps.executeUpdate() != 1)
                    throw new SQLException("Hóa đơn không hợp lệ hoặc đã có yêu cầu chờ duyệt.");
            }
        }
    }

    // 17. Lấy danh sách yêu cầu hủy đang chờ duyệt
    public List<String> yeuCauChoDuyet() throws SQLException {

        List<String> ds = new ArrayList<>();

        String sql = """
                SELECT y.maYC, h.maHD, y.lyDo
                FROM dbo.YeuCauHuyPhieuThu y
                JOIN dbo.HoaDon h ON h.maTT = y.maTT
                WHERE y.trangThai = N'Chờ duyệt'
                ORDER BY y.maYC DESC
                """;

        try (Connection con = ConnectDB.getConnection()) {

            kiemTraBang(con, true);

            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    String noiDung = rs.getInt("maYC") + " - Hóa đơn " + rs.getInt("maHD") + ": " + rs.getString("lyDo");

                    ds.add(noiDung);
                }
            }
        }

        return ds;
    }

    // 18. Duyệt hoặc từ chối yêu cầu hủy
    public void duyetHuy(int maYC, boolean dongY) throws SQLException {

        if (maYC <= 0)
            throw new IllegalArgumentException("Mã yêu cầu hủy không hợp lệ.");

        try (Connection con = ConnectDB.getConnection()) {

            kiemTraBang(con, true);
            con.setAutoCommit(false);

            try {

                // Lấy thông tin yêu cầu hủy
                String sql = """
                        SELECT y.maTT, t.trangThai
                        FROM dbo.YeuCauHuyPhieuThu y WITH (UPDLOCK, HOLDLOCK)
                        JOIN dbo.ThanhToan t WITH (UPDLOCK, HOLDLOCK) ON y.maTT = t.maTT
                        WHERE y.maYC = ?
                        AND y.trangThai = N'Chờ duyệt'
                        """;

                int maTT;
                String trangThaiThu;

                try (PreparedStatement ps = con.prepareStatement(sql)) {

                    ps.setInt(1, maYC);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next())
                            throw new SQLException("Yêu cầu không tồn tại hoặc đã xử lý.");

                        maTT = rs.getInt("maTT");
                        trangThaiThu = rs.getString("trangThai");
                    }
                }

                // Không cho duyệt hủy phiếu thu đã thanh toán
                if (dongY && !"Chờ xử lý".equals(trangThaiThu))
                    throw new SQLException("Phiếu đã thu hoặc đã xử lý, không thể duyệt hủy khi chưa hoàn tiền.");

                // Cập nhật trạng thái yêu cầu
                capNhatYeuCau(con, maYC, dongY);

                // Nếu đồng ý thì hủy thanh toán và hóa đơn
                if (dongY)
                    huyThanhToanVaHoaDon(con, maTT);

                // Lưu thông tin phê duyệt
                luuPhieuDuyet(con, maYC, dongY);

                con.commit();

            } catch (SQLException | RuntimeException e) {
                rollback(con, e);
                throw e;
            }
        }
    }

    // 19. Cập nhật trạng thái yêu cầu hủy
    private void capNhatYeuCau(Connection con, int maYC, boolean dongY) throws SQLException {

        String sql = "UPDATE dbo.YeuCauHuyPhieuThu SET trangThai = ? WHERE maYC = ? AND trangThai = N'Chờ duyệt'";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, dongY ? "Đã duyệt" : "Đã từ chối");
            ps.setInt(2, maYC);

            if (ps.executeUpdate() != 1)
                throw new SQLException("Yêu cầu đã được người khác xử lý.");
        }
    }

    // 20. Hủy thanh toán và hóa đơn
    private void huyThanhToanVaHoaDon(Connection con, int maTT) throws SQLException {

        // Hủy phiếu thanh toán đang chờ xử lý
        String sql = "UPDATE dbo.ThanhToan SET trangThai = N'Đã hủy' WHERE maTT = ? AND trangThai = N'Chờ xử lý'";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, maTT);

            if (ps.executeUpdate() != 1)
                throw new SQLException("Không hủy được thanh toán.");
        }

        // Hủy hóa đơn liên kết với thanh toán
        sql = "UPDATE dbo.HoaDon SET trangThai = N'Đã hủy' WHERE maTT = ? AND trangThai = N'Chờ thanh toán'";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, maTT);

            if (ps.executeUpdate() != 1)
                throw new SQLException("Không hủy được hóa đơn.");
        }
    }

    // 21. Lưu phiếu duyệt hủy phiếu thu
    private void luuPhieuDuyet(Connection con, int maYC, boolean dongY) throws SQLException {

        String sql = "INSERT INTO dbo.PhieuDuyetHuyPhieuThu (maYC, ngayPheDuyet, lyDoPheDuyet) VALUES (?, SYSDATETIME(), ?)";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, maYC);
            ps.setString(2, dongY ? "Duyệt hủy phiếu chưa thực thu" : "Không duyệt hủy");

            if (ps.executeUpdate() != 1)
                throw new SQLException("Không lưu được phiếu duyệt.");
        }
    }

    // 22. Thống kê doanh thu theo ngày, tháng hoặc năm
    public List<Object[]> thongKeDoanhThu(LocalDate tuNgay, LocalDate denNgay, String theo) throws SQLException {

        // Kiểm tra khoảng ngày thống kê
        if (tuNgay == null || denNgay == null || tuNgay.isAfter(denNgay))
            throw new IllegalArgumentException("Khoảng ngày thống kê không hợp lệ.");

        String ky;

        // Xác định kiểu nhóm dữ liệu
        switch (theo == null ? "" : theo) {

            case "Tháng":
                ky = "CONVERT(VARCHAR(7), t.ngayThanhToan, 23)";
                break;

            case "Năm":
                ky = "CONVERT(VARCHAR(4), YEAR(t.ngayThanhToan))";
                break;

            case "Ngày":
            case "":
                ky = "CONVERT(VARCHAR(10), t.ngayThanhToan, 23)";
                break;

            default:
                throw new IllegalArgumentException("Kiểu thống kê phải là Ngày, Tháng hoặc Năm.");
        }

        // Chỉ thống kê các hóa đơn đã thanh toán thành công
        String sql = """
                SELECT %s AS ky, COUNT(*) AS soGD, SUM(t.soTien) AS doanhThu
                FROM dbo.ThanhToan t
                JOIN dbo.HoaDon h ON h.maTT = t.maTT
                WHERE t.trangThai = N'Thành công'
                AND h.trangThai = N'Đã thanh toán'
                AND t.ngayThanhToan >= ?
                AND t.ngayThanhToan < DATEADD(DAY, 1, ?)
                GROUP BY %s
                ORDER BY ky
                """.formatted(ky, ky);

        List<Object[]> ds = new ArrayList<>();

        try (Connection con = ConnectDB.getConnection()) {

            kiemTraBang(con, false);

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setDate(1, Date.valueOf(tuNgay));
                ps.setDate(2, Date.valueOf(denNgay));

                try (ResultSet rs = ps.executeQuery()) {

                    while (rs.next()) {

                        ds.add(new Object[]{
                            rs.getString("ky"),
                            rs.getInt("soGD"),
                            rs.getBigDecimal("doanhThu")
                        });
                    }
                }
            }
        }

        return ds;
    }

    // 23. Kiểm tra các bảng cần thiết trong SQL Server
    private void kiemTraBang(Connection con, boolean canDuyet) throws SQLException {

        String[] cacBang = canDuyet
                ? new String[]{"HoaDon", "ThanhToan", "PhieuKham", "YeuCauHuyPhieuThu", "PhieuDuyetHuyPhieuThu"}
                : new String[]{"HoaDon", "ThanhToan", "PhieuKham"};

        String sql = "SELECT OBJECT_ID(?, N'U')";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            for (String tenBang : cacBang) {

                ps.setString(1, "dbo." + tenBang);

                try (ResultSet rs = ps.executeQuery()) {

                    if (!rs.next() || rs.getObject(1) == null)
                        throw new SQLException("Chưa có bảng " + tenBang + " trong SQL Server. Cần đồng bộ CSDL với nhóm.");
                }
            }
        }
    }

    // 24. Chuyển dữ liệu SQL thành đối tượng DongHoaDon
    private DongHoaDon doc(ResultSet rs) throws SQLException {

        Date ngay = rs.getDate("ngayLap");
        LocalDate ngayLap = ngay == null ? null : ngay.toLocalDate();

        return new DongHoaDon(
                rs.getInt("maHD"),
                rs.getInt("maPK"),
                rs.getInt("maTT"),
                ngayLap,
                rs.getBigDecimal("tongTien"),
                rs.getString("phuongThuc"),
                rs.getString("trangThai"));
    }

    // 25. Hoàn tác transaction
    private void rollback(Connection con, Exception e) {

        try {
            con.rollback();

        } catch (SQLException loiRollback) {
            e.addSuppressed(loiRollback);
        }
    }
}