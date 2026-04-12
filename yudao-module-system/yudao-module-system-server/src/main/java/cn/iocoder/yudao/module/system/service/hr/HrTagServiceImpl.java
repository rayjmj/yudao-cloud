package cn.iocoder.yudao.module.system.service.hr;

import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.system.controller.admin.hr.vo.HrTagSaveReqVO;
import cn.iocoder.yudao.module.system.dal.dataobject.hr.HrTagDO;
import cn.iocoder.yudao.module.system.dal.mysql.hr.HrTagMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.system.enums.ErrorCodeConstants.HR_TAG_NOT_EXISTS;

@Service
@Validated
public class HrTagServiceImpl implements HrTagService {

    @Resource
    private HrTagMapper tagMapper;

    @Override
    public Long createTag(HrTagSaveReqVO createReqVO) {
        HrTagDO tag = BeanUtils.toBean(createReqVO, HrTagDO.class);
        tagMapper.insert(tag);
        return tag.getId();
    }

    @Override
    public void updateTag(HrTagSaveReqVO updateReqVO) {
        if (tagMapper.selectById(updateReqVO.getId()) == null) {
            throw exception(HR_TAG_NOT_EXISTS);
        }
        HrTagDO updateObj = BeanUtils.toBean(updateReqVO, HrTagDO.class);
        tagMapper.updateById(updateObj);
    }

    @Override
    public void deleteTag(Long id) {
        if (tagMapper.selectById(id) == null) {
            throw exception(HR_TAG_NOT_EXISTS);
        }
        tagMapper.deleteById(id);
    }

    @Override
    public HrTagDO getTag(Long id) {
        return tagMapper.selectById(id);
    }

    @Override
    public List<HrTagDO> getTagList() {
        return tagMapper.selectListOrderBySort();
    }

}
