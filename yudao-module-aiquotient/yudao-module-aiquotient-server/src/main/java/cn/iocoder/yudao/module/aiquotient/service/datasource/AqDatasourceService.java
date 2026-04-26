package cn.iocoder.yudao.module.aiquotient.service.datasource;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.aiquotient.controller.admin.datasource.vo.AqDatasourcePageReqVO;
import cn.iocoder.yudao.module.aiquotient.controller.admin.datasource.vo.AqDatasourceSaveReqVO;
import cn.iocoder.yudao.module.aiquotient.controller.admin.datasource.vo.AqDatasourceTestReqVO;
import cn.iocoder.yudao.module.aiquotient.controller.admin.datasource.vo.AqTableCheckedUpdateReqVO;
import cn.iocoder.yudao.module.aiquotient.dal.dataobject.datasource.AqDatasourceDO;
import jakarta.validation.Valid;

import java.util.List;

/**
 * 智能问数 数据源 Service 接口
 */
public interface AqDatasourceService {

    /**
     * 创建数据源
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createDatasource(@Valid AqDatasourceSaveReqVO createReqVO);

    /**
     * 更新数据源
     *
     * @param updateReqVO 更新信息
     */
    void updateDatasource(@Valid AqDatasourceSaveReqVO updateReqVO);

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
    AqDatasourceDO getDatasource(Long id);

    /**
     * 校验数据源存在
     *
     * @param id 编号
     * @return 数据源
     */
    AqDatasourceDO validateDatasource(Long id);

    /**
     * 获得数据源分页
     *
     * @param pageReqVO 分页查询
     * @return 数据源分页
     */
    PageResult<AqDatasourceDO> getDatasourcePage(AqDatasourcePageReqVO pageReqVO);

    /**
     * 获得数据源列表
     *
     * @return 数据源列表
     */
    List<AqDatasourceDO> getDatasourceList();

    List<AqDatasourceDO> getDatasourceListByIds(List<Long> ids);

    /**
     * 测试数据源连接（通过连接信息）
     *
     * @param testReqVO 连接信息
     * @return 是否连接成功
     */
    Boolean testDatasourceConnection(@Valid AqDatasourceTestReqVO testReqVO);

    /**
     * 测试数据源连接（通过数据源 ID，从数据库读取连接信息）
     *
     * @param id 数据源编号
     * @return 是否连接成功
     */
    Boolean testDatasourceConnectionById(Long id);

    /**
     * 同步数据源表结构
     *
     * @param id 数据源编号
     */
    void syncDatasourceSchema(Long id);

    /**
     * 批量更新表的启用状态
     *
     * @param reqVO 请求
     */
    void updateTableChecked(AqTableCheckedUpdateReqVO reqVO);

}
