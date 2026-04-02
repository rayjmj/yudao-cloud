package cn.iocoder.yudao.module.crm.service.marketing;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.crm.controller.admin.marketing.vo.MarketingTrainingPageReqVO;
import cn.iocoder.yudao.module.crm.controller.admin.marketing.vo.MarketingTrainingSaveReqVO;
import cn.iocoder.yudao.module.crm.dal.dataobject.marketing.MarketingTrainingDO;
import cn.iocoder.yudao.module.crm.dal.dataobject.marketing.MarketingTrainingRecordDO;
import cn.iocoder.yudao.module.crm.dal.mysql.marketing.MarketingTrainingMapper;
import cn.iocoder.yudao.module.crm.dal.mysql.marketing.MarketingTrainingRecordMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.crm.enums.ErrorCodeConstants.TRAINING_NOT_EXISTS;

@Service
@Validated
public class MarketingTrainingServiceImpl implements MarketingTrainingService {

    @Resource
    private MarketingTrainingMapper trainingMapper;

    @Resource
    private MarketingTrainingRecordMapper recordMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createTraining(MarketingTrainingSaveReqVO createReqVO) {
        MarketingTrainingDO training = BeanUtils.toBean(createReqVO, MarketingTrainingDO.class);
        trainingMapper.insert(training);
        if (createReqVO.getRecords() != null) {
            createReqVO.getRecords().forEach(r -> {
                MarketingTrainingRecordDO record = new MarketingTrainingRecordDO();
                record.setTrainingId(training.getId());
                record.setDoctorId(r.getDoctorId());
                record.setExamResult(r.getExamResult());
                record.setCertified(r.getCertified());
                record.setCertNo(r.getCertNo());
                record.setRemark(r.getRemark());
                recordMapper.insert(record);
            });
        }
        return training.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateTraining(MarketingTrainingSaveReqVO updateReqVO) {
        validateTrainingExists(updateReqVO.getId());
        MarketingTrainingDO training = BeanUtils.toBean(updateReqVO, MarketingTrainingDO.class);
        trainingMapper.updateById(training);
        if (updateReqVO.getRecords() != null) {
            recordMapper.deleteByTrainingId(training.getId());
            updateReqVO.getRecords().forEach(r -> {
                MarketingTrainingRecordDO record = new MarketingTrainingRecordDO();
                record.setTrainingId(training.getId());
                record.setDoctorId(r.getDoctorId());
                record.setExamResult(r.getExamResult());
                record.setCertified(r.getCertified());
                record.setCertNo(r.getCertNo());
                record.setRemark(r.getRemark());
                recordMapper.insert(record);
            });
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteTraining(Long id) {
        validateTrainingExists(id);
        trainingMapper.deleteById(id);
        recordMapper.deleteByTrainingId(id);
    }

    @Override
    public MarketingTrainingDO getTraining(Long id) {
        return trainingMapper.selectById(id);
    }

    @Override
    public PageResult<MarketingTrainingDO> getTrainingPage(MarketingTrainingPageReqVO pageReqVO) {
        return trainingMapper.selectPage(pageReqVO);
    }

    @Override
    public List<MarketingTrainingRecordDO> getTrainingRecordListByTrainingId(Long trainingId) {
        return recordMapper.selectListByTrainingId(trainingId);
    }

    private void validateTrainingExists(Long id) {
        if (trainingMapper.selectById(id) == null) {
            throw exception(TRAINING_NOT_EXISTS);
        }
    }

}
