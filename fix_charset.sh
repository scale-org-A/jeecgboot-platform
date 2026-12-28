#!/bin/bash
cat > /tmp/fix.sql << 'SQLEOF'
UPDATE sys_permission SET name = CONVERT(CONVERT(CONVERT(name USING latin1) USING binary) USING utf8mb4) WHERE LENGTH(name) != CHAR_LENGTH(name);
SELECT ROW_COUNT() AS fixed_permission_rows;
UPDATE sys_dict_item SET item_text = CONVERT(CONVERT(CONVERT(item_text USING latin1) USING binary) USING utf8mb4) WHERE LENGTH(item_text) != CHAR_LENGTH(item_text);
SELECT ROW_COUNT() AS fixed_dict_rows;
UPDATE sys_category SET name = CONVERT(CONVERT(CONVERT(name USING latin1) USING binary) USING utf8mb4) WHERE LENGTH(name) != CHAR_LENGTH(name);
SELECT ROW_COUNT() AS fixed_category_rows;
UPDATE sys_user SET realname = CONVERT(CONVERT(CONVERT(realname USING latin1) USING binary) USING utf8mb4) WHERE LENGTH(realname) != CHAR_LENGTH(realname);
SELECT ROW_COUNT() AS fixed_user_rows;
SELECT id, name FROM sys_permission WHERE parent_id = 'iot_menu_root';
SELECT id, realname, username FROM sys_user LIMIT 5;
SQLEOF
mysql -u root -proot jeecg-boot --default-character-set=utf8mb4 < /tmp/fix.sql
