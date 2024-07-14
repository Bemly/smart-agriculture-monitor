-- 数字孪生是独立只读模块，管理员与运营人员均可访问。
INSERT INTO qf_menu
(perm_id, parent_id, perm_val, router_index, icon, type_level, create_time, update_time, VERSION, deleted, title)
VALUES
('0030', '-1', NULL, 'digitalTwin', 'el-icon-cpu', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 1, 0, '数字孪生'),
('0031', '0030', 'twin:select', NULL, NULL, 2, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 1, 0, '数字孪生查询(权限)');

INSERT INTO qf_role_menu (role_id, perm_id) VALUES
('1', '0030'),
('1', '0031'),
('2', '0030'),
('2', '0031');
