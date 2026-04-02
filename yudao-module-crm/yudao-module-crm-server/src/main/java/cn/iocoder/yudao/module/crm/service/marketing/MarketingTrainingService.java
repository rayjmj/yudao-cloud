package cn.iocoder.yudao.module.crm.service.marketing;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.crm.controller.admin.marketing.vo.MarketingTrainingPageReqVO;
import cn.iocoder.yudao.module.crm.controller.admin.marketing.vo.MarketingTrainingSaveReqVO;
import cn.iocoder.yudao.module.crm.dal.dataobject.marketing.MarketingTrainingDO;
import cn.iocoder.yudao.module.crm.dal.dataobject.marketing.MarketingTrainingRecordDO;
import jakarta.validation.Valid;

import java.util.List;

public interface MarketingTrainingService {

    Long createTraining(@Valid MarketingTrainingSaveReqVO createReqVO);

    void updateTraining(@Valid MarketingTrainingSaveReqVO updateReqVO);

    void deleteTraining(Long id);

    MarketingTrainingDO getTraining(Long id);

    PageResult<MarketingTrainingDO> getTrainingPage(MarketingTrainingPageReqVO pageReqVO);

    List<MarketingTrainingRecordDO> getTrainingRecordListByTrainingId(Long trainingId);

}
