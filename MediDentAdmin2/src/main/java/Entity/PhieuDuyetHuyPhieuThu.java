package Entity;

import java.time.LocalDateTime;
import java.util.Objects;

public class PhieuDuyetHuyPhieuThu {

    private Integer maPD;
    private YeuCauHuyPhieuThu yeuCauHuyPhieuThu;
    private LocalDateTime ngayPheDuyet;
    private String lyDoPheDuyet;

    public PhieuDuyetHuyPhieuThu() {
    }

    public PhieuDuyetHuyPhieuThu(Integer maPD, YeuCauHuyPhieuThu yeuCauHuyPhieuThu, LocalDateTime ngayPheDuyet, String lyDoPheDuyet) {
        this.maPD = maPD;
        this.yeuCauHuyPhieuThu = yeuCauHuyPhieuThu;
        this.ngayPheDuyet = ngayPheDuyet;
        this.lyDoPheDuyet = lyDoPheDuyet;
    }

    public Integer getMaPD() {
        return maPD;
    }

    public void setMaPD(Integer maPD) {
        this.maPD = maPD;
    }

    public YeuCauHuyPhieuThu getYeuCauHuyPhieuThu() {
        return yeuCauHuyPhieuThu;
    }

    public void setYeuCauHuyPhieuThu(YeuCauHuyPhieuThu yeuCauHuyPhieuThu) {
        this.yeuCauHuyPhieuThu = yeuCauHuyPhieuThu;
    }

    public LocalDateTime getNgayPheDuyet() {
        return ngayPheDuyet;
    }

    public void setNgayPheDuyet(LocalDateTime ngayPheDuyet) {
        this.ngayPheDuyet = ngayPheDuyet;
    }

    public String getLyDoPheDuyet() {
        return lyDoPheDuyet;
    }

    public void setLyDoPheDuyet(String lyDoPheDuyet) {
        this.lyDoPheDuyet = lyDoPheDuyet;
    }

    @Override
    public String toString() {
        return "PhieuDuyetHuyPhieuThu [" +
                "maPD=" + maPD + ", " +
                "yeuCauHuyPhieuThu=" + (yeuCauHuyPhieuThu == null ? null : yeuCauHuyPhieuThu.getMaYC()) + ", " +
                "ngayPheDuyet=" + ngayPheDuyet + ", " +
                "lyDoPheDuyet=" + lyDoPheDuyet + "]";
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        PhieuDuyetHuyPhieuThu other = (PhieuDuyetHuyPhieuThu) obj;
        return maPD != null && Objects.equals(maPD, other.maPD);
    }

    @Override
    public int hashCode() {
        // Hash code ổn định theo loại Entity; equals dựa trên khóa chính.
        return getClass().hashCode();
    }
}
