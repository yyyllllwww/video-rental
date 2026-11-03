-- MySQL 表结构（可选升级路线）：当前演示用内存数据层，换数据库时按此建表。
CREATE TABLE equipment (
    id BIGINT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    category VARCHAR(50) NOT NULL,
    brand VARCHAR(50),
    daily_price DECIMAL(10,2) NOT NULL,
    status VARCHAR(20) NOT NULL,
    description VARCHAR(500)
);

CREATE TABLE rental_order (
    id BIGINT PRIMARY KEY,
    equipment_id BIGINT NOT NULL,
    equipment_name VARCHAR(100) NOT NULL,
    user_name VARCHAR(50) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    total_price DECIMAL(10,2) NOT NULL,
    status VARCHAR(20) NOT NULL,
    FOREIGN KEY (equipment_id) REFERENCES equipment(id)
);
