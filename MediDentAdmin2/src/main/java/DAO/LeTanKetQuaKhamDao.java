package DAO;

import Entity.PhieuKham;
import Entity.BacSi;
import ConnectDB.ConnectDB;
import Entity.KetQuaKham;
import java.sql.*;
import java.time.LocalDate;

public class LeTanKetQuaKhamDao {

    // 1. Tìm kết quả khám theo mã phiếu khám
    public KetQuaKham findByMaPK(int maPK) throws SQLException {
        String sql = "SELECT kq.MaPK, kq.MaBS, nv.hoTen AS TenBS, kq.TrieuChung, kq.KetQuaLamSang, kq.ChanDoan, kq.HuongDieuTri, kq.DonThuoc, kq.GhiChu, kq.NgayTaiKham, kq.NgayCapNhat FROM KetQuaKham kq LEFT JOIN NhanVien nv ON nv.maNV = kq.MaBS WHERE kq.MaPK = ?";

        try (Connection con = ConnectDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, maPK);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? doc(rs) : null;
            }
        }
    }

    // 2. Lưu kết quả khám
    public void luu(KetQuaKham kq) throws SQLException {

        if (kq == null || kq.getPhieuKham().getMaPK() == null || kq.getPhieuKham().getMaPK() <= 0)
            throw new IllegalArgumentException("Kết quả khám phải gắn với một phiếu khám.");

        kiemTraDoDai(kq);

        try (Connection con = ConnectDB.getConnection()) {
            con.setAutoCommit(false);

            try {
                boolean daCo;

                // Kiểm tra kết quả khám đã tồn tại chưa
                String sql = "SELECT COUNT(*) FROM KetQuaKham WITH (UPDLOCK, HOLDLOCK) WHERE MaPK = ?";

                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setInt(1, kq.getPhieuKham().getMaPK());

                    try (ResultSet rs = ps.executeQuery()) {
                        daCo = rs.next() && rs.getInt(1) > 0;
                    }
                }

                // Đã có thì cập nhật, chưa có thì thêm mới
                if (daCo) {
                    sql = "UPDATE KetQuaKham SET MaBS = ?, TrieuChung = ?, KetQuaLamSang = ?, ChanDoan = ?, HuongDieuTri = ?, DonThuoc = ?, GhiChu = ?, NgayTaiKham = ?, NgayCapNhat = SYSDATETIME() WHERE MaPK = ?";
                } else {
                    sql = "INSERT INTO KetQuaKham (MaBS, TrieuChung, KetQuaLamSang, ChanDoan, HuongDieuTri, DonThuoc, GhiChu, NgayTaiKham, MaPK) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
                }

                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    gan(ps, kq);

                    if (ps.executeUpdate() != 1)
                        throw new SQLException("Không lưu được kết quả khám.");
                }

                con.commit();

            } catch (SQLException | RuntimeException e) {
                rollback(con, e);
                throw e;
            }
        }
    }

    // 3. Xóa kết quả khám
    public void xoa(int maPK) throws SQLException {
        String sql = "DELETE FROM KetQuaKham WHERE MaPK = ?";

        try (Connection con = ConnectDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, maPK);
            ps.executeUpdate();
        }
    }

    // 4. Gán dữ liệu dùng chung cho thêm và sửa
    private void gan(PreparedStatement ps, KetQuaKham kq) throws SQLException {
        int i = 1;

        ps.setObject(i++, kq.getBacSi() == null ? null : kq.getBacSi().getMaNV(), Types.INTEGER);

        ps.setString(i++, rong(kq.getTrieuChung()));
        ps.setString(i++, rong(kq.getKetQuaLamSang()));
        ps.setString(i++, rong(kq.getChanDoan()));
        ps.setString(i++, rong(kq.getHuongDieuTri()));
        ps.setString(i++, rong(kq.getDonThuoc()));
        ps.setString(i++, rong(kq.getGhiChu()));

        if (kq.getNgayTaiKham() == null)
            ps.setNull(i++, Types.DATE);
        else
            ps.setDate(i++, Date.valueOf(kq.getNgayTaiKham()));

        ps.setInt(i, kq.getPhieuKham().getMaPK());
    }

    // 5. Kiểm tra ràng buộc
    private void kiemTraDoDai(KetQuaKham kq) {
        kiemTra("Triệu chứng", kq.getTrieuChung(), 1000);
        kiemTra("Kết quả lâm sàng", kq.getKetQuaLamSang(), 2000);
        kiemTra("Chẩn đoán", kq.getChanDoan(), 1000);
        kiemTra("Hướng điều trị", kq.getHuongDieuTri(), 2000);
        kiemTra("Đơn thuốc", kq.getDonThuoc(), 2000);
        kiemTra("Ghi chú", kq.getGhiChu(), 1000);

        if (kq.getNgayTaiKham() != null && kq.getNgayTaiKham().isBefore(LocalDate.now()))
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

        PhieuKham doiTuongPhieuKham = new PhieuKham();
        doiTuongPhieuKham.setMaPK(rs.getInt("MaPK"));
        kq.setPhieuKham(doiTuongPhieuKham);

        int maBS = rs.getInt("MaBS");
        if (!rs.wasNull()) {
            BacSi doiTuongBacSi = new BacSi();
            doiTuongBacSi.setMaNV(maBS);
            kq.setBacSi(doiTuongBacSi);
        }

        if (kq.getBacSi() != null) kq.getBacSi().setHoTen(rs.getString("TenBS"));
        kq.setTrieuChung(rs.getString("TrieuChung"));
        kq.setKetQuaLamSang(rs.getString("KetQuaLamSang"));
        kq.setChanDoan(rs.getString("ChanDoan"));
        kq.setHuongDieuTri(rs.getString("HuongDieuTri"));
        kq.setDonThuoc(rs.getString("DonThuoc"));
        kq.setGhiChu(rs.getString("GhiChu"));

        Date ngay = rs.getDate("NgayTaiKham");
        kq.setNgayTaiKham(ngay == null ? null : ngay.toLocalDate());

        Timestamp capNhat = rs.getTimestamp("NgayCapNhat");
        kq.setNgayCapNhat(capNhat == null ? null : capNhat.toLocalDateTime());

        return kq;
    }

    // 9. Hoàn tác giao dịch
    private void rollback(Connection con, Exception e) {
        try {
            con.rollback();
        } catch (SQLException loi) {
            e.addSuppressed(loi);
        }
    }
}