package cn.iocoder.yudao.module.databi.service.datasource;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.databi.dal.dataobject.datasource.DatasourceDO;
import cn.iocoder.yudao.module.databi.dal.dataobject.datasource.FieldMetaDO;
import cn.iocoder.yudao.module.databi.dal.dataobject.datasource.TableMetaDO;

import jakarta.validation.Valid;
import java.util.List;

/**
 * DataBI 数据源 Service 接口
 *
 * @author DataBI
 */
public interface DatasourceService {

    /**
     * 创建数据源
     *
     * @param datasource 数据源信息
     * @return 编号
     */
    Long createDatasource(@Valid DatasourceDO datasource);

    /**
     * 更新数据源
     *
     * @param datasource 更新信息
     */
    void updateDatasource(@Valid DatasourceDO datasource);

    /**
     * 删除数据源
     *
     * @param id 编号
     */
    void deleteDatasource(Long id);

    /**
     * 获得数据源
     *
     * @param id 编号
     * @return 数据源
     */
    DatasourceDO getDatasource(Long id);

    /**
     * 获得数据源分页
     *
     * @param pageParam 分页参数
     * @return 数据源分页
     */
    PageResult<DatasourceDO> getDatasourcePage(PageParam pageParam);

    /**
     * 获得数据源列表
     *
     * @return 数据源列表
     */
    List<DatasourceDO> getDatasourceList();

    /**
     * 测试数据源连接
     *
     * @param id 数据源编号
     * @return 是否连接成功
     */
    boolean testConnection(Long id);

    /**
     * 同步数据源的表/字段元数据
     *
     * @param id 数据源编号
     */
    void syncSchema(Long id);

    /**
     * 获得数据源的表元数据列表
     *
     * @param id 数据源编号
     * @return 表元数据列表
     */
    List<TableMetaDO> getTables(Long id);

    /**
     * 获得指定表的字段元数据列表
     *
     * @param id 数据源编号
     * @param tableName 表名
     * @return 字段元数据列表
     */
    List<FieldMetaDO> getFields(Long id, String tableName);

}
