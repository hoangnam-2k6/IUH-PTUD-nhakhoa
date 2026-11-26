package DAO;

import ConnectDB.ConnectDB;
import Entity.KetQuaKham;
import java.sql.*;
import java.time.LocalDate;

public class KetQuaKhamDao {

    // 1. Tìm kết quả khám theo mã phiếu khám
    public KetQuaKham timTheoMaPK(int maPK) throws SQLException {
        String sql = "SELECT kq.MaPK, kq.MaBS, bs.HoTen AS TenBS, kq.TrieuChung, kq.KetQuaLamSang, kq.ChanDoan, kq.HuongDieuTri, kq.DonThuoc, kq.GhiChu, kq.NgayTaiKham, kq.NgayCapNhat FROM KetQuaKham kq LEFT JOIN BacSi bs ON bs.MaBS = kq.MaBS WHERE kq.MaPK = ?";

        try (Connection con = ConnectDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, maPK);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? doc(rs) : null;
            }
        }
    }

    // 2. Lưu kết quả khám
    // Chưa có thì thêm mới, đã có thì cập nhật
    public void luu(KetQuaKham kq) throws SQLException {

        if (kq == null || kq.layMaPK() == null || kq.layMaPK() <= 0)
            throw new IllegalArgumentException("Kết quả khám phải gắn với một phiếu khám.");

        kiemTraDoDai(kq);

        try (Connection con = ConnectDB.getConnection()) {
            con.setAutoCommit(false);

            try {
                boolean daCo;

                // Kiểm tra kết quả khám đã tồn tại chưa
                String sql = "SELECT COUNT(*) FROM KetQuaKham WITH (UPDLOCK, HOLDLOCK) WHERE MaPK = ?";

                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setInt(1, kq.layMaPK());

                    try (ResultSet rs = ps.executeQuery()) {
                        daCo = rs.next() && rs.getInt(1) > 0;
                    }
                }

                // Nếu đã tồn tại thì cập nhật
                if (daCo) {
                    sql = "UPDATE KetQuaKham SET MaBS = ?, TrieuChung = ?, KetQuaLamSang = ?, ChanDoan = ?, HuongDieuTri = ?, DonThuoc = ?, GhiChu = ?, NgayTaiKham = ?, NgayCapNhat = SYSDATETIME() WHERE MaPK = ?";
                } else {
                    // Nếu chưa tồn tại thì thêm mới
                    sql = "INSERT INTO KetQuaKham (MaBS, TrieuChung, KetQuaLamSang, ChanDoan, HuongDieuTri, DonThuoc, GhiChu, NgayTaiKham, MaPK) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
                }

                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    gan(ps, kq);
                    ps.executeUpdate();
                }

                con.commit();

            } catch (SQLException | RuntimeException e) {
                try {
                    con.rollback();
                } catch (SQLException loiRollback) {
                    e.addSuppressed(loiRollback);
                }

                throw e;
            }
        }
    }

    // 3. Xóa kết quả khám theo mã phiếu khám
    public void xoa(int maPK) throws SQLException {
        String sql = "DELETE FROM KetQuaKham WHERE MaPK = ?";

        try (Connection con = ConnectDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, maPK);
            ps.executeUpdate();
        }
    }

    // 4. Gán dữ liệu dùng chung cho INSERT và UPDATE
    private void gan(PreparedStatement ps, KetQuaKham kq) throws SQLException {
        int i = 1;

        if (kq.layMaBS() == null)
            ps.setNull(i++, Types.INTEGER);
        else
            ps.setInt(i++, kq.layMaBS());

        ps.setString(i++, rong(kq.layTrieuChung()));
        ps.setString(i++, rong(kq.layKetQuaLamSang()));
        ps.setString(i++, rong(kq.layChanDoan()));
        ps.setString(i++, rong(kq.layHuongDieuTri()));
        ps.setString(i++, rong(kq.layDonThuoc()));
        ps.setString(i++, rong(kq.layGhiChu()));

        if (kq.layNgayTaiKham() == null)
            ps.setNull(i++, Types.DATE);
        else
            ps.setDate(i++, Date.valueOf(kq.layNgayTaiKham()));

        ps.setInt(i, kq.layMaPK());
    }

    // 5. Kiểm tra ràng buộc dữ liệu
    private void kiemTraDoDai(KetQuaKham kq) {
        kiemTra("Triệu chứng", kq.layTrieuChung(), 1000);
        kiemTra("Kết quả lâm sàng", kq.layKetQuaLamSang(), 2000);
        kiemTra("Chẩn đoán", kq.layChanDoan(), 1000);
        kiemTra("Hướng điều trị", kq.layHuongDieuTri(), 2000);
        kiemTra("Đơn thuốc", kq.layDonThuoc(), 2000);
        kiemTra("Ghi chú", kq.layGhiChu(), 1000);

        if (kq.layNgayTaiKham() != null && kq.layNgayTaiKham().isBefore(LocalDate.now()))
            throw new IllegalArgumentException("Ngày tái khám không được ở quá khứ.");
    }

    // 6. Kiểm tra độ dài chuỗi
    private void kiemTra(String ten, String giaTri, int toiDa) {
        if (giaTri != null && giaTri.length() > toiDa)
            throw new IllegalArgumentException(ten + " tối đa " + toiDa + " ký tự.");
    }

    // 7. Chuẩn hóa chuỗi
    private static String rong(String s) {
        if (s == null) return null;

        String t = s.trim();
        return t.isEmpty() ? null : t;
    }

    // 8. Chuyển dữ liệu SQL thành đối tượng kết quả khám
    private KetQuaKham doc(ResultSet rs) throws SQLException {
        KetQuaKham kq = new KetQuaKham();

        kq.datMaPK(rs.getInt("MaPK"));

        int maBS = rs.getInt("MaBS");
        kq.datMaBS(rs.wasNull() ? null : maBS);

        kq.datTenBacSi(rs.getString("TenBS"));
        kq.datTrieuChung(rs.getString("TrieuChung"));
        kq.datKetQuaLamSang(rs.getString("KetQuaLamSang"));
        kq.datChanDoan(rs.getString("ChanDoan"));
        kq.datHuongDieuTri(rs.getString("HuongDieuTri"));
        kq.datDonThuoc(rs.getString("DonThuoc"));
        kq.datGhiChu(rs.getString("GhiChu"));

        Date ngay = rs.getDate("NgayTaiKham");
        kq.datNgayTaiKham(ngay == null ? null : ngay.toLocalDate());

        Timestamp capNhat = rs.getTimestamp("NgayCapNhat");
        kq.datNgayCapNhat(capNhat == null ? null : capNhat.toLocalDateTime());

        return kq;
    }
}