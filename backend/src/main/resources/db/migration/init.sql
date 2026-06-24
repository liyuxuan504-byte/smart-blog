-- ============================================
-- 智能博客系统 数据库初始化脚本
-- ============================================

CREATE DATABASE IF NOT EXISTS smart_blog
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE smart_blog;

-- 用户表
CREATE TABLE IF NOT EXISTS users (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    username    VARCHAR(50)  NOT NULL UNIQUE COMMENT '用户名',
    password    VARCHAR(255) NOT NULL COMMENT 'BCrypt加密密码',
    email       VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    avatar      VARCHAR(255) DEFAULT NULL COMMENT '头像URL',
    created_at  DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
    INDEX idx_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- 文章表
CREATE TABLE IF NOT EXISTS articles (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    title       VARCHAR(200) NOT NULL COMMENT '标题',
    content     LONGTEXT     NOT NULL COMMENT '内容(Markdown)',
    summary     VARCHAR(500) DEFAULT NULL COMMENT '摘要',
    category    VARCHAR(50)  DEFAULT NULL COMMENT '分类',
    tags        VARCHAR(255) DEFAULT NULL COMMENT '标签(JSON数组)',
    status      TINYINT      DEFAULT 0 COMMENT '0=草稿 1=发布',
    user_id     BIGINT       NOT NULL COMMENT '作者ID',
    view_count  INT          DEFAULT 0 COMMENT '浏览量',
    created_at  DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at  DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_user_id (user_id),
    INDEX idx_category (category),
    INDEX idx_status_created (status, created_at),
    INDEX idx_title (title),
    FULLTEXT INDEX ft_title_summary (title, summary)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='文章表';

-- 评论表
CREATE TABLE IF NOT EXISTS comments (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    content     TEXT         NOT NULL COMMENT '评论内容',
    user_id     BIGINT       NOT NULL COMMENT '评论者ID',
    article_id  BIGINT       NOT NULL COMMENT '文章ID',
    parent_id   BIGINT       DEFAULT NULL COMMENT '父评论ID(NULL=顶级评论)',
    created_at  DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '评论时间',
    INDEX idx_article_id (article_id),
    INDEX idx_user_id (user_id),
    INDEX idx_parent_id (parent_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='评论表';
