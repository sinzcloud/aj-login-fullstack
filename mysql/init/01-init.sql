CREATE DATABASE IF NOT EXISTS aj_login DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE aj_login;

CREATE TABLE IF NOT EXISTS sys_user (
  id BIGINT NOT NULL AUTO_INCREMENT,
  username VARCHAR(50) NOT NULL,
  password VARCHAR(100) NOT NULL,
  nickname VARCHAR(50) DEFAULT NULL,
  status INT DEFAULT 1,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_sys_user_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 默认账号：admin / 123456
INSERT INTO sys_user (username, password, nickname, status)
VALUES ('admin', '$2a$10$wH6bbB.QUsX9sEM7NX0DdeEs4dkH/E7KGO.Y4eTxap5wvK8mHx7vO', '管理员', 1)
ON DUPLICATE KEY UPDATE nickname = VALUES(nickname), status = VALUES(status);
