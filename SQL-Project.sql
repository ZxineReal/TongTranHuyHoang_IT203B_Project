DROP DATABASE IF EXISTS it203b_project;
CREATE DATABASE it203b_project;
USE it203b_project;

-- ==================== BẢNG USERS ====================
CREATE TABLE users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(100) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    fullname VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    phone VARCHAR(15) NOT NULL UNIQUE,
    department VARCHAR(100),
    role ENUM('employee', 'support', 'admin') NOT NULL DEFAULT 'employee',
    is_active BOOLEAN DEFAULT TRUE,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at DATETIME
);

-- ==================== BẢNG ROOMS ====================
CREATE TABLE rooms (
    id INT AUTO_INCREMENT PRIMARY KEY,
    room_name VARCHAR(100) NOT NULL,
    capacity INT NOT NULL CHECK (capacity > 0),
    location VARCHAR(100),
    description TEXT,
    is_active BOOLEAN DEFAULT TRUE,
    is_deleted TINYINT(1) DEFAULT 0,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at DATETIME
);

-- ==================== BẢNG EQUIPMENT ====================
CREATE TABLE equipment (
    id INT AUTO_INCREMENT PRIMARY KEY,
    equipment_name VARCHAR(100) NOT NULL,
    available_quantity INT NOT NULL DEFAULT 0 CHECK (available_quantity >= 0),
    status ENUM('good', 'repair', 'broken') DEFAULT 'good',
    description TEXT,
    is_active BOOLEAN DEFAULT TRUE,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at DATETIME
);

-- ==================== BẢNG ROOM_EQUIPMENT ====================
CREATE TABLE room_equipment (
    room_id INT NOT NULL,
    equipment_id INT NOT NULL,
    quantity INT NOT NULL CHECK (quantity > 0),
    status BOOLEAN DEFAULT TRUE,
    PRIMARY KEY (room_id, equipment_id),
    FOREIGN KEY (room_id) REFERENCES rooms(id),
    FOREIGN KEY (equipment_id) REFERENCES equipment(id)
);

-- ==================== BẢNG SERVICES ====================
CREATE TABLE services (
    id INT AUTO_INCREMENT PRIMARY KEY,
    service_name VARCHAR(100) NOT NULL,
    unit_price DECIMAL(10,2) NOT NULL CHECK (unit_price >= 0),
    description TEXT,
    is_active BOOLEAN DEFAULT TRUE,
    is_deleted TINYINT(1) DEFAULT 0,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at DATETIME
);

-- ==================== BẢNG BOOKINGS ====================
CREATE TABLE bookings (
    id INT AUTO_INCREMENT PRIMARY KEY,
    room_id INT NOT NULL,
    start_time DATETIME NOT NULL,
    end_time DATETIME NOT NULL,
    attendees INT NOT NULL CHECK (attendees > 0),
    status ENUM('pending', 'approved', 'rejected', 'cancelled', 'completed', 'preparing', 'ready', 'issue') DEFAULT 'pending',
    employee_id INT NOT NULL,
    support_staff_id INT DEFAULT NULL,
    notes TEXT,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at DATETIME,
    FOREIGN KEY (room_id) REFERENCES rooms(id),
    FOREIGN KEY (employee_id) REFERENCES users(id),
    FOREIGN KEY (support_staff_id) REFERENCES users(id)
);

-- ==================== BẢNG BOOKING_SERVICE ====================
CREATE TABLE booking_service (
    id INT AUTO_INCREMENT PRIMARY KEY,
    booking_id INT NOT NULL,
    service_id INT NOT NULL,
    quantity INT NOT NULL DEFAULT 1 CHECK (quantity > 0),
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (booking_id) REFERENCES bookings(id),
    FOREIGN KEY (service_id) REFERENCES services(id)
);

-- ==================== BẢNG FEEDBACK ====================
CREATE TABLE feedback (
    id INT AUTO_INCREMENT PRIMARY KEY,
    booking_id INT NOT NULL,
    user_id INT NOT NULL,
    room_rating INT CHECK (room_rating BETWEEN 1 AND 5),
    equipment_rating INT CHECK (equipment_rating BETWEEN 1 AND 5),
    service_rating INT CHECK (service_rating BETWEEN 1 AND 5),
    comment TEXT,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (booking_id) REFERENCES bookings(id),
    FOREIGN KEY (user_id) REFERENCES users(id)
);

-- ==================== BẢNG NOTIFICATIONS ====================
CREATE TABLE notifications (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    content TEXT NOT NULL,
    is_read BOOLEAN DEFAULT FALSE,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id)
);

-- ==================== BẢNG EMPLOYEE_SCHEDULES (tùy chọn) ====================
CREATE TABLE employee_schedules (
    id INT AUTO_INCREMENT PRIMARY KEY,
    employee_id INT,
    schedule_date DATE,
    start_time DATETIME,
    end_time DATETIME,
    FOREIGN KEY (employee_id) REFERENCES users(id)
);

-- ==================== DỮ LIỆU MẪU ====================

-- Thêm phòng mẫu
INSERT INTO rooms (room_name, capacity, location, description) VALUES
('Phòng Họp A101', 20, 'Tầng 1 - Khu A', 'Phòng họp lớn, có máy chiếu, điều hòa'),
('Phòng Họp A102', 10, 'Tầng 1 - Khu A', 'Phòng họp nhỏ, phù hợp họp nhóm'),
('Phòng Họp B201', 30, 'Tầng 2 - Khu B', 'Phòng họp lớn, view đẹp, có ban công'),
('Phòng Họp B202', 15, 'Tầng 2 - Khu B', 'Phòng họp trung, có máy chiếu'),
('Phòng Họp C301', 25, 'Tầng 3 - Khu C', 'Phòng họp hiện đại, đầy đủ tiện nghi');

-- Thêm thiết bị mẫu
INSERT INTO equipment (equipment_name, available_quantity, status, description) VALUES
('Máy chiếu', 5, 'good', 'Máy chiếu Full HD, độ phân giải cao'),
('Loa bluetooth', 3, 'good', 'Loa di động, kết nối không dây'),
('Bảng trắng', 10, 'good', 'Bảng lật 2 mặt, có bút viết'),
('Micro không dây', 4, 'good', 'Micro cầm tay, tầm xa 50m'),
('Máy tính bảng', 2, 'good', 'Máy tính bảng 10 inch, hỗ trợ trình chiếu');

-- Thêm dịch vụ mẫu
INSERT INTO services (service_name, unit_price, description, is_active) VALUES
('Cà phê', 15000, 'Ly cà phê đen/ sữa, phục vụ tận nơi', 1),
('Bánh ngọt', 25000, 'Bánh ngọt các loại (bánh bông lan, bánh quy)', 1),
('Nước suối', 10000, 'Chai nước suối 500ml', 1),
('Trà đào', 20000, 'Trà đào mát lạnh', 1),
('Combo trà bánh', 40000, '1 trà đào + 2 bánh ngọt', 1),
('Ăn trưa', 80000, 'Suất ăn trưa văn phòng', 1);

select * from users