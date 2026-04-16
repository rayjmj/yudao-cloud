package cn.iocoder.yudao.module.aiquotient.service.training;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.aiquotient.controller.admin.training.vo.AqTrainingPageReqVO;
import cn.iocoder.yudao.module.aiquotient.controller.admin.training.vo.AqTrainingSaveReqVO;
import cn.iocoder.yudao.module.aiquotient.dal.dataobject.training.AqTrainingDO;
import cn.iocoder.yudao.module.aiquotient.dal.mysql.training.AqTrainingMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.aiquotient.enums.ErrorCodeConstants.AQ_TRAINING_NOT_EXISTS;

/**
 * 智能问数 训练样例 Service 实现类
 */
@Service
@Validated
public class AqTrainingServiceImpl implements AqTrainingService {

    @Resource
    private AqTrainingMapper trainingMapper;

    @Override
    public Long createTraining(AqTrainingSaveReqVO createReqVO) {
        AqTrainingDO training = BeanUtils.toBean(createReqVO, AqTrainingDO.class);
        trainingMapper.insert(training);
        return training.getId();
    }

    @Override
    public void updateTraining(AqTrainingSaveReqVO updateReqVO) {
        // 校验存在
        validateTrainingExists(updateReqVO.getId());
        // 更新
        AqTrainingDO updateObj = BeanUtils.toBean(updateReqVO, AqTrainingDO.class);
        trainingMapper.updateById(updateObj);
    }

    @Override
    public void deleteTraining(Long id) {
        // 校验存在
        validateTrainingExists(id);
        // 删除
        trainingMapper.deleteById(id);
    }

    private void validateTrainingExists(Long id) {
        if (trainingMapper.selectById(id) == null) {
            throw exception(AQ_TRAINING_NOT_EXISTS);
        }
    }

    @Override
    public AqTrainingDO getTraining(Long id) {
        return trainingMapper.selectById(id);
    }

    @Override
    public PageResult<AqTrainingDO> getTrainingPage(AqTrainingPageReqVO pageReqVO) {
        return trainingMapper.selectPage(pageReqVO);
    }

    @Override
    public List<AqTrainingDO> getTrainingListByDatasourceId(Long datasourceId) {
        return trainingMapper.selectListByDatasourceId(datasourceId);
    }

}
