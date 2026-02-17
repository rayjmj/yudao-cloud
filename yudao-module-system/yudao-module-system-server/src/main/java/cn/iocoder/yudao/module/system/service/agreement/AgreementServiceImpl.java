package cn.iocoder.yudao.module.system.service.agreement;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.system.controller.admin.agreement.vo.AgreementPageReqVO;
import cn.iocoder.yudao.module.system.controller.admin.agreement.vo.AgreementSaveReqVO;
import cn.iocoder.yudao.module.system.dal.dataobject.agreement.AgreementDO;
import cn.iocoder.yudao.module.system.dal.mysql.agreement.AgreementMapper;
import cn.iocoder.yudao.module.system.enums.agreement.AgreementTypeEnum;
import com.google.common.annotations.VisibleForTesting;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.system.enums.ErrorCodeConstants.AGREEMENT_NOT_FOUND;
import static cn.iocoder.yudao.module.system.enums.ErrorCodeConstants.AGREEMENT_TYPE_DUPLICATE;

/**
 * 系统协议 Service 实现类
 */
@Service
public class AgreementServiceImpl implements AgreementService {

    @Resource
    private AgreementMapper agreementMapper;

    @Override
    public Long createAgreement(AgreementSaveReqVO createReqVO) {
        // 校验同一租户下类型唯一
        validateAgreementTypeUnique(null, createReqVO.getType());
        AgreementDO agreement = BeanUtils.toBean(createReqVO, AgreementDO.class);
        if (agreement.getVersion() == null) {
            agreement.setVersion("1.0");
        }
        agreementMapper.insert(agreement);
        return agreement.getId();
    }

    @Override
    public void updateAgreement(AgreementSaveReqVO updateReqVO) {
        validateAgreementExists(updateReqVO.getId());
        validateAgreementTypeUnique(updateReqVO.getId(), updateReqVO.getType());
        AgreementDO updateObj = BeanUtils.toBean(updateReqVO, AgreementDO.class);
        agreementMapper.updateById(updateObj);
    }

    @Override
    public void deleteAgreement(Long id) {
        validateAgreementExists(id);
        agreementMapper.deleteById(id);
    }

    @Override
    public void deleteAgreementList(List<Long> ids) {
        agreementMapper.deleteByIds(ids);
    }

    @Override
    public PageResult<AgreementDO> getAgreementPage(AgreementPageReqVO reqVO) {
        return agreementMapper.selectPage(reqVO);
    }

    @Override
    public AgreementDO getAgreement(Long id) {
        return agreementMapper.selectById(id);
    }

    @Override
    public AgreementDO getAgreementByType(String type) {
        AgreementTypeEnum typeEnum = AgreementTypeEnum.getByType(type);
        if (typeEnum == null) {
            throw exception(AGREEMENT_NOT_FOUND);
        }
        AgreementDO agreement = agreementMapper.selectByType(type);
        if (agreement == null) {
            throw exception(AGREEMENT_NOT_FOUND);
        }
        return agreement;
    }

    @VisibleForTesting
    public void validateAgreementExists(Long id) {
        if (id == null) {
            return;
        }
        AgreementDO agreement = agreementMapper.selectById(id);
        if (agreement == null) {
            throw exception(AGREEMENT_NOT_FOUND);
        }
    }

    private void validateAgreementTypeUnique(Long id, String type) {
        AgreementDO existing = agreementMapper.selectByType(type);
        if (existing == null) {
            return;
        }
        if (id == null || !id.equals(existing.getId())) {
            throw exception(AGREEMENT_TYPE_DUPLICATE);
        }
    }
}
