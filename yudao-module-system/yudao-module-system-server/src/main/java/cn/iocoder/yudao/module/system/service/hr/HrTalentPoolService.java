package cn.iocoder.yudao.module.system.service.hr;

import cn.iocoder.yudao.module.system.controller.admin.hr.vo.HrTalentPoolSaveReqVO;
import cn.iocoder.yudao.module.system.controller.admin.hr.vo.HrTalentPoolRespVO;
import cn.iocoder.yudao.module.system.dal.dataobject.hr.HrTalentPoolDO;

import java.util.List;

public interface HrTalentPoolService {

    Long createTalentPool(HrTalentPoolSaveReqVO createReqVO);

    void updateTalentPool(HrTalentPoolSaveReqVO updateReqVO);

    void deleteTalentPool(Long id);

    HrTalentPoolDO getTalentPool(Long id);

    List<HrTalentPoolDO> getTalentPoolList();

    /**
     * 获取人才库分组树
     */
    List<HrTalentPoolRespVO> getTalentPoolTree();

}
