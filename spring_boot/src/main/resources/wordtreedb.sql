/*
 Navicat Premium Data Transfer

 Source Server         : localhost_3306
 Source Server Type    : MySQL
 Source Server Version : 80022
 Source Host           : localhost:3306
 Source Schema         : WordCCBdb

 Target Server Type    : MySQL
 Target Server Version : 80022
 File Encoding         : 65001

 Date: 07/04/2024 18:16:22
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- 先尝试删除可能存在的外键约束，避免冲突
SET SESSION sql_mode = '';

-- 如果存在约束则删除
ALTER TABLE IF EXISTS `date_record` DROP FOREIGN KEY IF EXISTS `FK_dateRecord_user`, DROP FOREIGN KEY IF EXISTS `date_record_ibfk_1`;
ALTER TABLE IF EXISTS `memory_record` DROP FOREIGN KEY IF EXISTS `FK_memoryRecord_user`, DROP FOREIGN KEY IF EXISTS `FK_memoryRecord_word`, 
DROP FOREIGN KEY IF EXISTS `memory_record_ibfk_1`, DROP FOREIGN KEY IF EXISTS `memory_record_ibfk_2`;
ALTER TABLE IF EXISTS `phrase` DROP FOREIGN KEY IF EXISTS `FK_phrase_word`, DROP FOREIGN KEY IF EXISTS `phrase_ibfk_1`;
ALTER TABLE IF EXISTS `sentence` DROP FOREIGN KEY IF EXISTS `FK_sentence_word`, DROP FOREIGN KEY IF EXISTS `sentence_ibfk_1`;
ALTER TABLE IF EXISTS `translation` DROP FOREIGN KEY IF EXISTS `FK_translation_word`, DROP FOREIGN KEY IF EXISTS `translation_ibfk_1`;

-- 删除所有表（按照依赖关系的逆序）
DROP TABLE IF EXISTS `date_record`;
DROP TABLE IF EXISTS `memory_record`;
DROP TABLE IF EXISTS `phrase`;
DROP TABLE IF EXISTS `sentence`;
DROP TABLE IF EXISTS `translation`;
DROP TABLE IF EXISTS `word`;
DROP TABLE IF EXISTS `user`;

-- ----------------------------
-- Table structure for user (先创建被引用的表)
-- ----------------------------
CREATE TABLE `user`  (
  `user_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `username` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `password` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `email` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `register_time` datetime(0) NULL DEFAULT NULL,
  `total_learn` int(0) NULL DEFAULT NULL,
  `total_master` int(0) NULL DEFAULT NULL,
  PRIMARY KEY (`user_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for word (先创建被引用的表)
-- ----------------------------
CREATE TABLE `word`  (
  `word_id` int(0) NOT NULL AUTO_INCREMENT,
  `word` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `phonetic` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `audio_url` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `level` int(0) NULL DEFAULT NULL,
  PRIMARY KEY (`word_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 30001 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for date_record (引用user表)
-- ----------------------------
CREATE TABLE `date_record`  (
  `user_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '用户id',
  `date` date NOT NULL COMMENT '日期',
  `learn_count` int(0) NULL DEFAULT NULL COMMENT '当天记忆单词数量',
  `review_count` int(0) NULL DEFAULT NULL COMMENT '当天复习单词数量',
  `learning_time` int(0) NULL DEFAULT NULL COMMENT '当天学习时长',
  PRIMARY KEY (`user_id`, `date`) USING BTREE,
  INDEX `idx_user_id`(`user_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for memory_record (引用user和word表)
-- ----------------------------
CREATE TABLE `memory_record`  (
  `word_id` int(0) NOT NULL,
  `user_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `phase` int(0) NOT NULL,
  `next_mmry_time` date NULL DEFAULT NULL,
  PRIMARY KEY (`word_id`, `user_id`) USING BTREE,
  INDEX `idx_user_id`(`user_id`) USING BTREE,
  INDEX `idx_word_id`(`word_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for phrase
-- ----------------------------
CREATE TABLE `phrase`  (
  `phrase_id` int(0) NOT NULL AUTO_INCREMENT,
  `word_id` int(0) NOT NULL,
  `cn_phrase` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `en_phrase` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  PRIMARY KEY (`phrase_id`) USING BTREE,
  INDEX `idx_word_id`(`word_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 12853 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for sentence
-- ----------------------------
CREATE TABLE `sentence`  (
  `sentence_id` int(0) NOT NULL AUTO_INCREMENT,
  `word_id` int(0) NOT NULL,
  `cn_sentence` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `en_sentence` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  PRIMARY KEY (`sentence_id`) USING BTREE,
  INDEX `idx_word_id`(`word_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for translation
-- ----------------------------
CREATE TABLE `translation`  (
  `tran_id` int(0) NOT NULL AUTO_INCREMENT,
  `word_id` int(0) NOT NULL,
  `part_of_speech` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `meaning` varchar(256) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  PRIMARY KEY (`tran_id`) USING BTREE,
  INDEX `idx_word_id`(`word_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- 单独添加外键约束
ALTER TABLE `date_record`
ADD CONSTRAINT `FK_dateRecord_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`user_id`) ON DELETE RESTRICT ON UPDATE RESTRICT;

ALTER TABLE `memory_record`
ADD CONSTRAINT `FK_memoryRecord_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`user_id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
ADD CONSTRAINT `FK_memoryRecord_word` FOREIGN KEY (`word_id`) REFERENCES `word` (`word_id`) ON DELETE RESTRICT ON UPDATE RESTRICT;

ALTER TABLE `phrase`
ADD CONSTRAINT `FK_phrase_word` FOREIGN KEY (`word_id`) REFERENCES `word` (`word_id`) ON DELETE RESTRICT ON UPDATE RESTRICT;

ALTER TABLE `sentence`
ADD CONSTRAINT `FK_sentence_word` FOREIGN KEY (`word_id`) REFERENCES `word` (`word_id`) ON DELETE RESTRICT ON UPDATE RESTRICT;

ALTER TABLE `translation`
ADD CONSTRAINT `FK_translation_word` FOREIGN KEY (`word_id`) REFERENCES `word` (`word_id`) ON DELETE RESTRICT ON UPDATE RESTRICT;

SET FOREIGN_KEY_CHECKS = 1;
