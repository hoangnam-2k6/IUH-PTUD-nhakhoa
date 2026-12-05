package DAO;

import ConnectDB.ConnectDB;
import Entity.TaiKhoan;
import Entity.VaiTro;
import enums.VaiTroHeThong;
import Valid.EmailHopLe;
import Valid.MatKhauHopLe;

import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import org.mindrot.jbcrypt.BCrypt;

public class TaiKhoanDAO {
    // Các cột của truy vấn JOIN dùng để hiển thị hồ sơ của tài khoản.
    public static final class TaiKhoanNhanVien extends TaiKhoan {
        private final Entity.NhanVien nhanVien = new Entity.NhanVien();

        public TaiKhoanNhanVien(Integer ma, String ten, String matKhau, String trangThai,
                java.time.LocalDateTime ngayTao, java.time.LocalDateTime lanCuoi, Boolean doi, VaiTro vt) {
            super(ma, ten, matKhau, trangThai, ngayTao, lanCuoi, doi, vt);
        }
    }

    public static Entity.NhanVien hoSo(TaiKhoan tk) {
        if (tk instanceof TaiKhoanNhanVien ketQua) return ketQua.nhanVien;
        Entity.NhanVien nhanVien = new Entity.NhanVien();
        nhanVien.setHoTen(tk.getTenDangNhap());
        return nhanVien;
    }

    private static final class VaiTroDuocCap extends VaiTro {
        final java.util.Set<String> quyen = new java.util.HashSet<>();
        VaiTroDuocCap(int id, String ten, String moTa) { super(id, ten, moTa, null); }
    }

    public static boolean coQuyen(VaiTro vt, String ma) {
        return vt instanceof VaiTroDuocCap ketQua && ketQua.quyen.contains(ma);
    }


    // Danh sách mã quyền trong hệ thống
    private static final String[] QUYEN = {
        "TAIKHOAN", "PHANQUYEN", "HOTRO",
        "QL_NHANVIEN", "QL_DICHVU", "QL_BENHNHAN",
        "QL_LICHHEN", "QL_THANHTOAN", "QL_KHUYENMAI", "QL_BAOCAO",
        "LT_KHAM", "LT_TIEPNHAN", "LT_LICHHEN", "LT_THANHTOAN", "LT_TRACUU"
    };

    // Tên quyền hiển thị trên giao diện
    private static final String[] TEN_QUYEN = {
        "Quản lý tài khoản", "Phân quyền tài khoản", "Hỗ trợ",
        "Quản lý nhân viên", "Quản lý dịch vụ", "Quản lý bệnh nhân",
        "Lịch hẹn (Quản lý)", "Thanh toán (Quản lý)",
        "Quản lý mã khuyến mãi", "Báo cáo (Quản lý)",
        "Khám và điều trị", "Tiếp nhận bệnh nhân",
        "Lịch hẹn (Lễ tân)", "Thanh toán (Lễ tân)", "Tra cứu thông tin"
    };

    // Các cột thông tin tài khoản dùng chung
    private static final String COT_TAI_KHOAN =
            "t.maTK, t.tenDangNhap, n.maNV AS MaNV, COALESCE(n.hoTen, t.tenDangNhap) AS HoTen, "
            + "COALESCE(n.email, '') AS Email, t.maVaiTro, v.tenVaiTro AS TenVaiTro, "
            + "t.trangThai AS TrangThai, t.phaiDoiMatKhau AS PhaiDoiMatKhau, "
            + "t.ngayTao AS NgayTao ";

    // Liên kết tài khoản, vai trò và nhân viên
    private static final String JOIN_TAI_KHOAN =
            " FROM dbo.TaiKhoan t JOIN dbo.VaiTro v ON t.maVaiTro = v.maVaiTro "
            + "LEFT JOIN dbo.NhanVien n ON n.maTK = t.maTK ";

    // 1. Lấy danh sách mã quyền
    public static String[] cacQuyen() {
        return QUYEN.clone();
    }

    // 2. Lấy danh sách tên quyền
    public static String[] tenCacQuyen() {
        return TEN_QUYEN.clone();
    }

    // 3. Tạo kết nối SQL Server mới
    private static Connection ketNoi() throws SQLException {

        try {
            return ConnectDB.getConnection();

        } catch (IllegalStateException e) {
            throw new SQLException("Không thể kết nối SQL Server. Kiểm tra dịch vụ, cổng và database MediDent.", e);
        }
    }

    // 4. Đăng nhập và kiểm tra mật khẩu BCrypt
    public TaiKhoan dangNhap(String username, String password) throws SQLException {

        if (username == null || username.isBlank() || password == null)
            return null;

        String sql = "SELECT " + COT_TAI_KHOAN + ", t.matKhau " + JOIN_TAI_KHOAN
                + "WHERE t.tenDangNhap = ? AND n.trangThai = N'Đang làm việc' "
                + "AND v.tenVaiTro IN (N'Quản trị viên', N'Quản lý phòng khám', N'Lễ tân')";

        try (Connection con = ketNoi()) {

            TaiKhoan tk = null;

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, username);

                try (ResultSet rs = ps.executeQuery()) {

                    if (rs.next() && "Hoạt động".equals(rs.getString("TrangThai"))) {

                        String hash = rs.getString("matKhau");
                        boolean hopLe = false;

                        // Kiểm tra mật khẩu với chuỗi đã mã hóa
                        try {
                            hopLe = hash != null && BCrypt.checkpw(password, hash);
                        } catch (IllegalArgumentException e) {
                            hopLe = false;
                        }

                        if (hopLe)
                            tk = docTK(rs);
                    }
                }
            }

            // Nếu đăng nhập thất bại
            if (tk == null) {

                ghiDangNhap(con, username, null);

                return null;
            }

            // Cập nhật thời gian đăng nhập gần nhất
            sql = "UPDATE dbo.TaiKhoan SET ngayDangNhapCuoi = SYSDATETIME() WHERE maTK = ?";

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, tk.getMaTK());
                ps.executeUpdate();
            }

            // Ghi lịch sử đăng nhập thành công
            ghiDangNhap(con, username, tk);

            return tk;
        }
    }

    // 5. Ghi lịch sử đăng nhập
    private void ghiDangNhap(Connection con, String tenDangNhap, TaiKhoan user) throws SQLException {

        Integer id = user == null ? null : user.getMaTK();
        String vaiTro = user == null ? null : user.getVaiTro().getTenVaiTro();

        // Nếu đăng nhập thất bại thì tìm thông tin tài khoản
        if (user == null) {

            String sql = "SELECT t.maTK, v.tenVaiTro FROM dbo.TaiKhoan t JOIN dbo.VaiTro v ON v.maVaiTro = t.maVaiTro WHERE t.tenDangNhap = ?";

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, tenDangNhap);

                try (ResultSet rs = ps.executeQuery()) {

                    if (rs.next()) {

                        id = rs.getInt(1);
                        vaiTro = rs.getString(2);
                    }
                }
            }
        }

        // Không ghi mật khẩu vào lịch sử đăng nhập
        String sql = "INSERT INTO dbo.LichSuDangNhap (maTK, tenDangNhap, tenVaiTro, ketQua) VALUES (?, ?, ?, ?)";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            if (id == null)
                ps.setNull(1, Types.INTEGER);
            else
                ps.setInt(1, id);

            ps.setString(2, tenDangNhap);
            ps.setString(3, vaiTro);
            ps.setString(4, user == null ? "Thất bại" : "Thành công");

            ps.executeUpdate();
        }
    }

    // 6. Tự đặt lại mật khẩu theo tên đăng nhập và ngày sinh
    public String tuDatLaiMatKhau(String tenDangNhap, LocalDate ngaySinh) throws SQLException {

        if (tenDangNhap == null || tenDangNhap.isBlank() || ngaySinh == null)
            return null;

        try (Connection con = ketNoi()) {

            con.setAutoCommit(false);

            try {

                int maTK;
                String hoTen;

                String sql = """
                        SELECT t.maTK, n.hoTen
                        FROM dbo.TaiKhoan t WITH (UPDLOCK, HOLDLOCK)
                        JOIN dbo.NhanVien n ON n.maTK = t.maTK
                        WHERE t.tenDangNhap = ?
                        AND n.ngaySinh = ?
                        AND t.trangThai = N'Hoạt động'
                        AND n.trangThai = N'Đang làm việc'
                        AND t.tenDangNhap <> 'full'
                        """;

                // Kiểm tra tên đăng nhập và ngày sinh
                try (PreparedStatement ps = con.prepareStatement(sql)) {

                    ps.setString(1, tenDangNhap.trim());
                    ps.setDate(2, java.sql.Date.valueOf(ngaySinh));

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {

                            con.rollback();
                            return null;
                        }

                        maTK = rs.getInt(1);
                        hoTen = rs.getString(2);
                    }
                }

                // Tạo mật khẩu tạm thời
                String matKhauTam = taoMatKhauMacDinh(hoTen, ngaySinh);

                // Cập nhật mật khẩu đã mã hóa BCrypt
                capNhatMatKhau(con, maTK, matKhauTam, true);

                // Ghi nhật ký
                ghi(con, maTK, "Tự đặt lại mật khẩu", "TaiKhoan", "maTK=" + maTK);

                con.commit();

                return matKhauTam;

            } catch (SQLException | RuntimeException e) {

                rollback(con, e);

                throw e;
            }
        }
    }

    // 7. Lấy lịch sử đăng nhập
    public List<String[]> lichSuDangNhap(int actor) throws SQLException {

        yeuCauQuyen(actor, "TAIKHOAN");

        List<String[]> ds = new ArrayList<>();

        String sql = """
                SELECT TOP 100
                CONVERT(VARCHAR(19), thoiGian, 120) AS gio,
                tenDangNhap,
                ISNULL(tenVaiTro, N'Không xác định') AS vaiTro,
                ketQua
                FROM dbo.LichSuDangNhap
                WHERE tenDangNhap <> 'full'
                ORDER BY thoiGian DESC, maLichSu DESC
                """;

        try (Connection con = ketNoi();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                ds.add(new String[]{
                    rs.getString(1),
                    rs.getString(2),
                    rs.getString(3),
                    rs.getString(4)
                });
            }
        }

        return ds;
    }

    // 8. Thống kê tài khoản
    public int[] thongKeTaiKhoan(int actor) throws SQLException {

        yeuCauQuyen(actor, "TAIKHOAN");

        String sql = """
                SELECT COUNT(*),
                COUNT(CASE WHEN t.trangThai = N'Hoạt động' THEN 1 END),
                COUNT(CASE WHEN t.trangThai = N'Tạm khóa' THEN 1 END)
                FROM dbo.TaiKhoan t
                JOIN dbo.VaiTro v ON v.maVaiTro = t.maVaiTro
                WHERE v.tenVaiTro IN (N'Quản trị viên', N'Quản lý phòng khám', N'Lễ tân')
                AND t.tenDangNhap <> 'full'
                """;

        try (Connection con = ketNoi();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {

                return new int[]{
                    rs.getInt(1),
                    rs.getInt(2),
                    rs.getInt(3),
                    3
                };
            }
        }

        return new int[4];
    }

    // 9. Chuyển dữ liệu SQL thành đối tượng tài khoản
    private TaiKhoan docTK(ResultSet rs) throws SQLException {

        VaiTro vaiTro = new VaiTro(rs.getInt("maVaiTro"), rs.getString("TenVaiTro"), null, null);
        TaiKhoanNhanVien tk = new TaiKhoanNhanVien(rs.getInt("maTK"), rs.getString("tenDangNhap"),
                null, rs.getString("TrangThai"), null, null, rs.getBoolean("PhaiDoiMatKhau"), vaiTro);
        Entity.NhanVien nhanVien = tk.nhanVien;
        nhanVien.setMaNV(rs.getObject("MaNV", Integer.class));
        nhanVien.setHoTen(rs.getString("HoTen"));
        nhanVien.setEmail(rs.getString("Email"));
        nhanVien.setTaiKhoan(tk);

        Timestamp ngayTao = rs.getTimestamp("NgayTao");
        tk.setNgayTao(ngayTao == null ? null : ngayTao.toLocalDateTime());

        return tk;
    }

    // 10. Lấy danh sách tài khoản và tìm kiếm
    public List<TaiKhoan> taiKhoan(String keyword, int role, String status, int actor) throws SQLException {

        yeuCauQuyen(actor, "TAIKHOAN");

        List<TaiKhoan> ds = new ArrayList<>();

        String sql = "SELECT " + COT_TAI_KHOAN + JOIN_TAI_KHOAN + """
                WHERE v.tenVaiTro IN (N'Quản trị viên', N'Quản lý phòng khám', N'Lễ tân')
                AND t.tenDangNhap <> 'full'
                AND (n.hoTen LIKE ? OR n.email LIKE ? OR t.tenDangNhap LIKE ?)
                AND (? = 0 OR t.maVaiTro = ?)
                AND (? = '' OR t.trangThai = ?)
                ORDER BY t.maTK DESC
                """;

        try (Connection con = ketNoi();
             PreparedStatement ps = con.prepareStatement(sql)) {

            String mau = "%" + (keyword == null ? "" : keyword.trim()) + "%";
            String trangThai = status == null ? "" : status;

            // Tìm kiếm theo tên, email hoặc tên đăng nhập
            for (int i = 1; i <= 3; i++)
                ps.setString(i, mau);

            // Lọc theo vai trò
            ps.setInt(4, role);
            ps.setInt(5, role);

            // Lọc theo trạng thái
            ps.setString(6, trangThai);
            ps.setString(7, trangThai);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    ds.add(docTK(rs));
                }
            }
        }

        return ds;
    }

    // 11. Lấy danh sách vai trò và quyền tương ứng
    public List<VaiTro> vaiTro() throws SQLException {

        List<VaiTro> ds = new ArrayList<>();

        String sql = """
                SELECT v.maVaiTro, v.tenVaiTro, v.moTa, q.maQuyen, q.tenQuyen
                FROM dbo.VaiTro v
                LEFT JOIN dbo.VaiTroQuyen vq ON v.maVaiTro = vq.maVaiTro
                LEFT JOIN dbo.Quyen q ON vq.maQuyen = q.maQuyen
                WHERE v.tenVaiTro IN (N'Quản trị viên', N'Quản lý phòng khám', N'Lễ tân')
                ORDER BY v.maVaiTro
                """;

        try (Connection con = ketNoi();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            VaiTroDuocCap cu = null;

            while (rs.next()) {

                int id = rs.getInt(1);

                // Nếu là vai trò mới thì tạo đối tượng
                if (cu == null || cu.getMaVaiTro() != id) {

                    cu = new VaiTroDuocCap(id, rs.getString(2), rs.getString(3));

                    ds.add(cu);
                }

                String maQuyen = rs.getString(4);
                if (maQuyen != null) {
                    cu.quyen.add(maQuyen);
                }
            }
        }

        return ds;
    }

    // 12. Kiểm tra vai trò có phải quản trị viên không
    public boolean laQuanTriVien(int role) throws SQLException {

        String sql = "SELECT 1 FROM dbo.VaiTro WHERE maVaiTro = ? AND tenVaiTro = N'Quản trị viên'";

        try (Connection con = ketNoi();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, role);

            try (ResultSet rs = ps.executeQuery()) {

                return rs.next();
            }
        }
    }

    // 13. Kiểm tra quyền của một tài khoản
    public boolean coQuyenTaiKhoan(int maTK, String maQuyen) throws SQLException {

        String sql = """
                SELECT 1 FROM dbo.TaiKhoan t
                JOIN dbo.VaiTroQuyen q ON t.maVaiTro = q.maVaiTro
                JOIN dbo.NhanVien n ON n.maTK = t.maTK
                WHERE t.maTK = ?
                AND t.trangThai = N'Hoạt động'
                AND n.trangThai = N'Đang làm việc'
                AND q.maQuyen = ?
                """;

        try (Connection con = ketNoi();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, maTK);
            ps.setString(2, maQuyen);

            try (ResultSet rs = ps.executeQuery()) {

                return rs.next();
            }
        }
    }

    // 14. Kiểm tra tài khoản có phải quản trị viên không
    public boolean laQuanTriVienTaiKhoan(int maTK) throws SQLException {

        String sql = """
                SELECT 1 FROM dbo.TaiKhoan t
                JOIN dbo.VaiTro v ON t.maVaiTro = v.maVaiTro
                WHERE t.maTK = ?
                AND t.trangThai = N'Hoạt động'
                AND v.tenVaiTro = N'Quản trị viên'
                AND EXISTS (
                    SELECT 1 FROM dbo.NhanVien n
                    WHERE n.maTK = t.maTK AND n.trangThai = N'Đang làm việc'
                )
                """;

        try (Connection con = ketNoi();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, maTK);

            try (ResultSet rs = ps.executeQuery()) {

                return rs.next();
            }
        }
    }

    // 15. Không cho sửa tài khoản kiểm thử full
    private static void camSuaFull(int maTK) throws SQLException {

        String sql = "SELECT 1 FROM dbo.TaiKhoan WHERE maTK = ? AND tenDangNhap = 'full'";

        try (Connection con = ketNoi();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, maTK);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next())
                    throw new SQLException("Tài khoản kiểm thử full không được chỉnh sửa từ danh sách tài khoản.");
            }
        }
    }

    // 16. Lấy mã tài khoản dự kiến tiếp theo
    public int duKienMaTaiKhoan(int actor) throws SQLException {

        yeuCauQuyen(actor, "TAIKHOAN");

        String sql = """
                SELECT CASE WHEN last_value IS NULL
                THEN CONVERT(BIGINT, seed_value)
                ELSE CONVERT(BIGINT, last_value) + CONVERT(BIGINT, increment_value)
                END
                FROM sys.identity_columns
                WHERE object_id = OBJECT_ID(N'dbo.TaiKhoan')
                AND name = N'maTK'
                """;

        try (Connection con = ketNoi();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (!rs.next())
                throw new SQLException("Không tìm thấy cột IDENTITY dbo.TaiKhoan.maTK.");

            long ma = rs.getLong(1);

            if (ma < 1 || ma > Integer.MAX_VALUE)
                throw new SQLException("Mã tài khoản dự kiến vượt giới hạn INT.");

            return (int) ma;
        }
    }

    // 17. Tạo tên đăng nhập theo mã tài khoản
    public static String tenDangNhapTheoMa(int maTaiKhoan) {

        return "nv" + maTaiKhoan;
    }

    // 18. Thêm hoặc cập nhật tài khoản
    public int luuTaiKhoanTraVeMa(int id, String name, String email,
                                 int role, String status, String newPassword,
                                 LocalDate ngaySinh, int actor) throws SQLException {

        // Kiểm tra quyền người thao tác
        yeuCauQuyen(actor, "TAIKHOAN");

        if (id != 0)
            camSuaFull(id);

        // Kiểm tra dữ liệu đầu vào
        kiemTraTaiKhoan(id, name, email, newPassword, ngaySinh);

        email = email.trim();

        try (Connection con = ketNoi()) {

            con.setAutoCommit(false);

            try {

                // Không cho tự khóa hoặc tự đổi vai trò
                if (id != 0 && id == actor)
                    kiemTraTaiKhoanDangNhap(con, id, role, status);

                int accountId;

                // Thêm tài khoản mới
                if (id == 0) {

                    accountId = themTaiKhoan(con, role, status, newPassword);

                } else {

                    // Cập nhật tài khoản hiện có
                    capNhatTaiKhoan(con, id, role, status);

                    accountId = id;
                }

                // Lấy tên vai trò từ SQL
                String tenVaiTro = layTenVaiTro(con, role);

                // Lấy mã nhân viên đang liên kết với tài khoản
                int staffId = layMaNhanVien(con, accountId);

                // Nếu chưa có nhân viên thì thêm mới
                if (staffId == 0) {

                    staffId = themNhanVien(con, accountId, name, email, tenVaiTro, ngaySinh);

                } else {

                    // Nếu đã có nhân viên thì cập nhật
                    capNhatNhanVien(con, staffId, name, email, tenVaiTro, ngaySinh);
                }

                // Đồng bộ bảng phân loại nhân viên
                dongBoPhanLoai(con, staffId, tenVaiTro);

                // Ghi nhật ký thao tác
                ghi(con, actor,
                        id == 0 ? "Thêm tài khoản" : "Sửa tài khoản",
                        "TaiKhoan", name + " (maTK=" + accountId + ")");

                con.commit();

                return accountId;

            } catch (SQLException | RuntimeException e) {

                rollback(con, e);

                if (e instanceof SQLException loiSQL)
                    throw loiSQL;

                throw new SQLException("Không thể lưu tài khoản.", e);
            }
        }
    }

    // 19. Kiểm tra thông tin tài khoản
    private void kiemTraTaiKhoan(int id, String name, String email,
                                 String newPassword, LocalDate ngaySinh) throws SQLException {

        // Kiểm tra tên nhân viên
        if (name == null || name.isBlank())
            throw new SQLException("Thiếu tên nhân viên.");

        // Kiểm tra email theo class validation hiện có
        if (!EmailHopLe.kiemTra(email))
            throw new SQLException(EmailHopLe.huongDan());

        // Khi thêm tài khoản phải có ngày sinh
        if (id == 0 && ngaySinh == null)
            throw new SQLException("Hãy chọn ngày sinh thực tế của nhân viên.");

        // Kiểm tra ngày sinh hợp lệ
        if (ngaySinh != null && (ngaySinh.isAfter(LocalDate.now())
                || ngaySinh.isBefore(LocalDate.now().minusYears(100)))) {

            throw new SQLException("Ngày sinh nhân viên không hợp lệ.");
        }

        // Kiểm tra mật khẩu đối với tài khoản mới
        if (id == 0 && !MatKhauHopLe.kiemTra(newPassword))
            throw new SQLException(MatKhauHopLe.huongDan());
    }

    // 20. Kiểm tra không cho tự khóa hoặc tự đổi vai trò
    private void kiemTraTaiKhoanDangNhap(Connection con, int id, int role, String status) throws SQLException {

        String sql = "SELECT maVaiTro FROM dbo.TaiKhoan WHERE maTK = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next())
                    throw new SQLException("Tài khoản không còn tồn tại.");

                if (rs.getInt(1) != role || !"Hoạt động".equals(status))
                    throw new SQLException("Không thể tự đổi vai trò hoặc tự khóa tài khoản đang đăng nhập.");
            }
        }
    }

    // 21. Thêm tài khoản và trả về mã vừa tạo
    private int themTaiKhoan(Connection con, int role, String status, String password) throws SQLException {

        String sql = "INSERT INTO dbo.TaiKhoan (tenDangNhap, matKhau, maVaiTro, trangThai, phaiDoiMatKhau) VALUES (?, ?, ?, ?, 1)";

        int maTK;

        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            // Tạo tên đăng nhập tạm thời để lấy mã IDENTITY
            ps.setString(1, "tmp_" + UUID.randomUUID().toString().replace("-", ""));

            // Mã hóa mật khẩu bằng BCrypt
            ps.setString(2, BCrypt.hashpw(password, BCrypt.gensalt(11)));

            ps.setInt(3, role);
            ps.setString(4, status);

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {

                if (!rs.next())
                    throw new SQLException("Không lấy được mã tài khoản mới.");

                maTK = rs.getInt(1);
            }
        }

        // Cập nhật tên đăng nhập theo mã tài khoản thực tế
        sql = "UPDATE dbo.TaiKhoan SET tenDangNhap = ? WHERE maTK = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, tenDangNhapTheoMa(maTK));
            ps.setInt(2, maTK);

            if (ps.executeUpdate() != 1)
                throw new SQLException("Không cập nhật được tên đăng nhập.");
        }

        return maTK;
    }

    // 22. Cập nhật vai trò và trạng thái tài khoản
    private void capNhatTaiKhoan(Connection con, int id, int role, String status) throws SQLException {

        String sql = "UPDATE dbo.TaiKhoan SET maVaiTro = ?, trangThai = ? WHERE maTK = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, role);
            ps.setString(2, status);
            ps.setInt(3, id);

            if (ps.executeUpdate() != 1)
                throw new SQLException("Không tìm thấy tài khoản cần sửa.");
        }
    }

    // 23. Lấy tên vai trò từ mã vai trò
    private String layTenVaiTro(Connection con, int role) throws SQLException {

        String sql = "SELECT tenVaiTro FROM dbo.VaiTro WHERE maVaiTro = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, role);

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next())
                    throw new SQLException("Vai trò không tồn tại.");

                String tenVaiTro = rs.getString(1);

                // Chỉ cho phép các vai trò đã khai báo trong enum
                if (Arrays.stream(VaiTroHeThong.values()).noneMatch(v -> v.ten().equals(tenVaiTro))) {

                    throw new SQLException("Chỉ cho phép 3 vai trò đăng nhập: Quản trị viên, Quản lý phòng khám, Lễ tân.");
                }

                return tenVaiTro;
            }
        }
    }

    // 24. Lấy mã nhân viên liên kết với tài khoản
    private int layMaNhanVien(Connection con, int maTK) throws SQLException {

        String sql = "SELECT maNV FROM dbo.NhanVien WHERE maTK = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, maTK);

            try (ResultSet rs = ps.executeQuery()) {

                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    // 25. Thêm nhân viên khi tạo tài khoản mới
    private int themNhanVien(Connection con, int maTK, String hoTen,
                              String email, String tenVaiTro,
                              LocalDate ngaySinh) throws SQLException {

        String sql = "INSERT INTO dbo.NhanVien (hoTen, email, chucVu, trangThai, maTK, ngaySinh) VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, hoTen);
            ps.setString(2, email);
            ps.setString(3, tenVaiTro);
            ps.setString(4, "Đang làm việc");
            ps.setInt(5, maTK);

            ganNgaySinh(ps, 6, ngaySinh);

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {

                if (!rs.next())
                    throw new SQLException("Không lấy được mã nhân viên mới.");

                return rs.getInt(1);
            }
        }
    }

    // 26. Cập nhật thông tin nhân viên liên kết
    private void capNhatNhanVien(Connection con, int maNV, String hoTen,
                                 String email, String tenVaiTro,
                                 LocalDate ngaySinh) throws SQLException {

        String sql = "UPDATE dbo.NhanVien SET hoTen = ?, email = ?, chucVu = ?, ngaySinh = COALESCE(?, ngaySinh) WHERE maNV = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, hoTen);
            ps.setString(2, email);
            ps.setString(3, tenVaiTro);

            ganNgaySinh(ps, 4, ngaySinh);

            ps.setInt(5, maNV);

            ps.executeUpdate();
        }
    }

    // 27. Gán ngày sinh dùng chung
    private void ganNgaySinh(PreparedStatement ps, int i, LocalDate ngaySinh) throws SQLException {

        if (ngaySinh == null)
            ps.setNull(i, Types.DATE);
        else
            ps.setDate(i, java.sql.Date.valueOf(ngaySinh));
    }

    // 28. Đồng bộ bảng phân loại nhân viên theo vai trò
    private void dongBoPhanLoai(Connection con, int maNV, String vaiTro) throws SQLException {

        String bangDich = null;

        // Xác định bảng tương ứng với vai trò
        if ("Quản trị viên".equals(vaiTro))
            bangDich = "QuanTriVien";
        else if ("Quản lý phòng khám".equals(vaiTro))
            bangDich = "QuanLy";
        else if ("Lễ tân".equals(vaiTro))
            bangDich = "LeTan";

        // Xóa nhân viên khỏi các bảng vai trò không còn phù hợp
        for (String bang : new String[]{"QuanTriVien", "QuanLy", "LeTan"}) {

            if (bang.equals(bangDich))
                continue;

            String sql = "DELETE FROM dbo." + bang + " WHERE maNV = ?";

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, maNV);
                ps.executeUpdate();
            }
        }

        // Thêm nhân viên vào bảng vai trò mới nếu chưa tồn tại
        if (bangDich != null) {

            String sql = "IF NOT EXISTS (SELECT 1 FROM dbo." + bangDich + " WHERE maNV = ?) "
                    + "INSERT INTO dbo." + bangDich + " (maNV) VALUES (?)";

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, maNV);
                ps.setInt(2, maNV);

                ps.executeUpdate();
            }
        }
    }

    // 29. Xóa tài khoản
    public void xoaTK(int id, int actor) throws SQLException {

        yeuCauQuyen(actor, "TAIKHOAN");

        camSuaFull(id);

        // Không cho tự xóa tài khoản đang đăng nhập
        if (id == actor)
            throw new SQLException("Không thể xóa tài khoản đang đăng nhập.");

        try (Connection con = ketNoi()) {

            con.setAutoCommit(false);

            try {

                int maNV = layMaNhanVien(con, id);

                // Xóa dữ liệu nhân viên liên kết
                if (maNV != 0) {

                    xoaPhanLoaiNhanVien(con, maNV);

                    String sql = "DELETE FROM dbo.NhanVien WHERE maNV = ?";

                    try (PreparedStatement ps = con.prepareStatement(sql)) {

                        ps.setInt(1, maNV);
                        ps.executeUpdate();
                    }
                }

                // Xóa tài khoản
                String sql = "DELETE FROM dbo.TaiKhoan WHERE maTK = ?";

                try (PreparedStatement ps = con.prepareStatement(sql)) {

                    ps.setInt(1, id);

                    if (ps.executeUpdate() != 1)
                        throw new SQLException("Không tìm thấy tài khoản cần xóa.");
                }

                // Ghi nhật ký hệ thống
                ghi(con, actor, "Xóa tài khoản", "TaiKhoan", "maTK=" + id);

                con.commit();

            } catch (SQLException | RuntimeException e) {

                rollback(con, e);

                // Xử lý lỗi khóa ngoại SQL Server
                if (e instanceof SQLException loiSQL && loiSQL.getErrorCode() == 547) {

                    throw new SQLException("Nhân viên đã có dữ liệu nghiệp vụ. Hãy chọn 'Tạm khóa' thay vì xóa để bảo toàn lịch sử.", e);
                }

                throw e;
            }
        }
    }

    // 30. Xóa thông tin phân loại nhân viên
    private void xoaPhanLoaiNhanVien(Connection con, int maNV) throws SQLException {

        for (String bang : new String[]{"QuanTriVien", "QuanLy", "LeTan"}) {

            String sql = "DELETE FROM dbo." + bang + " WHERE maNV = ?";

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, maNV);
                ps.executeUpdate();
            }
        }
    }

    // 31. Cập nhật quyền cho quản lý và lễ tân
    public void luuVaiTro(int id, String ten, String moTa, boolean[] rights, int actor) throws SQLException {

        // Kiểm tra quyền phân quyền
        yeuCauQuyen(actor, "PHANQUYEN");

        // Không cho chỉnh sửa quyền quản trị viên
        if (id <= 0 || laQuanTriVien(id))
            throw new SQLException("Chỉ được chỉnh sửa quyền của Quản lý và Lễ tân.");

        // Kiểm tra danh sách quyền
        if (rights == null || rights.length != QUYEN.length)
            throw new SQLException("Danh sách quyền không hợp lệ.");

        // Không cấp quyền quản trị tài khoản hoặc phân quyền cho vai trò khác
        if (rights[0] || rights[1])
            throw new SQLException("Không được cấp quyền quản trị cho vai trò khác.");

        try (Connection con = ketNoi()) {

            con.setAutoCommit(false);

            try {

                // Cập nhật mô tả vai trò
                String sql = "UPDATE dbo.VaiTro SET moTa = ? WHERE maVaiTro = ? AND tenVaiTro IN (N'Quản lý phòng khám', N'Lễ tân')";

                try (PreparedStatement ps = con.prepareStatement(sql)) {

                    ps.setString(1, moTa);
                    ps.setInt(2, id);

                    if (ps.executeUpdate() != 1)
                        throw new SQLException("Vai trò không còn tồn tại.");
                }

                // Xóa toàn bộ quyền cũ
                sql = "DELETE FROM dbo.VaiTroQuyen WHERE maVaiTro = ?";

                try (PreparedStatement ps = con.prepareStatement(sql)) {

                    ps.setInt(1, id);
                    ps.executeUpdate();
                }

                // Thêm lại các quyền được chọn
                sql = "INSERT INTO dbo.VaiTroQuyen (maVaiTro, maQuyen) VALUES (?, ?)";

                try (PreparedStatement ps = con.prepareStatement(sql)) {

                    for (int i = 0; i < QUYEN.length; i++) {

                        if (!rights[i])
                            continue;

                        ps.setInt(1, id);
                        ps.setString(2, QUYEN[i]);

                        ps.addBatch();
                    }

                    ps.executeBatch();
                }

                // Ghi nhật ký sửa quyền
                ghi(con, actor, "Sửa phân quyền", "VaiTro", "maVaiTro=" + id);

                con.commit();

            } catch (SQLException | RuntimeException e) {

                rollback(con, e);

                throw e;
            }
        }
    }

    // 32. Kiểm tra quyền trước khi thực hiện chức năng
    private void yeuCauQuyen(int actor, String code) throws SQLException {

        // Các quyền quản trị chỉ dành cho quản trị viên
        if (("TAIKHOAN".equals(code) || "PHANQUYEN".equals(code))
                && !laQuanTriVienTaiKhoan(actor)) {

            throw new SQLException("Chỉ Quản trị viên được quản trị tài khoản và hệ thống.");
        }

        // Kiểm tra tài khoản có quyền tương ứng hay không
        if (!coQuyenTaiKhoan(actor, code))
            throw new SQLException("Tài khoản không còn quyền " + code + ".");
    }

    // 33. Lấy ngày sinh của nhân viên theo mã tài khoản
    public LocalDate ngaySinhNhanVien(int maTK, int actor) throws SQLException {

        camSuaFull(maTK);

        if (!laQuanTriVienTaiKhoan(actor) || !coQuyenTaiKhoan(actor, "TAIKHOAN"))
            throw new SQLException("Không có quyền đọc ngày sinh nhân viên.");

        String sql = "SELECT ngaySinh FROM dbo.NhanVien WHERE maTK = ?";

        try (Connection con = ketNoi();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, maTK);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    java.sql.Date ngay = rs.getDate(1);

                    return ngay == null ? null : ngay.toLocalDate();
                }
            }
        }

        return null;
    }

    // 34. Quản trị viên đặt lại mật khẩu cho nhân viên
    public String datLaiMatKhauTheoNgaySinh(int maTK, int actor) throws SQLException {

        yeuCauQuyen(actor, "TAIKHOAN");

        camSuaFull(maTK);

        try (Connection con = ketNoi()) {

            con.setAutoCommit(false);

            try {

                String matKhau = datLaiMatKhau(con, maTK, actor);

                ghi(con, actor, "Đặt lại mật khẩu", "TaiKhoan", "maTK=" + maTK);

                con.commit();

                return matKhau;

            } catch (SQLException | RuntimeException e) {

                rollback(con, e);

                throw e;
            }
        }
    }

    // 35. Xử lý nghiệp vụ đặt lại mật khẩu
    private String datLaiMatKhau(Connection con, int maTK, int actor) throws SQLException {

        if (maTK == actor)
            throw new SQLException("Không được tự đặt lại mật khẩu.");

        String sql = """
                SELECT n.hoTen, n.ngaySinh, v.tenVaiTro
                FROM dbo.TaiKhoan t WITH (UPDLOCK, HOLDLOCK)
                JOIN dbo.NhanVien n ON n.maTK = t.maTK
                JOIN dbo.VaiTro v ON v.maVaiTro = t.maVaiTro
                WHERE t.maTK = ?
                """;

        String hoTen;
        java.sql.Date ngaySinh;

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, maTK);

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next())
                    throw new SQLException("Không tìm thấy nhân viên.");

                // Không cho đặt lại mật khẩu quản trị viên tại màn hình này
                if ("Quản trị viên".equals(rs.getString(3)))
                    throw new SQLException("Không đặt lại mật khẩu Admin tại màn hình này.");

                hoTen = rs.getString(1);
                ngaySinh = rs.getDate(2);
            }
        }

        // Kiểm tra thông tin dùng để tạo mật khẩu
        if (ngaySinh == null || hoTen == null || hoTen.isBlank())
            throw new SQLException("Tài khoản thiếu họ tên hoặc ngày sinh; hãy cập nhật trước.");

        // Tạo mật khẩu mặc định
        String matKhau = taoMatKhauMacDinh(hoTen, ngaySinh.toLocalDate());

        // Lưu mật khẩu đã mã hóa
        capNhatMatKhau(con, maTK, matKhau, true);

        return matKhau;
    }

    // 36. Tạo mật khẩu mặc định theo họ tên và ngày sinh
    public static String taoMatKhauMacDinh(String hoTen, LocalDate ngaySinh) {

        if (hoTen == null || hoTen.isBlank() || ngaySinh == null)
            throw new IllegalArgumentException("Thiếu tên hoặc ngày sinh.");

        Locale locale = new Locale("vi", "VN");

        // Tách họ tên thành các từ
        String[] cacTu = hoTen.trim().split("\\s+");

        // Lấy từ cuối cùng trong họ tên
        String ten = cacTu[cacTu.length - 1].toLowerCase(locale);

        // Viết hoa ký tự đầu tiên
        ten = ten.substring(0, 1).toUpperCase(locale) + ten.substring(1);

        // Ghép tên với ngày tháng năm sinh
        return ten + ngaySinh.format(DateTimeFormatter.ofPattern("ddMMyyyy"));
    }

    // 37. Đổi mật khẩu sau khi được cấp lại
    public void doiMatKhauLanDau(int maTK, String matKhauCu, String matKhauMoi) throws SQLException {

        // Kiểm tra mật khẩu mới
        if (!MatKhauHopLe.kiemTra(matKhauMoi))
            throw new SQLException("Mật khẩu mới ít nhất 10 ký tự, có chữ hoa và số.");

        if (matKhauCu == null)
            throw new SQLException("Vui lòng nhập mật khẩu hiện tại.");

        try (Connection con = ketNoi()) {

            con.setAutoCommit(false);

            try {

                String oldHash;

                // Lấy mật khẩu đã mã hóa từ SQL
                String sql = "SELECT matKhau FROM dbo.TaiKhoan WITH (UPDLOCK) WHERE maTK = ? AND trangThai = N'Hoạt động'";

                try (PreparedStatement ps = con.prepareStatement(sql)) {

                    ps.setInt(1, maTK);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next())
                            throw new SQLException("Tài khoản không hoạt động.");

                        oldHash = rs.getString(1);
                    }
                }

                // Kiểm tra mật khẩu hiện tại
                if (!BCrypt.checkpw(matKhauCu, oldHash))
                    throw new SQLException("Mật khẩu hiện tại không đúng.");

                // Không cho đặt mật khẩu mới giống mật khẩu cũ
                if (BCrypt.checkpw(matKhauMoi, oldHash))
                    throw new SQLException("Mật khẩu mới phải khác mật khẩu cũ.");

                // Cập nhật mật khẩu và bỏ yêu cầu đổi mật khẩu
                capNhatMatKhau(con, maTK, matKhauMoi, false);

                // Ghi nhật ký đổi mật khẩu
                ghi(con, maTK, "Đổi mật khẩu sau cấp lại", "TaiKhoan", "maTK=" + maTK);

                con.commit();

            } catch (SQLException | RuntimeException e) {

                rollback(con, e);

                if (e instanceof SQLException loiSQL)
                    throw loiSQL;

                throw new SQLException("Không đổi được mật khẩu.", e);
            }
        }
    }

    // 38. Cập nhật mật khẩu dùng chung
    private void capNhatMatKhau(Connection con, int maTK, String matKhau,
                                 boolean phaiDoiMatKhau) throws SQLException {

        String sql = "UPDATE dbo.TaiKhoan SET matKhau = ?, phaiDoiMatKhau = ? WHERE maTK = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            // Mã hóa mật khẩu trước khi lưu
            ps.setString(1, BCrypt.hashpw(matKhau, BCrypt.gensalt(11)));

            ps.setBoolean(2, phaiDoiMatKhau);
            ps.setInt(3, maTK);

            if (ps.executeUpdate() != 1)
                throw new SQLException("Không cập nhật được mật khẩu tài khoản.");
        }
    }

    // 39. Ghi nhật ký thay đổi trong hệ thống
    private void ghi(Connection con, int actor, String action,
                     String object, String detail) throws SQLException {

        String sql = "INSERT INTO dbo.NhatKyHeThong (hanhDong, doiTuong, moTa) VALUES (?, ?, ?)";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, action);
            ps.setString(2, object);
            ps.setString(3, "Tài khoản thao tác #" + actor + " | " + detail);

            ps.executeUpdate();
        }
    }

    // 40. Hoàn tác giao dịch khi xảy ra lỗi
    private void rollback(Connection con, Exception e) {

        try {
            con.rollback();
        } catch (SQLException loi) {
            e.addSuppressed(loi);
        }
    }
}