-- 仅发布已具备完整前后端能力的菜单，未实现模块不进入导航。
DELETE FROM qf_role_menu
WHERE perm_id IN ('0008', '0009', '0010', '0011', '0012', '0013', '0014', '0015');

UPDATE qf_menu
SET deleted = 1
WHERE perm_id IN ('0008', '0009', '0010', '0011', '0012', '0013', '0014', '0015');

-- 租户审核与列表仅向管理员开放，后端接口使用同一角色约束。
DELETE FROM qf_role_menu
WHERE role_id = 2 AND perm_id IN ('0005', '0006', '0007');

UPDATE qf_menu SET router_index = 'tenantAudit', icon = 'el-icon-office-building' WHERE perm_id = '0006';
UPDATE qf_menu SET router_index = 'tenantList', icon = 'el-icon-office-building' WHERE perm_id = '0007';
UPDATE qf_menu SET icon = 'el-icon-office-building' WHERE perm_id = '0005';
UPDATE qf_menu SET icon = 'el-icon-user' WHERE perm_id = '0001';
UPDATE qf_menu SET icon = 'el-icon-cpu' WHERE perm_id = '0008';

INSERT INTO qf_menu
(perm_id, parent_id, perm_val, router_index, icon, type_level, create_time, update_time, VERSION, deleted, title)
VALUES
('0028', '0007', 'tenant:select', NULL, NULL, 2, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 1, 0, '租户查询(权限)'),
('0029', '0006', 'tenant:audit', NULL, NULL, 2, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 1, 0, '租户审核(权限)');

INSERT INTO qf_role_menu (role_id, perm_id) VALUES
('1', '0028'),
('1', '0029');
