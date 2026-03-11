create database base_core;
use base_core;

INSERT INTO role (id, role_name)
VALUES (1, 'ROLE_ADMIN'),
       (2, 'ROLE_MODERATOR'),
       (3, 'ROLE_USER');

-- password: abc12345
INSERT INTO account (id, created_at, email, first_name, last_name, password, phone, status, updated_at)
VALUES (1, NOW(), 'lekhanhduongpt@gmail.com', 'System', 'Admin',
        '$2a$12$1H26iDgH7psbEjFj6TBlWOyoaLwDMZkMovFEgHj79JixsTz1ZRQjy', '0900000001', 'ACTIVE', NOW());

INSERT INTO account_role (account_id, role_id)
VALUES (1, 1);


INSERT INTO banner (id, banner_url, created_at, position, status, updated_at)
VALUES (1, 'https://picsum.photos/seed/banner1/600/200', NOW(), 'TOP', 'ENABLED', NOW()),
       (2, 'https://picsum.photos/seed/banner2/600/200', NOW(), 'TOP', 'ENABLED', NOW()),
       (3, 'https://picsum.photos/seed/banner3/600/200', NOW(), 'TOP', 'ENABLED', NOW()),
       (4, 'https://picsum.photos/seed/banner4/600/200', NOW(), 'BOTTOM', 'DISABLED', NOW()),
       (5, 'https://picsum.photos/seed/banner5/600/200', NOW(), 'BOTTOM', 'ENABLED', NOW()),
       (6, 'https://picsum.photos/seed/banner6/600/200', NOW(), 'LEFT', 'ENABLED', NOW()),
       (7, 'https://picsum.photos/seed/banner7/600/200', NOW(), 'RIGHT', 'ENABLED', NOW()),
       (8, 'https://picsum.photos/seed/banner8/600/200', NOW(), 'RIGHT', 'DISABLED', NOW()),
       (9, 'https://picsum.photos/seed/banner9/600/200', NOW(), 'TOP', 'ENABLED', NOW()),
       (10, 'https://picsum.photos/seed/banner10/600/200', NOW(), 'BOTTOM', 'ENABLED', NOW());


INSERT INTO bus_company (id, company_name, created_at, descriptions, image, status, updated_at)
VALUES (1, 'Futa Bus', NOW(), 'Futa Bus Line', 'https://picsum.photos/seed/company1/400/200', 'ENABLED', NOW()),
       (2, 'Thanh Buoi', NOW(), 'Thanh Buoi Transport', 'https://picsum.photos/seed/company2/400/200', 'ENABLED',
        NOW()),
       (3, 'Hoang Long', NOW(), 'Hoang Long Bus', 'https://picsum.photos/seed/company3/400/200', 'ENABLED', NOW()),
       (4, 'Mai Linh', NOW(), 'Mai Linh Transport', 'https://picsum.photos/seed/company4/400/200', 'ENABLED', NOW()),
       (5, 'Phuong Trang', NOW(), 'Phuong Trang Bus', 'https://picsum.photos/seed/company5/400/200', 'ENABLED', NOW());


INSERT INTO bus (id, capacity, created_at, descriptions, license_plate, name, status, updated_at, company_id)
VALUES (1, 45, NOW(), 'Luxury Sleeper Bus', '51A-12345', 'Bus 1', 'ENABLED', NOW(), 1),
       (2, 40, NOW(), 'Standard Bus', '51B-23456', 'Bus 2', 'ENABLED', NOW(), 1),
       (3, 50, NOW(), 'VIP Bus', '51C-34567', 'Bus 3', 'ENABLED', NOW(), 2),
       (4, 30, NOW(), 'Mini Bus', '51D-45678', 'Bus 4', 'ENABLED', NOW(), 2),
       (5, 35, NOW(), 'Express Bus', '51E-56789', 'Bus 5', 'ENABLED', NOW(), 3),
       (6, 60, NOW(), 'Double Decker', '51F-67890', 'Bus 6', 'ENABLED', NOW(), 3),
       (7, 55, NOW(), 'Luxury Bus', '51G-78901', 'Bus 7', 'ENABLED', NOW(), 4),
       (8, 45, NOW(), 'Sleeper Bus', '51H-89012', 'Bus 8', 'ENABLED', NOW(), 4),
       (9, 40, NOW(), 'Standard Bus', '51I-90123', 'Bus 9', 'ENABLED', NOW(), 5),
       (10, 50, NOW(), 'VIP Sleeper Bus', '51K-01234', 'Bus 10', 'ENABLED', NOW(), 5);


INSERT INTO cancellation_policy (id, cancellation_time_limit, created_at, deletedAt, descriptions, name,
                                 refund_percentage, status, updated_at, validFrom, validTo)
VALUES (1, 24, NOW(), NULL, 'Cancel before 24h full refund', 'Policy 1', 100, 'ENABLED', NOW(), NOW(), NULL),
       (2, 12, NOW(), NULL, 'Cancel before 12h refund 80%', 'Policy 2', 80, 'ENABLED', NOW(), NOW(), NULL),
       (3, 6, NOW(), NULL, 'Cancel before 6h refund 50%', 'Policy 3', 50, 'ENABLED', NOW(), NOW(), NULL),
       (4, 3, NOW(), NULL, 'Cancel before 3h refund 30%', 'Policy 4', 30, 'ENABLED', NOW(), NOW(), NULL),
       (5, 1, NOW(), NULL, 'Cancel before 1h refund 10%', 'Policy 5', 10, 'ENABLED', NOW(), NOW(), NULL),
       (6, 48, NOW(), NULL, 'Cancel before 48h full refund', 'Policy 6', 100, 'ENABLED', NOW(), NOW(), NULL),
       (7, 36, NOW(), NULL, 'Cancel before 36h refund 90%', 'Policy 7', 90, 'ENABLED', NOW(), NOW(), NULL),
       (8, 18, NOW(), NULL, 'Cancel before 18h refund 70%', 'Policy 8', 70, 'ENABLED', NOW(), NOW(), NULL),
       (9, 72, NOW(), NULL, 'Cancel before 72h refund 100%', 'Policy 9', 100, 'ENABLED', NOW(), NOW(), NULL),
       (10, 2, NOW(), NULL, 'Cancel before 2h refund 20%', 'Policy 10', 20, 'ENABLED', NOW(), NOW(), NULL);


INSERT INTO station (id, created_at, descriptions, image, location, name, status, updated_at, wallpaper)
VALUES (1, NOW(), 'Sai Gon station', 'https://picsum.photos/seed/st1/400/200', 'HCMC', 'Sai Gon', 'ENABLED', NOW(),
        NULL),
       (2, NOW(), 'Ha Noi station', 'https://picsum.photos/seed/st2/400/200', 'Ha Noi', 'Ha Noi', 'ENABLED', NOW(),
        NULL),
       (3, NOW(), 'Da Nang station', 'https://picsum.photos/seed/st3/400/200', 'Da Nang', 'Da Nang', 'ENABLED', NOW(),
        NULL),
       (4, NOW(), 'Can Tho station', 'https://picsum.photos/seed/st4/400/200', 'Can Tho', 'Can Tho', 'ENABLED', NOW(),
        NULL),
       (5, NOW(), 'Hue station', 'https://picsum.photos/seed/st5/400/200', 'Hue', 'Hue', 'ENABLED', NOW(), NULL),
       (6, NOW(), 'Nha Trang station', 'https://picsum.photos/seed/st6/400/200', 'Nha Trang', 'Nha Trang', 'ENABLED',
        NOW(), NULL),
       (7, NOW(), 'Vung Tau station', 'https://picsum.photos/seed/st7/400/200', 'Vung Tau', 'Vung Tau', 'ENABLED',
        NOW(), NULL),
       (8, NOW(), 'Da Lat station', 'https://picsum.photos/seed/st8/400/200', 'Da Lat', 'Da Lat', 'ENABLED', NOW(),
        NULL),
       (9, NOW(), 'Quy Nhon station', 'https://picsum.photos/seed/st9/400/200', 'Quy Nhon', 'Quy Nhon', 'ENABLED',
        NOW(), NULL),
       (10, NOW(), 'Hai Phong station', 'https://picsum.photos/seed/st10/400/200', 'Hai Phong', 'Hai Phong', 'ENABLED',
        NOW(), NULL);


-- Futa Bus hoạt động tại Sài Gòn, Cần Thơ, Đà Nẵng
INSERT INTO company_station (company_id, station_id)
VALUES (1, 1), -- Futa Bus - Sai Gon
        (1, 2),
       (1, 4), -- Futa Bus - Can Tho
       (1, 3);
-- Futa Bus - Da Nang

-- Thanh Buoi hoạt động tại Sài Gòn, Đà Lạt, Huế
INSERT INTO company_station (company_id, station_id)
VALUES (2, 1), -- Thanh Buoi - Sai Gon
       (2, 8), -- Thanh Buoi - Da Lat
       (2, 5);
-- Thanh Buoi - Hue

-- Hoang Long hoạt động tại Hà Nội, Hải Phòng, Đà Nẵng
INSERT INTO company_station (company_id, station_id)
VALUES (3, 2),  -- Hoang Long - Ha Noi
       (3, 10), -- Hoang Long - Hai Phong
       (3, 3);
-- Hoang Long - Da Nang

-- Mai Linh hoạt động tại Sài Gòn, Vũng Tàu, Nha Trang
INSERT INTO company_station (company_id, station_id)
VALUES (4, 1), -- Mai Linh - Sai Gon
       (4, 7), -- Mai Linh - Vung Tau
       (4, 6);
-- Mai Linh - Nha Trang

-- Phuong Trang hoạt động tại Sài Gòn, Quy Nhơn, Đà Nẵng
INSERT INTO company_station (company_id, station_id)
VALUES (5, 1), -- Phuong Trang - Sai Gon
       (5, 9), -- Phuong Trang - Quy Nhon
       (5, 3); -- Phuong Trang - Da Nang


INSERT INTO bus_image (id, image_url, status, bus_id)
VALUES (1, 'https://picsum.photos/seed/bus1/400/200', 'ENABLED', 1),
       (2, 'https://picsum.photos/seed/bus2/400/200', 'ENABLED', 2),
       (3, 'https://picsum.photos/seed/bus3/400/200', 'ENABLED', 3),
       (4, 'https://picsum.photos/seed/bus4/400/200', 'ENABLED', 4),
       (5, 'https://picsum.photos/seed/bus5/400/200', 'ENABLED', 5),
       (6, 'https://picsum.photos/seed/bus6/400/200', 'ENABLED', 6),
       (7, 'https://picsum.photos/seed/bus7/400/200', 'ENABLED', 7),
       (8, 'https://picsum.photos/seed/bus8/400/200', 'ENABLED', 8),
       (9, 'https://picsum.photos/seed/bus9/400/200', 'ENABLED', 9),
       (10, 'https://picsum.photos/seed/bus10/400/200', 'ENABLED', 10);


INSERT INTO payment_provider (id, api_endpoint, created_at, provider_name, provider_type, status, updated_at)
VALUES (1, 'https://api.vnpay.vn', NOW(), 'VNPay', 'E_WALLET', 'ENABLED', NOW()),
       (2, 'https://api.momo.vn', NOW(), 'MoMo', 'E_WALLET', 'ENABLED', NOW()),
       (3, 'https://api.zalopay.vn', NOW(), 'ZaloPay', 'E_WALLET', 'ENABLED', NOW()),
       (4, 'https://api.paypal.com', NOW(), 'PayPal', 'CARD', 'ENABLED', NOW()),
       (5, 'https://api.visa.com', NOW(), 'Visa', 'CARD', 'ENABLED', NOW()),
       (6, 'https://api.mastercard.com', NOW(), 'MasterCard', 'CARD', 'ENABLED', NOW()),
       (7, 'https://api.vietinbank.vn', NOW(), 'VietinBank', 'BANK_TRANSFER', 'ENABLED', NOW()),
       (8, 'https://api.bidv.vn', NOW(), 'BIDV', 'BANK_TRANSFER', 'ENABLED', NOW()),
       (9, 'https://api.techcombank.vn', NOW(), 'Techcombank', 'BANK_TRANSFER', 'ENABLED', NOW()),
       (10, 'https://api.qrcodepay.vn', NOW(), 'QRCodePay', 'QR_CODE', 'ENABLED', NOW());


INSERT INTO route (id, created_at, distance, duration, price, status, updated_at, arrival_station_id,
                   departure_station_id)
VALUES (1, NOW(), 1700, 30, 500000, 'ENABLED', NOW(), 2, 1), -- HCMC -> Ha Noi
       (2, NOW(), 900, 18, 350000, 'ENABLED', NOW(), 3, 1),  -- HCMC -> Da Nang
       (3, NOW(), 160, 4, 100000, 'ENABLED', NOW(), 7, 1),   -- HCMC -> Vung Tau
       (4, NOW(), 300, 8, 200000, 'ENABLED', NOW(), 8, 1),   -- HCMC -> Da Lat
       (5, NOW(), 1200, 24, 400000, 'ENABLED', NOW(), 5, 1), -- HCMC -> Hue
       (6, NOW(), 280, 6, 180000, 'ENABLED', NOW(), 6, 1),   -- HCMC -> Nha Trang
       (7, NOW(), 1800, 36, 550000, 'ENABLED', NOW(), 4, 2), -- Ha Noi -> Can Tho
       (8, NOW(), 1500, 30, 450000, 'ENABLED', NOW(), 9, 2), -- Ha Noi -> Quy Nhon
       (9, NOW(), 120, 3, 80000, 'ENABLED', NOW(), 10, 2),   -- Ha Noi -> Hai Phong
       (10, NOW(), 700, 14, 280000, 'ENABLED', NOW(), 3, 5); -- Hue -> Da Nang

# thêm một số ghế để đặt vé
INSERT INTO seat (created_at, price_for_seat_type, seat_number_name, seat_type, status, updated_at, bus_id)
VALUES
    (NOW(), 100000, 'S1',  'STANDARD', 'AVAILABLE', NOW(), 1),
    (NOW(), 150000, 'S2',  'VIP',      'AVAILABLE', NOW(), 1),
    (NOW(), 120000, 'S3',  'LUXURY',   'AVAILABLE', NOW(), 1),
    (NOW(), 100000, 'S4',  'STANDARD', 'AVAILABLE', NOW(), 1),
    (NOW(), 150000, 'S5',  'VIP',      'AVAILABLE', NOW(), 1),
    (NOW(), 120000, 'S6',  'LUXURY',   'AVAILABLE', NOW(), 1),
    (NOW(), 100000, 'S7',  'STANDARD', 'AVAILABLE', NOW(), 1),
    (NOW(), 150000, 'S8',  'VIP',      'AVAILABLE', NOW(), 1),
    (NOW(), 120000, 'S9',  'LUXURY',   'AVAILABLE', NOW(), 1),
    (NOW(), 100000, 'S10', 'STANDARD', 'AVAILABLE', NOW(), 1);
