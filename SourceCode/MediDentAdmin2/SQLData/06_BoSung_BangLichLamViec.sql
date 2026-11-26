USE MediDent;
GO

-- Bảng lịch làm việc còn thiếu trong bản gốc; giữ nguyên các bảng hiện có.
IF OBJECT_ID(N'dbo.LichLamViec',N'U') IS NULL
CREATE TABLE dbo.LichLamViec (
    maLLV INT IDENTITY(1,1) NOT NULL PRIMARY KEY,
    maNV INT NOT NULL REFERENCES dbo.NhanVien(maNV),
    ngayLamViec DATE NOT NULL,
    gioBatDau TIME NOT NULL,
    gioKetThuc TIME NOT NULL,
    phongKham NVARCHAR(100) NULL,
    trangThai NVARCHAR(30) NOT NULL DEFAULT N'Hoạt động',
    CONSTRAINT CK_LLV_ThoiGian CHECK (gioBatDau<gioKetThuc)
);
GO
