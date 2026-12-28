UPDATE sys_user SET realname = '测试用户' WHERE username = 'ceshi';
UPDATE sys_user SET realname = '张三' WHERE username = 'zhangsan';
UPDATE sys_user SET realname = '管理员' WHERE username = 'admin';
SELECT id, realname, username FROM sys_user LIMIT 5;
