-- ============================================
-- GameHub 数据库初始化脚本
-- 游戏信息聚合与数据分析平台
-- ============================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS gamehub DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE gamehub;

-- ============================================
-- 1. 游戏表
-- ============================================
DROP TABLE IF EXISTS `game`;
CREATE TABLE `game` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `appid` INT NOT NULL COMMENT 'Steam AppID',
    `name` VARCHAR(255) NOT NULL COMMENT '游戏名称',
    `description` TEXT COMMENT '游戏简介',
    `genres` VARCHAR(500) COMMENT '类型列表（JSON格式）',
    `platforms` VARCHAR(500) COMMENT '平台列表（JSON格式）',
    `developers` VARCHAR(500) COMMENT '开发商列表',
    `publishers` VARCHAR(500) COMMENT '发行商列表',
    `release_date` DATE COMMENT '发售日期',
    `price` DECIMAL(10,2) COMMENT '价格（元）',
    `rating` DECIMAL(3,1) COMMENT 'RAWG 评分（0-5）',
    `metacritic` INT COMMENT 'Metacritic 评分（0-100）',
    `cover_url` VARCHAR(500) COMMENT '封面图URL',
    `screenshots` TEXT COMMENT '截图URL列表（JSON格式）',
    `tags` VARCHAR(1000) COMMENT '标签列表（JSON格式）',
    `positive_ratings` INT DEFAULT 0 COMMENT 'Steam 好评数',
    `negative_ratings` INT DEFAULT 0 COMMENT 'Steam 差评数',
    `average_playtime` INT COMMENT '平均游玩时长（分钟）',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_appid` (`appid`),
    KEY `idx_name` (`name`),
    KEY `idx_metacritic` (`metacritic`),
    KEY `idx_release_date` (`release_date`),
    KEY `idx_rating` (`rating`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='游戏表';

-- ============================================
-- 2. 用户表
-- ============================================
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `username` VARCHAR(50) NOT NULL COMMENT '用户名',
    `password` VARCHAR(255) NOT NULL COMMENT '密码（BCrypt加密）',
    `email` VARCHAR(100) COMMENT '邮箱',
    `avatar` VARCHAR(500) COMMENT '头像URL',
    `role` VARCHAR(20) DEFAULT 'USER' COMMENT '角色（USER/ADMIN）',
    `status` TINYINT DEFAULT 1 COMMENT '状态（1正常/0禁用）',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`),
    UNIQUE KEY `uk_email` (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 插入默认管理员账号（密码：admin123）
INSERT INTO `user` (`username`, `password`, `email`, `role`, `status`) VALUES
('admin', '$2a$10$EqKcp1WwVQ3QZ6yB6qJ6X.xhE5t5e5e5e5e5e5e5e5e5e5e5e5e5', 'admin@gamehub.com', 'ADMIN', 1);

-- ============================================
-- 3. 用户收藏表
-- ============================================
DROP TABLE IF EXISTS `user_favorite`;
CREATE TABLE `user_favorite` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `game_id` BIGINT NOT NULL COMMENT '游戏ID',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '收藏时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_game` (`user_id`, `game_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_game_id` (`game_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户收藏表';

-- ============================================
-- 4. 用户评分表
-- ============================================
DROP TABLE IF EXISTS `user_rating`;
CREATE TABLE `user_rating` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `game_id` BIGINT NOT NULL COMMENT '游戏ID',
    `score` TINYINT NOT NULL COMMENT '评分（1-5）',
    `comment` TEXT COMMENT '评论内容',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_game` (`user_id`, `game_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_game_id` (`game_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户评分表';

-- ============================================
-- 5. 浏览历史表
-- ============================================
DROP TABLE IF EXISTS `browse_history`;
CREATE TABLE `browse_history` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `game_id` BIGINT NOT NULL COMMENT '游戏ID',
    `browse_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '浏览时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_game_id` (`game_id`),
    KEY `idx_browse_time` (`browse_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='浏览历史表';

-- ============================================
-- 6. 资讯表
-- ============================================
DROP TABLE IF EXISTS `news`;
CREATE TABLE `news` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `title` VARCHAR(500) NOT NULL COMMENT '资讯标题',
    `source` VARCHAR(100) COMMENT '来源',
    `url` VARCHAR(500) COMMENT '原文链接',
    `pic_url` VARCHAR(500) COMMENT '配图URL',
    `content` TEXT COMMENT '资讯内容',
    `category` VARCHAR(50) COMMENT '分类（行业新闻/新游上线/电竞赛事/攻略技巧）',
    `publish_time` DATETIME COMMENT '发布时间',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_category` (`category`),
    KEY `idx_publish_time` (`publish_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='资讯表';

-- ============================================
-- 完成！
-- ============================================
SELECT '数据库初始化完成！' AS message;
