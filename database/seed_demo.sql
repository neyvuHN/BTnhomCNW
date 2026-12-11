-- ============================================================================
-- DỮ LIỆU DEMO ĐẦY ĐỦ CHỨC NĂNG (IMPORT BỔ SUNG VÀO hotel_db ĐANG CÓ)
-- Cách dùng:
--   1. Đảm bảo đã chạy database/hotel_db.sql trước đó.
--   2. Trong phpMyAdmin, chọn database `hotel_db` -> Import -> chọn file này.
--   3. Hoặc chạy CLI: mysql -u root -p hotel_db < database/seed_demo.sql
-- Lưu ý:
--   - Không DROP/CREATE database hay xóa dữ liệu cũ.
--   - Dùng mã DEMO riêng + biến @id để tránh trùng khóa và lệch AUTO_INCREMENT.
--   - Dùng CURDATE() / NOW() để lịch phòng, check-in hôm nay & báo cáo luôn mới.
-- ============================================================================

USE hotel_db;
SET NAMES utf8mb4;

-- ----------------------------------------------------------------------------
-- 1. TÀI KHOẢN BỔ SUNG (mật khẩu đều là '123456')
--    Bổ sung Staff thứ 2, Customer Gold/Platinum và 1 tài khoản bị Locked
-- ----------------------------------------------------------------------------
INSERT IGNORE INTO users (username, password, full_name, email, phone, role, status) VALUES
  ('staff2', '123456', 'Phạm Thu Hà',     'staff2@hotel.local',    '0901000003', 'Staff',    'Active'),
  ('khach3', '123456', 'Hoàng Minh Tuấn', 'tuan.hoang@gmail.com',  '0913555666', 'Customer', 'Active'),
  ('khach4', '123456', 'Đỗ Ngọc Lan',     'lan.do@gmail.com',      '0914777888', 'Customer', 'Active'),
  ('khach5', '123456', 'Vũ Văn Hùng',     'hung.vu@gmail.com',     '0915999000', 'Customer', 'Locked');

SET @u_admin  = (SELECT user_id FROM users WHERE username = 'admin'  LIMIT 1);
SET @u_staff1 = (SELECT user_id FROM users WHERE username = 'staff1' LIMIT 1);
SET @u_staff2 = (SELECT user_id FROM users WHERE username = 'staff2' LIMIT 1);
SET @u_k1     = (SELECT user_id FROM users WHERE username = 'khach1' LIMIT 1);
SET @u_k2     = (SELECT user_id FROM users WHERE username = 'khach2' LIMIT 1);
SET @u_k3     = (SELECT user_id FROM users WHERE username = 'khach3' LIMIT 1);
SET @u_k4     = (SELECT user_id FROM users WHERE username = 'khach4' LIMIT 1);
SET @u_k5     = (SELECT user_id FROM users WHERE username = 'khach5' LIMIT 1);

-- ----------------------------------------------------------------------------
-- 2. HỒ SƠ KHÁCH HÀNG (đủ 4 hạng Member / Silver / Gold / Platinum + WalkIn)
-- ----------------------------------------------------------------------------
INSERT IGNORE INTO customers (user_id, full_name, dob, gender, phone, email, address, id_number, loyalty_tier, next_year_tier, annual_spending, spending_year, loyalty_points) VALUES
  (@u_k3, 'Hoàng Minh Tuấn', '1995-03-22', 'Nam', '0913555666', 'tuan.hoang@gmail.com', '25 Hai Bà Trưng, Hà Nội', '001095003344', 'Gold',     'Gold',     18500000.00, YEAR(CURDATE()), 1250),
  (@u_k4, 'Đỗ Ngọc Lan',     '1990-11-08', 'Nữ',  '0914777888', 'lan.do@gmail.com',     '12 Nguyễn Đình Chiểu, Q3, TP.HCM', '079190007788', 'Platinum', 'Platinum', 36000000.00, YEAR(CURDATE()), 2800),
  (@u_k5, 'Vũ Văn Hùng',     '1999-07-14', 'Nam', '0915999000', 'hung.vu@gmail.com',    '70 Cầu Giấy, Hà Nội',    '001099001122', 'Member',   'Member',     500000.00, YEAR(CURDATE()),   50);

-- Khách Walk-in không có tài khoản online (tránh chèn trùng theo SĐT)
INSERT INTO customers (user_id, full_name, dob, gender, phone, email, address, id_number, loyalty_tier, next_year_tier, annual_spending, spending_year, loyalty_points)
SELECT NULL, 'Trần Thị Mai', '1993-08-19', 'Nữ', '0944112233', 'mai.tran@gmail.com', '19 Bạch Đằng, Đà Nẵng', '048193004455', 'Member', 'Member', 0.00, YEAR(CURDATE()), 0
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM customers WHERE phone = '0944112233');

INSERT INTO customers (user_id, full_name, dob, gender, phone, email, address, id_number, loyalty_tier, next_year_tier, annual_spending, spending_year, loyalty_points)
SELECT NULL, 'Lý Quốc Khánh', '1988-12-02', 'Nam', '0966889900', 'khanh.ly@yahoo.com', '102 Hùng Vương, Cần Thơ', '092088006677', 'Silver', 'Silver', 7200000.00, YEAR(CURDATE()), 320
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM customers WHERE phone = '0966889900');

SET @c_k1    = (SELECT customer_id FROM customers WHERE user_id = @u_k1 LIMIT 1);
SET @c_k2    = (SELECT customer_id FROM customers WHERE user_id = @u_k2 LIMIT 1);
SET @c_k3    = (SELECT customer_id FROM customers WHERE user_id = @u_k3 LIMIT 1);
SET @c_k4    = (SELECT customer_id FROM customers WHERE user_id = @u_k4 LIMIT 1);
SET @c_bao   = (SELECT customer_id FROM customers WHERE phone = '0933445566' LIMIT 1);
SET @c_mai   = (SELECT customer_id FROM customers WHERE phone = '0944112233' LIMIT 1);
SET @c_khanh = (SELECT customer_id FROM customers WHERE phone = '0966889900' LIMIT 1);

SET @rt_std = (SELECT room_type_id FROM room_types WHERE type_code = 'STD' LIMIT 1);
SET @rt_dlx = (SELECT room_type_id FROM room_types WHERE type_code = 'DLX' LIMIT 1);
SET @rt_fam = (SELECT room_type_id FROM room_types WHERE type_code = 'FAM' LIMIT 1);
SET @rt_sut = (SELECT room_type_id FROM room_types WHERE type_code = 'SUT' LIMIT 1);

-- ----------------------------------------------------------------------------
-- 3. PHÒNG BỔ SUNG (để đủ phòng cho đặt nhiều phòng, lịch & các trạng thái)
-- ----------------------------------------------------------------------------
INSERT IGNORE INTO rooms (room_number, room_type_id, floor, capacity, price_per_night, status, description, is_active) VALUES
  ('104', @rt_std, 1, 2,  500000.00, 'Available', 'Tầng 1 cửa sổ thoáng',        1),
  ('204', @rt_dlx, 2, 2,  900000.00, 'Occupied',  'Tầng 2 ban công view phố',    1),
  ('303', @rt_fam, 3, 4, 1400000.00, 'Occupied',  'Tầng 3 phòng gia đình lớn',   1),
  ('402', @rt_sut, 4, 3, 2200000.00, 'Cleaning',  'Tầng 4 Suite vừa trả phòng',  1),
  ('403', @rt_sut, 4, 3, 2200000.00, 'Available', 'Tầng 4 Suite view toàn cảnh', 1);

-- Đảm bảo trạng thái các phòng gắn stay đang ở khớp với dữ liệu demo
UPDATE rooms SET status = 'Occupied' WHERE room_number IN ('204', '303');
UPDATE rooms SET status = 'Cleaning' WHERE room_number = '402';

SET @r_101 = (SELECT room_id FROM rooms WHERE room_number = '101' LIMIT 1);
SET @r_104 = (SELECT room_id FROM rooms WHERE room_number = '104' LIMIT 1);
SET @r_201 = (SELECT room_id FROM rooms WHERE room_number = '201' LIMIT 1);
SET @r_203 = (SELECT room_id FROM rooms WHERE room_number = '203' LIMIT 1);
SET @r_204 = (SELECT room_id FROM rooms WHERE room_number = '204' LIMIT 1);
SET @r_301 = (SELECT room_id FROM rooms WHERE room_number = '301' LIMIT 1);
SET @r_302 = (SELECT room_id FROM rooms WHERE room_number = '302' LIMIT 1);
SET @r_303 = (SELECT room_id FROM rooms WHERE room_number = '303' LIMIT 1);
SET @r_401 = (SELECT room_id FROM rooms WHERE room_number = '401' LIMIT 1);
SET @r_402 = (SELECT room_id FROM rooms WHERE room_number = '402' LIMIT 1);

-- ----------------------------------------------------------------------------
-- 4. ĐƠN ĐẶT PHÒNG (đủ 8 trạng thái + Online/WalkIn + đặt nhiều phòng)
-- ----------------------------------------------------------------------------
INSERT IGNORE INTO bookings (booking_code, customer_id, room_type_id, room_quantity, guest_count, booking_source, booking_date, check_in_date, check_out_date, special_requests, estimated_total, required_deposit, paid_deposit, hold_expires_at, deposit_due_at, status, cancel_reason, cancelled_at, handled_by) VALUES
  -- Pending còn hạn giữ chỗ (Staff có thể duyệt/từ chối ngay)
  ('BKDEMO01', @c_k2, @rt_dlx, 1, 2, 'Online', NOW(),
   DATE_ADD(CURDATE(), INTERVAL 3 DAY), DATE_ADD(CURDATE(), INTERVAL 5 DAY),
   'Nhận phòng sau 15h', 1800000.00, 360000.00, 0.00,
   DATE_ADD(NOW(), INTERVAL 12 MINUTE), NULL, 'Pending', NULL, NULL, NULL),

  -- Confirmed đã cọc, check-in HÔM NAY (Staff test Check-in ngay)
  ('BKDEMO02', @c_k3, @rt_sut, 1, 2, 'Online', DATE_SUB(NOW(), INTERVAL 2 DAY),
   CURDATE(), DATE_ADD(CURDATE(), INTERVAL 2 DAY),
   'Chuẩn bị hoa tươi kỷ niệm', 4400000.00, 880000.00, 880000.00,
   NULL, NULL, 'Confirmed', NULL, NULL, @u_staff1),

  -- Confirmed đặt 2 phòng Family, chưa đóng cọc (test nhắc/thu cọc)
  ('BKDEMO03', @c_k4, @rt_fam, 2, 6, 'Online', DATE_SUB(NOW(), INTERVAL 2 HOUR),
   DATE_ADD(CURDATE(), INTERVAL 1 DAY), DATE_ADD(CURDATE(), INTERVAL 4 DAY),
   'Xếp 2 phòng cạnh nhau cho gia đình', 8400000.00, 1680000.00, 0.00,
   NULL, DATE_ADD(NOW(), INTERVAL 22 HOUR), 'Confirmed', NULL, NULL, @u_staff2),

  -- CheckedIn (đang lưu trú tại phòng 204)
  ('BKDEMO04', @c_k3, @rt_dlx, 1, 2, 'Online', DATE_SUB(NOW(), INTERVAL 4 DAY),
   DATE_SUB(CURDATE(), INTERVAL 1 DAY), DATE_ADD(CURDATE(), INTERVAL 2 DAY),
   'Thêm 1 gối mềm', 2700000.00, 540000.00, 540000.00,
   NULL, NULL, 'CheckedIn', NULL, NULL, @u_staff1),

  -- Completed (-10 -> -7 ngày)
  ('BKDEMO05', @c_k4, @rt_fam, 1, 3, 'Online', DATE_SUB(NOW(), INTERVAL 15 DAY),
   DATE_SUB(CURDATE(), INTERVAL 10 DAY), DATE_SUB(CURDATE(), INTERVAL 7 DAY),
   'Có nhu cầu nâng hạng Suite nếu còn phòng', 4200000.00, 840000.00, 840000.00,
   NULL, NULL, 'Completed', NULL, NULL, @u_staff1),

  -- Completed tháng trước (-35 -> -32 ngày)
  ('BKDEMO06', @c_k1, @rt_dlx, 1, 2, 'Online', DATE_SUB(NOW(), INTERVAL 40 DAY),
   DATE_SUB(CURDATE(), INTERVAL 35 DAY), DATE_SUB(CURDATE(), INTERVAL 32 DAY),
   'Phòng gần thang máy', 2700000.00, 540000.00, 540000.00,
   NULL, NULL, 'Completed', NULL, NULL, @u_staff2),

  -- Completed 2 tháng trước (-65 -> -62 ngày)
  ('BKDEMO07', @c_k3, @rt_fam, 1, 4, 'Online', DATE_SUB(NOW(), INTERVAL 70 DAY),
   DATE_SUB(CURDATE(), INTERVAL 65 DAY), DATE_SUB(CURDATE(), INTERVAL 62 DAY),
   NULL, 4200000.00, 840000.00, 840000.00,
   NULL, NULL, 'Completed', NULL, NULL, @u_staff1),

  -- Cancelled (khách hủy sớm, được hoàn 100% cọc)
  ('BKDEMO08', @c_k2, @rt_dlx, 1, 2, 'Online', DATE_SUB(NOW(), INTERVAL 3 DAY),
   DATE_ADD(CURDATE(), INTERVAL 6 DAY), DATE_ADD(CURDATE(), INTERVAL 8 DAY),
   NULL, 1800000.00, 360000.00, 360000.00,
   NULL, NULL, 'Cancelled', 'Thay đổi lịch trình công tác', DATE_SUB(NOW(), INTERVAL 1 DAY), @u_staff1),

  -- Rejected (lễ tân từ chối)
  ('BKDEMO09', @c_k1, @rt_sut, 1, 2, 'Online', DATE_SUB(NOW(), INTERVAL 2 DAY),
   DATE_ADD(CURDATE(), INTERVAL 10 DAY), DATE_ADD(CURDATE(), INTERVAL 12 DAY),
   NULL, 4400000.00, 880000.00, 0.00,
   NULL, NULL, 'Rejected', 'Hạng Suite đã kín lịch bảo trì định kỳ', NULL, @u_staff2),

  -- NoShow (khách không đến nhận phòng)
  ('BKDEMO10', @c_k2, @rt_std, 1, 1, 'Online', DATE_SUB(NOW(), INTERVAL 5 DAY),
   DATE_SUB(CURDATE(), INTERVAL 2 DAY), CURDATE(),
   NULL, 1000000.00, 200000.00, 200000.00,
   NULL, NULL, 'NoShow', 'Quá giờ chờ nhận phòng 6 tiếng không liên lạc được', NULL, @u_staff1),

  -- Expired (hết hạn giữ chỗ Pending)
  ('BKDEMO11', @c_k1, @rt_std, 1, 2, 'Online', DATE_SUB(NOW(), INTERVAL 2 DAY),
   DATE_ADD(CURDATE(), INTERVAL 2 DAY), DATE_ADD(CURDATE(), INTERVAL 4 DAY),
   NULL, 1000000.00, 200000.00, 0.00,
   DATE_SUB(NOW(), INTERVAL 1 DAY), NULL, 'Expired', 'Hết thời hạn tạm giữ 15 phút', NULL, NULL),

  -- Completed nguồn WalkIn (-15 -> -13 ngày)
  ('BKDEMO12', @c_khanh, @rt_std, 1, 2, 'WalkIn', DATE_SUB(NOW(), INTERVAL 15 DAY),
   DATE_SUB(CURDATE(), INTERVAL 15 DAY), DATE_SUB(CURDATE(), INTERVAL 13 DAY),
   'Khách đặt trực tiếp tại quầy', 1000000.00, 0.00, 0.00,
   NULL, NULL, 'Completed', NULL, NULL, @u_staff2);

SET @bk_04 = (SELECT booking_id FROM bookings WHERE booking_code = 'BKDEMO04' LIMIT 1);
SET @bk_05 = (SELECT booking_id FROM bookings WHERE booking_code = 'BKDEMO05' LIMIT 1);
SET @bk_06 = (SELECT booking_id FROM bookings WHERE booking_code = 'BKDEMO06' LIMIT 1);
SET @bk_07 = (SELECT booking_id FROM bookings WHERE booking_code = 'BKDEMO07' LIMIT 1);
SET @bk_08 = (SELECT booking_id FROM bookings WHERE booking_code = 'BKDEMO08' LIMIT 1);
SET @bk_12 = (SELECT booking_id FROM bookings WHERE booking_code = 'BKDEMO12' LIMIT 1);

-- ----------------------------------------------------------------------------
-- 5. PHIẾU LƯU TRÚ (STAYS): CheckedIn, WalkIn không qua booking, CheckedOut
-- ----------------------------------------------------------------------------
INSERT IGNORE INTO stays (stay_code, booking_id, customer_id, room_id, actual_check_in, expected_check_out, actual_check_out, nightly_rate, status, checked_in_by, checked_out_by, notes) VALUES
  -- Đang ở từ BKDEMO04 (phòng 204)
  ('STDEMO01', @bk_04, @c_k3, @r_204,
   DATE_SUB(NOW(), INTERVAL 1 DAY), DATE_ADD(CURDATE(), INTERVAL 2 DAY), NULL,
   900000.00, 'CheckedIn', @u_staff1, NULL, 'Khách Gold check-in đúng giờ'),

  -- Đang ở Walk-in trực tiếp không qua booking (phòng 303)
  ('STDEMO02', NULL, @c_mai, @r_303,
   DATE_SUB(NOW(), INTERVAL 4 HOUR), DATE_ADD(CURDATE(), INTERVAL 2 DAY), NULL,
   1400000.00, 'CheckedIn', @u_staff2, NULL, 'Khách vãng lai thuê trực tiếp 2 đêm'),

  -- Đã trả phòng (BKDEMO05 - có nâng cấp từ phòng 301 lên 401)
  ('STDEMO03', @bk_05, @c_k4, @r_401,
   DATE_SUB(NOW(), INTERVAL 10 DAY), DATE_SUB(CURDATE(), INTERVAL 7 DAY), DATE_SUB(NOW(), INTERVAL 7 DAY),
   2200000.00, 'CheckedOut', @u_staff1, @u_staff1, 'Đã nâng hạng lên Suite 401 theo yêu cầu'),

  -- Đã trả phòng tháng trước (BKDEMO06)
  ('STDEMO04', @bk_06, @c_k1, @r_201,
   DATE_SUB(NOW(), INTERVAL 35 DAY), DATE_SUB(CURDATE(), INTERVAL 32 DAY), DATE_SUB(NOW(), INTERVAL 32 DAY),
   900000.00, 'CheckedOut', @u_staff2, @u_staff2, 'Lưu trú tốt'),

  -- Đã trả phòng 2 tháng trước (BKDEMO07)
  ('STDEMO05', @bk_07, @c_k3, @r_302,
   DATE_SUB(NOW(), INTERVAL 65 DAY), DATE_SUB(CURDATE(), INTERVAL 62 DAY), DATE_SUB(NOW(), INTERVAL 62 DAY),
   1400000.00, 'CheckedOut', @u_staff1, @u_staff2, 'Gia đình 4 người'),

  -- Đã trả phòng (BKDEMO12 - thanh toán một phần, còn nợ)
  ('STDEMO06', @bk_12, @c_khanh, @r_101,
   DATE_SUB(NOW(), INTERVAL 15 DAY), DATE_SUB(CURDATE(), INTERVAL 13 DAY), DATE_SUB(NOW(), INTERVAL 13 DAY),
   500000.00, 'CheckedOut', @u_staff2, @u_staff2, 'Khách hẹn chuyển khoản phần còn lại'),

  -- Đã trả phòng Walk-in (chưa thanh toán - Unpaid)
  ('STDEMO07', NULL, @c_bao, @r_104,
   DATE_SUB(NOW(), INTERVAL 6 DAY), DATE_SUB(CURDATE(), INTERVAL 5 DAY), DATE_SUB(NOW(), INTERVAL 5 DAY),
   500000.00, 'CheckedOut', @u_staff1, @u_staff1, 'Trả phòng nhanh, chờ xuất VAT công ty');

SET @st_01 = (SELECT stay_id FROM stays WHERE stay_code = 'STDEMO01' LIMIT 1);
SET @st_02 = (SELECT stay_id FROM stays WHERE stay_code = 'STDEMO02' LIMIT 1);
SET @st_03 = (SELECT stay_id FROM stays WHERE stay_code = 'STDEMO03' LIMIT 1);
SET @st_04 = (SELECT stay_id FROM stays WHERE stay_code = 'STDEMO04' LIMIT 1);
SET @st_05 = (SELECT stay_id FROM stays WHERE stay_code = 'STDEMO05' LIMIT 1);
SET @st_06 = (SELECT stay_id FROM stays WHERE stay_code = 'STDEMO06' LIMIT 1);
SET @st_07 = (SELECT stay_id FROM stays WHERE stay_code = 'STDEMO07' LIMIT 1);

-- ----------------------------------------------------------------------------
-- 6. LỊCH SỬ NÂNG CẤP / ĐỔI PHÒNG (ROOM UPGRADES)
-- ----------------------------------------------------------------------------
INSERT INTO room_upgrades (stay_id, old_room_id, new_room_id, changed_at, reason, price_difference, handled_by)
SELECT @st_03, @r_301, @r_401, DATE_SUB(NOW(), INTERVAL 10 DAY), 'Khách Platinum yêu cầu nâng cấp lên phòng Suite 401', 2400000.00, @u_staff1
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM room_upgrades WHERE stay_id = @st_03);

-- ----------------------------------------------------------------------------
-- 7. DỊCH VỤ PHÁT SINH TRONG LƯU TRÚ (STAY SERVICES)
-- ----------------------------------------------------------------------------
SET @sv_giat   = (SELECT service_id FROM services WHERE service_code = 'DV_GIAT'   LIMIT 1);
SET @sv_ansang = (SELECT service_id FROM services WHERE service_code = 'DV_ANSANG' LIMIT 1);
SET @sv_nuoc   = (SELECT service_id FROM services WHERE service_code = 'DV_NUOC'   LIMIT 1);
SET @sv_xe     = (SELECT service_id FROM services WHERE service_code = 'DV_XE'     LIMIT 1);
SET @sv_sanbay = (SELECT service_id FROM services WHERE service_code = 'DV_SANBAY' LIMIT 1);

INSERT INTO stay_services (stay_id, service_id, quantity, unit_price, total_price, used_at, recorded_by, notes)
SELECT @st_01, @sv_ansang, 2, 120000.00, 240000.00, DATE_SUB(NOW(), INTERVAL 6 HOUR), @u_staff1, 'Ăn sáng buffet ngày 1'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM stay_services WHERE stay_id = @st_01 AND service_id = @sv_ansang);

INSERT INTO stay_services (stay_id, service_id, quantity, unit_price, total_price, used_at, recorded_by, notes)
SELECT @st_01, @sv_giat, 1, 60000.00, 60000.00, DATE_SUB(NOW(), INTERVAL 3 HOUR), @u_staff1, 'Giặt ủi áo sơ mi'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM stay_services WHERE stay_id = @st_01 AND service_id = @sv_giat);

INSERT INTO stay_services (stay_id, service_id, quantity, unit_price, total_price, used_at, recorded_by, notes)
SELECT @st_02, @sv_nuoc, 2, 50000.00, 100000.00, DATE_SUB(NOW(), INTERVAL 2 HOUR), @u_staff2, '2 combo minibar'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM stay_services WHERE stay_id = @st_02 AND service_id = @sv_nuoc);

INSERT INTO stay_services (stay_id, service_id, quantity, unit_price, total_price, used_at, recorded_by, notes)
SELECT @st_03, @sv_sanbay, 1, 300000.00, 300000.00, DATE_SUB(NOW(), INTERVAL 7 DAY), @u_staff1, 'Xe tiễn sân bay'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM stay_services WHERE stay_id = @st_03 AND service_id = @sv_sanbay);

INSERT INTO stay_services (stay_id, service_id, quantity, unit_price, total_price, used_at, recorded_by, notes)
SELECT @st_04, @sv_xe, 2, 150000.00, 300000.00, DATE_SUB(NOW(), INTERVAL 34 DAY), @u_staff2, 'Thuê xe máy 2 ngày'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM stay_services WHERE stay_id = @st_04 AND service_id = @sv_xe);

INSERT INTO stay_services (stay_id, service_id, quantity, unit_price, total_price, used_at, recorded_by, notes)
SELECT @st_05, @sv_ansang, 4, 120000.00, 480000.00, DATE_SUB(NOW(), INTERVAL 64 DAY), @u_staff1, '4 suất ăn sáng gia đình'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM stay_services WHERE stay_id = @st_05 AND service_id = @sv_ansang);

INSERT INTO stay_services (stay_id, service_id, quantity, unit_price, total_price, used_at, recorded_by, notes)
SELECT @st_06, @sv_nuoc, 2, 50000.00, 100000.00, DATE_SUB(NOW(), INTERVAL 14 DAY), @u_staff2, 'Minibar phòng 101'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM stay_services WHERE stay_id = @st_06 AND service_id = @sv_nuoc);

-- ----------------------------------------------------------------------------
-- 8. HÓA ĐƠN (đủ 4 trạng thái: Paid, PartiallyPaid, Unpaid, Refunded)
-- ----------------------------------------------------------------------------
INSERT IGNORE INTO invoices (invoice_code, stay_id, booking_id, customer_id, room_charge, service_charge, upgrade_charge, surcharge, tier_discount_amount, points_used, points_discount_amount, deposit_deducted, previous_paid_amount, total_amount, final_payable, paid_amount, payment_status, issued_at, created_by, notes) VALUES
  -- Paid: STDEMO03 (Platinum giảm 10% tiền phòng + đổi 200 điểm = 20k)
  ('INVDEMO01', @st_03, @bk_05, @c_k4,
   4200000.00, 300000.00, 2400000.00, 0.00,
   660000.00, 200, 20000.00, 840000.00, 0.00,
   6220000.00, 5380000.00, 5380000.00, 'Paid', DATE_SUB(NOW(), INTERVAL 7 DAY), @u_staff1, 'Đã thanh toán đủ khi checkout'),

  -- Paid: STDEMO04 tháng trước (Silver giảm 5%)
  ('INVDEMO02', @st_04, @bk_06, @c_k1,
   2700000.00, 300000.00, 0.00, 0.00,
   135000.00, 0, 0.00, 540000.00, 0.00,
   2865000.00, 2325000.00, 2325000.00, 'Paid', DATE_SUB(NOW(), INTERVAL 32 DAY), @u_staff2, 'Thanh toán qua ví điện tử'),

  -- Paid: STDEMO05 2 tháng trước (Gold giảm 7%)
  ('INVDEMO03', @st_05, @bk_07, @c_k3,
   4200000.00, 480000.00, 0.00, 100000.00,
   294000.00, 0, 0.00, 840000.00, 0.00,
   4486000.00, 3646000.00, 3646000.00, 'Paid', DATE_SUB(NOW(), INTERVAL 62 DAY), @u_staff2, 'Có phụ thu trả phòng muộn 100k'),

  -- PartiallyPaid: STDEMO06 (Silver giảm 5%, đã trả 500k, còn nợ 550k)
  ('INVDEMO04', @st_06, @bk_12, @c_khanh,
   1000000.00, 100000.00, 0.00, 0.00,
   50000.00, 0, 0.00, 0.00, 0.00,
   1050000.00, 1050000.00, 500000.00, 'PartiallyPaid', DATE_SUB(NOW(), INTERVAL 13 DAY), @u_staff2, 'Đã thu trước 500k tiền mặt, còn thiếu 550k'),

  -- Unpaid: STDEMO07 (Walk-in chưa thanh toán)
  ('INVDEMO05', @st_07, NULL, @c_bao,
   500000.00, 0.00, 0.00, 50000.00,
   0.00, 0, 0.00, 0.00, 0.00,
   550000.00, 550000.00, 0.00, 'Unpaid', DATE_SUB(NOW(), INTERVAL 5 DAY), @u_staff1, 'Chờ khách chuyển khoản công nợ'),

  -- Refunded: BKDEMO08 (hủy đơn sớm hoàn 100% cọc 360k)
  ('INVDEMO06', NULL, @bk_08, @c_k2,
   0.00, 0.00, 0.00, 0.00,
   0.00, 0, 0.00, 0.00, 360000.00,
   0.00, 0.00, 0.00, 'Refunded', DATE_SUB(NOW(), INTERVAL 1 DAY), @u_staff1, 'Hoàn 100% tiền cọc do hủy trước 3 ngày');

SET @inv_01 = (SELECT invoice_id FROM invoices WHERE invoice_code = 'INVDEMO01' LIMIT 1);
SET @inv_02 = (SELECT invoice_id FROM invoices WHERE invoice_code = 'INVDEMO02' LIMIT 1);
SET @inv_03 = (SELECT invoice_id FROM invoices WHERE invoice_code = 'INVDEMO03' LIMIT 1);
SET @inv_04 = (SELECT invoice_id FROM invoices WHERE invoice_code = 'INVDEMO04' LIMIT 1);
SET @inv_06 = (SELECT invoice_id FROM invoices WHERE invoice_code = 'INVDEMO06' LIMIT 1);

-- ----------------------------------------------------------------------------
-- 9. GIAO DỊCH THANH TOÁN (Deposit, Payment, Refund; Cash, BankTransfer, Card, EWallet)
-- ----------------------------------------------------------------------------
INSERT IGNORE INTO payments (payment_code, booking_id, invoice_id, customer_id, transaction_type, amount, payment_method, payment_time, status, reference_code, notes, confirmed_by) VALUES
  ('PMDEMO01', @bk_04, NULL,    @c_k3,    'Deposit',  540000.00, 'BankTransfer', DATE_SUB(NOW(), INTERVAL 4 DAY),  'Completed', 'VCB998801', 'Đặt cọc đơn BKDEMO04', @u_staff1),
  ('PMDEMO02', @bk_05, NULL,    @c_k4,    'Deposit',  840000.00, 'Card',         DATE_SUB(NOW(), INTERVAL 15 DAY), 'Completed', 'POS445501', 'Đặt cọc đơn BKDEMO05', @u_staff1),
  ('PMDEMO03', @bk_05, @inv_01, @c_k4,    'Payment', 5380000.00, 'Card',         DATE_SUB(NOW(), INTERVAL 7 DAY),  'Completed', 'POS445599', 'Thanh toán hóa đơn INVDEMO01', @u_staff1),
  ('PMDEMO04', @bk_06, @inv_02, @c_k1,    'Payment', 2325000.00, 'EWallet',      DATE_SUB(NOW(), INTERVAL 32 DAY), 'Completed', 'MOMO77112', 'Thanh toán hóa đơn INVDEMO02', @u_staff2),
  ('PMDEMO05', @bk_07, @inv_03, @c_k3,    'Payment', 3646000.00, 'BankTransfer', DATE_SUB(NOW(), INTERVAL 62 DAY), 'Completed', 'TCB332211', 'Thanh toán hóa đơn INVDEMO03', @u_staff2),
  ('PMDEMO06', @bk_12, @inv_04, @c_khanh, 'Payment',  500000.00, 'Cash',         DATE_SUB(NOW(), INTERVAL 13 DAY), 'Completed', NULL,        'Thu trước 500k hóa đơn INVDEMO04', @u_staff2),
  ('PMDEMO07', @bk_08, NULL,    @c_k2,    'Deposit',  360000.00, 'EWallet',      DATE_SUB(NOW(), INTERVAL 3 DAY),  'Completed', 'ZLP112233', 'Đặt cọc đơn BKDEMO08', @u_staff1),
  ('PMDEMO08', @bk_08, @inv_06, @c_k2,    'Refund',   360000.00, 'BankTransfer', DATE_SUB(NOW(), INTERVAL 1 DAY),  'Completed', 'REF889900', 'Hoàn 100% cọc đơn BKDEMO08', @u_staff1);

-- ----------------------------------------------------------------------------
-- 10. LỊCH SỬ ĐIỂM THÀNH VIÊN (Earn, Redeem, Adjust)
-- ----------------------------------------------------------------------------
INSERT INTO loyalty_transactions (customer_id, invoice_id, points_change, transaction_type, description, created_at)
SELECT @c_k4, @inv_01, 622, 'Earn', 'Tích điểm từ hóa đơn INVDEMO01', DATE_SUB(NOW(), INTERVAL 7 DAY)
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM loyalty_transactions WHERE invoice_id = @inv_01 AND transaction_type = 'Earn');

INSERT INTO loyalty_transactions (customer_id, invoice_id, points_change, transaction_type, description, created_at)
SELECT @c_k4, @inv_01, -200, 'Redeem', 'Quy đổi 200 điểm giảm 20.000đ cho hóa đơn INVDEMO01', DATE_SUB(NOW(), INTERVAL 7 DAY)
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM loyalty_transactions WHERE invoice_id = @inv_01 AND transaction_type = 'Redeem');

INSERT INTO loyalty_transactions (customer_id, invoice_id, points_change, transaction_type, description, created_at)
SELECT @c_k1, @inv_02, 286, 'Earn', 'Tích điểm từ hóa đơn INVDEMO02', DATE_SUB(NOW(), INTERVAL 32 DAY)
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM loyalty_transactions WHERE invoice_id = @inv_02 AND transaction_type = 'Earn');

INSERT INTO loyalty_transactions (customer_id, invoice_id, points_change, transaction_type, description, created_at)
SELECT @c_k3, @inv_03, 448, 'Earn', 'Tích điểm từ hóa đơn INVDEMO03', DATE_SUB(NOW(), INTERVAL 62 DAY)
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM loyalty_transactions WHERE invoice_id = @inv_03 AND transaction_type = 'Earn');

INSERT INTO loyalty_transactions (customer_id, invoice_id, points_change, transaction_type, description, created_at)
SELECT @c_k3, NULL, 100, 'Adjust', 'Tặng điểm tri ân khách hàng hạng Gold', DATE_SUB(NOW(), INTERVAL 5 DAY)
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM loyalty_transactions WHERE customer_id = @c_k3 AND transaction_type = 'Adjust');

-- ----------------------------------------------------------------------------
-- 11. NHẬT KÝ VỆ SINH & BẢO TRÌ PHÒNG (Pending, InProgress, Completed)
-- ----------------------------------------------------------------------------
INSERT INTO room_maintenance_logs (room_id, stay_id, task_type, issue_description, status, reported_by, assigned_to, created_at, started_at, completed_at, notes)
SELECT @r_402, NULL, 'Cleaning', 'Tổng vệ sinh phòng Suite 402 sau khi khách trả phòng', 'Pending', @u_staff1, @u_staff2, NOW(), NULL, NULL, 'Cần xong trước 14h'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM room_maintenance_logs WHERE room_id = @r_402 AND status = 'Pending');

INSERT INTO room_maintenance_logs (room_id, stay_id, task_type, issue_description, status, reported_by, assigned_to, created_at, started_at, completed_at, notes)
SELECT @r_401, @st_03, 'Cleaning', 'Dọn phòng 401 sau checkout STDEMO03', 'Completed', @u_staff1, @u_staff2, DATE_SUB(NOW(), INTERVAL 7 DAY), DATE_SUB(NOW(), INTERVAL 7 DAY), DATE_SUB(NOW(), INTERVAL 7 DAY), 'Đã hoàn tất và chuyển Available'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM room_maintenance_logs WHERE stay_id = @st_03);

INSERT INTO room_maintenance_logs (room_id, stay_id, task_type, issue_description, status, reported_by, assigned_to, created_at, started_at, completed_at, notes)
SELECT @r_201, @st_04, 'Maintenance', 'Thay bóng đèn ban công phòng 201', 'Completed', @u_staff2, @u_admin, DATE_SUB(NOW(), INTERVAL 32 DAY), DATE_SUB(NOW(), INTERVAL 32 DAY), DATE_SUB(NOW(), INTERVAL 32 DAY), 'Đã thay mới'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM room_maintenance_logs WHERE stay_id = @st_04);

-- ----------------------------------------------------------------------------
-- 12. ĐÁNH GIÁ & PHẢN HỒI SAU LƯU TRÚ (Visible có/chưa reply + Hidden)
-- ----------------------------------------------------------------------------
INSERT IGNORE INTO reviews (stay_id, customer_id, rating, comment, staff_reply, replied_by, replied_at, status, created_at) VALUES
  (@st_03, @c_k4, 5, 'Phòng Suite 401 rất đẹp, nhân viên hỗ trợ nâng hạng cực kỳ nhiệt tình!',
   'Aurore Boutique Hotel xin cảm ơn chị Lan đã tin tưởng và lựa chọn dịch vụ. Rất mong được đón tiếp chị lần tới!',
   @u_staff1, DATE_SUB(NOW(), INTERVAL 6 DAY), 'Visible', DATE_SUB(NOW(), INTERVAL 6 DAY)),

  (@st_04, @c_k1, 4, 'Phòng sạch sẽ, vị trí thuận tiện. Sẽ quay lại.',
   'Cảm ơn anh An đã để lại đánh giá tích cực cho khách sạn!',
   @u_staff2, DATE_SUB(NOW(), INTERVAL 30 DAY), 'Visible', DATE_SUB(NOW(), INTERVAL 31 DAY)),

  (@st_05, @c_k3, 5, 'Phòng gia đình rộng rãi, bữa sáng ngon miệng.',
   NULL, NULL, NULL, 'Visible', DATE_SUB(NOW(), INTERVAL 60 DAY)),

  (@st_06, @c_khanh, 2, 'Nội dung đánh giá test trạng thái ẩn (Hidden) khi kiểm duyệt.',
   NULL, NULL, NULL, 'Hidden', DATE_SUB(NOW(), INTERVAL 12 DAY));

-- ----------------------------------------------------------------------------
-- 13. THÔNG BÁO NỘI BỘ (đủ 6 loại + đã đọc / chưa đọc)
-- ----------------------------------------------------------------------------
INSERT INTO notifications (user_id, notification_type, title, content, related_booking_id, is_read, created_at)
SELECT @u_k3, 'CheckIn', 'Sẵn sàng đón tiếp hôm nay', 'Đơn BKDEMO02 đã sẵn sàng check-in hôm nay tại Aurore Boutique Hotel.', (SELECT booking_id FROM bookings WHERE booking_code = 'BKDEMO02' LIMIT 1), 0, NOW()
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM notifications WHERE user_id = @u_k3 AND title = 'Sẵn sàng đón tiếp hôm nay');

INSERT INTO notifications (user_id, notification_type, title, content, related_booking_id, is_read, created_at)
SELECT @u_k4, 'Deposit', 'Nhắc thanh toán tiền cọc', 'Đơn BKDEMO03 cần hoàn tất đặt cọc 1.680.000đ trong vòng 24 giờ.', (SELECT booking_id FROM bookings WHERE booking_code = 'BKDEMO03' LIMIT 1), 0, DATE_SUB(NOW(), INTERVAL 1 HOUR)
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM notifications WHERE user_id = @u_k4 AND title = 'Nhắc thanh toán tiền cọc');

INSERT INTO notifications (user_id, notification_type, title, content, related_booking_id, is_read, created_at)
SELECT @u_k2, 'Cancellation', 'Đã hoàn tiền cọc đơn hủy', 'Đơn BKDEMO08 đã được hủy và hoàn 360.000đ tiền cọc qua chuyển khoản.', @bk_08, 0, DATE_SUB(NOW(), INTERVAL 1 DAY)
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM notifications WHERE user_id = @u_k2 AND title = 'Đã hoàn tiền cọc đơn hủy');

INSERT INTO notifications (user_id, notification_type, title, content, related_booking_id, is_read, created_at)
SELECT @u_k4, 'Loyalty', 'Cập nhật điểm thành viên', 'Bạn vừa tích lũy 622 điểm và sử dụng 200 điểm cho hóa đơn INVDEMO01.', @bk_05, 1, DATE_SUB(NOW(), INTERVAL 7 DAY)
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM notifications WHERE user_id = @u_k4 AND title = 'Cập nhật điểm thành viên');

INSERT INTO notifications (user_id, notification_type, title, content, related_booking_id, is_read, created_at)
SELECT @u_k1, 'System', 'Ưu đãi thành viên cuối năm', 'Thành viên hạng Silver trở lên được ưu đãi giảm giá trực tiếp khi thanh toán tại quầy.', NULL, 1, DATE_SUB(NOW(), INTERVAL 10 DAY)
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM notifications WHERE user_id = @u_k1 AND title = 'Ưu đãi thành viên cuối năm');
