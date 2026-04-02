package cn.iocoder.yudao.module.bpm.service.oa;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.bpm.dal.dataobject.oa.BpmOaSealDO;
import cn.iocoder.yudao.module.bpm.dal.mysql.oa.BpmOaSealMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.system.enums.ErrorCodeConstants.*;

@Service
@Validated
public class BpmOaSealServiceImpl implements BpmOaSealService {
    @Resource
    private BpmOaSealMapper sealMapper;

    @Override
    public Long createSeal(BpmOaSealDO seal) {
        sealMapper.insert(seal);
        return seal.getId();
    }

    @Override
    public void updateSeal(BpmOaSealDO seal) {
        if (sealMapper.selectById(seal.getId()) == null) throw exception(OA_SEAL_NOT_EXISTS);
        sealMapper.updateById(seal);
    }

    @Override
    public void deleteSeal(Long id) {
        if (sealMapper.selectById(id) == null) throw exception(OA_SEAL_NOT_EXISTS);
        sealMapper.deleteById(id);
    }

    @Override
    public BpmOaSealDO getSeal(Long id) {
        return sealMapper.selectById(id);
    }

    @Override
    public PageResult<BpmOaSealDO> getSealPage(Integer pageNo, Integer pageSize, Long userId, Integer status) {
        return sealMapper.selectPage(pageNo, pageSize, userId, status);
    }
}
