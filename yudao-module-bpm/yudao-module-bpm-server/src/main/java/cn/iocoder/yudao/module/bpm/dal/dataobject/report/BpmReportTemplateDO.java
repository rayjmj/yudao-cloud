package cn.iocoder.yudao.module.bpm.dal.dataobject.report;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * 汇报模板 DO
 */
@TableName(value = "bpm_report_template", autoResultMap = true)
@KeySequence("bpm_report_template_seq")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BpmReportTemplateDO extends BaseDO {

    /** 主键 */
    @TableId
    private Long id;

    /** 模板名称 */
    private String name;

    /**
     * 模板名称多语言 JSON，如 {"zh":"日报","en":"Daily Report","ja":"日報"}
     */
    private String nameI18n;

    /**
     * 类型：1=日报 2=周报 3=月报 4=自主汇报 5=营业报告 6=销售业绩
     */
    private Integer type;

    /** 图标标识 */
    private String icon;

    /** 模板说明 */
    private String description;

    /**
     * 模板说明多语言 JSON，如 {"zh":"每日工作汇报","en":"Daily work report","ja":"日次業務報告"}
     */
    private String descriptionI18n;

    /**
     * 模板字段定义（JSON 数组）
     * 每个元素包含：key, label, type, required, placeholder, unit, maxCount 等
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<TemplateField> fields;

    /**
     * 默认接收人 ID 列表
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<Long> defaultReceiverIds;

    /** 是否开启定时提醒 */
    private Boolean remindEnabled;

    /** 提醒 CRON 表达式 */
    private String remindCron;

    /** 提醒时间（如 "18:00"） */
    private String remindTime;

    /** 状态：0=启用 1=禁用 */
    private Integer status;

    /** 排序 */
    private Integer sort;

    /**
     * 模板字段定义
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TemplateField {
        /** 字段标识 */
        private String key;
        /** 字段名称 */
        private String label;
        /**
         * 字段名称多语言，如 {"zh":"今日完成工作","en":"Today's work","ja":"本日の完了業務"}
         */
        private Map<String, String> labelI18n;
        /** 字段类型：textarea/text/number/images/date */
        private String type;
        /** 是否必填 */
        private Boolean required;
        /** 占位提示 */
        private String placeholder;
        /**
         * 占位提示多语言，如 {"zh":"请输入","en":"Please enter","ja":"入力してください"}
         */
        private Map<String, String> placeholderI18n;
        /** 数字单位 */
        private String unit;
        /** 图片最大数量 */
        private Integer maxCount;
    }

}
