-- 词词背系统数据库结构脚本
-- 根据实体类自动生成

-- 创建用户表
CREATE TABLE IF NOT EXISTS `user` (
  `user_id` VARCHAR(50) NOT NULL COMMENT '用户ID',
  `password` VARCHAR(100) NOT NULL COMMENT '密码',
  `username` VARCHAR(50) DEFAULT NULL COMMENT '用户名',
  `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
  `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 创建单词表
CREATE TABLE IF NOT EXISTS `word` (
  `id` INT AUTO_INCREMENT NOT NULL COMMENT '主键ID',
  `word` VARCHAR(50) NOT NULL COMMENT '单词',
  `definition` TEXT COMMENT '释义',
  `level` INT DEFAULT 1 COMMENT '等级',
  `tag` VARCHAR(50) DEFAULT NULL COMMENT '词库标签',
  `phonetic` VARCHAR(100) DEFAULT NULL COMMENT '音标',
  `translation` TEXT COMMENT '翻译',
  `exchange` TEXT COMMENT '变形',
  `detail` TEXT COMMENT '详细信息',
  `sample` TEXT COMMENT '例句',
  `is_learned` INT DEFAULT 0 COMMENT '是否已学习(0:未学习,1:已学习)',
  `is_mastered` INT DEFAULT 0 COMMENT '是否已掌握(0:未掌握,1:已掌握)',
  `review_phase` INT DEFAULT 0 COMMENT '复习阶段',
  PRIMARY KEY (`id`),
  UNIQUE INDEX `idx_word` (`word`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='单词表';

-- 创建词库表
CREATE TABLE IF NOT EXISTS `word_category` (
  `category_id` BIGINT AUTO_INCREMENT NOT NULL COMMENT '词库ID',
  `category_name` VARCHAR(50) NOT NULL COMMENT '词库名称，如cet4, cet6, toefl等',
  `description` VARCHAR(200) DEFAULT NULL COMMENT '词库描述',
  `total_words` INT DEFAULT 0 COMMENT '该词库的总单词数',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`category_id`),
  UNIQUE INDEX `idx_category_name` (`category_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='词库表';

-- 创建记忆记录表
CREATE TABLE IF NOT EXISTS `memory_record` (
  `id` INT AUTO_INCREMENT NOT NULL COMMENT '主键ID',
  `user_id` VARCHAR(50) NOT NULL COMMENT '用户ID',
  `word_id` VARCHAR(50) NOT NULL COMMENT '单词ID',
  `phase` INT DEFAULT 1 COMMENT '记忆阶段（1-7）',
  `next_review_time` DATETIME DEFAULT NULL COMMENT '下次复习时间',
  `is_mastered` INT DEFAULT 0 COMMENT '是否已掌握(0:未掌握,1:已掌握)',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  INDEX `idx_user_word` (`user_id`, `word_id`),
  INDEX `idx_next_review` (`next_review_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='记忆记录表';

-- 创建用户词库进度表
CREATE TABLE IF NOT EXISTS `user_category_progress` (
  `progress_id` BIGINT AUTO_INCREMENT NOT NULL COMMENT '进度ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `category_id` BIGINT NOT NULL COMMENT '词库ID',
  `current_words` INT DEFAULT 0 COMMENT '已学习单词数',
  `last_study_time` DATETIME DEFAULT NULL COMMENT '最后学习时间',
  `is_selected` BOOLEAN DEFAULT FALSE COMMENT '是否为当前选中的词库',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`progress_id`),
  UNIQUE INDEX `idx_user_category` (`user_id`, `category_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户词库学习进度表';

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
  UNIQUE INDEX `idx_user_date` (`user_id`, `date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学习记录表';

-- 插入一些初始数据
INSERT INTO `word_category` (`category_name`, `description`, `total_words`) VALUES
('cet4', '大学英语四级词汇', 4500),
('cet6', '大学英语六级词汇', 6500),
('toefl', '托福词汇', 8000),
('ielts', '雅思词汇', 7000),
('gre', 'GRE词汇', 12000);

-- 创建外键约束（可选，根据需要取消注释）
-- ALTER TABLE `memory_record` ADD CONSTRAINT `fk_memory_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`user_id`);
-- ALTER TABLE `date_record` ADD CONSTRAINT `fk_date_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`user_id`);
-- ALTER TABLE `user_category_progress` ADD CONSTRAINT `fk_progress_category` FOREIGN KEY (`category_id`) REFERENCES `word_category` (`category_id`);
