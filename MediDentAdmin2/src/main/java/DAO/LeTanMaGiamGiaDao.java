package DAO;

import ConnectDB.ConnectDB;
import Entity.KhuyenMai;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LeTanMaGiamGiaDao {

    // 1. Lấy danh sách mã giảm giá đang còn hiệu lực
    public List<KhuyenMai> findDangHoatDong() throws SQLException {
        List<KhuyenMai> ds = new ArrayList<>();

        String sql = "SELECT MaKM, TenKM, LoaiGiam, GiaTri, NgayBatDau, NgayKetThuc FROM dbo.KhuyenMai WHERE TrangThai = 1 AND CONVERT(DATE, GETDATE()) BETWEEN NgayBatDau AND NgayKetThuc ORDER BY MaKM";

        try (Connection con = ConnectDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                ds.add(doc(rs));
            }
        }

        return ds;
    }

    // 2. Chuyển dữ liệu SQL thành đối tượng mã giảm giá
    private KhuyenMai doc(ResultSet rs) throws SQLException {
        return new KhuyenMai(
                rs.getString("MaKM"),
                rs.getString("TenKM"),
                rs.getString("LoaiGiam"),
                rs.getBigDecimal("GiaTri"), rs.getDate("NgayBatDau").toLocalDate(),
                rs.getDate("NgayKetThuc").toLocalDate(), true);
    }
}