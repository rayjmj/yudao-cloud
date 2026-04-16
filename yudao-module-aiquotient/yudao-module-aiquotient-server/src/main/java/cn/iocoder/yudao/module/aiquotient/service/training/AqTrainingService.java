package cn.iocoder.yudao.module.aiquotient.service.training;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.aiquotient.controller.admin.training.vo.AqTrainingPageReqVO;
import cn.iocoder.yudao.module.aiquotient.controller.admin.training.vo.AqTrainingSaveReqVO;
import cn.iocoder.yudao.module.aiquotient.dal.dataobject.training.AqTrainingDO;
import jakarta.validation.Valid;

import java.util.List;

/**
 * 智能问数 训练样例 Service 接口
 */
public interface AqTrainingService {

    /**
     * 创建训练样例
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createTraining(@Valid AqTrainingSaveReqVO createReqVO);

    /**
     * 更新训练样例
     *
     * @param updateReqVO 更新信息
     */
    void updateTraining(@Valid AqTrainingSaveReqVO updateReqVO);

    /**
     * 删除训练样例
     *
     * @param id 编号
     */
    void deleteTraining(Long id);

    /**
     * 获得训练样例
     *
     * @param id 编号
     * @return 训练样例
     */
    AqTrainingDO getTraining(Long id);

    /**
     * 获得训练样例分页
     *
     * @param pageReqVO 分页查询
     * @return 训练样例分页
     */
    PageResult<AqTrainingDO> getTrainingPage(AqTrainingPageReqVO pageReqVO);

    /**
     * 获得指定数据源的训练样例列表
     *
     * @param datasourceId 数据源编号
     * @return 训练样例列表
     */
    List<AqTrainingDO> getTrainingListByDatasourceId(Long datasourceId);

}
