-- v2.0.0
-- 日志增加消息类型
alter table cabinet2_log add column msg_type int(2) comment '消息类型';
alter table cabinet2_log change ctx ctx text;

-- v2.0.1
-- 设备表增加版本信息
alter table device add column rom_version_date varchar(64) comment 'Android ROM版本';

-- v2.1.5
-- 增加离线日志表
CREATE TABLE cabinet_off_log  (
  `id` bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT,
  `mac` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '工控板MAC',
  `sno` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '柜子SNO',
  `name` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '站点名称',
  `mac_version` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '工控版本',
  `mac_desc` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '工控描述',
  `create_time` datetime(0) NOT NULL COMMENT '柜子离线时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_mac`(`mac`) USING BTREE,
  INDEX `idx_sno`(`sno`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = Compact;

-- v2.1.7
CREATE TABLE cabinet_host  (
  `id` int(10) UNSIGNED NOT NULL AUTO_INCREMENT,
  `ip` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `port` int(5) NOT NULL,
  `status` int(2) NOT NULL COMMENT '0：可用；1：不可用',
  `ctime` datetime(0) NOT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = Compact;

