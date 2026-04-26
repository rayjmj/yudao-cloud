package cn.iocoder.yudao.module.aiquotient.service.datasource;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.aiquotient.controller.admin.datasource.vo.AqDatasourcePageReqVO;
import cn.iocoder.yudao.module.aiquotient.controller.admin.datasource.vo.AqDatasourceSaveReqVO;
import cn.iocoder.yudao.module.aiquotient.controller.admin.datasource.vo.AqDatasourceTestReqVO;
import cn.iocoder.yudao.module.aiquotient.controller.admin.datasource.vo.AqTableCheckedUpdateReqVO;
import cn.iocoder.yudao.module.aiquotient.dal.dataobject.datasource.AqDatasourceDO;
import cn.iocoder.yudao.module.aiquotient.dal.dataobject.datasource.AqFieldDO;

import java.util.Collections;
import cn.iocoder.yudao.module.aiquotient.dal.dataobject.datasource.AqTableDO;
import cn.iocoder.yudao.module.aiquotient.dal.mysql.datasource.AqDatasourceMapper;
import cn.iocoder.yudao.module.aiquotient.dal.mysql.datasource.AqFieldMapper;
import cn.iocoder.yudao.module.aiquotient.dal.mysql.datasource.AqTableMapper;
import cn.iocoder.yudao.module.aiquotient.dal.mysql.datasource.AqTableRelationMapper;
import cn.iocoder.yudao.module.aiquotient.engine.connector.AqJdbcConnector;
import cn.iocoder.yudao.module.aiquotient.engine.schema.AqSchemaIntrospector;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.sql.Connection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.aiquotient.enums.ErrorCodeConstants.*;

/**
 * 智能问数 数据源 Service 实现类
 */
@Service
@Validated
@Slf4j
public class AqDatasourceServiceImpl implements AqDatasourceService {

    @Resource(name = "aqDatasourceMapper")
    private AqDatasourceMapper datasourceMapper;
    @Resource
    private AqTableMapper tableMapper;
    @Resource
    private AqFieldMapper fieldMapper;
    @Resource
    private AqTableRelationMapper tableRelationMapper;
    @Resource
    private AqJdbcConnector jdbcConnector;
    @Resource
    private AqSchemaIntrospector schemaIntrospector;

    @Override
    public Long createDatasource(AqDatasourceSaveReqVO createReqVO) {
        // 校验名称唯一
        validateDatasourceNameUnique(null, createReqVO.getName());
        // 插入
        AqDatasourceDO datasource = BeanUtils.toBean(createReqVO, AqDatasourceDO.class);
        datasourceMapper.insert(datasource);
        return datasource.getId();
    }

    @Override
    public void updateDatasource(AqDatasourceSaveReqVO updateReqVO) {
        // 校验存在
        validateDatasourceExists(updateReqVO.getId());
        // 校验名称唯一
        validateDatasourceNameUnique(updateReqVO.getId(), updateReqVO.getName());
        // 更新
        AqDatasourceDO updateObj = BeanUtils.toBean(updateReqVO, AqDatasourceDO.class);
        datasourceMapper.updateById(updateObj);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteDatasource(Long id) {
        // 校验存在
        validateDatasourceExists(id);
        // 删除数据源及关联数据
        datasourceMapper.deleteById(id);
        tableMapper.deleteByDatasourceId(id);
        fieldMapper.deleteByDatasourceId(id);
        tableRelationMapper.deleteByDatasourceId(id);
        // 关闭连接池
        jdbcConnector.removeDataSource(id);
    }

    private void validateDatasourceExists(Long id) {
        AqDatasourceDO datasource = datasourceMapper.selectById(id);
        if (datasource == null) {
            throw exception(AQ_DATASOURCE_NOT_EXISTS);
        }
    }

    private void validateDatasourceNameUnique(Long id, String name) {
        AqDatasourceDO datasource = datasourceMapper.selectByName(name);
        if (datasource == null) {
            return;
        }
        if (id == null) { // 新增时，已存在同名
            throw exception(AQ_DATASOURCE_NAME_DUPLICATE);
        }
        if (!datasource.getId().equals(id)) { // 更新时，其他记录同名
            throw exception(AQ_DATASOURCE_NAME_DUPLICATE);
        }
    }

    @Override
    public AqDatasourceDO getDatasource(Long id) {
        return datasourceMapper.selectById(id);
    }

    @Override
    public AqDatasourceDO validateDatasource(Long id) {
        AqDatasourceDO datasource = datasourceMapper.selectById(id);
        if (datasource == null) {
            throw exception(AQ_DATASOURCE_NOT_EXISTS);
        }
        return datasource;
    }

    @Override
    public PageResult<AqDatasourceDO> getDatasourcePage(AqDatasourcePageReqVO pageReqVO) {
        return datasourceMapper.selectPage(pageReqVO);
    }

    @Override
    public List<AqDatasourceDO> getDatasourceList() {
        return datasourceMapper.selectList();
    }

    @Override
    public List<AqDatasourceDO> getDatasourceListByIds(List<Long> ids) {
        if (ids == null || ids.isEmpty()) return Collections.emptyList();
        return datasourceMapper.selectBatchIds(ids);
    }

    @Override
    public Boolean testDatasourceConnection(AqDatasourceTestReqVO testReqVO) {
        try (Connection conn = jdbcConnector.getTestConnection(
                testReqVO.getType(), testReqVO.getHost(), testReqVO.getPort(),
                testReqVO.getDbName(), testReqVO.getSchemaName(),
                testReqVO.getUsername(), testReqVO.getPassword(),
                testReqVO.getExtraParams())) {
            return conn != null && conn.isValid(5);
        } catch (Exception e) {
            log.warn("[testDatasourceConnection] 连接失败: {}", e.getMessage());
            throw exception(AQ_DATASOURCE_CONNECTION_FAILED, e.getMessage());
        }
    }

    @Override
    public Boolean testDatasourceConnectionById(Long id) {
        // 校验数据源存在
        AqDatasourceDO datasource = validateDatasource(id);
        // 使用数据库中存储的连接信息进行测试
        try (Connection conn = jdbcConnector.getTestConnection(
                datasource.getType(), datasource.getHost(), datasource.getPort(),
                datasource.getDbName(), datasource.getSchemaName(),
                datasource.getUsername(), datasource.getPassword(),
                datasource.getExtraParams())) {
            return conn != null && conn.isValid(5);
        } catch (Exception e) {
            log.warn("[testDatasourceConnectionById] 连接失败: datasourceId={}, error={}", id, e.getMessage());
            throw exception(AQ_DATASOURCE_CONNECTION_FAILED, e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void syncDatasourceSchema(Long id) {
        AqDatasourceDO datasource = validateDatasource(id);

        // 获取连接
        Connection conn = jdbcConnector.getConnection(datasource);

        try {
            // 抓取表和字段元数据
            List<AqSchemaIntrospector.TableMeta> tableMetas = schemaIntrospector.introspect(conn, datasource);

            // 获取已有表（用于保留自定义备注和启用状态）
            List<AqTableDO> existingTables = tableMapper.selectListByDatasourceId(id);
            Map<String, AqTableDO> existingTableMap = existingTables.stream()
                    .collect(Collectors.toMap(AqTableDO::getTableName, t -> t, (a, b) -> a));

            List<AqFieldDO> existingFields = fieldMapper.selectListByDatasourceId(id);
            Map<String, AqFieldDO> existingFieldMap = existingFields.stream()
                    .collect(Collectors.toMap(
                            f -> f.getDatasourceId() + ":" + f.getTableId() + ":" + f.getFieldName(),
                            f -> f, (a, b) -> a));

            // 清除旧数据并重新插入
            tableMapper.deleteByDatasourceId(id);
            fieldMapper.deleteByDatasourceId(id);

            for (AqSchemaIntrospector.TableMeta tableMeta : tableMetas) {
                AqTableDO existingTable = existingTableMap.get(tableMeta.getTableName());

                AqTableDO tableDO = AqTableDO.builder()
                        .datasourceId(id)
                        .tableName(tableMeta.getTableName())
                        .tableComment(tableMeta.getTableComment())
                        .customComment(existingTable != null ? existingTable.getCustomComment() : null)
                        .checked(existingTable != null
                                ? existingTable.getChecked()
                                : !isNonBusinessTable(tableMeta.getTableName()))
                        .build();
                tableMapper.insert(tableDO);

                for (AqSchemaIntrospector.FieldMeta fieldMeta : tableMeta.getFields()) {
                    String fieldKey = id + ":" + (existingTable != null ? existingTable.getId() : 0) + ":" + fieldMeta.getFieldName();
                    AqFieldDO existingField = existingFieldMap.get(fieldKey);

                    AqFieldDO fieldDO = AqFieldDO.builder()
                            .tableId(tableDO.getId())
                            .datasourceId(id)
                            .fieldName(fieldMeta.getFieldName())
                            .fieldType(fieldMeta.getFieldType())
                            .fieldComment(fieldMeta.getFieldComment())
                            .customComment(existingField != null ? existingField.getCustomComment() : null)
                            .checked(existingField != null ? existingField.getChecked() : true)
                            .build();
                    fieldMapper.insert(fieldDO);
                }
            }

            // 更新数据库版本
            String dbVersion = schemaIntrospector.getDbVersion(conn);
            if (dbVersion != null) {
                AqDatasourceDO updateObj = new AqDatasourceDO();
                updateObj.setId(id);
                updateObj.setDbVersion(dbVersion);
                datasourceMapper.updateById(updateObj);
            }

            log.info("[syncDatasourceSchema] 同步完成: datasourceId={}, tables={}", id, tableMetas.size());
        } catch (Exception e) {
            log.error("[syncDatasourceSchema] 同步失败: datasourceId={}", id, e);
            throw exception(AQ_DATASOURCE_CONNECTION_FAILED, e.getMessage());
        } finally {
            jdbcConnector.releaseConnection(conn);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateTableChecked(AqTableCheckedUpdateReqVO reqVO) {
        // 校验数据源存在
        validateDatasourceExists(reqVO.getDatasourceId());
        // 批量更新
        for (AqTableCheckedUpdateReqVO.TableCheckedItem item : reqVO.getTables()) {
            AqTableDO updateObj = new AqTableDO();
            updateObj.setId(item.getId());
            updateObj.setChecked(item.getChecked());
            tableMapper.updateById(updateObj);
        }
    }

    // ========== 非业务表自动识别 ==========

    /**
     * yudao 框架常见的非业务表前缀
     * 这些表通常是系统管理、基础设施、工作流等框架功能表，不会被业务查询用到
     */
    private static final Set<String> NON_BUSINESS_PREFIXES = Set.of(
            "system_",       // 系统管理（用户、角色、菜单、字典等）
            "infra_",        // 基础设施（配置、文件、日志、定时任务等）
            "bpm_",          // 工作流
            "pay_",          // 支付
            "mp_",           // 微信公众号
            "qrtz_",         // Quartz 定时任务
            "QRTZ_",         // Quartz 大写形式
            "spring_session" // Spring Session
    );

    /**
     * 完全匹配的非业务表名
     */
    private static final Set<String> NON_BUSINESS_TABLES = Set.of(
            "dual",
            "flyway_schema_history",
            "schema_version",
            "DATABASECHANGELOG",
            "DATABASECHANGELOGLOCK"
    );

    /**
     * 判断是否为非业务表（框架/系统表）
     * 首次同步时，非业务表自动设置 checked=false，不纳入 AI Schema
     *
     * @param tableName 表名
     * @return true=非业务表，应设为 checked=false
     */
    private boolean isNonBusinessTable(String tableName) {
        if (tableName == null) return false;
        String lower = tableName.toLowerCase();
        // 前缀匹配
        for (String prefix : NON_BUSINESS_PREFIXES) {
            if (lower.startsWith(prefix.toLowerCase())) {
                return true;
            }
        }
        // 完全匹配
        return NON_BUSINESS_TABLES.contains(tableName);
    }

}
