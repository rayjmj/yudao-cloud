package cn.iocoder.yudao.module.aiquotient.service.variable;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.aiquotient.controller.admin.variable.vo.AqVariablePageReqVO;
import cn.iocoder.yudao.module.aiquotient.controller.admin.variable.vo.AqVariableSaveReqVO;
import cn.iocoder.yudao.module.aiquotient.dal.dataobject.variable.AqVariableDO;
import jakarta.validation.Valid;

import java.util.List;

/**
 * 智能问数 变量 Service 接口
 */
public interface AqVariableService {

    /**
     * 创建变量
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createVariable(@Valid AqVariableSaveReqVO createReqVO);

    /**
     * 更新变量
     *
     * @param updateReqVO 更新信息
     */
    void updateVariable(@Valid AqVariableSaveReqVO updateReqVO);

    /**
     * 删除变量
     *
     * @param id 编号
     */
    void deleteVariable(Long id);

    /**
     * 获得变量
     *
     * @param id 编号
     * @return 变量
     */
    AqVariableDO getVariable(Long id);

    /**
     * 获得变量分页
     *
     * @param pageReqVO 分页查询
     * @return 变量分页
     */
    PageResult<AqVariableDO> getVariablePage(AqVariablePageReqVO pageReqVO);

    /**
     * 获得指定数据源的变量列表
     * @param datasourceId 数据源编号
     * @return 变量列表
     */
    List<AqVariableDO> getVariableListByDatasourceId(Long datasourceId);

}
