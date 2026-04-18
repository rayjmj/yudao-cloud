package cn.iocoder.yudao.module.databi.service.datasource;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.databi.dal.dataobject.datasource.DatasourceDO;
import cn.iocoder.yudao.module.databi.dal.dataobject.datasource.FieldMetaDO;
import cn.iocoder.yudao.module.databi.dal.dataobject.datasource.TableMetaDO;
import cn.iocoder.yudao.module.databi.dal.mysql.datasource.DatasourceMapper;
import cn.iocoder.yudao.module.databi.dal.mysql.datasource.FieldMetaMapper;
import cn.iocoder.yudao.module.databi.dal.mysql.datasource.TableMetaMapper;
import cn.iocoder.yudao.module.databi.dal.mysql.dataset.DatasetMapper;
import cn.iocoder.yudao.module.databi.engine.connector.DatabiConnectorManager;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import javax.sql.DataSource;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.databi.enums.ErrorCodeConstants.*;

/**
 * DataBI 数据源 Service 实现类
 *
 * @author DataBI
 */
@Service
@Validated
@RequiredArgsConstructor
@Slf4j
public class DatasourceServiceImpl implements DatasourceService {

    private final DatasourceMapper datasourceMapper;
    private final TableMetaMapper tableMetaMapper;
    private final FieldMetaMapper fieldMetaMapper;
    private final DatasetMapper datasetMapper;
    private final DatabiConnectorManager connectorManager;

    @Override
    public Long createDatasource(DatasourceDO datasource) {
        // 校验名称唯一
        validateDatasourceNameUnique(null, datasource.getName());
        // 插入
        datasourceMapper.insert(datasource);
        return datasource.getId();
    }

    @Override
    public void updateDatasource(DatasourceDO datasource) {
        // 校验存在
        validateDatasourceExists(datasource.getId());
        // 校验名称唯一
        validateDatasourceNameUnique(datasource.getId(), datasource.getName());
        // 更新
        datasourceMapper.updateById(datasource);
        // 连接参数变更后，清除连接池缓存
        connectorManager.evict(datasource.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteDatasource(Long id) {
        // 校验存在
        validateDatasourceExists(id);
        // 校验是否被数据集引用
        Long usedCount = datasetMapper.selectCount(new LambdaQueryWrapper<cn.iocoder.yudao.module.databi.dal.dataobject.dataset.DatasetDO>()
                .eq(cn.iocoder.yudao.module.databi.dal.dataobject.dataset.DatasetDO::getDatasourceId, id));
        if (usedCount > 0) {
            throw exception(DATASOURCE_IN_USE);
        }
        // 删除关联元数据
        tableMetaMapper.delete(new LambdaQueryWrapper<TableMetaDO>().eq(TableMetaDO::getDatasourceId, id));
        fieldMetaMapper.delete(new LambdaQueryWrapper<FieldMetaDO>().eq(FieldMetaDO::getDatasourceId, id));
        // 删除数据源
        datasourceMapper.deleteById(id);
        // 清除连接池
        connectorManager.evict(id);
    }

    @Override
    public DatasourceDO getDatasource(Long id) {
        return datasourceMapper.selectById(id);
    }

    @Override
    public PageResult<DatasourceDO> getDatasourcePage(PageParam pageParam) {
        return datasourceMapper.selectPage(pageParam, new LambdaQueryWrapperX<DatasourceDO>()
                .orderByDesc(DatasourceDO::getId));
    }

    @Override
    public List<DatasourceDO> getDatasourceList() {
        return datasourceMapper.selectList();
    }

    @Override
    public boolean testConnection(Long id) {
        DatasourceDO datasource = validateDatasourceExists(id);
        try {
            DataSource dataSource = connectorManager.getDataSource(datasource);
            try (Connection conn = dataSource.getConnection()) {
                return conn.isValid(5);
            }
        } catch (Exception e) {
            log.warn("[testConnection][数据源({}) 连接测试失败]", id, e);
            throw exception(DATASOURCE_CONNECTION_FAILED);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void syncSchema(Long id) {
        DatasourceDO datasource = validateDatasourceExists(id);
        try {
            DataSource dataSource = connectorManager.getDataSource(datasource);
            try (Connection conn = dataSource.getConnection()) {
                DatabaseMetaData metaData = conn.getMetaData();
                // 清除旧的元数据
                tableMetaMapper.delete(new LambdaQueryWrapper<TableMetaDO>().eq(TableMetaDO::getDatasourceId, id));
                fieldMetaMapper.delete(new LambdaQueryWrapper<FieldMetaDO>().eq(FieldMetaDO::getDatasourceId, id));

                // 读取所有表
                try (ResultSet tables = metaData.getTables(datasource.getDbName(), null, "%", new String[]{"TABLE", "VIEW"})) {
                    while (tables.next()) {
                        String tableName = tables.getString("TABLE_NAME");
                        String tableComment = tables.getString("REMARKS");
                        TableMetaDO tableMeta = TableMetaDO.builder()
                                .datasourceId(id)
                                .tableName(tableName)
                                .tableComment(tableComment)
                                .build();
                        tableMetaMapper.insert(tableMeta);

                        // 读取表的字段
                        try (ResultSet columns = metaData.getColumns(datasource.getDbName(), null, tableName, "%")) {
                            int ordinal = 0;
                            while (columns.next()) {
                                FieldMetaDO fieldMeta = FieldMetaDO.builder()
                                        .datasourceId(id)
                                        .tableMetaId(tableMeta.getId())
                                        .fieldName(columns.getString("COLUMN_NAME"))
                                        .fieldType(columns.getString("TYPE_NAME"))
                                        .fieldComment(columns.getString("REMARKS"))
                                        .nullable("YES".equals(columns.getString("IS_NULLABLE")))
                                        .ordinalPosition(ordinal++)
                                        .build();
                                fieldMetaMapper.insert(fieldMeta);
                            }
                        }

                        // 标记主键
                        try (ResultSet pks = metaData.getPrimaryKeys(datasource.getDbName(), null, tableName)) {
                            while (pks.next()) {
                                String pkColumn = pks.getString("COLUMN_NAME");
                                FieldMetaDO pkField = fieldMetaMapper.selectOne(new LambdaQueryWrapper<FieldMetaDO>()
                                        .eq(FieldMetaDO::getTableMetaId, tableMeta.getId())
                                        .eq(FieldMetaDO::getFieldName, pkColumn));
                                if (pkField != null) {
                                    pkField.setIsPrimaryKey(true);
                                    fieldMetaMapper.updateById(pkField);
                                }
                            }
                        }
                    }
                }

                // 更新最后同步时间
                datasource.setLastSyncTime(LocalDateTime.now());
                datasourceMapper.updateById(datasource);
            }
        } catch (SQLException e) {
            log.error("[syncSchema][数据源({}) 同步表结构失败]", id, e);
            throw exception(DATASOURCE_SYNC_FAILED);
        }
    }

    @Override
    public List<TableMetaDO> getTables(Long id) {
        validateDatasourceExists(id);
        return tableMetaMapper.selectList(new LambdaQueryWrapper<TableMetaDO>()
                .eq(TableMetaDO::getDatasourceId, id)
                .orderByAsc(TableMetaDO::getTableName));
    }

    @Override
    public List<FieldMetaDO> getFields(Long id, String tableName) {
        validateDatasourceExists(id);
        // 先找到 tableMeta
        TableMetaDO tableMeta = tableMetaMapper.selectOne(new LambdaQueryWrapper<TableMetaDO>()
                .eq(TableMetaDO::getDatasourceId, id)
                .eq(TableMetaDO::getTableName, tableName));
        if (tableMeta == null) {
            return new ArrayList<>();
        }
        return fieldMetaMapper.selectList(new LambdaQueryWrapper<FieldMetaDO>()
                .eq(FieldMetaDO::getTableMetaId, tableMeta.getId())
                .orderByAsc(FieldMetaDO::getOrdinalPosition));
    }

    // ========== 校验方法 ==========

    private DatasourceDO validateDatasourceExists(Long id) {
        DatasourceDO datasource = datasourceMapper.selectById(id);
        if (datasource == null) {
            throw exception(DATASOURCE_NOT_EXISTS);
        }
        return datasource;
    }

    private void validateDatasourceNameUnique(Long id, String name) {
        DatasourceDO existing = datasourceMapper.selectOne(new LambdaQueryWrapper<DatasourceDO>()
                .eq(DatasourceDO::getName, name));
        if (existing != null && !existing.getId().equals(id)) {
            throw exception(DATASOURCE_NAME_DUPLICATE);
        }
    }

}
