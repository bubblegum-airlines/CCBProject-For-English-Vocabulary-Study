-- 创建用户表
CREATE TABLE IF NOT EXISTS user (
    user_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    level INT DEFAULT 1,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 创建单词表
CREATE TABLE IF NOT EXISTS word (
    word_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    word VARCHAR(100) NOT NULL UNIQUE,
    phonetic VARCHAR(100),
    audio_url VARCHAR(255),
    level INT NOT NULL
);

-- 创建记忆记录表
CREATE TABLE IF NOT EXISTS memory_record (
    record_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    word_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    phase INT NOT NULL,  -- 1:容易记住 2:记住了 3:一般/有点难 4:忘记了
    next_mmry_time TIMESTAMP NOT NULL,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_user_word (user_id, word_id),
    FOREIGN KEY (word_id) REFERENCES word(word_id),
    FOREIGN KEY (user_id) REFERENCES user(user_id)
);

-- 创建学习记录表
CREATE TABLE IF NOT EXISTS date_record (
    record_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    category_id BIGINT DEFAULT NULL,  -- 关联当前学习的词库
    date VARCHAR(10) NOT NULL,  -- 格式：YYYY-MM-DD
    learn_count INT DEFAULT 0,
    review_count INT DEFAULT 0,
    learning_time INT DEFAULT 0,  -- 单位：分钟
    UNIQUE KEY uk_user_date (user_id, date),
    FOREIGN KEY (user_id) REFERENCES user(user_id),
    FOREIGN KEY (category_id) REFERENCES word_category(category_id)
);

-- 插入一些示例单词数据
INSERT IGNORE INTO word (word, phonetic, level) VALUES
('abandon', '/əˈbændən/', 1),
('ability', '/əˈbɪləti/', 1),
('able', '/ˈeɪbl/', 1),
('about', '/əˈbaʊt/', 1),
('above', '/əˈbʌv/', 1),
('abroad', '/əˈbrɔːd/', 1),
('absence', '/ˈæbsəns/', 1),
('absolute', '/ˈæbsəluːt/', 1),
('academic', '/ˌækəˈdemɪk/', 1),
('accept', '/əkˈsept/', 1),
('access', '/ˈækses/', 1),
('accident', '/ˈæksɪdənt/', 1),
('according', '/əˈkɔːdɪŋ/', 1),
('account', '/əˈkaʊnt/', 1),
('achieve', '/əˈtʃiːv/', 1),
('achievement', '/əˈtʃiːvmənt/', 1),
('acid', '/ˈæsɪd/', 1),
('acquire', '/əˈkwaɪə/', 1),
('across', '/əˈkrɒs/', 1),
('act', '/ækt/', 1);

-- 创建词库表 (用于管理单词分类)
CREATE TABLE IF NOT EXISTS word_category (
    category_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    category_name VARCHAR(50) NOT NULL UNIQUE,  -- 如: cet4, cet6, toefl
    description VARCHAR(255),
    total_words INT DEFAULT 0,  -- 该词库的总单词数
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 创建用户词库学习进度表
CREATE TABLE IF NOT EXISTS user_category_progress (
    progress_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    category_id BIGINT NOT NULL,
    current_words INT DEFAULT 0,  -- 已学习单词数
    last_study_time TIMESTAMP,
    is_selected BOOLEAN DEFAULT FALSE,  -- 是否为当前选中的词库
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_user_category (user_id, category_id),
    FOREIGN KEY (user_id) REFERENCES user(user_id),
    FOREIGN KEY (category_id) REFERENCES word_category(category_id)
);

-- 创建示例词库数据
INSERT IGNORE INTO word_category (category_name, description) VALUES
('all', '所有单词'),
('cet4', '大学英语四级'),
('cet6', '大学英语六级'),
('ky', '考研英语'),
('toefl', '托福'),
('ielts', '雅思'),
('gk', '高考英语');

-- 创建存储过程：更新词库总单词数
DELIMITER //
CREATE PROCEDURE IF NOT EXISTS update_category_word_count()
BEGIN
    -- 更新各词库的总单词数
    UPDATE word_category wc
    SET total_words = (
        SELECT COUNT(*)
        FROM stardict s
        WHERE s.tag LIKE CONCAT('%', wc.category_name, '%')
    );
END //
DELIMITER ;

-- 创建视图：用户当前学习词库信息
CREATE VIEW IF NOT EXISTS user_current_category_view AS
SELECT 
    ucp.user_id,
    wc.category_id,
    wc.category_name,
    wc.total_words,
    ucp.current_words,
    ucp.last_study_time
FROM 
    user_category_progress ucp
JOIN 
    word_category wc ON ucp.category_id = wc.category_id
WHERE 
    ucp.is_selected = TRUE;