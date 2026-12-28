SET NAMES utf8mb4;
-- lab 模块菜单（根据 ? 个数与模块功能推断）
UPDATE sys_permission SET name = CONVERT(UNHEX('E5AE9EE9AA8CE5AEA4E7AEAEE79086') USING utf8mb4) WHERE id = 'lab_menu_root';
UPDATE sys_permission SET name = CONVERT(UNHEX('E5AE9EE9AA8CE5AEA4E79C8BE69DBF') USING utf8mb4) WHERE id = 'lab_dashboard';
UPDATE sys_permission SET name = CONVERT(UNHEX('E7949FE4BAA7E8AEA2E58D95') USING utf8mb4) WHERE id = 'lab_production_order';
UPDATE sys_permission SET name = CONVERT(UNHEX('E6A0B7E5938DE7AEAEE79086') USING utf8mb4) WHERE id = 'lab_sample';
UPDATE sys_permission SET name = CONVERT(UNHEX('E5B7A5E58D95E7AEAEE79086') USING utf8mb4) WHERE id = 'lab_work_order';
-- /test 自定义菜单（推断：测试 / 测试1 / 测试报表）
UPDATE sys_permission SET name = CONVERT(UNHEX('E6B58BE8AF95') USING utf8mb4) WHERE id = '2087816533933801473';
UPDATE sys_permission SET name = CONVERT(UNHEX('E6B58BE8AF9531') USING utf8mb4) WHERE id = '2087821290467475458';
UPDATE sys_permission SET name = CONVERT(UNHEX('E6B58BE8AF95E68AA5E8A1A8') USING utf8mb4) WHERE id = '2087843348790362113';
SELECT id, name FROM sys_permission WHERE id IN ('lab_menu_root','lab_dashboard','lab_production_order','lab_sample','lab_work_order','2087816533933801473','2087821290467475458','2087843348790362113');
