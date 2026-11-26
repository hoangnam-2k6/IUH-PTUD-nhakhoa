USE MediDent;
GO
-- Cấp mã khuyến mãi tự động trên SQL Server 2012 (không đặt mã tại giao diện).
IF OBJECT_ID(N'dbo.SeqKhuyenMai', N'SO') IS NULL
    EXEC(N'CREATE SEQUENCE dbo.SeqKhuyenMai AS BIGINT START WITH 1 INCREMENT BY 1');
GO
IF EXISTS (SELECT 1 FROM sys.sequences
           WHERE object_id=OBJECT_ID(N'dbo.SeqKhuyenMai') AND CONVERT(BIGINT,start_value)>=100000)
BEGIN
    -- Chuyển sequence cũ từ KM100000 sang số tiếp theo chưa trùng với mã KM đã lưu.
    DECLARE @maTiepTheo BIGINT;
    SELECT @maTiepTheo=ISNULL(MAX(TRY_CONVERT(BIGINT,SUBSTRING(MaKM,3,28))),0)+1
    FROM dbo.KhuyenMai
    WHERE UPPER(LEFT(MaKM,2))='KM' AND LEN(MaKM)>2
      AND SUBSTRING(MaKM,3,28) NOT LIKE '%[^0-9]%';
    EXEC(N'ALTER SEQUENCE dbo.SeqKhuyenMai RESTART WITH '+CONVERT(NVARCHAR(25),@maTiepTheo));
END;
GO
-- Thông tin ngân hàng phải do phòng khám nhập. Không tự đặt tài khoản demo để tránh chuyển nhầm.
IF OBJECT_ID(N'dbo.CauHinhChuyenKhoan', N'U') IS NULL
CREATE TABLE dbo.CauHinhChuyenKhoan (
    Id TINYINT NOT NULL PRIMARY KEY CHECK(Id=1),
    BinNganHang VARCHAR(6) NOT NULL DEFAULT '',
    SoTaiKhoan VARCHAR(19) NOT NULL DEFAULT '',
    ChuTaiKhoan NVARCHAR(100) NOT NULL DEFAULT N''
);
GO
IF NOT EXISTS(SELECT 1 FROM dbo.CauHinhChuyenKhoan WHERE Id=1)
INSERT dbo.CauHinhChuyenKhoan(Id,BinNganHang,SoTaiKhoan,ChuTaiKhoan)
VALUES(1,'','',N'');
GO
