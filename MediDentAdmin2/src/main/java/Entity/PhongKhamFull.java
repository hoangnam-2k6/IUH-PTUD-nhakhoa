package Entity;

import Entity.PhongKham;


public class PhongKhamFull extends PhongKham {
    private Integer maBS;

    public PhongKhamFull() {
    }

    public PhongKhamFull(Integer maPhong, String tenPhong, Integer sucChua,
                         String trangThai, Integer maBS) {
        super(maPhong, tenPhong, sucChua, trangThai);
        this.maBS = maBS;
    }

    public Integer getMaBS() {
        return maBS;
    }

    public void setMaBS(Integer maBS) {
        this.maBS = maBS;
    }
}
