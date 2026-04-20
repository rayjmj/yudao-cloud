-- LuckReport 报表分享表
CREATE TABLE lreport_share (
    id           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    template_id  BIGINT       NOT NULL COMMENT '报表模板ID',
    token        VARCHAR(64)  NOT NULL COMMENT '分享 token（URL中使用）',
    password     VARCHAR(128) DEFAULT NULL COMMENT '访问密码（BCrypt加密，NULL=无密码）',
    expire_time  DATETIME     DEFAULT NULL COMMENT '过期时间（NULL=永不过期）',
    fixed_params JSON         DEFAULT NULL COMMENT '固定参数（后端强制注入，前端不可修改）',
    view_count   INT          NOT NULL DEFAULT 0 COMMENT '累计访问次数',
    creator      VARCHAR(64)  DEFAULT '' COMMENT '创建者',
    create_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updater      VARCHAR(64)  DEFAULT '',
    update_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted      BIT(1)       NOT NULL DEFAULT b'0',
    tenant_id    BIGINT       NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    UNIQUE KEY uk_token (token),
    INDEX idx_template (template_id),
    INDEX idx_tenant (tenant_id)
) COMMENT='LuckReport 报表分享';
