-- 创建数据库
CREATE DATABASE IF NOT EXISTS smart_home DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE smart_home;

-- 火灾报警记录表
CREATE TABLE IF NOT EXISTS fire_alert (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    time VARCHAR(20) NOT NULL COMMENT '时间',
    tip INT NOT NULL COMMENT '状态：0火灾警告，1正常',
    INDEX idx_time (time) COMMENT '时间索引'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='火灾报警记录';

-- 灯光控制记录表
CREATE TABLE IF NOT EXISTS light_control (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    time VARCHAR(20) NOT NULL COMMENT '时间',
    light INT NOT NULL COMMENT '状态：0关灯，1开灯',
    INDEX idx_time (time) COMMENT '时间索引'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='灯光控制记录'; 