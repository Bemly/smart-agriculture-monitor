-- V1：建立完整业务表结构；数据库需预先创建，不在迁移内创建或切换数据库。
-- 全库统一 InnoDB/utf8mb4；逻辑删除统一为 0=未删除、1=已删除。
-- 外键集中在 V2 添加，避免原脚本中先引用后建表导致空库初始化失败。
SET NAMES utf8mb4 COLLATE utf8mb4_unicode_ci;

CREATE TABLE `qf_area` (
  `code` int NOT NULL COMMENT '行政区划代码',
  `name` varchar(20) NOT NULL COMMENT '名字',
  `level` tinyint NOT NULL COMMENT '等级:1-省级;2-地级市;3-区/县;4-乡/镇',
  `type` tinyint NOT NULL COMMENT '类型:1-省;2-自治区;3-直辖市;4-特别行政区;5-地级市;6-地区;7-自治州;8-盟;9-市辖区;10-县;11-县级市;12-自治县;13-旗;14-自治旗;15-特区;16-林区',
  `abname` varchar(10) NOT NULL COMMENT '简称',
  `pid` int NOT NULL COMMENT '所属行政区划代码',
  `pname` varchar(20) NOT NULL COMMENT '所属行政区划名字',
  `note` varchar(200) NOT NULL COMMENT '备注',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`code`),
  KEY `idx_area_pid` (`pid`),
  KEY `idx_area_level_type` (`level`, `type`),
  KEY `idx_area_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='行政区划表';

CREATE TABLE `qf_behavior` (
  `behavior_id` varchar(19) NOT NULL COMMENT '访问记录主键',
  `username` varchar(50) DEFAULT NULL COMMENT '用户名',
  `visite_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '访问时间',
  `model_name` varchar(255) DEFAULT NULL COMMENT '模块名',
  `method_name` varchar(255) DEFAULT NULL COMMENT '方法名',
  `status` int NOT NULL DEFAULT '0' COMMENT '0:正在访问 1:访问成功 2:访问失败',
  PRIMARY KEY (`behavior_id`),
  KEY `idx_behavior_username` (`username`),
  KEY `idx_behavior_visite_time` (`visite_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='访问行为表';

CREATE TABLE `qf_tenant` (
  `id` varchar(32) NOT NULL COMMENT '主键ID',
  `name` varchar(64) NOT NULL COMMENT '租户用户名',
  `pwd` varchar(100) NOT NULL COMMENT '密码哈希',
  `company_name` varchar(100) NOT NULL COMMENT '公司名称',
  `company_code` varchar(100) NOT NULL COMMENT '公司编码',
  `enable` tinyint NOT NULL DEFAULT '1' COMMENT '是否可用:1可用,2不可用',
  `description` varchar(380) DEFAULT '' COMMENT '描述',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint NOT NULL DEFAULT '0' COMMENT '逻辑删除:0未删除,1已删除',
  `access_key` varchar(255) NOT NULL COMMENT '租户访问标识',
  `access_securit` varchar(255) NOT NULL COMMENT '租户访问密钥',
  `audit_status` int NOT NULL DEFAULT '0' COMMENT '审核状态:0待审核,1通过,2不通过',
  `phone` varchar(50) DEFAULT NULL COMMENT '联系电话',
  `version` int NOT NULL DEFAULT '0' COMMENT '乐观锁版本',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_tenant_name` (`name`),
  UNIQUE KEY `uk_tenant_access_key` (`access_key`),
  UNIQUE KEY `uk_tenant_access_secret` (`access_securit`),
  KEY `idx_tenant_deleted` (`deleted`),
  KEY `idx_tenant_create_time` (`create_time`),
  CONSTRAINT `chk_tenant_deleted` CHECK (`deleted` IN (0, 1))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='租户表';

CREATE TABLE `qf_industry` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `name` varchar(100) DEFAULT NULL COMMENT '行业名称',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_industry_name` (`name`),
  KEY `idx_industry_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='行业表';

CREATE TABLE `qf_device_type` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `industry_id` bigint DEFAULT NULL COMMENT '所属行业ID',
  `name` varchar(50) DEFAULT NULL COMMENT '设备类型名称',
  `device_type` int DEFAULT NULL COMMENT '类型:1网关,2传感器,3继电器,4摄像头',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint NOT NULL DEFAULT '0' COMMENT '逻辑删除:0未删除,1已删除',
  PRIMARY KEY (`id`),
  KEY `idx_device_type_industry` (`industry_id`),
  KEY `idx_device_type_deleted` (`deleted`),
  KEY `idx_device_type_create_time` (`create_time`),
  CONSTRAINT `chk_device_type_deleted` CHECK (`deleted` IN (0, 1))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='设备类型表';

CREATE TABLE `qf_product` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `name` varchar(100) DEFAULT NULL COMMENT '产品名称',
  `product_key` varchar(50) NOT NULL COMMENT '产品标识',
  `tenant_id` varchar(50) DEFAULT NULL COMMENT '所属租户',
  `area_code` int DEFAULT NULL COMMENT '所属行政区编码',
  `username` varchar(50) DEFAULT NULL COMMENT '产品用户名',
  `password` varchar(100) DEFAULT NULL COMMENT '密码哈希',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint NOT NULL DEFAULT '0' COMMENT '逻辑删除:0未删除,1已删除',
  `version` int NOT NULL DEFAULT '0' COMMENT '乐观锁版本',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_product_name` (`name`),
  UNIQUE KEY `uk_product_key` (`product_key`),
  UNIQUE KEY `uk_product_username` (`username`),
  KEY `idx_product_tenant_deleted` (`tenant_id`, `deleted`),
  KEY `idx_product_area` (`area_code`),
  KEY `idx_product_create_time` (`create_time`),
  CONSTRAINT `chk_product_deleted` CHECK (`deleted` IN (0, 1))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='产品表';

CREATE TABLE `qf_group` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '分组ID',
  `group_name` varchar(100) NOT NULL COMMENT '分组名称',
  `description` varchar(255) DEFAULT NULL COMMENT '分组描述',
  `tenant_id` varchar(50) DEFAULT NULL COMMENT '租户ID',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint NOT NULL DEFAULT '0' COMMENT '逻辑删除:0未删除,1已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_group_tenant_name` (`tenant_id`, `group_name`),
  KEY `idx_group_tenant_deleted` (`tenant_id`, `deleted`),
  KEY `idx_group_create_time` (`create_time`),
  CONSTRAINT `chk_group_deleted` CHECK (`deleted` IN (0, 1))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='租户设备分组表';

CREATE TABLE `qf_device` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `name` varchar(50) DEFAULT NULL COMMENT '设备名称',
  `device_key` varchar(50) NOT NULL COMMENT '设备唯一标识',
  `device_type_id` bigint DEFAULT NULL COMMENT '设备类型ID',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint NOT NULL DEFAULT '0' COMMENT '逻辑删除:0未删除,1已删除',
  `product_id` bigint NOT NULL COMMENT '所属产品',
  `parent_id` bigint NOT NULL DEFAULT '0' COMMENT '父设备:0表示无父设备',
  `tenant_id` varchar(50) NOT NULL COMMENT '租户ID',
  `group_id` bigint NOT NULL DEFAULT '0' COMMENT '分组ID:0表示未分组',
  `active` tinyint NOT NULL DEFAULT '1' COMMENT '设备激活状态:1未激活,2已激活',
  `device_secret` varchar(100) NOT NULL COMMENT '设备认证密钥',
  `device_index` int NOT NULL DEFAULT '0' COMMENT '同一产品内的设备编号',
  `version` int NOT NULL DEFAULT '0' COMMENT '乐观锁版本',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_device_key` (`device_key`),
  UNIQUE KEY `uk_device_product_index` (`product_id`, `device_index`),
  KEY `idx_device_type` (`device_type_id`),
  KEY `idx_device_tenant_deleted` (`tenant_id`, `deleted`),
  KEY `idx_device_group` (`group_id`),
  KEY `idx_device_parent` (`parent_id`),
  KEY `idx_device_create_time` (`create_time`),
  CONSTRAINT `chk_device_deleted` CHECK (`deleted` IN (0, 1)),
  CONSTRAINT `chk_device_active` CHECK (`active` IN (1, 2))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='设备表';

CREATE TABLE `qf_device_model` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '租户物模型主键',
  `device_key` varchar(50) DEFAULT NULL COMMENT '设备标识',
  `tenant_id` varchar(50) DEFAULT NULL COMMENT '租户ID',
  `property_name` varchar(300) DEFAULT NULL COMMENT '物模型属性名称',
  `model_type` tinyint DEFAULT NULL COMMENT '物模型类型:1属性,2事件,3服务',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint NOT NULL DEFAULT '0' COMMENT '逻辑删除:0未删除,1已删除',
  `description` varchar(150) DEFAULT NULL COMMENT '物模型描述',
  `template_id` bigint DEFAULT NULL COMMENT '物模型模板ID',
  PRIMARY KEY (`id`),
  KEY `idx_device_model_device` (`device_key`),
  KEY `idx_device_model_tenant_deleted` (`tenant_id`, `deleted`),
  KEY `idx_device_model_template` (`template_id`),
  KEY `idx_device_model_create_time` (`create_time`),
  CONSTRAINT `chk_device_model_deleted` CHECK (`deleted` IN (0, 1))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='租户物模型属性表';

CREATE TABLE `qf_device_topic` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `topic` varchar(200) DEFAULT NULL COMMENT '主题',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint NOT NULL DEFAULT '0' COMMENT '逻辑删除:0未删除,1已删除',
  `device_key` varchar(50) DEFAULT NULL COMMENT '所属设备标识',
  `version` int NOT NULL DEFAULT '0' COMMENT '乐观锁版本',
  PRIMARY KEY (`id`),
  KEY `idx_device_topic_device` (`device_key`),
  KEY `idx_device_topic_deleted` (`deleted`),
  KEY `idx_device_topic_create_time` (`create_time`),
  CONSTRAINT `chk_device_topic_deleted` CHECK (`deleted` IN (0, 1))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Topic主题表';

CREATE TABLE `qf_menu` (
  `perm_id` varchar(19) NOT NULL COMMENT '菜单ID',
  `parent_id` varchar(19) DEFAULT NULL COMMENT '父菜单ID',
  `perm_val` varchar(50) DEFAULT NULL COMMENT '权限值',
  `router_index` varchar(100) DEFAULT NULL COMMENT '路由索引',
  `icon` varchar(200) DEFAULT NULL COMMENT '显示图标',
  `type_level` int DEFAULT NULL COMMENT '分类等级',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `version` int NOT NULL DEFAULT '1' COMMENT '版本号',
  `deleted` tinyint NOT NULL DEFAULT '0' COMMENT '逻辑删除:0未删除,1已删除',
  `title` varchar(200) DEFAULT NULL COMMENT '标题',
  PRIMARY KEY (`perm_id`),
  KEY `idx_menu_parent` (`parent_id`),
  KEY `idx_menu_deleted` (`deleted`),
  KEY `idx_menu_create_time` (`create_time`),
  CONSTRAINT `chk_menu_deleted` CHECK (`deleted` IN (0, 1))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='菜单表';

CREATE TABLE `qf_role` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `name` varchar(100) DEFAULT NULL COMMENT '角色名称',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_role_name` (`name`),
  KEY `idx_role_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='角色管理';

CREATE TABLE `qf_model_data` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '租户物模型主键',
  `device_id` bigint DEFAULT NULL COMMENT '设备ID',
  `type` tinyint DEFAULT NULL COMMENT '物模型类型:1读取型,2写入型,3读写型',
  `tenant_id` bigint DEFAULT NULL COMMENT '租户ID:-1表示系统内置物模型',
  `property_name` varchar(255) DEFAULT NULL COMMENT '物模型属性名称',
  `property_value` varchar(255) DEFAULT NULL COMMENT '物模型属性值',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint NOT NULL DEFAULT '0' COMMENT '逻辑删除:0未删除,1已删除',
  PRIMARY KEY (`id`),
  KEY `idx_model_data_device` (`device_id`),
  KEY `idx_model_data_deleted` (`deleted`),
  KEY `idx_model_data_create_time` (`create_time`),
  CONSTRAINT `chk_model_data_deleted` CHECK (`deleted` IN (0, 1))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='租户物模型属性数据表';

CREATE TABLE `qf_model_template` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `device_type_id` bigint DEFAULT NULL COMMENT '设备类型ID',
  `property_name` varchar(100) DEFAULT NULL COMMENT '模型名称',
  `model_type` int DEFAULT NULL COMMENT '物模型类型:1属性,2事件,3服务',
  `description` varchar(100) DEFAULT NULL COMMENT '描述',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_model_template_type` (`device_type_id`),
  KEY `idx_model_template_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='物模型模板表';

CREATE TABLE `qf_mqtt_user` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '主键',
  `username` varchar(100) NOT NULL COMMENT 'MQTT用户名',
  `salt` varchar(100) DEFAULT NULL COMMENT '盐值',
  `is_superuser` int DEFAULT NULL COMMENT '是否超级用户',
  `created` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `tenant_id` varchar(100) DEFAULT NULL COMMENT '租户ID',
  `password` varchar(100) DEFAULT NULL COMMENT '密码哈希',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_mqtt_user_username` (`username`),
  KEY `idx_mqtt_user_tenant` (`tenant_id`),
  KEY `idx_mqtt_user_created` (`created`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='MQTT用户表';

CREATE TABLE `qf_user` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `nick_name` varchar(50) DEFAULT NULL COMMENT '昵称',
  `real_name` varchar(50) DEFAULT NULL COMMENT '真实姓名',
  `user_name` varchar(100) NOT NULL COMMENT '登录用户名',
  `password` varchar(100) NOT NULL COMMENT '密码哈希',
  `phone` varchar(20) DEFAULT NULL COMMENT '联系电话',
  `email` varchar(50) DEFAULT NULL COMMENT '邮箱',
  `enable` tinyint DEFAULT NULL COMMENT '是否可用:1可用,2不可用',
  `description` varchar(200) DEFAULT NULL COMMENT '描述',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint NOT NULL DEFAULT '0' COMMENT '逻辑删除:0未删除,1已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_name` (`user_name`),
  KEY `idx_user_nick_name` (`nick_name`),
  KEY `idx_user_phone` (`phone`),
  KEY `idx_user_deleted` (`deleted`),
  KEY `idx_user_create_time` (`create_time`),
  CONSTRAINT `chk_user_deleted` CHECK (`deleted` IN (0, 1))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='管理员用户表';

CREATE TABLE `qf_user_role` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `role_id` bigint NOT NULL COMMENT '角色ID',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_role` (`user_id`, `role_id`),
  KEY `idx_user_role_role` (`role_id`),
  KEY `idx_user_role_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户角色关联表';

CREATE TABLE `qf_role_menu` (
  `role_id` bigint NOT NULL COMMENT '角色ID',
  `perm_id` varchar(19) NOT NULL COMMENT '菜单ID',
  PRIMARY KEY (`role_id`, `perm_id`),
  KEY `idx_role_menu_perm` (`perm_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='角色菜单关联表';

CREATE TABLE `qf_sys_dict_type` (
  `dict_id` bigint NOT NULL AUTO_INCREMENT COMMENT '字典主键',
  `dict_name` varchar(100) NOT NULL DEFAULT '' COMMENT '字典名称',
  `dict_type` varchar(100) NOT NULL DEFAULT '' COMMENT '字典类型',
  `status` char(1) NOT NULL DEFAULT '0' COMMENT '状态:0正常,1停用',
  `create_by` varchar(64) NOT NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) NOT NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`dict_id`),
  UNIQUE KEY `uk_dict_type` (`dict_type`),
  KEY `idx_dict_type_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='字典类型表';

CREATE TABLE `qf_sys_dict_data` (
  `dict_code` bigint NOT NULL AUTO_INCREMENT COMMENT '字典编码',
  `dict_sort` int NOT NULL DEFAULT '0' COMMENT '字典排序',
  `dict_label` varchar(100) NOT NULL DEFAULT '' COMMENT '字典标签',
  `dict_value` varchar(100) NOT NULL DEFAULT '' COMMENT '字典键值',
  `dict_type` varchar(100) NOT NULL DEFAULT '' COMMENT '字典类型',
  `css_class` varchar(100) DEFAULT NULL COMMENT '样式属性',
  `list_class` varchar(100) DEFAULT NULL COMMENT '表格回显样式',
  `is_default` char(1) NOT NULL DEFAULT 'N' COMMENT '是否默认:Y是,N否',
  `status` char(1) NOT NULL DEFAULT '0' COMMENT '状态:0正常,1停用',
  `create_by` varchar(64) NOT NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) NOT NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`dict_code`),
  UNIQUE KEY `uk_dict_data_type_value` (`dict_type`, `dict_value`),
  KEY `idx_dict_data_create_time` (`create_time`),
  CONSTRAINT `chk_dict_data_default` CHECK (`is_default` IN ('Y', 'N')),
  CONSTRAINT `chk_dict_data_status` CHECK (`status` IN ('0', '1'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='字典数据表';
