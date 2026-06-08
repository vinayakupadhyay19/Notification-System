-- Run once on MySQL container first start
CREATE DATABASE IF NOT EXISTS user_db;
CREATE DATABASE IF NOT EXISTS notification_db;
CREATE DATABASE IF NOT EXISTS email_db;

-- Grant root access to all (dev only — tighten in production)
GRANT ALL PRIVILEGES ON user_db.*         TO 'root'@'%';
GRANT ALL PRIVILEGES ON notification_db.* TO 'root'@'%';
GRANT ALL PRIVILEGES ON email_db.*        TO 'root'@'%';
FLUSH PRIVILEGES;
