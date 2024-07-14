-- 数字孪生设备控制仅向内部运维角色开放。
INSERT INTO qf_menu
(perm_id, parent_id, perm_val, router_index, icon, type_level, create_time, update_time, VERSION, deleted, title)
VALUES
('0032', '0030', 'twin:control', NULL, NULL, 2, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 1, 0, '数字孪生控制(权限)');

INSERT INTO qf_role_menu (role_id, perm_id) VALUES
('1', '0032'),
('2', '0032');
