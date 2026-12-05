-- File SQL mau de test JSPTemplate tren XAMPP (phpMyAdmin)
-- Khi di thi: doi ten database, ten bang, ten cot theo de bai

CREATE DATABASE IF NOT EXISTS template_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE template_db;

-- 1. Bang dang nhap
CREATE TABLE IF NOT EXISTS users (
  username VARCHAR(50) PRIMARY KEY,
  password VARCHAR(100) NOT NULL,
  fullname VARCHAR(100) NOT NULL,
  role VARCHAR(20) NOT NULL DEFAULT 'user'
);

INSERT INTO users (username, password, fullname, role) VALUES
  ('admin', '123', 'Quản trị viên', 'admin'),
  ('user1', '123', 'Nguyễn Văn A', 'user');

-- 2. Bang cha (VD: Khoa / LoaiDuAn / DanhMuc)
CREATE TABLE IF NOT EXISTS category (
  id VARCHAR(20) PRIMARY KEY,
  name VARCHAR(100) NOT NULL
);

INSERT INTO category (id, name) VALUES
  ('CNTT', 'Khoa Công nghệ thông tin'),
  ('TOAN', 'Khoa Toán'),
  ('HOA', 'Khoa Hóa');

-- 3. Bang chinh (VD: SinhVien / DuAn / SanPham)
CREATE TABLE IF NOT EXISTS item (
  id VARCHAR(20) PRIMARY KEY,
  name VARCHAR(100) NOT NULL,
  gender VARCHAR(10) NOT NULL,
  created_date DATE NOT NULL,
  amount DECIMAL(15, 2) NOT NULL DEFAULT 0,
  category_id VARCHAR(20) NOT NULL,
  CONSTRAINT fk_item_category FOREIGN KEY (category_id) REFERENCES category(id)
);

INSERT INTO item (id, name, gender, created_date, amount, category_id) VALUES
  ('SV001', 'Lý Lê Bằng', 'Nam', '2026-01-10', 1500000, 'TOAN'),
  ('SV002', 'Nguyễn Thị Hoa', 'Nữ', '2026-02-15', 2500000, 'CNTT'),
  ('SV003', 'Trần Văn Long', 'Nam', '2026-03-01', 1800000, 'CNTT'),
  ('SV004', 'Lê Lan Anh', 'Nữ', '2026-03-20', 1200000, 'HOA');
