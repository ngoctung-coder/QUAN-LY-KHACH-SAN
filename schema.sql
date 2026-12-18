CREATE DATABASE IF NOT EXISTS quan_ly_khach_san CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE quan_ly_khach_san;

-- =========================================================
-- NHOM 8: HE THONG, NHAN SU, TAI KHOAN, THAM SO, NHAT KY
-- =========================================================
CREATE TABLE IF NOT EXISTS tham_so_he_thong (
    khoa VARCHAR(50) PRIMARY KEY,
    gia_tri VARCHAR(255) NOT NULL,
    mo_ta VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS nhan_vien (
    ma_nv VARCHAR(20) PRIMARY KEY,
    ho_ten VARCHAR(100) NOT NULL,
    so_dien_thoai VARCHAR(15) NOT NULL,
    email VARCHAR(100),
    cccd VARCHAR(20),
    bo_phan VARCHAR(50) NOT NULL,
    vai_tro VARCHAR(30) NOT NULL,
    luong_co_ban DECIMAL(15,2) NOT NULL DEFAULT 8000000,
    phu_cap DECIMAL(15,2) NOT NULL DEFAULT 0,
    ngay_vao_lam DATE NOT NULL,
    dang_lam_viec BOOLEAN NOT NULL DEFAULT TRUE,
    thuoc_tinh_rieng VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS tai_khoan (
    ten_dang_nhap VARCHAR(50) PRIMARY KEY,
    ma_nv VARCHAR(20) NOT NULL UNIQUE,
    mat_khau_bam VARCHAR(128) NOT NULL,
    vai_tro VARCHAR(30) NOT NULL,
    bi_khoa BOOLEAN NOT NULL DEFAULT FALSE,
    so_lan_sai_lien_tiep INT NOT NULL DEFAULT 0,
    FOREIGN KEY (ma_nv) REFERENCES nhan_vien(ma_nv)
);

CREATE TABLE IF NOT EXISTS nhat_ky_he_thong (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    thoi_diem TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    ten_dang_nhap VARCHAR(50),
    hanh_dong VARCHAR(100) NOT NULL,
    doi_tuong VARCHAR(255) NOT NULL
);

-- =========================================================
-- NHOM 1: PHONG, LOAI PHONG, BANG GIA, CONG VIEC PHONG
-- =========================================================
CREATE TABLE IF NOT EXISTS loai_phong (
    ma VARCHAR(10) PRIMARY KEY,
    ten VARCHAR(100) NOT NULL,
    suc_chua INT NOT NULL,
    gia_dem DECIMAL(15,2) NOT NULL,
    gia_gio DECIMAL(15,2) DEFAULT 0,
    tien_nghi VARCHAR(500),
    ngung_su_dung BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE TABLE IF NOT EXISTS phong (
    so_phong VARCHAR(10) PRIMARY KEY,
    tang INT NOT NULL,
    ma_loai VARCHAR(10) NOT NULL,
    trang_thai VARCHAR(20) NOT NULL DEFAULT 'TRONG',
    dien_tich DOUBLE DEFAULT 25.0,
    loai_giuong VARCHAR(50) NOT NULL DEFAULT 'Giường đôi',
    huong VARCHAR(50),
    tam_nhin VARCHAR(100),
    ghi_chu VARCHAR(255),
    ngung_su_dung BOOLEAN NOT NULL DEFAULT FALSE,
    FOREIGN KEY (ma_loai) REFERENCES loai_phong(ma)
);

CREATE TABLE IF NOT EXISTS bang_gia (
    ma_bang_gia VARCHAR(20) PRIMARY KEY,
    ten_bang_gia VARCHAR(100) NOT NULL,
    loai_bang_gia VARCHAR(20) NOT NULL,
    ngay_bat_dau DATE NOT NULL,
    ngay_ket_thuc DATE NOT NULL,
    ma_loai_phong VARCHAR(10),
    he_so DOUBLE NOT NULL DEFAULT 1.0,
    FOREIGN KEY (ma_loai_phong) REFERENCES loai_phong(ma)
);

CREATE TABLE IF NOT EXISTS cong_viec_phong (
    ma_cv VARCHAR(20) PRIMARY KEY,
    so_phong VARCHAR(10) NOT NULL,
    loai_cong_viec VARCHAR(20) NOT NULL,
    ma_nv_thuc_hien VARCHAR(20),
    trang_thai VARCHAR(20) NOT NULL DEFAULT 'CHO_GIAO',
    uu_tien BOOLEAN NOT NULL DEFAULT FALSE,
    han_hoan_thanh DATETIME,
    ghi_chu VARCHAR(255),
    ket_qua VARCHAR(255),
    FOREIGN KEY (so_phong) REFERENCES phong(so_phong),
    FOREIGN KEY (ma_nv_thuc_hien) REFERENCES nhan_vien(ma_nv)
);

CREATE TABLE IF NOT EXISTS nhat_ky_phong (
    id INT AUTO_INCREMENT PRIMARY KEY,
    so_phong VARCHAR(10) NOT NULL,
    tu_trang_thai VARCHAR(20) NOT NULL,
    den_trang_thai VARCHAR(20) NOT NULL,
    vai_tro VARCHAR(30) NOT NULL,
    ghi_chu VARCHAR(500),
    thoi_gian TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- =========================================================
-- NHOM 5 (TOI THIEU): KHACH HANG & DICH VU
-- =========================================================
CREATE TABLE IF NOT EXISTS khach_hang (
    ma_kh VARCHAR(20) PRIMARY KEY,
    ho_ten VARCHAR(100) NOT NULL,
    ngay_sinh DATE,
    gioi_tinh VARCHAR(10),
    cccd VARCHAR(20) UNIQUE,
    passport VARCHAR(30),
    quoc_tich VARCHAR(50) DEFAULT 'Việt Nam',
    so_dien_thoai VARCHAR(15) NOT NULL,
    email VARCHAR(100),
    dia_chi VARCHAR(255),
    hang_khach VARCHAR(20) NOT NULL DEFAULT 'THUONG',
    tong_chi_tieu DECIMAL(15,2) NOT NULL DEFAULT 0,
    muc_danh_sach_den VARCHAR(20) DEFAULT NULL,
    ly_do_danh_sach_den VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS dich_vu (
    ma_dv VARCHAR(20) PRIMARY KEY,
    ten_dv VARCHAR(100) NOT NULL,
    don_vi VARCHAR(30) NOT NULL,
    don_gia DECIMAL(15,2) NOT NULL,
    ngung_su_dung BOOLEAN NOT NULL DEFAULT FALSE
);

-- =========================================================
-- NHOM 2: DAT PHONG & DAT COC
-- =========================================================
CREATE TABLE IF NOT EXISTS phieu_dat_phong (
    ma_phieu VARCHAR(20) PRIMARY KEY,
    ma_kh VARCHAR(20) NOT NULL,
    ma_nv_lap VARCHAR(20) NOT NULL,
    ngay_lap DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    ngay_nhan DATE NOT NULL,
    ngay_tra DATE NOT NULL,
    kenh_dat VARCHAR(20) NOT NULL,
    trang_thai VARCHAR(20) NOT NULL,
    han_giu_phong DATETIME,
    yeu_cau_dac_biet VARCHAR(500),
    la_phieu_doan BOOLEAN NOT NULL DEFAULT FALSE,
    ten_doan VARCHAR(100),
    so_thanh_vien INT DEFAULT 0,
    gop_hoa_don BOOLEAN NOT NULL DEFAULT TRUE,
    FOREIGN KEY (ma_kh) REFERENCES khach_hang(ma_kh),
    FOREIGN KEY (ma_nv_lap) REFERENCES nhan_vien(ma_nv)
);

CREATE TABLE IF NOT EXISTS chi_tiet_dat_phong (
    id INT AUTO_INCREMENT PRIMARY KEY,
    ma_phieu VARCHAR(20) NOT NULL,
    so_phong VARCHAR(10) NOT NULL,
    gia_ap_dung DECIMAL(15,2) NOT NULL,
    so_nguoi_lon INT NOT NULL DEFAULT 1,
    so_tre_em INT NOT NULL DEFAULT 0,
    FOREIGN KEY (ma_phieu) REFERENCES phieu_dat_phong(ma_phieu),
    FOREIGN KEY (so_phong) REFERENCES phong(so_phong)
);

CREATE TABLE IF NOT EXISTS dat_coc (
    ma_coc VARCHAR(20) PRIMARY KEY,
    ma_phieu VARCHAR(20) NOT NULL,
    so_tien DECIMAL(15,2) NOT NULL,
    hinh_thuc VARCHAR(20) NOT NULL,
    trang_thai VARCHAR(30) NOT NULL,
    thoi_gian DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    ma_nv_thuc_hien VARCHAR(20) NOT NULL,
    ghi_chu VARCHAR(255),
    FOREIGN KEY (ma_phieu) REFERENCES phieu_dat_phong(ma_phieu),
    FOREIGN KEY (ma_nv_thuc_hien) REFERENCES nhan_vien(ma_nv)
);

-- =========================================================
-- NHOM 3: LUU TRU, KHACH O CUNG, LICH SU DOI PHONG
-- =========================================================
CREATE TABLE IF NOT EXISTS luu_tru (
    ma_luu_tru VARCHAR(20) PRIMARY KEY,
    ma_phieu VARCHAR(20) NOT NULL UNIQUE,
    thoi_gian_nhan_thuc_te DATETIME NOT NULL,
    thoi_gian_tra_du_kien DATETIME NOT NULL,
    thoi_gian_tra_thuc_te DATETIME,
    trang_thai VARCHAR(20) NOT NULL DEFAULT 'DANG_O',
    so_the_khoa VARCHAR(50),
    ma_nv_check_in VARCHAR(20) NOT NULL,
    FOREIGN KEY (ma_phieu) REFERENCES phieu_dat_phong(ma_phieu),
    FOREIGN KEY (ma_nv_check_in) REFERENCES nhan_vien(ma_nv)
);

CREATE TABLE IF NOT EXISTS khach_o_cung (
    id INT AUTO_INCREMENT PRIMARY KEY,
    ma_luu_tru VARCHAR(20) NOT NULL,
    ho_ten VARCHAR(100) NOT NULL,
    nam_sinh INT NOT NULL,
    loai_giay_to VARCHAR(20),
    so_giay_to VARCHAR(30),
    FOREIGN KEY (ma_luu_tru) REFERENCES luu_tru(ma_luu_tru)
);

CREATE TABLE IF NOT EXISTS lich_su_doi_phong (
    id INT AUTO_INCREMENT PRIMARY KEY,
    ma_luu_tru VARCHAR(20) NOT NULL,
    phong_cu VARCHAR(10) NOT NULL,
    phong_moi VARCHAR(10) NOT NULL,
    ngay_doi DATE NOT NULL,
    chenh_lech_gia DECIMAL(15,2) NOT NULL DEFAULT 0,
    ly_do VARCHAR(255) NOT NULL,
    ma_nv VARCHAR(20) NOT NULL,
    FOREIGN KEY (ma_luu_tru) REFERENCES luu_tru(ma_luu_tru),
    FOREIGN KEY (phong_cu) REFERENCES phong(so_phong),
    FOREIGN KEY (phong_moi) REFERENCES phong(so_phong)
);

CREATE TABLE IF NOT EXISTS su_dung_dich_vu (
    id INT AUTO_INCREMENT PRIMARY KEY,
    ma_luu_tru VARCHAR(20) NOT NULL,
    ma_dv VARCHAR(20) NOT NULL,
    so_luong INT NOT NULL,
    don_gia_tai_thoi_diem DECIMAL(15,2) NOT NULL,
    thoi_gian DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    ma_nv_ghi_nhan VARCHAR(20) NOT NULL,
    FOREIGN KEY (ma_luu_tru) REFERENCES luu_tru(ma_luu_tru),
    FOREIGN KEY (ma_dv) REFERENCES dich_vu(ma_dv)
);

-- =========================================================
-- NHOM 4 (TOI THIEU): KIEM TRA PHONG & SU CO THIET BI
-- =========================================================
CREATE TABLE IF NOT EXISTS kiem_tra_phong (
    ma_kiem_tra VARCHAR(20) PRIMARY KEY,
    ma_luu_tru VARCHAR(20) NOT NULL,
    so_phong VARCHAR(10) NOT NULL,
    ma_nv_kiem_tra VARCHAR(20) NOT NULL,
    thoi_gian DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    ket_luan VARCHAR(255),
    FOREIGN KEY (ma_luu_tru) REFERENCES luu_tru(ma_luu_tru),
    FOREIGN KEY (so_phong) REFERENCES phong(so_phong)
);

CREATE TABLE IF NOT EXISTS su_co_thiet_bi (
    id INT AUTO_INCREMENT PRIMARY KEY,
    ma_kiem_tra VARCHAR(20) NOT NULL,
    ten_thiet_bi VARCHAR(100) NOT NULL,
    loai_su_co VARCHAR(20) NOT NULL,
    so_luong INT NOT NULL DEFAULT 1,
    tien_den_bu DECIMAL(15,2) NOT NULL DEFAULT 0,
    mien_den_bu BOOLEAN NOT NULL DEFAULT FALSE,
    ly_do VARCHAR(255),
    FOREIGN KEY (ma_kiem_tra) REFERENCES kiem_tra_phong(ma_kiem_tra)
);

-- =========================================================
-- NHOM 7 (TOI THIEU): KHUYEN MAI, HOA DON, THANH TOAN
-- =========================================================
CREATE TABLE IF NOT EXISTS khuyen_mai (
    ma_km VARCHAR(20) PRIMARY KEY,
    ten_km VARCHAR(100) NOT NULL,
    phan_tram_giam DOUBLE NOT NULL,
    ngay_bat_dau DATE NOT NULL,
    ngay_ket_thuc DATE NOT NULL,
    trang_thai BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS hoa_don (
    ma_hd VARCHAR(20) PRIMARY KEY,
    ma_luu_tru VARCHAR(20) NOT NULL,
    ma_nv_lap VARCHAR(20) NOT NULL,
    ngay_lap DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    tien_phong DECIMAL(15,2) NOT NULL DEFAULT 0,
    tien_dich_vu DECIMAL(15,2) NOT NULL DEFAULT 0,
    tien_den_bu DECIMAL(15,2) NOT NULL DEFAULT 0,
    phu_phi DECIMAL(15,2) NOT NULL DEFAULT 0,
    giam_gia_hang_khach DECIMAL(15,2) NOT NULL DEFAULT 0,
    giam_gia_khuyen_mai DECIMAL(15,2) NOT NULL DEFAULT 0,
    vat DECIMAL(15,2) NOT NULL DEFAULT 0,
    tien_da_coc DECIMAL(15,2) NOT NULL DEFAULT 0,
    tong_thanh_toan DECIMAL(15,2) NOT NULL DEFAULT 0,
    da_thanh_toan DECIMAL(15,2) NOT NULL DEFAULT 0,
    trang_thai VARCHAR(25) NOT NULL DEFAULT 'CHUA_THANH_TOAN',
    FOREIGN KEY (ma_luu_tru) REFERENCES luu_tru(ma_luu_tru),
    FOREIGN KEY (ma_nv_lap) REFERENCES nhan_vien(ma_nv)
);

CREATE TABLE IF NOT EXISTS thanh_toan (
    id INT AUTO_INCREMENT PRIMARY KEY,
    ma_hd VARCHAR(20) NOT NULL,
    so_tien DECIMAL(15,2) NOT NULL,
    hinh_thuc VARCHAR(20) NOT NULL,
    thoi_gian DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    ma_nv_thu VARCHAR(20) NOT NULL,
    FOREIGN KEY (ma_hd) REFERENCES hoa_don(ma_hd)
);

-- =========================================================
-- DU LIEU MAU KHOI TAO
-- =========================================================
INSERT IGNORE INTO tham_so_he_thong VALUES
('GIO_NHAN_CHUAN', '14:00', 'Giờ nhận phòng chuẩn (BR-11)'),
('GIO_TRA_CHUAN', '12:00', 'Giờ trả phòng chuẩn (BR-11)'),
('GIO_GIU_PHONG', '18:00', 'Giờ giữ phòng mặc định (BR-10)'),
('HAN_COC_DIEN_THOAI_GIO', '24', 'Số giờ giữ phòng chờ cọc (BR-06)'),
('TY_LE_COC_TOI_THIEU', '0.20', 'Tỷ lệ cọc tối thiểu 20% (BR-06)'),
('VAT', '0.10', 'Thuế VAT 10% (BR-12)'),
('GIAM_TOI_DA', '0.30', 'Tổng giảm tối đa 30% (BR-12)');

-- Mat khau mac dinh: "123456" -> SHA-256 = 8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92
INSERT IGNORE INTO nhan_vien VALUES
('NV01', 'Nguyễn Văn Admin', '0901000001', 'admin@hotel.vn', '001090000001', 'IT', 'ADMIN', 15000000, 2000000, '2024-01-01', TRUE, 'SUPER'),
('NV02', 'Trần Thị Quản Lý', '0901000002', 'ql@hotel.vn', '001090000002', 'Ban Giám Đốc', 'QUAN_LY', 20000000, 3000000, '2024-01-01', TRUE, '50000000'),
('NV03', 'Lê Ngọc Tùng', '0901000003', 'letan@hotel.vn', '001090000003', 'Tiền Sảnh', 'LE_TAN', 9000000, 1000000, '2024-06-01', TRUE, 'Tiếng Anh'),
('NV04', 'Phạm Thị Buồng', '0901000004', 'buong@hotel.vn', '001090000004', 'Buồng Phòng', 'BUONG_PHONG', 7500000, 500000, '2024-06-01', TRUE, '12');

INSERT IGNORE INTO tai_khoan VALUES
('admin', 'NV01', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'ADMIN', FALSE, 0),
('quanly', 'NV02', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'QUAN_LY', FALSE, 0),
('letan', 'NV03', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'LE_TAN', FALSE, 0),
('buongphong', 'NV04', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'BUONG_PHONG', FALSE, 0);

INSERT IGNORE INTO loai_phong VALUES
('STD', 'Standard', 2, 500000, 120000, 'WiFi, TV, Điều hòa', FALSE),
('SUP', 'Superior', 2, 700000, 160000, 'WiFi, TV, Điều hòa, Bàn làm việc', FALSE),
('DLX', 'Deluxe', 3, 1000000, 220000, 'WiFi, TV, Bồn tắm, Ban công', FALSE),
('SUT', 'Suite', 4, 1800000, 350000, 'WiFi, Smart TV, Phòng khách, Bồn tắm', FALSE);

INSERT IGNORE INTO phong (so_phong, tang, ma_loai, trang_thai, dien_tich, loai_giuong, huong, tam_nhin) VALUES
('101', 1, 'STD', 'TRONG', 22, 'Giường đơn', 'Đông', 'Sân vườn'), ('102', 1, 'STD', 'TRONG', 22, 'Giường đôi', 'Tây', 'Phố'),
('103', 1, 'STD', 'DANG_DON_DEP', 22, '2 Giường đơn', 'Nam', 'Sân vườn'), ('104', 1, 'STD', 'TRONG', 22, 'Giường đôi', 'Bắc', 'Phố'),
('105', 1, 'STD', 'TRONG', 22, 'Giường đơn', 'Đông', 'Sân vườn'), ('106', 1, 'SUP', 'TRONG', 26, 'Giường đôi', 'Tây', 'Phố'),
('107', 1, 'SUP', 'TRONG', 26, '2 Giường đơn', 'Nam', 'Hồ bơi'), ('108', 1, 'SUP', 'TRONG', 26, 'Giường đôi', 'Bắc', 'Phố'),
('109', 1, 'SUP', 'TRONG', 26, 'Giường đơn', 'Đông', 'Hồ bơi'), ('110', 1, 'SUP', 'TRONG', 26, '2 Giường đơn', 'Tây', 'Sân vườn'),
('201', 2, 'STD', 'TRONG', 22, 'Giường đơn', 'Đông', 'Hồ bơi'), ('202', 2, 'STD', 'TRONG', 22, 'Giường đôi', 'Tây', 'Phố'),
('203', 2, 'SUP', 'BAO_TRI', 26, '2 Giường đơn', 'Nam', 'Biển'), ('204', 2, 'SUP', 'TRONG', 26, 'Giường đôi', 'Bắc', 'Phố'),
('205', 2, 'SUP', 'TRONG', 26, 'Giường đơn', 'Đông', 'Hồ bơi'), ('206', 2, 'DLX', 'TRONG', 32, 'Giường đôi lớn', 'Tây', 'Phố'),
('207', 2, 'DLX', 'TRONG', 32, '2 Giường đơn', 'Nam', 'Biển'), ('208', 2, 'DLX', 'TRONG', 32, 'Giường đôi lớn', 'Bắc', 'Thành phố'),
('209', 2, 'DLX', 'TRONG', 32, 'Giường đôi lớn', 'Đông', 'Biển'), ('210', 2, 'DLX', 'TRONG', 32, '2 Giường đơn', 'Tây', 'Biển'),
('301', 3, 'SUP', 'TRONG', 26, 'Giường đôi', 'Đông', 'Biển'), ('302', 3, 'SUP', 'TRONG', 26, '2 Giường đơn', 'Tây', 'Phố'),
('303', 3, 'DLX', 'TRONG', 32, 'Giường đôi lớn', 'Nam', 'Biển'), ('304', 3, 'DLX', 'TRONG', 32, '2 Giường đơn', 'Bắc', 'Thành phố'),
('305', 3, 'DLX', 'TRONG', 34, 'Giường đôi lớn', 'Đông', 'Biển'), ('306', 3, 'DLX', 'TRONG', 34, '2 Giường đơn', 'Tây', 'Biển'),
('307', 3, 'SUT', 'TRONG', 48, 'Giường đôi lớn', 'Nam', 'Toàn cảnh'), ('308', 3, 'SUT', 'TRONG', 48, 'Giường đôi lớn', 'Bắc', 'Toàn cảnh'),
('309', 3, 'SUT', 'TRONG', 50, 'Giường đôi lớn', 'Đông Nam', 'Toàn cảnh'), ('310', 3, 'SUT', 'TRONG', 50, 'Giường đôi lớn', 'Đông', 'Biển'),
('401', 4, 'DLX', 'TRONG', 34, 'Giường đôi lớn', 'Đông', 'Biển'), ('402', 4, 'DLX', 'TRONG', 34, '2 Giường đơn', 'Tây', 'Thành phố'),
('403', 4, 'DLX', 'TRONG', 34, 'Giường đôi lớn', 'Nam', 'Biển'), ('404', 4, 'DLX', 'TRONG', 34, '2 Giường đơn', 'Bắc', 'Thành phố'),
('405', 4, 'SUT', 'TRONG', 50, 'Giường đôi lớn', 'Đông Nam', 'Toàn cảnh'), ('406', 4, 'SUT', 'TRONG', 50, 'Giường đôi lớn', 'Đông', 'Biển'),
('407', 4, 'SUT', 'TRONG', 52, 'Giường đôi lớn', 'Nam', 'Biển'), ('408', 4, 'SUT', 'TRONG', 52, 'Giường đôi lớn', 'Tây', 'Toàn cảnh'),
('409', 4, 'SUT', 'TRONG', 55, 'Giường đôi lớn', 'Đông Nam', 'Toàn cảnh'), ('410', 4, 'SUT', 'TRONG', 55, 'Giường đôi lớn', 'Đông', 'Toàn cảnh'),
('501', 5, 'STD', 'TRONG', 22, 'Giường đơn', 'Đông', 'Phố'), ('502', 5, 'STD', 'TRONG', 22, 'Giường đôi', 'Tây', 'Phố'),
('503', 5, 'STD', 'TRONG', 22, 'Giường đơn', 'Nam', 'Sân vườn'), ('504', 5, 'STD', 'TRONG', 22, 'Giường đôi', 'Bắc', 'Phố'),
('505', 5, 'STD', 'TRONG', 22, 'Giường đơn', 'Đông', 'Phố'), ('506', 5, 'STD', 'TRONG', 22, 'Giường đôi', 'Tây', 'Phố'),
('507', 5, 'STD', 'TRONG', 22, 'Giường đơn', 'Nam', 'Sân vườn'), ('508', 5, 'STD', 'TRONG', 22, 'Giường đôi', 'Bắc', 'Phố'),
('509', 5, 'STD', 'TRONG', 22, 'Giường đơn', 'Đông', 'Phố'), ('510', 5, 'STD', 'TRONG', 22, 'Giường đôi', 'Tây', 'Phố'),
('601', 6, 'STD', 'TRONG', 22, 'Giường đơn', 'Đông', 'Phố'), ('602', 6, 'STD', 'TRONG', 22, 'Giường đôi', 'Tây', 'Phố'),
('603', 6, 'STD', 'TRONG', 22, 'Giường đơn', 'Nam', 'Sân vườn'), ('604', 6, 'STD', 'TRONG', 22, 'Giường đôi', 'Bắc', 'Phố'),
('605', 6, 'STD', 'TRONG', 22, 'Giường đơn', 'Đông', 'Phố'), ('606', 6, 'STD', 'TRONG', 22, 'Giường đôi', 'Tây', 'Phố'),
('607', 6, 'SUP', 'TRONG', 28, 'Giường đôi', 'Đông', 'Thành phố'), ('608', 6, 'SUP', 'TRONG', 28, '2 Giường đơn', 'Tây', 'Thành phố'),
('609', 6, 'SUP', 'TRONG', 28, 'Giường đôi', 'Nam', 'Hồ bơi'), ('610', 6, 'SUP', 'TRONG', 28, '2 Giường đơn', 'Bắc', 'Thành phố'),
('701', 7, 'SUP', 'TRONG', 28, 'Giường đôi', 'Đông', 'Thành phố'), ('702', 7, 'SUP', 'TRONG', 28, '2 Giường đơn', 'Tây', 'Thành phố'),
('703', 7, 'SUP', 'TRONG', 28, 'Giường đôi', 'Nam', 'Hồ bơi'), ('704', 7, 'SUP', 'TRONG', 28, '2 Giường đơn', 'Bắc', 'Thành phố'),
('705', 7, 'SUP', 'TRONG', 28, 'Giường đôi', 'Đông', 'Thành phố'), ('706', 7, 'SUP', 'TRONG', 28, '2 Giường đơn', 'Tây', 'Thành phố'),
('707', 7, 'DLX', 'TRONG', 36, 'Giường đôi lớn', 'Đông', 'Toàn cảnh'), ('708', 7, 'DLX', 'TRONG', 36, '2 Giường đơn', 'Tây', 'Toàn cảnh'),
('709', 7, 'DLX', 'TRONG', 36, 'Giường đôi lớn', 'Nam', 'Hồ bơi'), ('710', 7, 'DLX', 'TRONG', 36, '2 Giường đơn', 'Bắc', 'Toàn cảnh'),
('801', 8, 'DLX', 'TRONG', 36, 'Giường đôi lớn', 'Đông', 'Toàn cảnh'), ('802', 8, 'SUT', 'TRONG', 55, 'Giường đôi lớn', 'Đông Nam', 'Toàn cảnh'),
('803', 8, 'SUT', 'TRONG', 55, 'Giường đôi lớn', 'Đông', 'Toàn cảnh'), ('804', 8, 'SUT', 'TRONG', 55, 'Giường đôi lớn', 'Nam', 'Toàn cảnh'),
('805', 8, 'SUT', 'TRONG', 55, 'Giường đôi lớn', 'Tây Nam', 'Toàn cảnh'), ('806', 8, 'SUT', 'TRONG', 55, 'Giường đôi lớn', 'Đông', 'Toàn cảnh'),
('807', 8, 'SUT', 'TRONG', 55, 'Giường đôi lớn', 'Đông Nam', 'Toàn cảnh'), ('808', 8, 'SUT', 'TRONG', 55, 'Giường đôi lớn', 'Nam', 'Toàn cảnh'),
('809', 8, 'SUT', 'TRONG', 55, 'Giường đôi lớn', 'Đông', 'Toàn cảnh'), ('810', 8, 'SUT', 'TRONG', 55, 'Giường đôi lớn', 'Đông Nam', 'Toàn cảnh');

INSERT IGNORE INTO bang_gia VALUES
('BG_CUOI_TUAN', 'Phụ thu cuối tuần', 'CUOI_TUAN', '2026-01-01', '2026-12-31', NULL, 1.2),
('BG_LE_TET', 'Mùa lễ hội', 'LE', '2026-12-24', '2026-12-31', NULL, 1.5);

INSERT IGNORE INTO khach_hang VALUES
('KH01', 'Nguyễn Minh Anh', '1995-05-12', 'Nữ', '001195001122', NULL, 'Việt Nam', '0912345678', 'minhanh@gmail.com', 'Hà Nội', 'VANG', 35000000, NULL, NULL),
('KH02', 'Trần Quốc Bảo', '1990-08-20', 'Nam', '001090003344', NULL, 'Việt Nam', '0987654321', 'quocbao@gmail.com', 'TP.HCM', 'THUONG', 2000000, NULL, NULL);

INSERT IGNORE INTO dich_vu VALUES
('DV01', 'Nước suối Lavie', 'Chai', 20000, FALSE),
('DV02', 'Giặt ủi nhanh', 'Kg', 50000, FALSE),
('DV03', 'Ăn sáng Buffet', 'Suất', 150000, FALSE),
('DV04', 'Đưa đón sân bay', 'Lượt', 300000, FALSE);

INSERT IGNORE INTO khuyen_mai VALUES
('KM10', 'Giảm 10% khách hàng mới', 10.0, '2026-01-01', '2026-12-31', TRUE),
('KM20', 'Ưu đãi cuối năm 20%', 20.0, '2026-12-01', '2026-12-31', TRUE);
