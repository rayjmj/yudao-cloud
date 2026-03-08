package cn.iocoder.yudao.module.bpm.framework.flowable.core.util;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.util.json.JsonUtils;

import cn.iocoder.yudao.module.bpm.dal.dataobject.report.BpmReportTemplateDO;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * BPM 表单字段多语言解析工具
 * <p>
 * 当流程定义/表单配置中表单项包含 titleI18n、props.placeholderI18n、props.options[].labelI18n 时，
 * 根据请求语言返回已本地化的 formFields，供 App 等端直接展示。
 * </p>
 *
 * @author yudao
 */
public class BpmFormFieldI18nUtils {

    private static final String KEY_TITLE = "title";
    private static final String KEY_LABEL = "label";
    private static final String KEY_TITLE_I18N = "titleI18n";
    private static final String KEY_LABEL_I18N = "labelI18n";
    private static final String KEY_PROPS = "props";
    private static final String KEY_PLACEHOLDER = "placeholder";
    private static final String KEY_PLACEHOLDER_I18N = "placeholderI18n";
    private static final String KEY_OPTIONS = "options";

    /**
     * 支持的语言：zh / en / ja，回退顺序为 lang -> zh -> 原文
     */
    static String pickLang(String lang) {
        if (StrUtil.isBlank(lang)) return null;
        String lower = lang.trim().toLowerCase();
        if (lower.startsWith("zh")) return "zh";
        if (lower.startsWith("en")) return "en";
        if (lower.startsWith("ja")) return "ja";
        return null;
    }

    @SuppressWarnings("unchecked")
    private static String fromI18nMap(Map<String, String> i18n, String lang, String fallback) {
        if (i18n == null || lang == null) return fallback;
        String v = i18n.get(lang);
        if (StrUtil.isNotBlank(v)) return v;
        v = i18n.get("zh");
        if (StrUtil.isNotBlank(v)) return v;
        return fallback;
    }

    /**
     * 从 JSON 字符串（如 {"zh":"考勤","en":"Attendance","ja":"勤怠"}）中按语言取值，供分类名、流程名等多语言使用
     *
     * @param jsonMap  nameI18n / descriptionI18n 等 JSON 字符串，可为 null
     * @param lang     语言 zh / en / ja
     * @param fallback 无匹配时的回退文案
     * @return 对应语言的文案，无则回退
     */
    @SuppressWarnings("unchecked")
    public static String resolveMapByLang(String jsonMap, String lang, String fallback) {
        String resolvedLang = pickLang(lang);
        if (resolvedLang == null || StrUtil.isBlank(jsonMap)) return fallback;
        try {
            Map<String, String> map = JsonUtils.parseObject(jsonMap, Map.class);
            return fromI18nMap(map, resolvedLang, fallback);
        } catch (Exception e) {
            return fallback;
        }
    }

    /**
     * 根据语言解析 formFields，将 titleI18n / placeholderI18n / options[].labelI18n 解析为单语言文案
     *
     * @param formFields 原始 formFields（JSON 字符串数组，与 form-generator 结构一致）
     * @param lang       语言，如 zh / en / ja；为空则不解析，直接返回原列表
     * @return 解析后的 formFields（新 List，不修改原列表）
     */
    public static List<String> resolveFormFieldsByLang(List<String> formFields, String lang) {
        String resolvedLang = pickLang(lang);
        if (resolvedLang == null || formFields == null || formFields.isEmpty()) {
            return formFields;
        }
        List<String> result = new ArrayList<>(formFields.size());
        for (String raw : formFields) {
            if (StrUtil.isBlank(raw)) {
                result.add(raw);
                continue;
            }
            try {
                Map<String, Object> rule = JsonUtils.parseObject(raw, Map.class);
                if (rule == null) {
                    result.add(raw);
                    continue;
                }
                // title / label
                Map<String, String> titleI18n = (Map<String, String>) rule.get(KEY_TITLE_I18N);
                if (titleI18n != null) {
                    String title = rule.get(KEY_TITLE) != null ? String.valueOf(rule.get(KEY_TITLE)) : null;
                    String label = rule.get(KEY_LABEL) != null ? String.valueOf(rule.get(KEY_LABEL)) : title;
                    String resolved = fromI18nMap(titleI18n, resolvedLang, title != null ? title : label);
                    rule.put(KEY_TITLE, resolved);
                    if (rule.containsKey(KEY_LABEL)) rule.put(KEY_LABEL, resolved);
                }
                Map<String, String> labelI18n = (Map<String, String>) rule.get(KEY_LABEL_I18N);
                if (labelI18n != null && titleI18n == null) {
                    String label = rule.get(KEY_LABEL) != null ? String.valueOf(rule.get(KEY_LABEL)) : String.valueOf(rule.get(KEY_TITLE));
                    String resolved = fromI18nMap(labelI18n, resolvedLang, label);
                    rule.put(KEY_TITLE, resolved);
                    if (rule.containsKey(KEY_LABEL)) rule.put(KEY_LABEL, resolved);
                }
                // props.placeholder
                Object propsObj = rule.get(KEY_PROPS);
                if (propsObj instanceof Map) {
                    Map<String, Object> props = (Map<String, Object>) propsObj;
                    Map<String, String> placeholderI18n = (Map<String, String>) props.get(KEY_PLACEHOLDER_I18N);
                    if (placeholderI18n != null) {
                        String placeholder = props.get(KEY_PLACEHOLDER) != null ? String.valueOf(props.get(KEY_PLACEHOLDER)) : "";
                        props.put(KEY_PLACEHOLDER, fromI18nMap(placeholderI18n, resolvedLang, placeholder));
                    }
                    // props.options[].labelI18n
                    Object optionsObj = props.get(KEY_OPTIONS);
                    if (optionsObj instanceof List) {
                        for (Object o : (List<?>) optionsObj) {
                            if (!(o instanceof Map)) continue;
                            Map<String, Object> opt = (Map<String, Object>) o;
                            Map<String, String> optLabelI18n = (Map<String, String>) opt.get(KEY_LABEL_I18N);
                            if (optLabelI18n != null) {
                                String label = opt.get(KEY_LABEL) != null ? String.valueOf(opt.get(KEY_LABEL)) : "";
                                opt.put(KEY_LABEL, fromI18nMap(optLabelI18n, resolvedLang, label));
                            }
                        }
                    }
                }
                result.add(JsonUtils.toJsonString(rule));
            } catch (Exception e) {
                result.add(raw);
            }
        }
        return result;
    }

    /**
     * 按语言解析汇报模板字段：将各字段的 label、placeholder 从 labelI18n、placeholderI18n 解析为单语言
     *
     * @param fields 模板字段列表，可为 null；会原地修改每个元素的 label、placeholder
     * @param lang   语言 zh / en / ja
     */
    public static void resolveReportTemplateFieldsByLang(List<BpmReportTemplateDO.TemplateField> fields, String lang) {
        String resolvedLang = pickLang(lang);
        if (resolvedLang == null || fields == null) return;
        for (BpmReportTemplateDO.TemplateField field : fields) {
            if (field == null) continue;
            if (field.getLabelI18n() != null && !field.getLabelI18n().isEmpty()) {
                String resolved = fromI18nMap(field.getLabelI18n(), resolvedLang, field.getLabel());
                field.setLabel(resolved);
            }
            if (field.getPlaceholderI18n() != null && !field.getPlaceholderI18n().isEmpty()) {
                String resolved = fromI18nMap(field.getPlaceholderI18n(), resolvedLang, field.getPlaceholder());
                field.setPlaceholder(resolved);
            }
        }
    }
}
