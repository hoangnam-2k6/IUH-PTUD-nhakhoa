package Entity;

import Entity.PhieuKham;

import java.time.LocalDate;
import java.time.LocalTime;






public class PhieuKhamFull extends PhieuKham {
    public static final String CHO_THANH_TOAN = "Chờ thanh toán";

    private LocalDate ngayTiepNhan;
    private LocalTime gioTiepNhan;
    private int soThuTuTiepNhan;
    private String lyDoKham;
    private Integer maBS;
    private String soDienThoai;
    private String tenBacSi;

    public LocalDate getNgayTiepNhan() {
        return ngayTiepNhan;
    }

    public void setNgayTiepNhan(LocalDate ngayTiepNhan) {
        this.ngayTiepNhan = ngayTiepNhan;
    }

    public LocalTime getGioTiepNhan() {
        return gioTiepNhan;
    }

    public void setGioTiepNhan(LocalTime gioTiepNhan) {
        this.gioTiepNhan = gioTiepNhan;
    }

    public int getSoThuTuTiepNhan() {
        return soThuTuTiepNhan;
    }

    public void setSoThuTuTiepNhan(int soThuTuTiepNhan) {
        this.soThuTuTiepNhan = soThuTuTiepNhan;
    }

    public String getLyDoKham() {
        return lyDoKham;
    }

    public void setLyDoKham(String lyDoKham) {
        this.lyDoKham = lyDoKham;
    }

    public Integer getMaBS() {
        return maBS;
    }

    public void setMaBS(Integer maBS) {
        this.maBS = maBS;
    }

    public String getSoDienThoai() {
        return soDienThoai;
    }

    public void setSoDienThoai(String soDienThoai) {
        this.soDienThoai = soDienThoai;
    }

    public String getTenBacSi() {
        return tenBacSi;
    }

    public void setTenBacSi(String tenBacSi) {
        this.tenBacSi = tenBacSi;
    }

    public boolean choThanhToan() {
        return CHO_THANH_TOAN.equals(getTrangThai());
    }
}
