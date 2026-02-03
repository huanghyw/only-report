-- only-report 数据库初始化脚本
-- 创建数据库
CREATE DATABASE IF NOT EXISTS only_report DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE only_report;

-- 用户表
CREATE TABLE IF NOT EXISTS `sys_user` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    `username` VARCHAR(50) NOT NULL COMMENT '用户名',
    `password` VARCHAR(100) NOT NULL COMMENT '密码',
    `nickname` VARCHAR(50) COMMENT '昵称',
    `email` VARCHAR(100) COMMENT '邮箱',
    `phone` VARCHAR(20) COMMENT '手机号',
    `avatar` VARCHAR(255) COMMENT '头像',
    `status` TINYINT DEFAULT 1 COMMENT '状态: 0-禁用, 1-启用',
    `role` VARCHAR(20) DEFAULT 'USER' COMMENT '角色: ADMIN-管理员, USER-普通用户',
    `created_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标识: 0-未删除, 1-已删除',
    UNIQUE KEY `uk_username` (`username`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 数据源配置表
CREATE TABLE IF NOT EXISTS `report_datasource` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '数据源ID',
    `name` VARCHAR(100) NOT NULL COMMENT '数据源名称',
    `type` VARCHAR(20) NOT NULL COMMENT '类型: mysql, postgresql, api',
    `host` VARCHAR(100) COMMENT '主机地址',
    `port` INT COMMENT '端口',
    `database_name` VARCHAR(100) COMMENT '数据库名称',
    `username` VARCHAR(100) COMMENT '用户名',
    `password` VARCHAR(255) COMMENT '密码',
    `api_url` VARCHAR(500) COMMENT 'API地址',
    `api_method` VARCHAR(10) DEFAULT 'GET' COMMENT 'API方法',
    `api_headers` TEXT COMMENT 'API请求头(JSON)',
    `api_body` TEXT COMMENT 'API请求体(JSON)',
    `status` TINYINT DEFAULT 1 COMMENT '状态: 0-禁用, 1-启用',
    `remark` VARCHAR(500) COMMENT '备注',
    `created_by` BIGINT COMMENT '创建人',
    `created_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标识',
    KEY `idx_status` (`status`),
    KEY `idx_created_by` (`created_by`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='数据源配置表';

-- 报表模板表
CREATE TABLE IF NOT EXISTS `report_template` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '报表ID',
    `name` VARCHAR(100) NOT NULL COMMENT '报表名称',
    `description` VARCHAR(500) COMMENT '报表描述',
    `thumbnail` TEXT COMMENT '缩略图(Base64)',
    `config` LONGTEXT NOT NULL COMMENT '报表配置(JSON)',
    `status` TINYINT DEFAULT 1 COMMENT '状态: 0-草稿, 1-已发布',
    `view_count` INT DEFAULT 0 COMMENT '浏览次数',
    `created_by` BIGINT COMMENT '创建人',
    `created_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标识',
    KEY `idx_status` (`status`),
    KEY `idx_created_by` (`created_by`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='报表模板表';

-- 图表配置表
CREATE TABLE IF NOT EXISTS `report_chart` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '图表ID',
    `report_id` BIGINT NOT NULL COMMENT '报表ID',
    `title` VARCHAR(100) NOT NULL COMMENT '图表标题',
    `chart_type` VARCHAR(20) NOT NULL COMMENT '图表类型: line, bar, pie, radar, scatter',
    `config` LONGTEXT NOT NULL COMMENT '图表配置(JSON)',
    `data_config` LONGTEXT COMMENT '数据配置(JSON)',
    `position_x` INT DEFAULT 0 COMMENT 'X坐标',
    `position_y` INT DEFAULT 0 COMMENT 'Y坐标',
    `width` INT DEFAULT 400 COMMENT '宽度',
    `height` INT DEFAULT 300 COMMENT '高度',
    `order_num` INT DEFAULT 0 COMMENT '排序号',
    `created_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标识',
    KEY `idx_report_id` (`report_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='图表配置表';

-- 导出记录表
CREATE TABLE IF NOT EXISTS `report_export_log` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '导出ID',
    `report_id` BIGINT NOT NULL COMMENT '报表ID',
    `export_type` VARCHAR(20) NOT NULL COMMENT '导出类型: pdf, excel, image',
    `file_name` VARCHAR(200) NOT NULL COMMENT '文件名',
    `file_path` VARCHAR(500) COMMENT '文件路径',
    `file_size` BIGINT COMMENT '文件大小',
    `status` TINYINT DEFAULT 1 COMMENT '状态: 0-失败, 1-成功',
    `error_msg` VARCHAR(500) COMMENT '错误信息',
    `created_by` BIGINT COMMENT '导出人',
    `created_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '导出时间',
    KEY `idx_report_id` (`report_id`),
    KEY `idx_created_by` (`created_by`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='导出记录表';

-- 初始化管理员账号 (密码: admin123)
INSERT INTO `sys_user` (`username`, `password`, `nickname`, `email`, `role`) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '管理员', 'admin@onlyreport.com', 'ADMIN'),
('test', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '测试用户', 'test@onlyreport.com', 'USER');

-- 说明: 密码 'admin123' 的 BCrypt 加密结果
