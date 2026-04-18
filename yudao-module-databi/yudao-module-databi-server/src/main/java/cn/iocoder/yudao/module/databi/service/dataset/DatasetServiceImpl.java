package cn.iocoder.yudao.module.databi.service.dataset;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.databi.dal.dataobject.dataset.DatasetDO;
import cn.iocoder.yudao.module.databi.dal.dataobject.dataset.DatasetFieldDO;
import cn.iocoder.yudao.module.databi.dal.dataobject.datasource.DatasourceDO;
import cn.iocoder.yudao.module.databi.dal.mysql.chart.ChartMapper;
import cn.iocoder.yudao.module.databi.dal.mysql.dataset.DatasetFieldMapper;
import cn.iocoder.yudao.module.databi.dal.mysql.dataset.DatasetMapper;
import cn.iocoder.yudao.module.databi.dal.dataobject.chart.ChartDO;
import cn.iocoder.yudao.module.databi.engine.dataset.ExcelDatasetParser;
import cn.iocoder.yudao.module.databi.engine.executor.DatabiSqlExecutor;
import cn.iocoder.yudao.module.databi.engine.executor.DatabiSqlValidator;
import cn.iocoder.yudao.module.databi.enums.DatasetTypeEnum;
import cn.iocoder.yudao.module.databi.service.datasource.DatasourceService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.databi.enums.ErrorCodeConstants.*;

/**
 * DataBI 数据集 Service 实现类
 *
 * @author DataBI
 */
@Service
@Validated
@RequiredArgsConstructor
@Slf4j
public class DatasetServiceImpl implements DatasetService {

    private final DatasetMapper datasetMapper;
    private final DatasetFieldMapper datasetFieldMapper;
    private final ChartMapper chartMapper;
    private final DatasourceService datasourceService;
    private final DatabiSqlExecutor sqlExecutor;
    private final DatabiSqlValidator sqlValidator;
    private final ExcelDatasetParser excelDatasetParser;

    @Override
    public Long createDataset(DatasetDO dataset) {
        // 校验名称唯一
        validateDatasetNameUnique(null, dataset.getName());
        // 校验数据源存在（SQL 类型需要）
        if (dataset.getDatasourceId() != null) {
            DatasourceDO datasource = datasourceService.getDatasource(dataset.getDatasourceId());
            if (datasource == null) {
                throw exception(DATASOURCE_NOT_EXISTS);
            }
        }
        // 校验 SQL 安全
        if (dataset.getSqlContent() != null) {
            sqlValidator.validateReadOnly(dataset.getSqlContent());
        }
        // 插入
        datasetMapper.insert(dataset);
        return dataset.getId();
    }

    @Override
    public void updateDataset(DatasetDO dataset) {
        // 校验存在
        validateDatasetExists(dataset.getId());
        // 校验名称唯一
        validateDatasetNameUnique(dataset.getId(), dataset.getName());
        // 校验 SQL 安全
        if (dataset.getSqlContent() != null) {
            sqlValidator.validateReadOnly(dataset.getSqlContent());
        }
        // 更新
        datasetMapper.updateById(dataset);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteDataset(Long id) {
        // 校验存在
        validateDatasetExists(id);
        // 校验是否被图表引用
        Long usedCount = chartMapper.selectCount(new LambdaQueryWrapper<ChartDO>()
                .eq(ChartDO::getDatasetId, id));
        if (usedCount > 0) {
            throw exception(DATASET_IN_USE);
        }
        // 删除关联字段
        datasetFieldMapper.delete(new LambdaQueryWrapper<DatasetFieldDO>()
                .eq(DatasetFieldDO::getDatasetId, id));
        // 删除数据集
        datasetMapper.deleteById(id);
    }

    @Override
    public DatasetDO getDataset(Long id) {
        return datasetMapper.selectById(id);
    }

    @Override
    public PageResult<DatasetDO> getDatasetPage(PageParam pageParam) {
        return datasetMapper.selectPage(pageParam, new LambdaQueryWrapperX<DatasetDO>()
                .orderByDesc(DatasetDO::getId));
    }

    @Override
    public List<DatasetDO> getDatasetList() {
        return datasetMapper.selectList();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveFieldsBatch(Long datasetId, List<DatasetFieldDO> fields) {
        validateDatasetExists(datasetId);
        // 删除旧字段
        datasetFieldMapper.delete(new LambdaQueryWrapper<DatasetFieldDO>()
                .eq(DatasetFieldDO::getDatasetId, datasetId));
        // 批量插入新字段
        if (fields != null && !fields.isEmpty()) {
            int ordinal = 0;
            for (DatasetFieldDO field : fields) {
                field.setDatasetId(datasetId);
                field.setOrdinal(ordinal++);
                datasetFieldMapper.insert(field);
            }
        }
    }

    @Override
    public List<DatasetFieldDO> getFields(Long datasetId) {
        return datasetFieldMapper.selectList(new LambdaQueryWrapper<DatasetFieldDO>()
                .eq(DatasetFieldDO::getDatasetId, datasetId)
                .orderByAsc(DatasetFieldDO::getOrdinal));
    }

    @Override
    public List<Map<String, Object>> previewData(Long datasetId, Map<String, Object> params, int limit) {
        DatasetDO dataset = validateDatasetExists(datasetId);
        try {
            if (Objects.equals(dataset.getType(), DatasetTypeEnum.SQL.getType())) {
                // SQL 数据集
                DatasourceDO datasource = datasourceService.getDatasource(dataset.getDatasourceId());
                if (datasource == null) {
                    throw exception(DATASOURCE_NOT_EXISTS);
                }
                String sql = dataset.getSqlContent();
                sqlValidator.validateReadOnly(sql);
                return sqlExecutor.execute(datasource, sql, limit);
            } else if (Objects.equals(dataset.getType(), DatasetTypeEnum.EXCEL.getType())) {
                // Excel 数据集
                List<Map<String, Object>> allData = excelDatasetParser.parse(dataset.getExcelFileUrl());
                return allData.stream().limit(limit).collect(Collectors.toList());
            } else {
                throw exception(DATASET_PREVIEW_FAILED);
            }
        } catch (Exception e) {
            log.error("[previewData][数据集({}) 预览数据失败]", datasetId, e);
            if (e instanceof cn.iocoder.yudao.framework.common.exception.ServiceException) {
                throw e;
            }
            throw exception(DATASET_PREVIEW_FAILED);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void syncFields(Long datasetId) {
        DatasetDO dataset = validateDatasetExists(datasetId);
        try {
            List<DatasetFieldDO> fields = new ArrayList<>();
            if (Objects.equals(dataset.getType(), DatasetTypeEnum.SQL.getType())) {
                // SQL 数据集：执行一条 LIMIT 0 查询获取列信息
                DatasourceDO datasource = datasourceService.getDatasource(dataset.getDatasourceId());
                if (datasource == null) {
                    throw exception(DATASOURCE_NOT_EXISTS);
                }
                sqlValidator.validateReadOnly(dataset.getSqlContent());
                List<Map<String, Object>> metaResult = sqlExecutor.execute(datasource, dataset.getSqlContent(), 0);
                // 从结果集元数据中获取字段名（executeQuery limit=0 会返回空行但有 column meta）
                // 备选：直接从 SQL 解析字段
            } else if (Objects.equals(dataset.getType(), DatasetTypeEnum.EXCEL.getType())) {
                // Excel 数据集：解析表头作为字段
                List<Map<String, Object>> data = excelDatasetParser.parse(dataset.getExcelFileUrl());
                if (!data.isEmpty()) {
                    Map<String, Object> firstRow = data.get(0);
                    int ordinal = 0;
                    for (String key : firstRow.keySet()) {
                        DatasetFieldDO field = DatasetFieldDO.builder()
                                .datasetId(datasetId)
                                .originName(key)
                                .alias(key)
                                .fieldType(inferFieldType(firstRow.get(key)))
                                .role("dimension")
                                .isComputed(false)
                                .ordinal(ordinal++)
                                .build();
                        fields.add(field);
                    }
                }
            }
            // 保存字段
            if (!fields.isEmpty()) {
                saveFieldsBatch(datasetId, fields);
            }
        } catch (Exception e) {
            log.error("[syncFields][数据集({}) 同步字段失败]", datasetId, e);
            if (e instanceof cn.iocoder.yudao.framework.common.exception.ServiceException) {
                throw e;
            }
            throw exception(DATASET_PREVIEW_FAILED);
        }
    }

    @Override
    public String uploadExcel(MultipartFile file) {
        // TODO 接入文件上传组件（如 MinIO、OSS），返回文件 URL
        // 这里暂时抛出异常，待接入文件服务后实现
        throw exception(DATASET_EXCEL_PARSE_FAILED);
    }

    // ========== 内部方法 ==========

    private DatasetDO validateDatasetExists(Long id) {
        DatasetDO dataset = datasetMapper.selectById(id);
        if (dataset == null) {
            throw exception(DATASET_NOT_EXISTS);
        }
        return dataset;
    }

    private void validateDatasetNameUnique(Long id, String name) {
        DatasetDO existing = datasetMapper.selectOne(new LambdaQueryWrapper<DatasetDO>()
                .eq(DatasetDO::getName, name));
        if (existing != null && !existing.getId().equals(id)) {
            throw exception(DATASET_NAME_DUPLICATE);
        }
    }

    /**
     * 简单推断字段类型
     */
    private String inferFieldType(Object value) {
        if (value == null) {
            return "string";
        }
        if (value instanceof Number) {
            return "number";
        }
        if (value instanceof java.util.Date || value instanceof java.time.temporal.Temporal) {
            return "date";
        }
        return "string";
    }

}
