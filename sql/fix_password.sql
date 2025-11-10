-- 更新用户密码为正确的BCrypt加密值
-- 执行此脚本修复密码问题

USE bot_security;

-- 更新admin用户密码 (明文: admin123)
UPDATE sys_user SET password = '$2a$10$hq6zxi54ZaCwC./9yqkn2e8fpbQlHvF1oH/bYNIoSym0uc6Umhn0W' 
WHERE username = 'admin';

-- 更新user用户密码 (明文: user123)
UPDATE sys_user SET password = '$2a$10$br2ehRpS/v4cyCh5yRlob.mhBgcLWKwjm0UJUKtIfdfAN18O/AiH2' 
WHERE username = 'user';

-- 验证更新结果
SELECT id, username, 
       SUBSTRING(password, 1, 20) as password_prefix,
       LENGTH(password) as password_length,
       nickname, status 
FROM sys_user;
