-- ============================================================================
-- ZhiQu Community (知趣在线交流社区) Database Schema
-- MySQL 8.0+ / utf8mb4
-- ============================================================================

CREATE DATABASE IF NOT EXISTS `community`
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_unicode_ci;

USE `community`;
-- MySQL dump 10.13  Distrib 8.0.22, for Win64 (x86_64)
--
-- Host: localhost    Database: community
-- ------------------------------------------------------
-- Server version	8.0.22

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `chat_message`
--

DROP TABLE IF EXISTS `chat_message`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `chat_message` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '消息唯一标识，自增主键',
  `session_id` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '会话ID（格式：user1Id_user2Id）',
  `sender_id` int NOT NULL COMMENT '发送者用户ID（关联用户表）',
  `receiver_id` int NOT NULL COMMENT '接收者用户ID（关联用户表）',
  `content` text COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '消息内容（支持文本/富文本）',
  `message_type` enum('TEXT','IMAGE') CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'TEXT' COMMENT '消息类型',
  `status` enum('SENDING','DELIVERED','READ') COLLATE utf8mb4_unicode_ci DEFAULT 'SENDING' COMMENT '消息状态: SENDING-发送中, DELIVERED-已送达, READ-已读',
  `timestamp` datetime(3) NOT NULL COMMENT '消息时间（精确到毫秒，格式：YYYY-MM-DD HH:mm:ss.SSS）',
  PRIMARY KEY (`id`),
  KEY `idx_session_time` (`session_id`,`timestamp`) COMMENT '会话消息时间联合索引'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='聊天消息表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `chat_session`
--

DROP TABLE IF EXISTS `chat_session`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `chat_session` (
  `id` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '会话唯一ID（与消息表的session_id一致）',
  `user_id` int NOT NULL COMMENT '所属用户ID（当前查看会话的用户）',
  `contact_id` int NOT NULL COMMENT '联系人用户ID（会话的另一方）',
  `last_message` text COLLATE utf8mb4_unicode_ci COMMENT '最后一条消息内容（用于会话列表预览）',
  `unread_count` int DEFAULT '0' COMMENT '未读消息数（实时统计）',
  `last_active_time` datetime(3) DEFAULT NULL COMMENT '最后活跃时间（用于会话排序）',
  PRIMARY KEY (`id`),
  KEY `idx_user` (`user_id`) COMMENT '用户ID索引（快速查询用户会话）'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='聊天会话表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `comments`
--

DROP TABLE IF EXISTS `comments`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `comments` (
  `comment_id` int NOT NULL AUTO_INCREMENT,
  `content` text COLLATE utf8mb4_unicode_ci NOT NULL,
  `release_date` datetime NOT NULL,
  `likes` int DEFAULT '0',
  `replies` int DEFAULT '0',
  `user_id` int NOT NULL,
  `post_id` int NOT NULL,
  PRIMARY KEY (`comment_id`),
  KEY `user_id` (`user_id`),
  KEY `post_id` (`post_id`),
  CONSTRAINT `comments_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE CASCADE,
  CONSTRAINT `comments_ibfk_2` FOREIGN KEY (`post_id`) REFERENCES `posts` (`post_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `declarations`
--

DROP TABLE IF EXISTS `declarations`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `declarations` (
  `declare_id` int NOT NULL AUTO_INCREMENT,
  `title` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `content` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `notice_type` enum('system','security') COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `create_time` datetime DEFAULT NULL,
  `author_id` int DEFAULT NULL,
  PRIMARY KEY (`declare_id`),
  KEY `declarations_ibfk_1` (`author_id`),
  CONSTRAINT `declarations_ibfk_1` FOREIGN KEY (`author_id`) REFERENCES `users` (`user_id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `information`
--

DROP TABLE IF EXISTS `information`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `information` (
  `info_id` int NOT NULL AUTO_INCREMENT COMMENT '信息ID',
  `nickname` varchar(50) NOT NULL COMMENT '昵称',
  `avatar_url` varchar(255) DEFAULT '/default_avatar.png' COMMENT '头像路径',
  `cover_url` varchar(255) DEFAULT NULL COMMENT '个人主页封面路径',
  `dm_policy` enum('all','following','mutual','none') NOT NULL DEFAULT 'all' COMMENT '私信接收策略: all-所有人(未互关限1条), following-仅我关注的人, mutual-仅互相关注, none-关闭私信',
  `gender` enum('male','female','unknown') DEFAULT 'unknown' COMMENT '性别',
  `briefing` varchar(255) DEFAULT NULL COMMENT '简介',
  `following` int unsigned DEFAULT '0' COMMENT '关注数',
  `followers` int unsigned DEFAULT '0' COMMENT '粉丝数',
  `points` int unsigned DEFAULT '0' COMMENT '积分数',
  `likes` int unsigned DEFAULT '0' COMMENT '获赞数',
  `views` int unsigned DEFAULT '0' COMMENT '浏览数',
  `birthday` date DEFAULT NULL COMMENT '生日',
  `phone_number` varchar(15) DEFAULT NULL COMMENT '电话号码',
  `wechat_id` varchar(50) DEFAULT NULL COMMENT '微信号',
  `email` varchar(100) DEFAULT NULL COMMENT '邮箱号',
  `district` varchar(50) DEFAULT NULL COMMENT '所在地区',
  `community` varchar(50) DEFAULT NULL COMMENT '隶属社区',
  `address` varchar(100) DEFAULT NULL COMMENT '详细地址',
  `user_id` int NOT NULL COMMENT '用户ID',
  PRIMARY KEY (`info_id` DESC) USING BTREE,
  KEY `idx_nickname` (`nickname`),
  KEY `idx_phone` (`phone_number`),
  KEY `idx_email` (`email`),
  KEY `info_ibfk_1` (`user_id`),
  CONSTRAINT `info_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='用户信息表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `likes`
--

DROP TABLE IF EXISTS `likes`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `likes` (
  `like_id` int NOT NULL AUTO_INCREMENT,
  `user_id` int NOT NULL,
  `target_type` enum('post','comment','reply') COLLATE utf8mb4_unicode_ci NOT NULL,
  `target_id` int NOT NULL,
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`like_id`),
  UNIQUE KEY `uk_user_target` (`user_id`,`target_type`,`target_id`),
  CONSTRAINT `likes_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'STRICT_TRANS_TABLES,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE TRIGGER `after_like_insert` AFTER INSERT ON `likes` FOR EACH ROW BEGIN
    IF NEW.target_type = 'post' THEN
        UPDATE information i
        JOIN posts p ON p.post_id = NEW.target_id
        SET i.likes = i.likes + 1
        WHERE i.user_id = p.user_id;
    ELSEIF NEW.target_type = 'comment' THEN
        UPDATE information i
        JOIN comments c ON c.comment_id = NEW.target_id
        SET i.likes = i.likes + 1
        WHERE i.user_id = c.user_id;
    ELSEIF NEW.target_type = 'reply' THEN
        UPDATE information i
        JOIN replies r ON r.reply_id = NEW.target_id
        SET i.likes = i.likes + 1
        WHERE i.user_id = r.user_id;
    END IF;
END;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'STRICT_TRANS_TABLES,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE TRIGGER `after_like_delete` AFTER DELETE ON `likes` FOR EACH ROW BEGIN
    IF OLD.target_type = 'post' THEN
        UPDATE information i
        JOIN posts p ON p.post_id = OLD.target_id
        SET i.likes = GREATEST(0, CAST(i.likes AS SIGNED) - 1)
        WHERE i.user_id = p.user_id;
    ELSEIF OLD.target_type = 'comment' THEN
        UPDATE information i
        JOIN comments c ON c.comment_id = OLD.target_id
        SET i.likes = GREATEST(0, CAST(i.likes AS SIGNED) - 1)
        WHERE i.user_id = c.user_id;
    ELSEIF OLD.target_type = 'reply' THEN
        UPDATE information i
        JOIN replies r ON r.reply_id = OLD.target_id
        SET i.likes = GREATEST(0, CAST(i.likes AS SIGNED) - 1)
        WHERE i.user_id = r.user_id;
    END IF;
END;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;

--
-- Table structure for table `notifications`
--

DROP TABLE IF EXISTS `notifications`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `notifications` (
  `notification_id` int NOT NULL AUTO_INCREMENT,
  `user_id` int NOT NULL COMMENT '接收通知的用户ID',
  `trigger_user_id` int NOT NULL COMMENT '触发通知的用户ID（如点赞者、评论者、私信发送方,系统管理员）',
  `target_type` enum('post','comment','reply','whisper','system','security') CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '目标类型：帖子、评论、回复、私信、系统通知',
  `target_id` int NOT NULL COMMENT '目标ID（如帖子ID、评论ID、回复ID、消息ID）',
  `action_type` enum('like','comment','reply','whisper','system') COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '操作类型：点赞、评论、回复、私信、系统通知',
  `content` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '附加内容（如评论/回复的文本片段/私信消息的最新内容）',
  `is_read` tinyint(1) DEFAULT '0' COMMENT '是否已读（0未读，1已读）',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '通知时间',
  PRIMARY KEY (`notification_id`),
  KEY `user_id` (`user_id`),
  KEY `trigger_user_id` (`trigger_user_id`),
  CONSTRAINT `notifications_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`),
  CONSTRAINT `notifications_ibfk_2` FOREIGN KEY (`trigger_user_id`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `posts`
--

DROP TABLE IF EXISTS `posts`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `posts` (
  `post_id` int NOT NULL AUTO_INCREMENT,
  `content` text COLLATE utf8mb4_unicode_ci NOT NULL,
  `images` text COLLATE utf8mb4_unicode_ci COMMENT '图片的URL列表',
  `release_date` datetime NOT NULL,
  `likes` int DEFAULT '0',
  `comments` int DEFAULT '0',
  `stars` int DEFAULT '0',
  `user_id` int NOT NULL,
  PRIMARY KEY (`post_id`),
  KEY `user_id` (`user_id`),
  CONSTRAINT `posts_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `replies`
--

DROP TABLE IF EXISTS `replies`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `replies` (
  `reply_id` int NOT NULL AUTO_INCREMENT,
  `content` text COLLATE utf8mb4_unicode_ci NOT NULL,
  `release_date` datetime NOT NULL,
  `likes` int DEFAULT '0',
  `user_id` int NOT NULL,
  `post_id` int NOT NULL,
  `parent_comment_id` int NOT NULL,
  `parent_reply_id` int DEFAULT NULL,
  PRIMARY KEY (`reply_id`),
  KEY `user_id` (`user_id`),
  KEY `post_id` (`post_id`),
  KEY `parent_comment_id` (`parent_comment_id`),
  KEY `replies_ibfk_4` (`parent_reply_id`),
  CONSTRAINT `replies_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE CASCADE,
  CONSTRAINT `replies_ibfk_2` FOREIGN KEY (`post_id`) REFERENCES `posts` (`post_id`) ON DELETE CASCADE,
  CONSTRAINT `replies_ibfk_3` FOREIGN KEY (`parent_comment_id`) REFERENCES `comments` (`comment_id`) ON DELETE CASCADE,
  CONSTRAINT `replies_ibfk_4` FOREIGN KEY (`parent_reply_id`) REFERENCES `replies` (`reply_id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `stars`
--

DROP TABLE IF EXISTS `stars`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `stars` (
  `star_id` int NOT NULL AUTO_INCREMENT,
  `user_id` int NOT NULL,
  `post_id` int NOT NULL,
  `starred_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`star_id`),
  UNIQUE KEY `unique_user_post` (`user_id`,`post_id`),
  KEY `post_id` (`post_id`),
  CONSTRAINT `stars_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE CASCADE,
  CONSTRAINT `stars_ibfk_2` FOREIGN KEY (`post_id`) REFERENCES `posts` (`post_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'STRICT_TRANS_TABLES,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE TRIGGER `after_star_insert` AFTER INSERT ON `stars` FOR EACH ROW BEGIN
    UPDATE posts
    SET stars = stars + 1
    WHERE post_id = NEW.post_id;
END;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'STRICT_TRANS_TABLES,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE TRIGGER `after_star_delete` AFTER DELETE ON `stars` FOR EACH ROW BEGIN
    UPDATE posts
    SET stars = GREATEST(0, CAST(stars AS SIGNED) - 1)
    WHERE post_id = OLD.post_id;
END;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;

--
-- Table structure for table `userfollows`
--

DROP TABLE IF EXISTS `userfollows`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `userfollows` (
  `follower_id` int NOT NULL COMMENT '关注者ID（粉丝的用户ID）',
  `followed_id` int NOT NULL COMMENT '被关注者ID（被关注的用户ID）',
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '关注时间',
  PRIMARY KEY (`follower_id`,`followed_id`),
  KEY `idx_followed_id` (`followed_id`),
  CONSTRAINT `userfollows_ibfk_1` FOREIGN KEY (`follower_id`) REFERENCES `users` (`user_id`) ON DELETE CASCADE,
  CONSTRAINT `userfollows_ibfk_2` FOREIGN KEY (`followed_id`) REFERENCES `users` (`user_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='用户关注关系表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `users`
--

DROP TABLE IF EXISTS `users`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `users` (
  `user_id` int NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `chat_number` varchar(20) NOT NULL COMMENT '社区账号',
  `password_hash` char(64) NOT NULL COMMENT '密码哈希',
  `register_date` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
  `last_login` datetime DEFAULT NULL COMMENT '最后登录时间',
  `status` enum('active','inactive','normal','frozen','banned') CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT 'inactive' COMMENT '账户状态',
  `role` enum('admin','user','moderator') DEFAULT 'user' COMMENT '用户角色',
  PRIMARY KEY (`user_id`),
  UNIQUE KEY `chat_number` (`chat_number`),
  KEY `idx_status` (`status`),
  KEY `idx_regdate` (`register_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='用户账户表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `topics`
--

DROP TABLE IF EXISTS `topics`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `topics` (
  `topic_id` int NOT NULL AUTO_INCREMENT COMMENT '话题ID',
  `name` varchar(32) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '话题名称（不含#号）',
  `description` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '话题简介/引导语',
  `creator_id` int NOT NULL COMMENT '发起人用户ID',
  `post_count` int unsigned NOT NULL DEFAULT '0' COMMENT '话题讨论帖数',
  `view_count` int unsigned NOT NULL DEFAULT '0' COMMENT '话题浏览量',
  `is_official` tinyint(1) NOT NULL DEFAULT '0' COMMENT '是否官方推荐话题',
  `is_pinned` tinyint(1) NOT NULL DEFAULT '0' COMMENT '是否置顶话题',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`topic_id`),
  UNIQUE KEY `uk_topic_name` (`name`),
  KEY `idx_topic_hot` (`is_pinned` DESC, `post_count` DESC, `view_count` DESC),
  KEY `fk_topics_creator` (`creator_id`),
  CONSTRAINT `fk_topics_creator` FOREIGN KEY (`creator_id`) REFERENCES `users` (`user_id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='社区话题表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `post_topics`
--

DROP TABLE IF EXISTS `post_topics`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `post_topics` (
  `post_id` int NOT NULL COMMENT '帖子ID',
  `topic_id` int NOT NULL COMMENT '话题ID',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '关联时间',
  PRIMARY KEY (`post_id`, `topic_id`),
  KEY `idx_pt_topic` (`topic_id`, `post_id`),
  CONSTRAINT `fk_post_topics_post` FOREIGN KEY (`post_id`) REFERENCES `posts` (`post_id`) ON DELETE CASCADE,
  CONSTRAINT `fk_post_topics_topic` FOREIGN KEY (`topic_id`) REFERENCES `topics` (`topic_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='帖子与话题关联表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping routines for database 'community'
--
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-12-28 14:58:49
