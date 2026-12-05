USE MediDent;
GO
IF NOT EXISTS(SELECT 1 FROM dbo.VaiTro WHERE tenVaiTro=N'Bác sĩ')
 INSERT dbo.VaiTro(tenVaiTro,moTa) VALUES(N'Bác sĩ',N'Khám và ghi nhận điều trị');
IF COL_LENGTH('dbo.BacSi','MaTK') IS NULL
 ALTER TABLE dbo.BacSi ADD MaTK INT NULL REFERENCES dbo.TaiKhoan(maTK) ON DELETE SET NULL;
GO
IF NOT EXISTS(SELECT 1 FROM sys.indexes WHERE object_id=OBJECT_ID('dbo.BacSi') AND name='UX_BacSi_MaTK')
 CREATE UNIQUE INDEX UX_BacSi_MaTK ON dbo.BacSi(MaTK) WHERE MaTK IS NOT NULL;
GO
-- Sau khi quản trị viên tạo tài khoản Bác sĩ, liên kết với hồ sơ bác sĩ hiện có.
-- Xem mã trước khi chạy UPDATE (không tự ghép theo tên).
SELECT MaBS,HoTen,MaTK FROM dbo.BacSi;
SELECT t.maTK,t.tenDangNhap,n.hoTen FROM dbo.TaiKhoan t JOIN dbo.VaiTro v ON v.maVaiTro=t.maVaiTro JOIN dbo.NhanVien n ON n.maTK=t.maTK WHERE v.tenVaiTro=N'Bác sĩ';
-- UPDATE dbo.BacSi SET MaTK = <maTK> WHERE MaBS = <MaBS>;
GO
