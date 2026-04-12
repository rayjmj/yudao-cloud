package cn.iocoder.yudao.module.system.service.hr;

import cn.iocoder.yudao.module.system.controller.admin.hr.vo.HrTagSaveReqVO;
import cn.iocoder.yudao.module.system.dal.dataobject.hr.HrTagDO;

import java.util.List;

public interface HrTagService {

    Long createTag(HrTagSaveReqVO createReqVO);

    void updateTag(HrTagSaveReqVO updateReqVO);

    void deleteTag(Long id);

    HrTagDO getTag(Long id);

    List<HrTagDO> getTagList();

}
