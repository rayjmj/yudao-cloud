package cn.iocoder.yudao.module.databi.engine.audit;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * DataBI 审计日志注解
 * <p>
 * 标注在 Service/Controller 方法上，通过 AOP 自动记录操作审计日志。
 * 配合 {@link AuditLogAspect} 使用。
 *
 * @author DataBI
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface DatabiAudit {

    /**
     * 资源类型，如 "datasource", "dataset", "chart", "dashboard", "screen" 等
     *
     * @return 资源类型标识
     */
    String resourceType();

    /**
     * 操作类型，如 "create", "update", "delete", "query", "export", "share" 等
     *
     * @return 操作标识
     */
    String action();

}
