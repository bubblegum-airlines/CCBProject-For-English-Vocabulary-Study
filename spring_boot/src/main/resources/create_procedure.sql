-- 创建更新词库单词数量的存储过程
DELIMITER //
CREATE PROCEDURE update_category_word_count()
BEGIN
    -- 更新每个词库的单词数量
    UPDATE word_category wc
    SET total_words = (
        SELECT COUNT(*) 
        FROM word w 
        WHERE w.tag = wc.category_name
    );
END //
DELIMITER ;
