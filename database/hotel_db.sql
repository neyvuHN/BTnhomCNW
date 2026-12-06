-- ============================================================================
-- CƠ SỞ DỮ LIỆU: WEBSITE QUẢN LÝ THUÊ - TRẢ PHÒNG KHÁCH SẠN (hotel_db)
-- Môi trường: MySQL / MariaDB trên XAMPP (phpMyAdmin)
-- Charset: utf8mb4_unicode_ci
-- ============================================================================

CREATE DATABASE IF NOT EXISTS hotel_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE hotel_db;

SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS reviews;
DROP TABLE IF EXISTS notifications;
DROP TABLE IF EXISTS loyalty_transactions;
DROP TABLE IF EXISTS room_maintenance_logs;
DROP TABLE IF EXISTS payments;
DROP TABLE IF EXISTS invoices;
DROP TABLE IF EXISTS stay_services;
DROP TABLE IF EXISTS services;
DROP TABLE IF EXISTS room_upgrades;
DROP TABLE IF EXISTS stays;
DROP TABLE IF EXISTS bookings;
DROP TABLE IF EXISTS system_policies;
DROP TABLE IF EXISTS rooms;
DROP TABLE IF EXISTS room_types;
DROP TABLE IF EXISTS customers;
DROP TABLE IF EXISTS users;

SET FOREIGN_KEY_CHECKS = 1;

-- ----------------------------------------------------------------------------
-- 1. Bảng tài khoản người dùng (Guest không có dòng ở đây; Customer/Staff/Admin)
-- ----------------------------------------------------------------------------
CREATE TABLE users (
  user_id    INT AUTO_INCREMENT PRIMARY KEY,
  username   VARCHAR(50)  NOT NULL UNIQUE,
  password   VARCHAR(255) NOT NULL,
  full_name  VARCHAR(100) NOT NULL,
  email      VARCHAR(100) NOT NULL UNIQUE,
  phone      VARCHAR(20)  NULL,
  role       ENUM('Customer', 'Staff', 'Admin') NOT NULL DEFAULT 'Customer',
  status     ENUM('Active', 'Locked') NOT NULL DEFAULT 'Active',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 2. Bảng hồ sơ khách hàng & thành viên thân thiết (3.5, 3.9)
--    user_id có thể NULL đối với khách đến đặt/thuê trực tiếp tại quầy
-- ----------------------------------------------------------------------------
CREATE TABLE customers (
  customer_id     INT AUTO_INCREMENT PRIMARY KEY,
  user_id         INT NULL UNIQUE,
  full_name       VARCHAR(100) NOT NULL,
  dob             DATE NULL,
  gender          VARCHAR(10) NULL,
  phone           VARCHAR(20) NOT NULL,
  email           VARCHAR(100) NULL,
  address         VARCHAR(255) NULL,
  id_number       VARCHAR(30) NULL,
  loyalty_tier    ENUM('Member', 'Silver', 'Gold', 'Platinum') NOT NULL DEFAULT 'Member',
  next_year_tier  ENUM('Member', 'Silver', 'Gold', 'Platinum') NOT NULL DEFAULT 'Member',
  annual_spending DECIMAL(15, 2) NOT NULL DEFAULT 0.00,
  spending_year   INT NOT NULL DEFAULT 2026,
  loyalty_points  INT NOT NULL DEFAULT 0,
  created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT fk_customer_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE SET NULL,
  INDEX idx_customer_phone (phone),
  INDEX idx_customer_id_number (id_number)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 3. Bảng loại phòng (3.3)
-- ----------------------------------------------------------------------------
CREATE TABLE room_types (
  room_type_id      INT AUTO_INCREMENT PRIMARY KEY,
  type_code         VARCHAR(20) NOT NULL UNIQUE,
  type_name         VARCHAR(100) NOT NULL,
  description       TEXT NULL,
  standard_capacity INT NOT NULL DEFAULT 2,
  amenities         TEXT NULL,
  base_price        DECIMAL(15, 2) NOT NULL,
  image_url         VARCHAR(255) NULL,
  is_active         TINYINT(1) NOT NULL DEFAULT 1,
  created_at        DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 4. Bảng phòng khách sạn (3.4)
-- ----------------------------------------------------------------------------
CREATE TABLE rooms (
  room_id         INT AUTO_INCREMENT PRIMARY KEY,
  room_number     VARCHAR(20) NOT NULL UNIQUE,
  room_type_id    INT NOT NULL,
  floor           INT NOT NULL DEFAULT 1,
  capacity        INT NOT NULL DEFAULT 2,
  price_per_night DECIMAL(15, 2) NOT NULL,
  status          ENUM('Available', 'Occupied', 'Cleaning', 'Maintenance') NOT NULL DEFAULT 'Available',
  description     TEXT NULL,
  is_active       TINYINT(1) NOT NULL DEFAULT 1,
  CONSTRAINT fk_room_type FOREIGN KEY (room_type_id) REFERENCES room_types(room_type_id),
  INDEX idx_room_status (status),
  INDEX idx_room_type (room_type_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 5. Bảng cấu hình chính sách đặt phòng, hủy phòng, loyalty (2.4, 3.6, 3.9)
-- ----------------------------------------------------------------------------
CREATE TABLE system_policies (
  policy_key   VARCHAR(60) PRIMARY KEY,
  policy_value VARCHAR(100) NOT NULL,
  description  VARCHAR(255) NULL,
  updated_at   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 6. Bảng đơn đặt phòng (3.6 - đặt theo loại phòng và số lượng phòng)
-- ----------------------------------------------------------------------------
CREATE TABLE bookings (
  booking_id       INT AUTO_INCREMENT PRIMARY KEY,
  booking_code     VARCHAR(20) NOT NULL UNIQUE,
  customer_id      INT NOT NULL,
  room_type_id     INT NOT NULL,
  room_quantity    INT NOT NULL DEFAULT 1,
  guest_count      INT NOT NULL DEFAULT 1,
  booking_source   ENUM('Online', 'WalkIn') NOT NULL DEFAULT 'Online',
  booking_date     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  check_in_date    DATE NOT NULL,
  check_out_date   DATE NOT NULL,
  special_requests TEXT NULL,
  estimated_total  DECIMAL(15, 2) NOT NULL DEFAULT 0.00,
  required_deposit DECIMAL(15, 2) NOT NULL DEFAULT 0.00,
  paid_deposit     DECIMAL(15, 2) NOT NULL DEFAULT 0.00,
  hold_expires_at  DATETIME NULL,
  deposit_due_at   DATETIME NULL,
  status           ENUM('Pending', 'Confirmed', 'Rejected', 'Cancelled', 'CheckedIn', 'Completed', 'NoShow', 'Expired')
                   NOT NULL DEFAULT 'Pending',
  cancel_reason    VARCHAR(255) NULL,
  cancelled_at     DATETIME NULL,
  handled_by       INT NULL,
  created_at       DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at       DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT fk_booking_customer FOREIGN KEY (customer_id) REFERENCES customers(customer_id),
  CONSTRAINT fk_booking_room_type FOREIGN KEY (room_type_id) REFERENCES room_types(room_type_id),
  CONSTRAINT fk_booking_handler FOREIGN KEY (handled_by) REFERENCES users(user_id) ON DELETE SET NULL,
  INDEX idx_booking_dates (check_in_date, check_out_date),
  INDEX idx_booking_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 7. Bảng phiếu thuê / lưu trú (3.7 - phân công phòng thực tế)
-- ----------------------------------------------------------------------------
CREATE TABLE stays (
  stay_id            INT AUTO_INCREMENT PRIMARY KEY,
  stay_code          VARCHAR(20) NOT NULL UNIQUE,
  booking_id         INT NULL,
  customer_id        INT NOT NULL,
  room_id            INT NOT NULL,
  actual_check_in    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  expected_check_out DATE NOT NULL,
  actual_check_out   DATETIME NULL,
  nightly_rate       DECIMAL(15, 2) NOT NULL,
  status             ENUM('CheckedIn', 'CheckedOut') NOT NULL DEFAULT 'CheckedIn',
  checked_in_by      INT NULL,
  checked_out_by     INT NULL,
  notes              TEXT NULL,
  CONSTRAINT fk_stay_booking FOREIGN KEY (booking_id) REFERENCES bookings(booking_id) ON DELETE SET NULL,
  CONSTRAINT fk_stay_customer FOREIGN KEY (customer_id) REFERENCES customers(customer_id),
  CONSTRAINT fk_stay_room FOREIGN KEY (room_id) REFERENCES rooms(room_id),
  CONSTRAINT fk_stay_checkin_user FOREIGN KEY (checked_in_by) REFERENCES users(user_id) ON DELETE SET NULL,
  CONSTRAINT fk_stay_checkout_user FOREIGN KEY (checked_out_by) REFERENCES users(user_id) ON DELETE SET NULL,
  INDEX idx_stay_status (status),
  INDEX idx_stay_room_dates (room_id, actual_check_in, expected_check_out)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 8. Bảng lịch sử nâng cấp / đổi phòng (3.7 - B7)
-- ----------------------------------------------------------------------------
CREATE TABLE room_upgrades (
  upgrade_id       INT AUTO_INCREMENT PRIMARY KEY,
  stay_id          INT NOT NULL,
  old_room_id      INT NOT NULL,
  new_room_id      INT NOT NULL,
  changed_at       DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  reason           VARCHAR(255) NULL,
  price_difference DECIMAL(15, 2) NOT NULL DEFAULT 0.00,
  handled_by       INT NULL,
  CONSTRAINT fk_upgrade_stay FOREIGN KEY (stay_id) REFERENCES stays(stay_id),
  CONSTRAINT fk_upgrade_old_room FOREIGN KEY (old_room_id) REFERENCES rooms(room_id),
  CONSTRAINT fk_upgrade_new_room FOREIGN KEY (new_room_id) REFERENCES rooms(room_id),
  CONSTRAINT fk_upgrade_user FOREIGN KEY (handled_by) REFERENCES users(user_id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 9. Bảng danh mục dịch vụ phát sinh (3.8 - A3)
-- ----------------------------------------------------------------------------
CREATE TABLE services (
  service_id   INT AUTO_INCREMENT PRIMARY KEY,
  service_code VARCHAR(20) NOT NULL UNIQUE,
  service_name VARCHAR(100) NOT NULL,
  description  TEXT NULL,
  unit_price   DECIMAL(15, 2) NOT NULL,
  is_active    TINYINT(1) NOT NULL DEFAULT 1
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 10. Bảng dịch vụ phát sinh trong thời gian lưu trú (3.8 - A3)
-- ----------------------------------------------------------------------------
CREATE TABLE stay_services (
  stay_service_id INT AUTO_INCREMENT PRIMARY KEY,
  stay_id         INT NOT NULL,
  service_id      INT NOT NULL,
  quantity        INT NOT NULL DEFAULT 1,
  unit_price      DECIMAL(15, 2) NOT NULL,
  total_price     DECIMAL(15, 2) NOT NULL,
  used_at         DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  recorded_by     INT NULL,
  notes           VARCHAR(255) NULL,
  CONSTRAINT fk_stay_service_stay FOREIGN KEY (stay_id) REFERENCES stays(stay_id),
  CONSTRAINT fk_stay_service_service FOREIGN KEY (service_id) REFERENCES services(service_id),
  CONSTRAINT fk_stay_service_user FOREIGN KEY (recorded_by) REFERENCES users(user_id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 11. Bảng hóa đơn (3.8 - tách trạng thái lưu trú và trạng thái thanh toán)
-- ----------------------------------------------------------------------------
CREATE TABLE invoices (
  invoice_id             INT AUTO_INCREMENT PRIMARY KEY,
  invoice_code           VARCHAR(20) NOT NULL UNIQUE,
  stay_id                INT NULL,
  booking_id             INT NULL,
  customer_id            INT NOT NULL,
  room_charge            DECIMAL(15, 2) NOT NULL DEFAULT 0.00,
  service_charge         DECIMAL(15, 2) NOT NULL DEFAULT 0.00,
  upgrade_charge         DECIMAL(15, 2) NOT NULL DEFAULT 0.00,
  surcharge              DECIMAL(15, 2) NOT NULL DEFAULT 0.00,
  tier_discount_amount   DECIMAL(15, 2) NOT NULL DEFAULT 0.00,
  points_used            INT NOT NULL DEFAULT 0,
  points_discount_amount DECIMAL(15, 2) NOT NULL DEFAULT 0.00,
  deposit_deducted       DECIMAL(15, 2) NOT NULL DEFAULT 0.00,
  previous_paid_amount   DECIMAL(15, 2) NOT NULL DEFAULT 0.00,
  total_amount           DECIMAL(15, 2) NOT NULL DEFAULT 0.00,
  final_payable          DECIMAL(15, 2) NOT NULL DEFAULT 0.00,
  paid_amount            DECIMAL(15, 2) NOT NULL DEFAULT 0.00,
  payment_status         ENUM('Unpaid', 'PartiallyPaid', 'Paid', 'Refunded') NOT NULL DEFAULT 'Unpaid',
  issued_at              DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  created_by             INT NULL,
  notes                  TEXT NULL,
  CONSTRAINT fk_invoice_stay FOREIGN KEY (stay_id) REFERENCES stays(stay_id) ON DELETE SET NULL,
  CONSTRAINT fk_invoice_booking FOREIGN KEY (booking_id) REFERENCES bookings(booking_id) ON DELETE SET NULL,
  CONSTRAINT fk_invoice_customer FOREIGN KEY (customer_id) REFERENCES customers(customer_id),
  CONSTRAINT fk_invoice_user FOREIGN KEY (created_by) REFERENCES users(user_id) ON DELETE SET NULL,
  INDEX idx_invoice_status (payment_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 12. Bảng giao dịch thanh toán / đặt cọc / hoàn tiền (3.6, 3.8 - A1)
-- ----------------------------------------------------------------------------
CREATE TABLE payments (
  payment_id       INT AUTO_INCREMENT PRIMARY KEY,
  payment_code     VARCHAR(20) NOT NULL UNIQUE,
  booking_id       INT NULL,
  invoice_id       INT NULL,
  customer_id      INT NOT NULL,
  transaction_type ENUM('Deposit', 'Payment', 'Refund') NOT NULL,
  amount           DECIMAL(15, 2) NOT NULL,
  payment_method   ENUM('Cash', 'BankTransfer', 'Card', 'EWallet') NOT NULL DEFAULT 'Cash',
  payment_time     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  status           ENUM('Pending', 'Completed', 'Failed', 'Cancelled') NOT NULL DEFAULT 'Completed',
  reference_code   VARCHAR(50) NULL,
  notes            VARCHAR(255) NULL,
  confirmed_by     INT NULL,
  CONSTRAINT fk_payment_booking FOREIGN KEY (booking_id) REFERENCES bookings(booking_id) ON DELETE SET NULL,
  CONSTRAINT fk_payment_invoice FOREIGN KEY (invoice_id) REFERENCES invoices(invoice_id) ON DELETE SET NULL,
  CONSTRAINT fk_payment_customer FOREIGN KEY (customer_id) REFERENCES customers(customer_id),
  CONSTRAINT fk_payment_user FOREIGN KEY (confirmed_by) REFERENCES users(user_id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 13. Bảng lịch sử vệ sinh và bảo trì phòng (3.8 - A2)
-- ----------------------------------------------------------------------------
CREATE TABLE room_maintenance_logs (
  log_id            INT AUTO_INCREMENT PRIMARY KEY,
  room_id           INT NOT NULL,
  stay_id           INT NULL,
  task_type         ENUM('Cleaning', 'Maintenance') NOT NULL,
  issue_description TEXT NULL,
  status            ENUM('Pending', 'InProgress', 'Completed') NOT NULL DEFAULT 'Pending',
  reported_by       INT NULL,
  assigned_to       INT NULL,
  created_at        DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  started_at        DATETIME NULL,
  completed_at      DATETIME NULL,
  notes             TEXT NULL,
  CONSTRAINT fk_maint_room FOREIGN KEY (room_id) REFERENCES rooms(room_id),
  CONSTRAINT fk_maint_stay FOREIGN KEY (stay_id) REFERENCES stays(stay_id) ON DELETE SET NULL,
  CONSTRAINT fk_maint_reporter FOREIGN KEY (reported_by) REFERENCES users(user_id) ON DELETE SET NULL,
  CONSTRAINT fk_maint_assignee FOREIGN KEY (assigned_to) REFERENCES users(user_id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 14. Bảng lịch sử tích điểm và đổi điểm thành viên (3.9)
-- ----------------------------------------------------------------------------
CREATE TABLE loyalty_transactions (
  transaction_id   INT AUTO_INCREMENT PRIMARY KEY,
  customer_id      INT NOT NULL,
  invoice_id       INT NULL,
  points_change    INT NOT NULL,
  transaction_type ENUM('Earn', 'Redeem', 'Adjust') NOT NULL,
  description      VARCHAR(255) NULL,
  created_at       DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_loyalty_customer FOREIGN KEY (customer_id) REFERENCES customers(customer_id),
  CONSTRAINT fk_loyalty_invoice FOREIGN KEY (invoice_id) REFERENCES invoices(invoice_id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 15. Bảng thông báo nội bộ cho khách hàng (3.10 - A4)
-- ----------------------------------------------------------------------------
CREATE TABLE notifications (
  notification_id    INT AUTO_INCREMENT PRIMARY KEY,
  user_id            INT NOT NULL,
  notification_type  ENUM('Booking', 'Deposit', 'CheckIn', 'Cancellation', 'Loyalty', 'System') NOT NULL,
  title              VARCHAR(150) NOT NULL,
  content            TEXT NOT NULL,
  related_booking_id INT NULL,
  is_read            TINYINT(1) NOT NULL DEFAULT 0,
  created_at         DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_notif_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
  CONSTRAINT fk_notif_booking FOREIGN KEY (related_booking_id) REFERENCES bookings(booking_id) ON DELETE SET NULL,
  INDEX idx_notif_user_read (user_id, is_read)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 16. Bảng đánh giá và phản hồi sau lưu trú (3.13 - B9)
--     UNIQUE(stay_id) đảm bảo mỗi lượt lưu trú chỉ đánh giá 1 lần
-- ----------------------------------------------------------------------------
CREATE TABLE reviews (
  review_id   INT AUTO_INCREMENT PRIMARY KEY,
  stay_id     INT NOT NULL UNIQUE,
  customer_id INT NOT NULL,
  rating      TINYINT NOT NULL,
  comment     TEXT NULL,
  staff_reply TEXT NULL,
  replied_by  INT NULL,
  replied_at  DATETIME NULL,
  status      ENUM('Visible', 'Hidden') NOT NULL DEFAULT 'Visible',
  created_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_review_stay FOREIGN KEY (stay_id) REFERENCES stays(stay_id),
  CONSTRAINT fk_review_customer FOREIGN KEY (customer_id) REFERENCES customers(customer_id),
  CONSTRAINT fk_review_replier FOREIGN KEY (replied_by) REFERENCES users(user_id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- DỮ LIỆU MẪU BAN ĐẦU (SEED DATA)
-- ============================================================================

-- Tài khoản mẫu (password mẫu '123456' để dễ test ở giai đoạn phát triển)
INSERT INTO users (username, password, full_name, email, phone, role, status) VALUES
  ('admin',   '123456', 'Quản trị viên Hệ thống', 'admin@hotel.local',   '0901000001', 'Admin',    'Active'),
  ('staff1',  '123456', 'Trần Minh Lễ Tân',       'staff1@hotel.local',  '0901000002', 'Staff',    'Active'),
  ('khach1',  '123456', 'Nguyễn Văn An',          'an.nguyen@gmail.com', '0912345678', 'Customer', 'Active'),
  ('khach2',  '123456', 'Lê Thị Bình',            'binh.le@gmail.com',   '0987654321', 'Customer', 'Active');

-- Hồ sơ khách hàng mẫu (bao gồm khách online liên kết user và khách tại quầy)
INSERT INTO customers (user_id, full_name, dob, gender, phone, email, address, id_number, loyalty_tier, next_year_tier, annual_spending, spending_year, loyalty_points) VALUES
  (3,    'Nguyễn Văn An', '1998-05-12', 'Nam', '0912345678', 'an.nguyen@gmail.com', '123 Lê Lợi, Q1, TP.HCM',   '079098001234', 'Silver', 'Silver', 6500000.00, 2026, 450),
  (4,    'Lê Thị Bình',   '2000-09-20', 'Nữ',  '0987654321', 'binh.le@gmail.com',   '45 Nguyễn Huệ, Huế',       '046200005678', 'Member', 'Member', 1200000.00, 2026, 120),
  (NULL, 'Phạm Quốc Bảo', '1992-01-15', 'Nam', '0933445566', 'bao.pham@yahoo.com',  '88 Trần Phú, Nha Trang',   '056092009988', 'Member', 'Member', 0.00,       2026, 0);

-- Loại phòng mẫu
INSERT INTO room_types (type_code, type_name, description, standard_capacity, amenities, base_price, image_url, is_active) VALUES
  ('STD', 'Phòng Tiêu Chuẩn (Standard)', 'Phòng gọn gàng đầy đủ tiện nghi cơ bản cho 1-2 khách.', 2, 'Wifi, Điều hòa, TV, Máy sấy tóc', 500000.00, NULL, 1),
  ('DLX', 'Phòng Cao Cấp (Deluxe)',      'Phòng rộng rãi có ban công view thành phố.',              2, 'Wifi, Điều hòa, Smart TV, Minibar, Ban công, Bồn tắm', 900000.00, NULL, 1),
  ('FAM', 'Phòng Gia Đình (Family)',     'Phòng 2 giường lớn phù hợp gia đình hoặc nhóm bạn.',     4, 'Wifi, Điều hòa, 2 Smart TV, Minibar, Bếp mini', 1400000.00, NULL, 1),
  ('SUT', 'Phòng Hạng Sang (Suite)',     'Phòng VIP phòng khách riêng, view toàn cảnh.',           3, 'Wifi, Điều hòa, Smart TV, Minibar, Bồn tắm jacuzzi, Ăn sáng miễn phí', 2200000.00, NULL, 1);

-- Phòng khách sạn mẫu
INSERT INTO rooms (room_number, room_type_id, floor, capacity, price_per_night, status, description, is_active) VALUES
  ('101', 1, 1, 2, 500000.00,  'Available',   'Tầng 1 hướng sân vườn', 1),
  ('102', 1, 1, 2, 500000.00,  'Occupied',    'Tầng 1 hướng sân vườn', 1),
  ('103', 1, 1, 2, 500000.00,  'Cleaning',    'Tầng 1 gần thang máy',  1),
  ('201', 2, 2, 2, 900000.00,  'Available',   'Tầng 2 ban công phố',   1),
  ('202', 2, 2, 2, 900000.00,  'Available',   'Tầng 2 ban công phố',   1),
  ('203', 2, 2, 2, 900000.00,  'Maintenance', 'Đang bảo trì điều hòa', 1),
  ('301', 3, 3, 4, 1400000.00, 'Available',   'Tầng 3 phòng góc rộng', 1),
  ('302', 3, 3, 4, 1400000.00, 'Available',   'Tầng 3 phòng gia đình', 1),
  ('401', 4, 4, 3, 2200000.00, 'Available',   'Tầng 4 Suite VIP',      1);

-- Chính sách hệ thống mặc định theo đặc tả (3.6 & 3.9)
INSERT INTO system_policies (policy_key, policy_value, description) VALUES
  ('pending_hold_minutes',         '15',       'Thời hạn tạm giữ đơn Pending (phút)'),
  ('deposit_rate',                 '0.20',     'Tỷ lệ đặt cọc mặc định (20% tổng tiền phòng dự kiến)'),
  ('deposit_payment_hours',        '24',       'Thời hạn thanh toán tiền cọc sau khi xác nhận (giờ)'),
  ('cancel_full_refund_days',      '3',        'Số ngày trước check-in được hoàn 100% tiền cọc'),
  ('cancel_half_refund_days',      '1',        'Số ngày tối thiểu trước check-in được hoàn 50% tiền cọc'),
  ('noshow_wait_hours',            '6',        'Số giờ chờ nhận phòng trước khi xử lý NoShow'),
  ('loyalty_earn_vnd_per_point',   '10000',    'Chi tiêu thực tế (VNĐ) để tích 1 điểm'),
  ('loyalty_redeem_points',        '100',      'Số điểm quy đổi 1 lần'),
  ('loyalty_redeem_vnd',           '10000',    'Giá trị giảm giá (VNĐ) tương ứng mỗi lần đổi điểm'),
  ('loyalty_max_room_discount_rate','0.10',    'Tỷ lệ giảm tối đa từ điểm trên tiền phòng (10%)'),
  ('tier_silver_min_spending',     '5000000',  'Ngưỡng chi tiêu năm đạt hạng Silver'),
  ('tier_silver_discount_rate',    '0.05',     'Ưu đãi giảm giá hạng Silver (5%)'),
  ('tier_gold_min_spending',       '15000000', 'Ngưỡng chi tiêu năm đạt hạng Gold'),
  ('tier_gold_discount_rate',      '0.07',     'Ưu đãi giảm giá hạng Gold (7%)'),
  ('tier_platinum_min_spending',   '30000000', 'Ngưỡng chi tiêu năm đạt hạng Platinum'),
  ('tier_platinum_discount_rate',  '0.10',     'Ưu đãi giảm giá hạng Platinum (10%)');

-- Dịch vụ phát sinh mẫu (3.8 - A3)
INSERT INTO services (service_code, service_name, description, unit_price, is_active) VALUES
  ('DV_GIAT',  'Giặt ủi quần áo',        'Giặt ủi nhanh theo kg/lượt',        60000.00,  1),
  ('DV_ANSANG','Ăn sáng Buffet',         'Suất ăn sáng tại nhà hàng tầng 1', 120000.00, 1),
  ('DV_NUOC',  'Nước suối & Minibar',    'Combo đồ uống minibar trong phòng', 50000.00,  1),
  ('DV_XE',    'Thuê xe máy theo ngày',  'Thuê xe máy di chuyển trong ngày', 150000.00, 1),
  ('DV_SANBAY','Đưa đón sân bay',        'Xe 4 chỗ đưa hoặc đón sân bay',    300000.00, 1);

-- Dữ liệu đặt phòng / lưu trú / thông báo mẫu để test ngay
INSERT INTO bookings (booking_code, customer_id, room_type_id, room_quantity, guest_count, booking_source, check_in_date, check_out_date, special_requests, estimated_total, required_deposit, paid_deposit, status, handled_by) VALUES
  ('BK20261201', 1, 1, 1, 2, 'Online', '2026-12-05', '2026-12-07', 'Phòng yên tĩnh', 1000000.00, 200000.00, 200000.00, 'CheckedIn', 2),
  ('BK20261202', 2, 2, 1, 2, 'Online', '2026-12-10', '2026-12-12', 'Tầng cao',       1800000.00, 360000.00, 0.00,      'Pending',   NULL);

INSERT INTO stays (stay_code, booking_id, customer_id, room_id, actual_check_in, expected_check_out, nightly_rate, status, checked_in_by, notes) VALUES
  ('ST20261201', 1, 1, 2, '2026-12-05 14:00:00', '2026-12-07', 500000.00, 'CheckedIn', 2, 'Khách nhận phòng đúng giờ');

INSERT INTO stay_services (stay_id, service_id, quantity, unit_price, total_price, recorded_by, notes) VALUES
  (1, 2, 2, 120000.00, 240000.00, 2, '2 suất ăn sáng ngày 06/12');

INSERT INTO payments (payment_code, booking_id, invoice_id, customer_id, transaction_type, amount, payment_method, status, reference_code, notes, confirmed_by) VALUES
  ('PM20261201', 1, NULL, 1, 'Deposit', 200000.00, 'BankTransfer', 'Completed', 'VCB123456', 'Tiền cọc 20% đơn BK20261201', 2);

INSERT INTO room_maintenance_logs (room_id, task_type, issue_description, status, reported_by, assigned_to, notes) VALUES
  (3, 'Cleaning',    'Dọn dẹp phòng sau khi khách trả phòng', 'Pending',    2, 2, 'Ưu tiên trước 14h'),
  (6, 'Maintenance', 'Điều hòa không mát, cần kiểm tra gas',  'InProgress', 2, 1, 'Đã gọi kỹ thuật');

INSERT INTO notifications (user_id, notification_type, title, content, related_booking_id, is_read) VALUES
  (3, 'Booking', 'Đặt phòng thành công', 'Đơn đặt phòng BK20261201 đã được nhận phòng tại phòng 102.', 1, 0),
  (4, 'Booking', 'Đơn đặt phòng đang chờ xác nhận', 'Đơn BK20261202 đang chờ lễ tân xác nhận trong 15 phút.', 2, 0);
