-- Online Toolbox Database Schema
-- Charset: utf8mb4 to support full Unicode
-- Note: When running via Docker, the database is created by MYSQL_DATABASE env var.
-- For manual setup, uncomment the following:
-- CREATE DATABASE IF NOT EXISTS online_toolbox DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
-- USE online_toolbox;

-- Force UTF-8 for this session (critical for Docker init scripts)
SET NAMES utf8mb4;
SET CHARACTER SET utf8mb4;

-- User table
CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE COMMENT 'Login username',
    password VARCHAR(100) NOT NULL COMMENT 'Encrypted password',
    nickname VARCHAR(50) NOT NULL COMMENT 'Display name',
    email VARCHAR(100) DEFAULT NULL COMMENT 'Email address',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '1=active, 0=disabled',
    role VARCHAR(20) NOT NULL DEFAULT 'USER' COMMENT 'USER or ADMIN',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='System users';

-- Tool category table
CREATE TABLE IF NOT EXISTS tool_category (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL COMMENT 'Category name',
    icon VARCHAR(50) DEFAULT NULL COMMENT 'Icon class name',
    sort_order INT NOT NULL DEFAULT 0 COMMENT 'Sort order',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '1=active, 0=disabled',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Tool categories';

-- Tool table
CREATE TABLE IF NOT EXISTS tool (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    category_id BIGINT NOT NULL COMMENT 'Category ID',
    name VARCHAR(100) NOT NULL COMMENT 'Tool name',
    code VARCHAR(50) NOT NULL UNIQUE COMMENT 'Tool code',
    description VARCHAR(500) DEFAULT NULL COMMENT 'Tool description',
    icon VARCHAR(50) DEFAULT NULL COMMENT 'Icon class name',
    route_path VARCHAR(100) DEFAULT NULL COMMENT 'Frontend route path',
    sort_order INT NOT NULL DEFAULT 0 COMMENT 'Sort order',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '1=active, 0=disabled',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_category (category_id),
    INDEX idx_code (code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Tools';

-- Tool usage log table
CREATE TABLE IF NOT EXISTS tool_usage_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tool_id BIGINT DEFAULT NULL COMMENT 'Tool ID',
    user_id BIGINT DEFAULT NULL COMMENT 'User ID (nullable for anonymous)',
    tool_code VARCHAR(50) NOT NULL COMMENT 'Tool code',
    input_summary VARCHAR(200) DEFAULT NULL COMMENT 'Input summary',
    result_status TINYINT DEFAULT 1 COMMENT '1=success, 0=fail',
    ip_address VARCHAR(50) DEFAULT NULL COMMENT 'Client IP',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_tool_code (tool_code),
    INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Tool usage logs';

-- ============================================
-- Initial Data
-- ============================================

-- Admin user (password: admin123, encrypted with salt)
INSERT INTO sys_user (username, password, nickname, email, status, role) VALUES
('admin', '2a4e1b837e8e9b3f6c5d4a2b1c0e9f8d', '管理员', 'admin@toolbox.com', 1, 'ADMIN');

-- Test user (password: user123, encrypted with salt)
INSERT INTO sys_user (username, password, nickname, email, status, role) VALUES
('testuser', 'e5d8f2a1b3c4d5e6f7a8b9c0d1e2f3a4', '测试用户', 'test@toolbox.com', 1, 'USER');

-- Tool categories
INSERT INTO tool_category (name, icon, sort_order, status) VALUES
('文本工具', 'el-icon-edit-outline', 1, 1),
('文件转换', 'el-icon-document', 2, 1),
('加解密工具', 'el-icon-lock', 3, 1);

-- Tools
INSERT INTO tool (category_id, name, code, description, icon, route_path, sort_order, status) VALUES
(1, '大小写转换', 'CASE_CONVERT', '支持全大写、全小写、驼峰命名、下划线命名等多种格式转换', 'el-icon-sort', '/tools/case-convert', 1, 1),
(1, 'Base64 编解码', 'BASE64', '将文本编码为 Base64 或将 Base64 解码为原始文本', 'el-icon-connection', '/tools/base64', 2, 1),
(1, 'URL 编解码', 'URL_ENCODE', '对 URL 字符串进行编码或解码', 'el-icon-link', '/tools/url-encode', 3, 1),
(1, '哈希生成器', 'HASH', '生成 MD5、SHA-1、SHA-256、SHA-512 哈希值', 'el-icon-key', '/tools/hash', 4, 1),
(1, '正则测试', 'REGEX_TEST', '在线测试正则表达式，支持匹配结果展示和捕获分组高亮', 'el-icon-search', '/tools/regex-tester', 5, 1),
(2, 'Word 转 PDF', 'WORD_TO_PDF', '将 Word 文档（.docx）转换为 PDF 格式', 'el-icon-document-copy', '/tools/word-to-pdf', 1, 1),
(3, 'AES 加解密', 'AES', 'AES 对称加密与解密', 'el-icon-lock', '/tools/aes', 1, 1),
(3, 'DES 加解密', 'DES', 'DES 对称加密与解密', 'el-icon-unlock', '/tools/des', 2, 1),
(3, 'MD5 摘要', 'MD5', '生成 MD5 消息摘要', 'el-icon-finished', '/tools/md5', 3, 1);
