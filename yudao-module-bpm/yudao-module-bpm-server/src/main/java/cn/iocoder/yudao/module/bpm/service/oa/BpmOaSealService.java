package cn.iocoder.yudao.module.bpm.service.oa;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.bpm.dal.dataobject.oa.BpmOaSealDO;

public interface BpmOaSealService {
    Long createSeal(BpmOaSealDO seal);
    void updateSeal(BpmOaSealDO seal);
    void submitSeal(Long id, Long userId);
    void updateSealStatus(Long id, Integer status);
    void deleteSeal(Long id);
    BpmOaSealDO getSeal(Long id);
    PageResult<BpmOaSealDO> getSealPage(Integer pageNo, Integer pageSize, Long userId, Integer status);
}
