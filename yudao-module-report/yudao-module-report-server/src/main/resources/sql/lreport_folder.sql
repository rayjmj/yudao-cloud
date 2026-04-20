-- LuckReport 报表文件夹
CREATE TABLE lreport_folder (
    id          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    name        VARCHAR(64) NOT NULL COMMENT '文件夹名称',
    parent_id   BIGINT      NOT NULL DEFAULT 0 COMMENT '父文件夹ID（0=根目录）',
    sort        INT         NOT NULL DEFAULT 0 COMMENT '排序',
    creator     VARCHAR(64) DEFAULT '',
    create_time DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updater     VARCHAR(64) DEFAULT '',
    update_time DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted     BIT(1)      NOT NULL DEFAULT b'0',
    tenant_id   BIGINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    INDEX idx_parent (parent_id),
    INDEX idx_tenant (tenant_id)
) COMMENT='LuckReport 报表文件夹';
