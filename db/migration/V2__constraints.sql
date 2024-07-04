-- V2：所有表建立后集中添加外键，保证空库按 V1→V2→V3 顺序可初始化。
-- 采用默认 RESTRICT，避免逻辑删除关联被物理级联破坏。

-- 层级父键使用合成根节点，避免 0/-1 哨兵及原数据缺失父记录造成孤立。
ALTER TABLE `qf_area`
  ADD CONSTRAINT `fk_area_parent` FOREIGN KEY (`pid`) REFERENCES `qf_area` (`code`);

ALTER TABLE `qf_menu`
  ADD CONSTRAINT `fk_menu_parent` FOREIGN KEY (`parent_id`) REFERENCES `qf_menu` (`perm_id`);

ALTER TABLE `qf_device`
  ADD CONSTRAINT `fk_device_parent` FOREIGN KEY (`parent_id`) REFERENCES `qf_device` (`id`);

ALTER TABLE `qf_device_type`
  ADD CONSTRAINT `fk_device_type_industry` FOREIGN KEY (`industry_id`) REFERENCES `qf_industry` (`id`);

ALTER TABLE `qf_product`
  ADD CONSTRAINT `fk_product_tenant` FOREIGN KEY (`tenant_id`) REFERENCES `qf_tenant` (`id`),
  ADD CONSTRAINT `fk_product_area` FOREIGN KEY (`area_code`) REFERENCES `qf_area` (`code`);

ALTER TABLE `qf_group`
  ADD CONSTRAINT `fk_group_tenant` FOREIGN KEY (`tenant_id`) REFERENCES `qf_tenant` (`id`);

ALTER TABLE `qf_device`
  ADD CONSTRAINT `fk_device_product` FOREIGN KEY (`product_id`) REFERENCES `qf_product` (`id`),
  ADD CONSTRAINT `fk_device_type` FOREIGN KEY (`device_type_id`) REFERENCES `qf_device_type` (`id`),
  ADD CONSTRAINT `fk_device_tenant` FOREIGN KEY (`tenant_id`) REFERENCES `qf_tenant` (`id`),
  ADD CONSTRAINT `fk_device_group` FOREIGN KEY (`group_id`) REFERENCES `qf_group` (`id`);

ALTER TABLE `qf_model_template`
  ADD CONSTRAINT `fk_model_template_type` FOREIGN KEY (`device_type_id`) REFERENCES `qf_device_type` (`id`);

ALTER TABLE `qf_device_model`
  ADD CONSTRAINT `fk_device_model_device` FOREIGN KEY (`device_key`) REFERENCES `qf_device` (`device_key`),
  ADD CONSTRAINT `fk_device_model_tenant` FOREIGN KEY (`tenant_id`) REFERENCES `qf_tenant` (`id`),
  ADD CONSTRAINT `fk_device_model_template` FOREIGN KEY (`template_id`) REFERENCES `qf_model_template` (`id`);

ALTER TABLE `qf_device_topic`
  ADD CONSTRAINT `fk_device_topic_device` FOREIGN KEY (`device_key`) REFERENCES `qf_device` (`device_key`);

ALTER TABLE `qf_model_data`
  ADD CONSTRAINT `fk_model_data_device` FOREIGN KEY (`device_id`) REFERENCES `qf_device` (`id`);

ALTER TABLE `qf_mqtt_user`
  ADD CONSTRAINT `fk_mqtt_user_tenant` FOREIGN KEY (`tenant_id`) REFERENCES `qf_tenant` (`id`);

ALTER TABLE `qf_user_role`
  ADD CONSTRAINT `fk_user_role_user` FOREIGN KEY (`user_id`) REFERENCES `qf_user` (`id`),
  ADD CONSTRAINT `fk_user_role_role` FOREIGN KEY (`role_id`) REFERENCES `qf_role` (`id`);

ALTER TABLE `qf_role_menu`
  ADD CONSTRAINT `fk_role_menu_role` FOREIGN KEY (`role_id`) REFERENCES `qf_role` (`id`),
  ADD CONSTRAINT `fk_role_menu_perm` FOREIGN KEY (`perm_id`) REFERENCES `qf_menu` (`perm_id`);

ALTER TABLE `qf_sys_dict_data`
  ADD CONSTRAINT `fk_dict_data_type` FOREIGN KEY (`dict_type`) REFERENCES `qf_sys_dict_type` (`dict_type`);
