-- 词词背系统数据库结构脚本
-- 根据基础设计文档创建

-- 创建用户表
CREATE TABLE IF NOT EXISTS `user` (
  `user_id` VARCHAR(50) NOT NULL COMMENT '用户ID',
  `username` VARCHAR(50) NOT NULL COMMENT '用户名',
  `password` VARCHAR(100) NOT NULL COMMENT '密码',
  `email` VARCHAR(100) NOT NULL COMMENT '注册邮箱',
  `register_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
  `current_category_id` BIGINT DEFAULT NULL COMMENT '当前选择词库id',
  `current_learned_count` INT DEFAULT 0 COMMENT '当前词库已学习数量',
  `current_total_words` INT DEFAULT 0 COMMENT '当前词库单词总量',
  `total_learn` INT DEFAULT 0 COMMENT '已背单词数量（累计所有词库的学习总量）',
  `total_learning_time` INT DEFAULT 0 COMMENT '总学习时间（单位：分钟）',
  `deleted` INT DEFAULT 0 COMMENT '已删除账号（1=已删除，0=正常）',
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 创建已背诵单词表（记忆记录表）
CREATE TABLE IF NOT EXISTS `memory_record` (
  `id` INT AUTO_INCREMENT NOT NULL COMMENT '主键ID',
  `user_id` VARCHAR(50) NOT NULL COMMENT '用户ID',
  `word_id` INT NOT NULL COMMENT '单词ID（与stardict表关联）',
  `phase` INT DEFAULT 0 COMMENT '记忆阶段（0-5级，0=初识，1-4=复习中，5=已掌握）',
  `next_review_time` DATETIME NOT NULL COMMENT '下次复习时间',
  `is_mastered` INT DEFAULT 0 COMMENT '是否已掌握（1=已掌握，0=未掌握）',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '首次学习时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `idx_user_word` (`user_id`, `word_id`),
  INDEX `idx_next_review` (`next_review_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='已背诵单词表';

-- 创建词库表
CREATE TABLE IF NOT EXISTS `word_library` (
  `id` BIGINT AUTO_INCREMENT NOT NULL COMMENT '主键ID',
  `creator_id` BIGINT NOT NULL COMMENT '创建人ID',
  `library_id` BIGINT NOT NULL COMMENT '词库ID（与词库索引表关联）',
  `word_id` INT NOT NULL COMMENT '单词ID（与stardict表关联）',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `idx_library_word` (`library_id`, `word_id`),
  INDEX `idx_library` (`library_id`),
  INDEX `idx_word` (`word_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='词库表';

-- 创建词库索引表
CREATE TABLE IF NOT EXISTS `library_index` (
  `library_id` BIGINT AUTO_INCREMENT NOT NULL COMMENT '词库ID（唯一标识，区分同名词库）',
  `creator_id` BIGINT NOT NULL COMMENT '创建人ID',
  `library_name` VARCHAR(100) NOT NULL COMMENT '词库名',
  `total_words` INT DEFAULT 0 COMMENT '词库名词汇总数',
  `is_public` INT DEFAULT 1 COMMENT '是否公开（1=公开，0=私有）',
  `popularity` INT DEFAULT 0 COMMENT '热门程度（统计被其他用户选择的次数）',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `description` VARCHAR(255) DEFAULT NULL COMMENT '词库描述',
  PRIMARY KEY (`library_id`),
  INDEX `idx_creator` (`creator_id`),
  INDEX `idx_popularity` (`popularity`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='词库索引表';

-- 创建学习记录表
CREATE TABLE IF NOT EXISTS `date_record` (
  `record_id` INT AUTO_INCREMENT NOT NULL COMMENT '记录ID',
  `user_id` VARCHAR(50) NOT NULL COMMENT '用户ID',
  `date` DATE NOT NULL COMMENT '学习日期',
  `learn_count` INT DEFAULT 0 COMMENT '学习单词数',
  `review_count` INT DEFAULT 0 COMMENT '复习单词数',
  `learning_time` INT DEFAULT 0 COMMENT '学习时长（分钟）',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`record_id`),
  UNIQUE KEY `idx_user_date` (`user_id`, `date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学习记录表';

-- 插入官方词库数据
INSERT INTO `library_index` (`creator_id`, `library_name`, `total_words`, `is_public`, `description`) VALUES
(0, 'CET4', 4500, 1, '大学英语四级词汇'),
(0, 'CET6', 6500, 1, '大学英语六级词汇'),
(0, '考研核心词汇', 5500, 1, '考研必备核心词汇'),
(0, '商务英语', 3000, 1, '商务英语常用词汇'),
(0, '日常口语', 2000, 1, '日常生活常用口语词汇');

-- 创建存储过程：更新词库单词数量
DELIMITER //
CREATE PROCEDURE update_library_word_count()
BEGIN
    UPDATE library_index li
    SET total_words = (
        SELECT COUNT(*) FROM word_library wl
        WHERE wl.library_id = li.library_id
    );
END //
DELIMITER ;
