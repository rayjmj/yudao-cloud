package cn.iocoder.yudao.module.aiquotient.service.training;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.aiquotient.controller.admin.training.vo.AqTerminologyPageReqVO;
import cn.iocoder.yudao.module.aiquotient.controller.admin.training.vo.AqTerminologySaveReqVO;
import cn.iocoder.yudao.module.aiquotient.dal.dataobject.training.AqTerminologyDO;
import jakarta.validation.Valid;

import java.util.List;

/**
 * 智能问数 业务术语 Service 接口
 */
public interface AqTerminologyService {

    /**
     * 创建业务术语
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createTerminology(@Valid AqTerminologySaveReqVO createReqVO);

    /**
     * 更新业务术语
     *
     * @param updateReqVO 更新信息
     */
    void updateTerminology(@Valid AqTerminologySaveReqVO updateReqVO);

    /**
     * 删除业务术语
     *
     * @param id 编号
     */
    void deleteTerminology(Long id);

    /**
     * 获得业务术语
     *
     * @param id 编号
     * @return 业务术语
     */
    AqTerminologyDO getTerminology(Long id);

    /**
     * 获得业务术语分页
     *
     * @param pageReqVO 分页查询
     * @return 业务术语分页
     */
    PageResult<AqTerminologyDO> getTerminologyPage(AqTerminologyPageReqVO pageReqVO);

    /**
     * 获得数据源的启用业务术语列表
     *
     * @param datasourceId 数据源编号
     * @return 业务术语列表
     */
    List<AqTerminologyDO> getTerminologyListByDatasourceId(Long datasourceId);

}
