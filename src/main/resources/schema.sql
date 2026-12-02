-- 短视频拍摄设备租赁与排期系统 数据库初始化脚本
-- 数据库：video_rental  MySQL 8
CREATE DATABASE IF NOT EXISTS video_rental DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE video_rental;

DROP TABLE IF EXISTS rental_order;
DROP TABLE IF EXISTS equipment;
DROP TABLE IF EXISTS app_user;

-- 设备表：主键 + 业务字段 + 创建时间
CREATE TABLE equipment (
    id BIGINT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    category VARCHAR(50) NOT NULL,
    brand VARCHAR(50),
    daily_price DECIMAL(10,2) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT '可租',
    description VARCHAR(500),
    image VARCHAR(100),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 订单表：主键 + 外键 + 租期 + 金额 + 状态
CREATE TABLE rental_order (
    id BIGINT PRIMARY KEY,
    equipment_id BIGINT NOT NULL,
    equipment_name VARCHAR(100) NOT NULL,
    user_name VARCHAR(50) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    total_price DECIMAL(10,2) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT '已预订',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (equipment_id) REFERENCES equipment(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 用户表：实验三引入的登录会话场景
CREATE TABLE app_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    real_name VARCHAR(50)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 测试数据：设备（12 组）
INSERT INTO equipment (id,name,category,brand,daily_price,status,description,image) VALUES
(101,'索尼 A7M4 微单相机','相机','索尼',280,'可租','全画幅微单，适合短视频、访谈拍摄','camera.jpg'),
(102,'大疆 RS3 稳定器','稳定器','大疆',120,'可租','三轴手持稳定器，适合跟拍、运镜','gimbal.jpg'),
(103,'爱图仕 120D 补光灯','灯光','爱图仕',90,'可租','120W 影视灯，含柔光罩','light.jpg'),
(104,'罗德 VideoMic 指向麦','收音','罗德',60,'可租','机顶指向麦，适合户外收音','mic.jpg'),
(105,'索尼 24-70mm F2.8 镜头','镜头','索尼',200,'可租','标准变焦镜头，适合人像与产品拍摄','lens.jpg'),
(106,'南光 660 LED 面板灯','灯光','南光',70,'维修中','双色温面板灯，正在维修，暂不可租','light.jpg'),
(107,'大疆 Mini 4 Pro 无人机','配件','大疆',180,'可租','航拍设备，需遵守当地飞行规定','drone.jpg'),
(108,'神牛 SL60W 摄影灯','灯光','神牛',50,'可租','入门影视灯，适合小场景补光','light.jpg'),
(109,'佳能 EOS R6 Mark II 相机','相机','佳能',320,'可租','全画幅相机，视频与照片双修','camera.jpg'),
(110,'大疆 RS 4 稳定器','稳定器','大疆',150,'可租','新一代三轴稳定器，承重更强','gimbal.jpg'),
(111,'罗德 Wireless GO II 无线麦','收音','罗德',80,'可租','一拖二无线麦，适合双人访谈','mic.jpg'),
(112,'索尼 FE 85mm F1.8 人像镜头','镜头','索尼',150,'可租','人像定焦镜头，虚化自然','lens.jpg');

-- 测试数据：登录用户（密码为明文演示，仅课程环境使用）
INSERT INTO app_user (username,password,real_name) VALUES
('admin','123456','管理员'),
('demo','demo123','演示用户');

-- 测试数据：订单（2 组）
INSERT INTO rental_order (id,equipment_id,equipment_name,user_name,phone,start_date,end_date,total_price,status) VALUES
(1001,101,'索尼 A7M4 微单相机','演示用户','13800000000',DATE_ADD(CURDATE(),INTERVAL 1 DAY),DATE_ADD(CURDATE(),INTERVAL 2 DAY),560,'已预订'),
(1002,104,'罗德 VideoMic 指向麦','张三','13900000000',DATE_ADD(CURDATE(),INTERVAL 5 DAY),DATE_ADD(CURDATE(),INTERVAL 6 DAY),120,'已预订');
