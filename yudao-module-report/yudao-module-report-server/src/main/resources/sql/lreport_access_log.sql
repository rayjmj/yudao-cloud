-- LuckReport 报表访问日志
CREATE TABLE lreport_access_log (
    id           BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    template_id  BIGINT      NOT NULL COMMENT '报表模板ID',
    user_id      BIGINT      DEFAULT NULL COMMENT '访问用户ID（匿名=NULL）',
    share_id     BIGINT      DEFAULT NULL COMMENT '通过分享链接访问时的分享ID',
    access_type  VARCHAR(16) NOT NULL COMMENT '访问类型：preview/export_pdf/export_excel',
    duration_ms  INT         DEFAULT NULL COMMENT '渲染耗时（ms）',
    access_time  DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    tenant_id    BIGINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    INDEX idx_template (template_id),
    INDEX idx_time (access_time),
    INDEX idx_tenant (tenant_id)
) COMMENT='LuckReport 报表访问日志';
