package cn.iocoder.yudao.module.databi.dal.dataobject.dataset;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import cn.iocoder.yudao.module.databi.dal.dataobject.datasource.DatasourceDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.*;

import java.util.List;
import java.util.Map;

/**
 * DataBI 数据集 DO
 *
 * @author DataBI
 */
@TableName(value = "databi_dataset", autoResultMap = true)
@KeySequence("databi_dataset_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DatasetDO extends TenantBaseDO {

    /**
     * 编号
     */
    @TableId
    private Long id;
    /**
     * 数据集名称
     */
    private String name;
    /**
     * 类型
     */
    private Integer type;
    /**
     * 数据源编号
     *
     * 关联 {@link DatasourceDO#getId()}
     */
    private Long datasourceId;
    /**
     * SQL 内容
     */
    private String sqlContent;
    /**
     * SQL 参数
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<Map<String, Object>> sqlParams;
    /**
     * 多表关联配置
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private Map<String, Object> joinConfig;
    /**
     * API 地址
     */
    private String apiUrl;
    /**
     * API 请求方法
     */
    private String apiMethod;
    /**
     * API 请求头
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private Map<String, String> apiHeaders;
    /**
     * API 请求体
     */
    private String apiBody;
    /**
     * API 数据路径
     */
    private String apiDataPath;
    /**
     * Excel 文件地址
     */
    private String excelFileUrl;
    /**
     * 是否启用缓存
     */
    private Boolean cacheEnabled;
    /**
     * 缓存刷新 CRON 表达式
     */
    private String cacheRefreshCron;
    /**
     * 文件夹编号
     */
    private Long folderId;
    /**
     * 状态
     */
    private Integer status;

}
