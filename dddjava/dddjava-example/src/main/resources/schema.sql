-- ===========================================================
-- DDDJava 示例应用 - H2 数据库初始化脚本
-- ===========================================================
-- 本脚本在应用启动时自动执行，创建用户表结构。
-- 仅在 H2 开发环境中使用，MySQL 环境请手动建表。
-- ===========================================================

-- 用户表
CREATE TABLE IF NOT EXISTS user (
    -- 主键：雪花算法生成的 64 位长整型 ID
    id BIGINT NOT NULL PRIMARY KEY,
    -- 用户名（全局唯一，不可修改）
    username VARCHAR(50) NOT NULL,
    -- 密码（加密存储）
    password VARCHAR(255) NOT NULL,
    -- 昵称
    nickname VARCHAR(50) DEFAULT NULL,
    -- 邮箱（全局唯一）
    email VARCHAR(100) NOT NULL,
    -- 手机号
    phone VARCHAR(20) DEFAULT NULL,
    -- 头像 URL
    avatar VARCHAR(500) DEFAULT NULL,
    -- 用户状态：ACTIVE/DISABLED/DELETED
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    -- 最后登录时间
    last_login_time DATETIME DEFAULT NULL,
    -- 创建时间
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    -- 更新时间
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    -- 创建人
    create_by VARCHAR(50) DEFAULT NULL,
    -- 更新人
    update_by VARCHAR(50) DEFAULT NULL,
    -- 逻辑删除标记
    deleted TINYINT(1) DEFAULT 0,
    -- 乐观锁版本号
    version INT DEFAULT 0,

    -- 唯一索引
    UNIQUE KEY uk_username (username),
    UNIQUE KEY uk_email (email),
    UNIQUE KEY uk_phone (phone)
);

-- 插入测试数据
INSERT INTO user (id, username, password, nickname, email, phone, avatar, status, last_login_time, create_time, update_time, deleted, version) VALUES
(1001, 'admin', 'admin123', '系统管理员', 'admin@dddjava.com', '13800000001', 'https://api.dicebear.com/7.x/initials/svg?seed=admin', 'ACTIVE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0, 0),
(1002, 'zhangsan', '123456', '张三', 'zhangsan@example.com', '13800000002', 'https://api.dicebear.com/7.x/initials/svg?seed=zhangsan', 'ACTIVE', null, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0, 0),
(1003, 'lisi', '123456', '李四', 'lisi@example.com', '13800000003', 'https://api.dicebear.com/7.x/initials/svg?seed=lisi', 'DISABLED', null, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0, 0),
(1004, 'wangwu', '123456', '王五', 'wangwu@example.com', '13800000004', 'https://api.dicebear.com/7.x/initials/svg?seed=wangwu', 'ACTIVE', null, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0, 0);