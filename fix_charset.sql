-- 修复 sys_permission 表中的乱码数据
UPDATE sys_permission SET name = CONVERT(CONVERT(CONVERT(name USING latin1) USING binary) USING utf8mb4) WHERE LENGTH(name) != CHAR_LENGTH(name);
SELECT ROW_COUNT() AS fixed_permission_rows;

-- 修复 sys_dict_item 表中的乱码数据
UPDATE sys_dict_item SET item_text = CONVERT(CONVERT(CONVERT(item_text USING latin1) USING binary) USING utf8mb4) WHERE LENGTH(item_text) != CHAR_LENGTH(item_text);
SELECT ROW_COUNT() AS fixed_dict_rows;

-- 修复 sys_category 表中的乱码数据
UPDATE sys_category SET name = CONVERT(CONVERT(CONVERT(name USING latin1) USING binary) USING utf8mb4) WHERE LENGTH(name) != CHAR_LENGTH(name);
SELECT ROW_COUNT() AS fixed_category_rows;

-- 修复 sys_user 表中的乱码数据
UPDATE sys_user SET realname = CONVERT(CONVERT(CONVERT(realname USING latin1) USING binary) USING utf8mb4) WHERE LENGTH(realname) != CHAR_LENGTH(realname);
SELECT ROW_COUNT() AS fixed_user_rows;

-- 验证修复结果
SELECT '=== sys_permission 验证 ===' AS info;
SELECT id, name FROM sys_permission WHERE parent_id = 'iot_menu_root';

SELECT '=== sys_user 验证 ===' AS info;
SELECT id, realname, username FROM sys_user LIMIT 5;
