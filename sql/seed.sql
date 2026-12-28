# ============================================================================
# ZhiLin Community (智邻在线交流社区) Demo Seed Data (Optional)
# Execute after sql/schema.sql on a fresh database.
#
# Demo credentials (BCrypt-encoded):
#   Admin : chat_number = admin001   / password = Admin123456
#   User 1: chat_number = 100001     / password = User123456
#   User 2: chat_number = 100002     / password = User123456
# ============================================================================

USE `community`;

-- Demo accounts (BCrypt strength 12 hashes generated with Spring Security BCryptPasswordEncoder)
-- Note: You can also register new accounts directly via /user/register in the web UI.
INSERT INTO `users` (`user_id`, `chat_number`, `password_hash`, `register_date`, `status`, `role`)
VALUES
  (1, 'admin001', '$2a$12$.0OBs64CNufSg0AZiMHQU.9XyU8tXy8wMCIiepeh9bthm7pVx7WR.', NOW(), 'normal', 'admin'),
  (2, '100001',   '$2a$12$e3t.mr/5kPg.RmMb9bGEXe1XQnB6Rtl6.iEu1h9ete95eahE2r0ma', NOW(), 'normal', 'user'),
  (3, '100002',   '$2a$12$e3t.mr/5kPg.RmMb9bGEXe1XQnB6Rtl6.iEu1h9ete95eahE2r0ma', NOW(), 'normal', 'user')
ON DUPLICATE KEY UPDATE `chat_number` = VALUES(`chat_number`);

INSERT INTO `information` (`info_id`, `nickname`, `avatar_url`, `gender`, `briefing`, `following`, `followers`, `points`, `likes`, `views`, `phone_number`, `email`, `district`, `community`, `address`, `user_id`)
VALUES
  (1, '社区管理员', '/default_avatar.png', 'unknown', '智邻社区官方管理员账号', 0, 0, 100, 0, 0, '13800000000', 'admin@example.com', '示例市/示例区', '智邻示范社区', '社区服务中心', 1),
  (2, '邻里小明',   '/default_avatar.png', 'male',    '热爱分享社区生活与技术心得', 1, 1, 50, 1, 10, '13800000001', 'xiaoming@example.com', '示例市/示例区', '智邻示范社区', '1栋1单元', 2),
  (3, '邻里小红',   '/default_avatar.png', 'female',  '欢迎交流社区新鲜事！', 1, 1, 30, 0, 8, '13800000002', 'xiaohong@example.com', '示例市/示例区', '智邻示范社区', '2栋3单元', 3)
ON DUPLICATE KEY UPDATE `nickname` = VALUES(`nickname`);

INSERT INTO `userfollows` (`follower_id`, `followed_id`, `created_at`)
VALUES
  (2, 3, NOW()),
  (3, 2, NOW())
ON DUPLICATE KEY UPDATE `created_at` = VALUES(`created_at`);

INSERT INTO `posts` (`post_id`, `content`, `images`, `release_date`, `likes`, `comments`, `stars`, `user_id`)
VALUES
  (1, '欢迎来到智邻在线交流社区！这里可以分享社区动态、评论互动并与邻居实时私信交流。', '[]', NOW(), 1, 1, 0, 2)
ON DUPLICATE KEY UPDATE `content` = VALUES(`content`);

INSERT INTO `comments` (`comment_id`, `content`, `release_date`, `likes`, `replies`, `user_id`, `post_id`)
VALUES
  (1, '很高兴加入智邻社区，期待大家多多分享！', NOW(), 0, 0, 3, 1)
ON DUPLICATE KEY UPDATE `content` = VALUES(`content`);

INSERT INTO `declarations` (`declare_id`, `title`, `content`, `notice_type`, `create_time`, `author_id`)
VALUES
  (1, '欢迎使用智邻在线交流社区', '社区平台已上线，请文明发言、友善交流，共建和谐线上邻里社区。', 'system', NOW(), 1)
ON DUPLICATE KEY UPDATE `title` = VALUES(`title`);

INSERT INTO `notifications` (`notification_id`, `user_id`, `trigger_user_id`, `target_type`, `target_id`, `action_type`, `content`, `is_read`, `create_time`)
VALUES
  (1, 2, 1, 'system', 1, 'system', '社区平台已上线，请文明发言、友善交流，共建和谐线上邻里社区。', 0, NOW())
ON DUPLICATE KEY UPDATE `content` = VALUES(`content`);
