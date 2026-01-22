-- 智慧医疗预约管理系统数据库脚本
CREATE DATABASE IF NOT EXISTS medical DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE medical;

-- 用户信息表
CREATE TABLE IF NOT EXISTS user_account (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(50) NOT NULL UNIQUE,
  phone VARCHAR(20) NOT NULL UNIQUE,
  email VARCHAR(100),
  password_hash VARCHAR(255) NOT NULL,
  status VARCHAR(20) NOT NULL,
  created_at DATETIME NOT NULL,
  updated_at DATETIME NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 就诊人信息表
CREATE TABLE IF NOT EXISTS patient_profile (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  name VARCHAR(50) NOT NULL,
  id_card VARCHAR(30),
  gender VARCHAR(10),
  birthday DATE,
  phone VARCHAR(20),
  relationship VARCHAR(20),
  created_at DATETIME NOT NULL,
  updated_at DATETIME NULL,
  INDEX idx_patient_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 科室信息表
CREATE TABLE IF NOT EXISTS department (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(50) NOT NULL,
  category VARCHAR(50),
  description VARCHAR(255),
  status VARCHAR(20) NOT NULL,
  created_at DATETIME NOT NULL,
  updated_at DATETIME NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 医生信息表
CREATE TABLE IF NOT EXISTS doctor (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  department_id BIGINT NOT NULL,
  name VARCHAR(50) NOT NULL,
  title VARCHAR(50),
  specialty VARCHAR(255),
  avatar VARCHAR(255),
  status VARCHAR(20) NOT NULL,
  created_at DATETIME NOT NULL,
  updated_at DATETIME NULL,
  INDEX idx_doctor_department_id (department_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 医生排班表
CREATE TABLE IF NOT EXISTS doctor_schedule (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  doctor_id BIGINT NOT NULL,
  date DATE NOT NULL,
  time_slot VARCHAR(30) NOT NULL,
  quota INT NOT NULL,
  remaining INT NOT NULL,
  created_at DATETIME NOT NULL,
  INDEX idx_schedule_doctor_id (doctor_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 预约挂号表
CREATE TABLE IF NOT EXISTS appointment (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  patient_id BIGINT NOT NULL,
  department_id BIGINT NOT NULL,
  doctor_id BIGINT NOT NULL,
  schedule_id BIGINT NULL,
  visit_date DATE NOT NULL,
  time_slot VARCHAR(30) NOT NULL,
  status VARCHAR(20) NOT NULL,
  fee INT NOT NULL,
  created_at DATETIME NOT NULL,
  updated_at DATETIME NULL,
  INDEX idx_appointment_patient_id (patient_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 订单支付表
CREATE TABLE IF NOT EXISTS payment_order (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  appointment_id BIGINT NOT NULL,
  amount INT NOT NULL,
  pay_channel VARCHAR(20) NOT NULL,
  status VARCHAR(20) NOT NULL,
  transaction_no VARCHAR(64),
  created_at DATETIME NOT NULL,
  paid_at DATETIME NULL,
  INDEX idx_payment_appointment_id (appointment_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 电子处方表
CREATE TABLE IF NOT EXISTS prescription (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  patient_id BIGINT NOT NULL,
  doctor_id BIGINT NOT NULL,
  diagnosis VARCHAR(500),
  status VARCHAR(20) NOT NULL,
  created_at DATETIME NOT NULL,
  INDEX idx_prescription_patient_id (patient_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 处方明细表
CREATE TABLE IF NOT EXISTS prescription_item (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  prescription_id BIGINT NOT NULL,
  medicine_name VARCHAR(100) NOT NULL,
  dosage VARCHAR(50) NOT NULL,
  frequency VARCHAR(50) NOT NULL,
  duration VARCHAR(50) NOT NULL,
  INDEX idx_prescription_item_pid (prescription_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 检查检验报告表
CREATE TABLE IF NOT EXISTS inspection_report (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  patient_id BIGINT NOT NULL,
  report_type VARCHAR(50) NOT NULL,
  summary VARCHAR(500),
  details VARCHAR(2000),
  created_at DATETIME NOT NULL,
  INDEX idx_report_patient_id (patient_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 系统配置表
CREATE TABLE IF NOT EXISTS system_config (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  config_key VARCHAR(50) NOT NULL UNIQUE,
  config_value VARCHAR(200) NOT NULL,
  description VARCHAR(200),
  updated_at DATETIME NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 医院基础信息表
CREATE TABLE IF NOT EXISTS hospital_info (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(100) NOT NULL,
  address VARCHAR(200),
  phone VARCHAR(200),
  intro VARCHAR(500),
  features VARCHAR(500),
  created_at DATETIME NOT NULL,
  updated_at DATETIME NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 基础数据示例
INSERT INTO hospital_info (name, address, phone, intro, features, created_at)
VALUES ('智慧医疗中心', '上海市示例路88号', '400-800-1234', '三甲综合医院，提供全流程就诊服务。', '智慧挂号、一站式缴费、报告查询', NOW())
ON DUPLICATE KEY UPDATE name = VALUES(name);

-- 基础科室
INSERT INTO department (id, name, category, description, status, created_at)
VALUES
  (1, '内科', '临床科室', '常见内科疾病诊疗', 'ENABLED', NOW()),
  (2, '外科', '临床科室', '普外、创伤、微创手术', 'ENABLED', NOW()),
  (3, '儿科', '临床科室', '儿童常见疾病诊疗', 'ENABLED', NOW())
ON DUPLICATE KEY UPDATE name = VALUES(name), category = VALUES(category), description = VALUES(description), status = VALUES(status);

-- 基础医生，每科室至少3位
INSERT INTO doctor (id, department_id, name, title, specialty, avatar, status, created_at)
VALUES
  -- 内科
  (11, 1, '王晨', '主任医师', '高血压、糖尿病管理', NULL, 'ENABLED', NOW()),
  (12, 1, '李蓉', '副主任医师', '心血管疾病、胸痛', NULL, 'ENABLED', NOW()),
  (13, 1, '周航', '主治医师', '消化系统疾病', NULL, 'ENABLED', NOW()),
  -- 外科
  (21, 2, '赵磊', '主任医师', '普外、疝气及甲状腺', NULL, 'ENABLED', NOW()),
  (22, 2, '陈锋', '副主任医师', '创伤及微创手术', NULL, 'ENABLED', NOW()),
  (23, 2, '孙宁', '主治医师', '胆囊结石、阑尾炎', NULL, 'ENABLED', NOW()),
  -- 儿科
  (31, 3, '刘彤', '主任医师', '儿童呼吸道感染、哮喘', NULL, 'ENABLED', NOW()),
  (32, 3, '何静', '副主任医师', '儿童消化及营养', NULL, 'ENABLED', NOW()),
  (33, 3, '张弛', '主治医师', '儿童发热、过敏', NULL, 'ENABLED', NOW())
ON DUPLICATE KEY UPDATE department_id = VALUES(department_id), name = VALUES(name), title = VALUES(title), specialty = VALUES(specialty), status = VALUES(status);

-- 基础排班：未来三天，每名医生上午/下午各一档，可预约号源10
INSERT INTO doctor_schedule (doctor_id, date, time_slot, quota, remaining, created_at)
SELECT d.id,
       CURDATE() + INTERVAL seq.day_offset DAY AS date,
       seq.time_slot,
       10,
       10,
       NOW()
FROM doctor d
JOIN (
  SELECT 0 AS day_offset, '上午 09:00-11:30' AS time_slot
  UNION ALL SELECT 0, '下午 14:00-16:30'
  UNION ALL SELECT 1, '上午 09:00-11:30'
  UNION ALL SELECT 1, '下午 14:00-16:30'
  UNION ALL SELECT 2, '上午 09:00-11:30'
  UNION ALL SELECT 2, '下午 14:00-16:30'
) AS seq;

-- 用户与就诊人
INSERT INTO user_account (id, username, phone, email, password_hash, status, created_at, updated_at)
VALUES
  (101, 'alice', '13800000001', 'alice@example.com', '$2a$10$alicehash', 'ACTIVE', NOW(), NOW()),
  (102, 'bob',   '13800000002', 'bob@example.com',   '$2a$10$bobhash',   'ACTIVE', NOW(), NOW())
ON DUPLICATE KEY UPDATE username = VALUES(username), phone = VALUES(phone), email = VALUES(email), password_hash = VALUES(password_hash), status = VALUES(status), updated_at = NOW();

INSERT INTO patient_profile (id, user_id, name, id_card, gender, birthday, phone, relationship, created_at, updated_at)
VALUES
  (1001, 101, '张小明', '310101199001011234', '男', '1990-01-01', '13800000001', '本人', NOW(), NOW()),
  (1002, 101, '张妈妈', '310101196501015678', '女', '1965-01-01', '13800000003', '母亲', NOW(), NOW()),
  (1003, 102, '李小红', '310101199202023456', '女', '1992-02-02', '13800000002', '本人', NOW(), NOW())
ON DUPLICATE KEY UPDATE user_id = VALUES(user_id), name = VALUES(name), phone = VALUES(phone), relationship = VALUES(relationship), updated_at = NOW();

-- 预约与支付示例
INSERT INTO appointment (id, patient_id, department_id, doctor_id, schedule_id, visit_date, time_slot, status, fee, created_at, updated_at)
VALUES
  (5001, 1001, 1, 11, NULL, CURDATE(), '上午 09:00-11:30', 'BOOKED', 3000, NOW(), NOW()),
  (5002, 1003, 2, 22, NULL, CURDATE() + INTERVAL 1 DAY, '下午 14:00-16:30', 'PAID', 4500, NOW(), NOW())
ON DUPLICATE KEY UPDATE status = VALUES(status), updated_at = NOW();

INSERT INTO payment_order (id, appointment_id, amount, pay_channel, status, transaction_no, created_at, paid_at)
VALUES
  (6001, 5002, 4500, 'WECHAT', 'SUCCESS', 'TXN123456', NOW(), NOW())
ON DUPLICATE KEY UPDATE status = VALUES(status), transaction_no = VALUES(transaction_no), paid_at = VALUES(paid_at);

-- 处方与明细
INSERT INTO prescription (id, patient_id, doctor_id, diagnosis, status, created_at)
VALUES
  (7001, 1001, 11, '上呼吸道感染', 'ISSUED', NOW())
ON DUPLICATE KEY UPDATE diagnosis = VALUES(diagnosis), status = VALUES(status);

INSERT INTO prescription_item (id, prescription_id, medicine_name, dosage, frequency, duration)
VALUES
  (8001, 7001, '阿莫西林胶囊 0.5g', '1粒', 'tid', '5天'),
  (8002, 7001, '氯雷他定片 10mg', '1片', 'qn', '5天')
ON DUPLICATE KEY UPDATE medicine_name = VALUES(medicine_name), dosage = VALUES(dosage), frequency = VALUES(frequency), duration = VALUES(duration);

-- 检查检验报告
INSERT INTO inspection_report (id, patient_id, report_type, summary, details, created_at)
VALUES
  (9001, 1001, '血常规', '白细胞正常', 'WBC 6.0; RBC 4.5; Hb 135', NOW())
ON DUPLICATE KEY UPDATE summary = VALUES(summary), details = VALUES(details);

-- 系统配置
INSERT INTO system_config (id, config_key, config_value, description, updated_at)
VALUES
  (1, 'payment.timeout.minutes', '30', '支付超时分钟数', NOW()),
  (2, 'appointment.daily.limit', '5', '单日预约上限', NOW())
ON DUPLICATE KEY UPDATE config_value = VALUES(config_value), description = VALUES(description), updated_at = NOW();

-- ==========================================
-- 2026-01-22 医生登录和权限管理功能更新
-- ==========================================

-- 1. 添加用户角色字段
ALTER TABLE user_account 
ADD COLUMN IF NOT EXISTS role VARCHAR(20) DEFAULT 'PATIENT' COMMENT '用户角色: PATIENT-患者, DOCTOR-医生' AFTER password_hash;

-- 2. 添加医生关联字段
ALTER TABLE user_account 
ADD COLUMN IF NOT EXISTS doctor_id BIGINT NULL COMMENT '关联的医生ID(仅医生角色使用)' AFTER role;

-- 3. 更新现有用户为患者角色
UPDATE user_account SET role = 'PATIENT' WHERE role IS NULL OR role = '';

-- 4. 创建医生测试账号（密码: doctor123，SHA-256哈希）
INSERT INTO user_account (username, phone, email, password_hash, role, status, created_at)
VALUES 
  ('doctor_wang', '13900000011', 'wang@hospital.com', 'f348d5628621f3d8f59c8cabda0f8eb0aa7e0514a90be7571020b1336f26c113', 'DOCTOR', 'ACTIVE', NOW()),
  ('doctor_chen', '13900000022', 'chen@hospital.com', 'f348d5628621f3d8f59c8cabda0f8eb0aa7e0514a90be7571020b1336f26c113', 'DOCTOR', 'ACTIVE', NOW()),
  ('doctor_zhang', '13900000033', 'zhang@hospital.com', 'f348d5628621f3d8f59c8cabda0f8eb0aa7e0514a90be7571020b1336f26c113', 'DOCTOR', 'ACTIVE', NOW())
ON DUPLICATE KEY UPDATE 
  password_hash = VALUES(password_hash),
  role = VALUES(role),
  updated_at = NOW();

-- 5. 关联医生账号到医生信息
UPDATE user_account SET doctor_id = 11 WHERE username = 'doctor_wang';
UPDATE user_account SET doctor_id = 22 WHERE username = 'doctor_chen';
UPDATE user_account SET doctor_id = 33 WHERE username = 'doctor_zhang';

-- 6. 添加索引优化查询性能
CREATE INDEX IF NOT EXISTS idx_user_role ON user_account(role);
CREATE INDEX IF NOT EXISTS idx_user_doctor_id ON user_account(doctor_id);

-- ==========================================
-- 功能说明:
-- 1. user_account.role: 区分患者(PATIENT)和医生(DOCTOR)
-- 2. user_account.doctor_id: 医生账号关联到doctor表的ID
-- 3. 医生账号可以管理自己的排班信息
-- 4. 患者账号只能查看和预约，无排班管理权限
-- 测试账号:
--   医生: doctor_wang/doctor123 (医生ID: 11-王晨)
--   医生: doctor_chen/doctor123 (医生ID: 22-陈锋)
--   医生: doctor_zhang/doctor123 (医生ID: 33-张弛)
-- ==========================================
