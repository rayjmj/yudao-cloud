-- =============================================
-- 考勤（打卡）模块 SQL（可重复执行）
-- 对齐企业微信打卡功能，覆盖考勤组、班次、排班、
-- 打卡记录、每日汇总、补卡申请、防作弊、考勤机等
--
-- 策略：已存在的表先 DROP 再 CREATE，
--       字典/菜单/定时任务先 DELETE 再 INSERT
-- =============================================

-- -------------------------------------------
-- 1. 考勤组表
-- -------------------------------------------
DROP TABLE IF EXISTS `bpm_attendance_group`;
CREATE TABLE `bpm_attendance_group` (
    `id`               bigint       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `name`             varchar(100) NOT NULL                COMMENT '考勤组名称',
    `type`             tinyint      NOT NULL DEFAULT 1      COMMENT '打卡类型：1=固定班制，2=弹性班制，3=自由打卡',
    `member_user_ids`  varchar(4096)                        COMMENT '适用员工 ID 列表（JSON 数组）',
    `member_dept_ids`  varchar(4096)                        COMMENT '适用部门 ID 列表（JSON 数组）',
    `leader_user_ids`  varchar(4096)                        COMMENT '考勤负责人 ID 列表',
    `status`           tinyint      NOT NULL DEFAULT 0      COMMENT '状态：0=开启，1=关闭',
    `remark`           varchar(500)                         COMMENT '备注',
    `creator`          varchar(64)  DEFAULT ''              COMMENT '创建者',
    `create_time`      datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`          varchar(64)  DEFAULT ''              COMMENT '更新者',
    `update_time`      datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`          bit(1)       NOT NULL DEFAULT b'0'   COMMENT '是否删除',
    `tenant_id`        bigint       NOT NULL DEFAULT 0      COMMENT '租户 ID',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='考勤组';

-- -------------------------------------------
-- 2. 班次配置表
-- -------------------------------------------
DROP TABLE IF EXISTS `bpm_attendance_shift`;
CREATE TABLE `bpm_attendance_shift` (
    `id`               bigint       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `group_id`         bigint       NOT NULL                COMMENT '所属考勤组',
    `name`             varchar(100) NOT NULL                COMMENT '班次名称',
    `check_in_time`    time                                 COMMENT '上班打卡时间',
    `check_in_start`   time                                 COMMENT '最早可打卡时间',
    `check_in_end`     time                                 COMMENT '上班打卡截止时间',
    `check_out_time`   time                                 COMMENT '下班打卡时间',
    `check_out_start`  time                                 COMMENT '最早可下班打卡时间',
    `check_out_end`    time                                 COMMENT '最晚下班打卡时间',
    `late_minutes`     int          NOT NULL DEFAULT 0      COMMENT '迟到容忍分钟数',
    `early_minutes`    int          NOT NULL DEFAULT 0      COMMENT '早退容忍分钟数',
    `flexible_minutes` int          NOT NULL DEFAULT 0      COMMENT '弹性时间（分钟）',
    `work_hours`       decimal(4,1) NOT NULL DEFAULT 8.0    COMMENT '工作时长（小时）',
    `creator`          varchar(64)  DEFAULT ''              COMMENT '创建者',
    `create_time`      datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`          varchar(64)  DEFAULT ''              COMMENT '更新者',
    `update_time`      datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`          bit(1)       NOT NULL DEFAULT b'0'   COMMENT '是否删除',
    `tenant_id`        bigint       NOT NULL DEFAULT 0      COMMENT '租户 ID',
    PRIMARY KEY (`id`),
    KEY `idx_group_id` (`group_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='班次配置';

-- -------------------------------------------
-- 3. 排班表
-- -------------------------------------------
DROP TABLE IF EXISTS `bpm_attendance_schedule`;
CREATE TABLE `bpm_attendance_schedule` (
    `id`               bigint       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `group_id`         bigint       NOT NULL                COMMENT '考勤组 ID',
    `user_id`          bigint       NOT NULL                COMMENT '员工 ID',
    `schedule_date`    date         NOT NULL                COMMENT '排班日期',
    `shift_id`         bigint       NOT NULL DEFAULT 0      COMMENT '班次 ID（0=休息）',
    `creator`          varchar(64)  DEFAULT ''              COMMENT '创建者',
    `create_time`      datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`          varchar(64)  DEFAULT ''              COMMENT '更新者',
    `update_time`      datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`          bit(1)       NOT NULL DEFAULT b'0'   COMMENT '是否删除',
    `tenant_id`        bigint       NOT NULL DEFAULT 0      COMMENT '租户 ID',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_date` (`user_id`, `schedule_date`),
    KEY `idx_group_date` (`group_id`, `schedule_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='排班';

-- -------------------------------------------
-- 4. 打卡地点表
-- -------------------------------------------
DROP TABLE IF EXISTS `bpm_attendance_location`;
CREATE TABLE `bpm_attendance_location` (
    `id`               bigint        NOT NULL AUTO_INCREMENT COMMENT '主键',
    `group_id`         bigint        NOT NULL                COMMENT '考勤组 ID',
    `name`             varchar(200)  NOT NULL                COMMENT '地点名称',
    `address`          varchar(500)                          COMMENT '详细地址',
    `latitude`         decimal(10,7) NOT NULL                COMMENT '纬度',
    `longitude`        decimal(10,7) NOT NULL                COMMENT '经度',
    `radius`           int           NOT NULL DEFAULT 300    COMMENT '允许打卡半径（米）',
    `creator`          varchar(64)   DEFAULT ''              COMMENT '创建者',
    `create_time`      datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`          varchar(64)   DEFAULT ''              COMMENT '更新者',
    `update_time`      datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`          bit(1)        NOT NULL DEFAULT b'0'   COMMENT '是否删除',
    `tenant_id`        bigint        NOT NULL DEFAULT 0      COMMENT '租户 ID',
    PRIMARY KEY (`id`),
    KEY `idx_group_id` (`group_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='打卡地点';

-- -------------------------------------------
-- 5. 打卡 WiFi 表
-- -------------------------------------------
DROP TABLE IF EXISTS `bpm_attendance_wifi`;
CREATE TABLE `bpm_attendance_wifi` (
    `id`               bigint       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `group_id`         bigint       NOT NULL                COMMENT '考勤组 ID',
    `wifi_name`        varchar(200) NOT NULL                COMMENT 'WiFi 名称（SSID）',
    `mac_address`      varchar(100)                         COMMENT 'WiFi MAC 地址（BSSID）',
    `creator`          varchar(64)  DEFAULT ''              COMMENT '创建者',
    `create_time`      datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`          varchar(64)  DEFAULT ''              COMMENT '更新者',
    `update_time`      datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`          bit(1)       NOT NULL DEFAULT b'0'   COMMENT '是否删除',
    `tenant_id`        bigint       NOT NULL DEFAULT 0      COMMENT '租户 ID',
    PRIMARY KEY (`id`),
    KEY `idx_group_id` (`group_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='打卡 WiFi';

-- -------------------------------------------
-- 6. 打卡记录表（核心表）
-- -------------------------------------------
DROP TABLE IF EXISTS `bpm_attendance_record`;
CREATE TABLE `bpm_attendance_record` (
    `id`               bigint        NOT NULL AUTO_INCREMENT COMMENT '主键',
    `user_id`          bigint        NOT NULL                COMMENT '打卡员工 ID',
    `group_id`         bigint                                COMMENT '考勤组 ID',
    `shift_id`         bigint                                COMMENT '对应班次 ID',
    `attendance_date`  date          NOT NULL                COMMENT '考勤日期',
    `type`             tinyint       NOT NULL                COMMENT '打卡类型：1=上班，2=下班，3=外出，4=外出返回',
    `check_time`       datetime      NOT NULL                COMMENT '实际打卡时间',
    `status`           tinyint       NOT NULL DEFAULT 0      COMMENT '打卡状态：0=正常，1=迟到，2=早退，3=缺卡，4=补卡，5=外勤',
    `latitude`         decimal(10,7)                         COMMENT '打卡纬度',
    `longitude`        decimal(10,7)                         COMMENT '打卡经度',
    `address`          varchar(500)                          COMMENT '打卡地址',
    `location_result`  tinyint       NOT NULL DEFAULT 2      COMMENT '定位结果：0=范围内，1=范围外，2=无法定位',
    `wifi_name`        varchar(200)                          COMMENT '打卡时连接的 WiFi',
    `wifi_mac`         varchar(100)                          COMMENT 'WiFi MAC',
    `device_id`        varchar(200)                          COMMENT '设备标识',
    `photo_url`        varchar(500)                          COMMENT '拍照打卡图片 URL',
    `remark`           varchar(500)                          COMMENT '备注',
    `source`           tinyint       NOT NULL DEFAULT 0      COMMENT '来源：0=手动打卡，1=考勤机，2=补卡，3=系统自动',
    `creator`          varchar(64)   DEFAULT ''              COMMENT '创建者',
    `create_time`      datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`          varchar(64)   DEFAULT ''              COMMENT '更新者',
    `update_time`      datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`          bit(1)        NOT NULL DEFAULT b'0'   COMMENT '是否删除',
    `tenant_id`        bigint        NOT NULL DEFAULT 0      COMMENT '租户 ID',
    PRIMARY KEY (`id`),
    KEY `idx_user_date` (`user_id`, `attendance_date`),
    KEY `idx_date_status` (`attendance_date`, `status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='打卡记录';

-- -------------------------------------------
-- 7. 每日考勤汇总表
-- -------------------------------------------
DROP TABLE IF EXISTS `bpm_attendance_daily`;
CREATE TABLE `bpm_attendance_daily` (
    `id`                bigint       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `user_id`           bigint       NOT NULL                COMMENT '员工 ID',
    `group_id`          bigint                               COMMENT '考勤组 ID',
    `shift_id`          bigint                               COMMENT '班次 ID',
    `attendance_date`   date         NOT NULL                COMMENT '日期',
    `check_in_time`     datetime                             COMMENT '实际上班打卡时间',
    `check_in_status`   tinyint      NOT NULL DEFAULT 3      COMMENT '上班状态：0=正常，1=迟到，3=缺卡，4=补卡',
    `check_out_time`    datetime                             COMMENT '实际下班打卡时间',
    `check_out_status`  tinyint      NOT NULL DEFAULT 3      COMMENT '下班状态：0=正常，2=早退，3=缺卡，4=补卡',
    `work_hours`        decimal(4,1) NOT NULL DEFAULT 0.0    COMMENT '实际工作时长（小时）',
    `overtime_hours`    decimal(4,1) NOT NULL DEFAULT 0.0    COMMENT '加班时长',
    `outside_count`     int          NOT NULL DEFAULT 0      COMMENT '外出打卡次数',
    `result`            tinyint      NOT NULL DEFAULT 0      COMMENT '当日结果：0=正常，1=异常，2=休息，3=请假，4=出差',
    `confirmed`         bit(1)       NOT NULL DEFAULT b'0'   COMMENT '是否已确认',
    `creator`           varchar(64)  DEFAULT ''              COMMENT '创建者',
    `create_time`       datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`           varchar(64)  DEFAULT ''              COMMENT '更新者',
    `update_time`       datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`           bit(1)       NOT NULL DEFAULT b'0'   COMMENT '是否删除',
    `tenant_id`         bigint       NOT NULL DEFAULT 0      COMMENT '租户 ID',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_date` (`user_id`, `attendance_date`),
    KEY `idx_date_result` (`attendance_date`, `result`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='每日考勤汇总';

-- -------------------------------------------
-- 8. 补卡申请表
-- -------------------------------------------
DROP TABLE IF EXISTS `bpm_attendance_correction`;
CREATE TABLE `bpm_attendance_correction` (
    `id`                  bigint       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `user_id`             bigint       NOT NULL                COMMENT '申请人',
    `attendance_date`     date         NOT NULL                COMMENT '补卡日期',
    `type`                tinyint      NOT NULL                COMMENT '补卡类型：1=上班补卡，2=下班补卡',
    `correction_time`     datetime     NOT NULL                COMMENT '补卡时间',
    `reason`              varchar(500) NOT NULL                COMMENT '补卡原因',
    `status`              tinyint      NOT NULL DEFAULT 0      COMMENT '审批状态：0=审批中，1=已通过，2=已拒绝，3=已撤销',
    `process_instance_id` varchar(64)                          COMMENT 'BPM 流程实例 ID',
    `creator`             varchar(64)  DEFAULT ''              COMMENT '创建者',
    `create_time`         datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`             varchar(64)  DEFAULT ''              COMMENT '更新者',
    `update_time`         datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`             bit(1)       NOT NULL DEFAULT b'0'   COMMENT '是否删除',
    `tenant_id`           bigint       NOT NULL DEFAULT 0      COMMENT '租户 ID',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='补卡申请';

-- -------------------------------------------
-- 9. 防作弊配置表
-- -------------------------------------------
DROP TABLE IF EXISTS `bpm_attendance_anti_cheat`;
CREATE TABLE `bpm_attendance_anti_cheat` (
    `id`                   bigint      NOT NULL AUTO_INCREMENT COMMENT '主键',
    `group_id`             bigint      NOT NULL                COMMENT '考勤组 ID',
    `require_photo`        bit(1)      NOT NULL DEFAULT b'0'   COMMENT '是否要求拍照打卡',
    `detect_mock_location` bit(1)      NOT NULL DEFAULT b'1'   COMMENT '是否检测虚拟定位',
    `allow_pc_check`       bit(1)      NOT NULL DEFAULT b'0'   COMMENT '是否允许 PC 端打卡',
    `limit_device`         bit(1)      NOT NULL DEFAULT b'0'   COMMENT '是否限制打卡设备数',
    `max_device_count`     int         NOT NULL DEFAULT 3      COMMENT '最大设备数',
    `creator`              varchar(64) DEFAULT ''              COMMENT '创建者',
    `create_time`          datetime    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`              varchar(64) DEFAULT ''              COMMENT '更新者',
    `update_time`          datetime    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`              bit(1)      NOT NULL DEFAULT b'0'   COMMENT '是否删除',
    `tenant_id`            bigint      NOT NULL DEFAULT 0      COMMENT '租户 ID',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_group_id` (`group_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='防作弊配置';

-- -------------------------------------------
-- 10. 考勤机表
-- -------------------------------------------
DROP TABLE IF EXISTS `bpm_attendance_machine`;
CREATE TABLE `bpm_attendance_machine` (
    `id`                   bigint        NOT NULL AUTO_INCREMENT COMMENT '主键',
    `name`                 varchar(100)  NOT NULL                COMMENT '设备名称',
    `serial_number`        varchar(100)  NOT NULL                COMMENT '设备序列号（唯一标识，厂商出厂SN）',
    `device_secret`        varchar(100)  NOT NULL                COMMENT '设备密钥（接口认证）',
    `device_type`          tinyint       NOT NULL DEFAULT 2      COMMENT '设备类型：1=指纹机，2=人脸识别机，3=刷卡机，4=混合型',
    `brand`                varchar(30)   NOT NULL DEFAULT 'generic' COMMENT '品牌：zkteco/hikvision/dahua/deli/uniubi/anviz/uniview/10moons/comet/hysoon/presp/dingtalk/generic',
    `sync_protocol`        varchar(30)   NOT NULL DEFAULT 'api_push' COMMENT '同步协议：adms/pull_sdk/isapi/webhook/api_push',
    `device_address`       varchar(200)                          COMMENT '设备连接地址（SDK拉取模式下使用）',
    `device_port`          int                                   COMMENT '设备连接端口',
    `comm_password`        varchar(100)                          COMMENT '通信密钥（部分设备需要）',
    `group_id`             bigint                                COMMENT '所属考勤组 ID',
    `location`             varchar(500)                          COMMENT '安装位置/地址',
    `ip_address`           varchar(50)                           COMMENT '设备 IP 地址',
    `latitude`             decimal(10,7)                         COMMENT '纬度',
    `longitude`            decimal(10,7)                         COMMENT '经度',
    `status`               tinyint       NOT NULL DEFAULT 1      COMMENT '状态：0=在线，1=离线，2=故障',
    `last_heartbeat_time`  datetime                              COMMENT '最后心跳时间',
    `last_sync_time`       datetime                              COMMENT '最后成功同步时间',
    `last_sync_result`     varchar(500)                          COMMENT '最后同步结果描述',
    `user_mapping_type`    varchar(20)   NOT NULL DEFAULT 'user_id' COMMENT '员工ID映射：user_id/work_no',
    `firmware_version`     varchar(50)                           COMMENT '固件版本',
    `remark`               varchar(500)                          COMMENT '备注',
    `creator`              varchar(64)   DEFAULT ''              COMMENT '创建者',
    `create_time`          datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`              varchar(64)   DEFAULT ''              COMMENT '更新者',
    `update_time`          datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`              bit(1)        NOT NULL DEFAULT b'0'   COMMENT '是否删除',
    `tenant_id`            bigint        NOT NULL DEFAULT 0      COMMENT '租户 ID',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_serial_number` (`serial_number`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='考勤机';

-- =============================================
-- 字典数据初始化（先清理旧数据再插入）
-- =============================================

-- 清理考勤相关的字典类型和字典数据
DELETE FROM `system_dict_data` WHERE `dict_type` IN (
    'attendance_group_type', 'attendance_check_type', 'attendance_check_status',
    'attendance_daily_result', 'attendance_correction_status', 'attendance_location_result',
    'attendance_record_source', 'attendance_machine_type', 'attendance_machine_status',
    'attendance_machine_brand'
);
DELETE FROM `system_dict_type` WHERE `type` IN (
    'attendance_group_type', 'attendance_check_type', 'attendance_check_status',
    'attendance_daily_result', 'attendance_correction_status', 'attendance_location_result',
    'attendance_record_source', 'attendance_machine_type', 'attendance_machine_status',
    'attendance_machine_brand'
);

-- 考勤组类型
INSERT INTO `system_dict_type` (`name`, `type`, `status`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('考勤组类型', 'attendance_group_type', 0, '固定班制/弹性班制/自由打卡', 'admin', NOW(), 'admin', NOW(), b'0');

INSERT INTO `system_dict_data` (`sort`, `label`, `value`, `dict_type`, `status`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (1, '固定班制', '1', 'attendance_group_type', 0, 'admin', NOW(), 'admin', NOW(), b'0'),
       (2, '弹性班制', '2', 'attendance_group_type', 0, 'admin', NOW(), 'admin', NOW(), b'0'),
       (3, '自由打卡', '3', 'attendance_group_type', 0, 'admin', NOW(), 'admin', NOW(), b'0');

-- 打卡类型
INSERT INTO `system_dict_type` (`name`, `type`, `status`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('打卡类型', 'attendance_check_type', 0, '上班/下班/外出/外出返回', 'admin', NOW(), 'admin', NOW(), b'0');

INSERT INTO `system_dict_data` (`sort`, `label`, `value`, `dict_type`, `status`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (1, '上班', '1', 'attendance_check_type', 0, 'admin', NOW(), 'admin', NOW(), b'0'),
       (2, '下班', '2', 'attendance_check_type', 0, 'admin', NOW(), 'admin', NOW(), b'0'),
       (3, '外出', '3', 'attendance_check_type', 0, 'admin', NOW(), 'admin', NOW(), b'0'),
       (4, '外出返回', '4', 'attendance_check_type', 0, 'admin', NOW(), 'admin', NOW(), b'0');

-- 打卡状态
INSERT INTO `system_dict_type` (`name`, `type`, `status`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('打卡状态', 'attendance_check_status', 0, '正常/迟到/早退/缺卡/补卡/外勤', 'admin', NOW(), 'admin', NOW(), b'0');

INSERT INTO `system_dict_data` (`sort`, `label`, `value`, `dict_type`, `status`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (0, '正常', '0', 'attendance_check_status', 0, 'admin', NOW(), 'admin', NOW(), b'0'),
       (1, '迟到', '1', 'attendance_check_status', 0, 'admin', NOW(), 'admin', NOW(), b'0'),
       (2, '早退', '2', 'attendance_check_status', 0, 'admin', NOW(), 'admin', NOW(), b'0'),
       (3, '缺卡', '3', 'attendance_check_status', 0, 'admin', NOW(), 'admin', NOW(), b'0'),
       (4, '补卡', '4', 'attendance_check_status', 0, 'admin', NOW(), 'admin', NOW(), b'0'),
       (5, '外勤', '5', 'attendance_check_status', 0, 'admin', NOW(), 'admin', NOW(), b'0');

-- 当日结果
INSERT INTO `system_dict_type` (`name`, `type`, `status`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('当日考勤结果', 'attendance_daily_result', 0, '正常/异常/休息/请假/出差', 'admin', NOW(), 'admin', NOW(), b'0');

INSERT INTO `system_dict_data` (`sort`, `label`, `value`, `dict_type`, `status`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (0, '正常', '0', 'attendance_daily_result', 0, 'admin', NOW(), 'admin', NOW(), b'0'),
       (1, '异常', '1', 'attendance_daily_result', 0, 'admin', NOW(), 'admin', NOW(), b'0'),
       (2, '休息', '2', 'attendance_daily_result', 0, 'admin', NOW(), 'admin', NOW(), b'0'),
       (3, '请假', '3', 'attendance_daily_result', 0, 'admin', NOW(), 'admin', NOW(), b'0'),
       (4, '出差', '4', 'attendance_daily_result', 0, 'admin', NOW(), 'admin', NOW(), b'0');

-- 补卡审批状态
INSERT INTO `system_dict_type` (`name`, `type`, `status`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('补卡审批状态', 'attendance_correction_status', 0, '审批中/已通过/已拒绝/已撤销', 'admin', NOW(), 'admin', NOW(), b'0');

INSERT INTO `system_dict_data` (`sort`, `label`, `value`, `dict_type`, `status`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (0, '审批中', '0', 'attendance_correction_status', 0, 'admin', NOW(), 'admin', NOW(), b'0'),
       (1, '已通过', '1', 'attendance_correction_status', 0, 'admin', NOW(), 'admin', NOW(), b'0'),
       (2, '已拒绝', '2', 'attendance_correction_status', 0, 'admin', NOW(), 'admin', NOW(), b'0'),
       (3, '已撤销', '3', 'attendance_correction_status', 0, 'admin', NOW(), 'admin', NOW(), b'0');

-- 定位结果
INSERT INTO `system_dict_type` (`name`, `type`, `status`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('定位结果', 'attendance_location_result', 0, '范围内/范围外/无法定位', 'admin', NOW(), 'admin', NOW(), b'0');

INSERT INTO `system_dict_data` (`sort`, `label`, `value`, `dict_type`, `status`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (0, '范围内', '0', 'attendance_location_result', 0, 'admin', NOW(), 'admin', NOW(), b'0'),
       (1, '范围外', '1', 'attendance_location_result', 0, 'admin', NOW(), 'admin', NOW(), b'0'),
       (2, '无法定位', '2', 'attendance_location_result', 0, 'admin', NOW(), 'admin', NOW(), b'0');

-- 打卡来源
INSERT INTO `system_dict_type` (`name`, `type`, `status`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('打卡来源', 'attendance_record_source', 0, '手动/考勤机/补卡/系统', 'admin', NOW(), 'admin', NOW(), b'0');

INSERT INTO `system_dict_data` (`sort`, `label`, `value`, `dict_type`, `status`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (0, '手动打卡', '0', 'attendance_record_source', 0, 'admin', NOW(), 'admin', NOW(), b'0'),
       (1, '考勤机', '1', 'attendance_record_source', 0, 'admin', NOW(), 'admin', NOW(), b'0'),
       (2, '补卡', '2', 'attendance_record_source', 0, 'admin', NOW(), 'admin', NOW(), b'0'),
       (3, '系统自动', '3', 'attendance_record_source', 0, 'admin', NOW(), 'admin', NOW(), b'0');

-- 考勤机设备类型
INSERT INTO `system_dict_type` (`name`, `type`, `status`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('考勤机设备类型', 'attendance_machine_type', 0, '指纹机/人脸识别机/刷卡机/混合型', 'admin', NOW(), 'admin', NOW(), b'0');

INSERT INTO `system_dict_data` (`sort`, `label`, `value`, `dict_type`, `status`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (1, '指纹机', '1', 'attendance_machine_type', 0, 'admin', NOW(), 'admin', NOW(), b'0'),
       (2, '人脸识别机', '2', 'attendance_machine_type', 0, 'admin', NOW(), 'admin', NOW(), b'0'),
       (3, '刷卡机', '3', 'attendance_machine_type', 0, 'admin', NOW(), 'admin', NOW(), b'0'),
       (4, '混合型', '4', 'attendance_machine_type', 0, 'admin', NOW(), 'admin', NOW(), b'0');

-- 考勤机状态
INSERT INTO `system_dict_type` (`name`, `type`, `status`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('考勤机状态', 'attendance_machine_status', 0, '在线/离线/故障', 'admin', NOW(), 'admin', NOW(), b'0');

INSERT INTO `system_dict_data` (`sort`, `label`, `value`, `dict_type`, `status`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (0, '在线', '0', 'attendance_machine_status', 0, 'admin', NOW(), 'admin', NOW(), b'0'),
       (1, '离线', '1', 'attendance_machine_status', 0, 'admin', NOW(), 'admin', NOW(), b'0'),
       (2, '故障', '2', 'attendance_machine_status', 0, 'admin', NOW(), 'admin', NOW(), b'0');

-- 考勤机品牌（对齐企业微信支持的主流品牌 + 扩展）
INSERT INTO `system_dict_type` (`name`, `type`, `status`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('考勤机品牌', 'attendance_machine_brand', 0, '对齐企业微信：得力/海康/大华/中控/宇泛/宇视/科密/浩顺/安威士/天敏/应人等', 'admin', NOW(), 'admin', NOW(), b'0');

INSERT INTO `system_dict_data` (`sort`, `label`, `value`, `dict_type`, `status`, `color_type`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES
    (1,  '得力',        'deli',       'attendance_machine_brand', 0, 'danger',  'admin', NOW(), 'admin', NOW(), b'0'),
    (2,  'ZKTeco 熵基', 'zkteco',     'attendance_machine_brand', 0, 'primary', 'admin', NOW(), 'admin', NOW(), b'0'),
    (3,  '海康威视',    'hikvision',  'attendance_machine_brand', 0, 'success', 'admin', NOW(), 'admin', NOW(), b'0'),
    (4,  '大华股份',    'dahua',      'attendance_machine_brand', 0, 'warning', 'admin', NOW(), 'admin', NOW(), b'0'),
    (5,  '宇泛',        'uniubi',     'attendance_machine_brand', 0, 'primary', 'admin', NOW(), 'admin', NOW(), b'0'),
    (6,  '安威士',      'anviz',      'attendance_machine_brand', 0, 'info',    'admin', NOW(), 'admin', NOW(), b'0'),
    (7,  '宇视科技',    'uniview',    'attendance_machine_brand', 0, 'success', 'admin', NOW(), 'admin', NOW(), b'0'),
    (8,  '天敏',        '10moons',    'attendance_machine_brand', 0, '',        'admin', NOW(), 'admin', NOW(), b'0'),
    (9,  '科密',        'comet',      'attendance_machine_brand', 0, '',        'admin', NOW(), 'admin', NOW(), b'0'),
    (10, '浩顺',        'hysoon',     'attendance_machine_brand', 0, 'warning', 'admin', NOW(), 'admin', NOW(), b'0'),
    (11, '应人',        'presp',      'attendance_machine_brand', 0, '',        'admin', NOW(), 'admin', NOW(), b'0'),
    (12, '钉钉',        'dingtalk',   'attendance_machine_brand', 0, 'info',    'admin', NOW(), 'admin', NOW(), b'0'),
    (13, '通用设备',    'generic',    'attendance_machine_brand', 0, '',        'admin', NOW(), 'admin', NOW(), b'0');

-- =============================================
-- 菜单 & 权限初始化（先清理旧数据再插入）
-- =============================================

-- 清理考勤相关的角色菜单关联
DELETE FROM `system_role_menu` WHERE `menu_id` IN (
    SELECT `id` FROM `system_menu` WHERE `name` IN (
        'HR系统', '考勤管理',
        '考勤组管理', '考勤组查询', '考勤组创建', '考勤组更新', '考勤组删除',
        '排班管理', '排班查询', '排班创建', '排班删除',
        '打卡记录', '打卡记录查询', '打卡记录导出',
        '考勤汇总', '考勤汇总查询', '考勤汇总更新',
        '考勤报表', '考勤报表查询', '考勤报表导出',
        '补卡管理', '补卡查询',
        '考勤设置', '班次查询', '班次创建', '班次更新', '班次删除',
        '打卡地点查询', '打卡地点创建', '打卡地点更新', '打卡地点删除',
        '防作弊查询', '防作弊更新',
        '考勤机管理', '考勤机查询', '考勤机创建', '考勤机更新', '考勤机删除'
    )
);

-- 清理考勤相关菜单（先删子菜单再删父菜单，避免外键约束）
DELETE FROM `system_menu` WHERE `name` IN (
    '考勤组查询', '考勤组创建', '考勤组更新', '考勤组删除',
    '排班查询', '排班创建', '排班删除',
    '打卡记录查询', '打卡记录导出',
    '考勤汇总查询', '考勤汇总更新',
    '考勤报表查询', '考勤报表导出',
    '补卡查询',
    '班次查询', '班次创建', '班次更新', '班次删除',
    '打卡地点查询', '打卡地点创建', '打卡地点更新', '打卡地点删除',
    '防作弊查询', '防作弊更新',
    '考勤机查询', '考勤机创建', '考勤机更新', '考勤机删除'
);
DELETE FROM `system_menu` WHERE `name` IN (
    '考勤组管理', '排班管理', '打卡记录', '考勤汇总', '考勤报表',
    '补卡管理', '考勤设置', '考勤机管理'
);
DELETE FROM `system_menu` WHERE `name` = '考勤管理';
DELETE FROM `system_menu` WHERE `name` = 'HR系统' AND `path` = '/hr';

-- 一级菜单：HR系统
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('HR系统', '', 1, 55, 0, '/hr', 'ep:avatar', NULL, NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0');
SET @hr_menu_id = LAST_INSERT_ID();

-- 二级菜单：考勤管理
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('考勤管理', '', 1, 1, @hr_menu_id, 'attendance', 'ep:clock', NULL, NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0');
SET @attendance_menu_id = LAST_INSERT_ID();

-- 1. 考勤组管理
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('考勤组管理', '', 2, 1, @attendance_menu_id, 'group', 'ep:user', 'attendance/group/index', 'AttendanceGroup', 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0');
SET @group_menu_id = LAST_INSERT_ID();
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('考勤组查询', 'attendance:group:query',  3, 1, @group_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
       ('考勤组创建', 'attendance:group:create', 3, 2, @group_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
       ('考勤组更新', 'attendance:group:update', 3, 3, @group_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
       ('考勤组删除', 'attendance:group:delete', 3, 4, @group_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0');

-- 2. 排班管理
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('排班管理', '', 2, 2, @attendance_menu_id, 'schedule', 'ep:calendar', 'attendance/schedule/index', 'AttendanceSchedule', 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0');
SET @schedule_menu_id = LAST_INSERT_ID();
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('排班查询', 'attendance:schedule:query',  3, 1, @schedule_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
       ('排班创建', 'attendance:schedule:create', 3, 2, @schedule_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
       ('排班删除', 'attendance:schedule:delete', 3, 3, @schedule_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0');

-- 3. 打卡记录
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('打卡记录', '', 2, 3, @attendance_menu_id, 'record', 'ep:location', 'attendance/record/index', 'AttendanceRecord', 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0');
SET @record_menu_id = LAST_INSERT_ID();
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('打卡记录查询', 'attendance:record:query',  3, 1, @record_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
       ('打卡记录导出', 'attendance:record:export', 3, 2, @record_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0');

-- 4. 考勤汇总
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('考勤汇总', '', 2, 4, @attendance_menu_id, 'daily', 'ep:document', 'attendance/daily/index', 'AttendanceDaily', 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0');
SET @daily_menu_id = LAST_INSERT_ID();
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('考勤汇总查询', 'attendance:daily:query',  3, 1, @daily_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
       ('考勤汇总更新', 'attendance:daily:update', 3, 2, @daily_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0');

-- 5. 考勤报表
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('考勤报表', '', 2, 5, @attendance_menu_id, 'report', 'ep:data-analysis', 'attendance/report/index', 'AttendanceReport', 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0');
SET @report_menu_id = LAST_INSERT_ID();
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('考勤报表查询', 'attendance:report:query',  3, 1, @report_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
       ('考勤报表导出', 'attendance:report:export', 3, 2, @report_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0');

-- 6. 补卡管理
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('补卡管理', '', 2, 6, @attendance_menu_id, 'correction', 'ep:edit-pen', 'attendance/correction/index', 'AttendanceCorrection', 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0');
SET @correction_menu_id = LAST_INSERT_ID();
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('补卡查询', 'attendance:correction:query', 3, 1, @correction_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0');

-- 7. 考勤设置
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('考勤设置', '', 2, 7, @attendance_menu_id, 'setting', 'ep:setting', 'attendance/setting/index', 'AttendanceSetting', 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0');
SET @setting_menu_id = LAST_INSERT_ID();
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('班次查询', 'attendance:shift:query',     3, 1, @setting_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
       ('班次创建', 'attendance:shift:create',    3, 2, @setting_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
       ('班次更新', 'attendance:shift:update',    3, 3, @setting_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
       ('班次删除', 'attendance:shift:delete',    3, 4, @setting_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
       ('打卡地点查询', 'attendance:location:query',  3, 5, @setting_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
       ('打卡地点创建', 'attendance:location:create', 3, 6, @setting_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
       ('打卡地点更新', 'attendance:location:update', 3, 7, @setting_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
       ('打卡地点删除', 'attendance:location:delete', 3, 8, @setting_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
       ('防作弊查询', 'attendance:anti-cheat:query',  3, 9,  @setting_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
       ('防作弊更新', 'attendance:anti-cheat:update', 3, 10, @setting_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0');

-- 8. 考勤机管理
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('考勤机管理', '', 2, 8, @attendance_menu_id, 'machine', 'ep:monitor', 'attendance/machine/index', 'AttendanceMachine', 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0');
SET @machine_menu_id = LAST_INSERT_ID();
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('考勤机查询', 'attendance:machine:query',  3, 1, @machine_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
       ('考勤机创建', 'attendance:machine:create', 3, 2, @machine_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
       ('考勤机更新', 'attendance:machine:update', 3, 3, @machine_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
       ('考勤机删除', 'attendance:machine:delete', 3, 4, @machine_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0');

-- -------------------------------------------
-- 流程管理下：一键初始化考勤流程（前端页 bpm/initAttendance/index）
-- -------------------------------------------
SET @bpm_manager_id = (SELECT id FROM system_menu WHERE name = '流程管理' AND deleted = b'0' LIMIT 1);
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('初始化考勤流程', 'bpm:init-attendance:page', 2, 100, @bpm_manager_id, 'init-attendance', 'ep:magic-stick', 'bpm/initAttendance/index', 'BpmInitAttendance', 0, b'1', b'0', b'1', 'admin', NOW(), 'admin', NOW(), b'0');

-- =============================================
-- 定时任务注册（先清理旧数据再插入）
-- 在「基础设施 → 定时任务」页面统一管理
-- =============================================

DELETE FROM `infra_job` WHERE `handler_name` IN (
    'attendanceDailySummaryJob', 'attendanceMachineHeartbeatCheckJob',
    'attendanceCheckInRemindJob', 'attendanceCheckOutRemindJob'
);

INSERT INTO `infra_job` (`name`, `status`, `handler_name`, `handler_param`, `cron_expression`,
    `retry_count`, `retry_interval`, `monitor_timeout`,
    `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('考勤日汇总 Job', 1, 'attendanceDailySummaryJob', '', '0 0 1 * * ?',
    3, 0, 0, '1', NOW(), '1', NOW(), b'0');

INSERT INTO `infra_job` (`name`, `status`, `handler_name`, `handler_param`, `cron_expression`,
    `retry_count`, `retry_interval`, `monitor_timeout`,
    `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('考勤机心跳检查 Job', 1, 'attendanceMachineHeartbeatCheckJob', '', '0 */5 * * * ?',
    1, 0, 0, '1', NOW(), '1', NOW(), b'0');

INSERT INTO `infra_job` (`name`, `status`, `handler_name`, `handler_param`, `cron_expression`,
    `retry_count`, `retry_interval`, `monitor_timeout`,
    `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('上班打卡提醒 Job', 1, 'attendanceCheckInRemindJob', '', '0 5 9 * * ?',
    1, 0, 0, '1', NOW(), '1', NOW(), b'0');

INSERT INTO `infra_job` (`name`, `status`, `handler_name`, `handler_param`, `cron_expression`,
    `retry_count`, `retry_interval`, `monitor_timeout`,
    `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('下班打卡提醒 Job', 1, 'attendanceCheckOutRemindJob', '', '0 55 17 * * ?',
    1, 0, 0, '1', NOW(), '1', NOW(), b'0');
