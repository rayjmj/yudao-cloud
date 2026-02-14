package cn.iocoder.yudao.module.infra.service.hr;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.infra.controller.admin.hr.vo.HrAnnouncementPageReqVO;
import cn.iocoder.yudao.module.infra.controller.admin.hr.vo.HrAnnouncementSaveReqVO;
import cn.iocoder.yudao.module.infra.dal.dataobject.hr.HrAnnouncementDO;
import cn.iocoder.yudao.module.infra.dal.mysql.hr.HrAnnouncementMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.infra.enums.ErrorCodeConstants.HR_ANNOUNCEMENT_NOT_EXISTS;

/**
 * HR 公告 Service 实现类
 */
@Service
@Validated
public class HrAnnouncementServiceImpl implements HrAnnouncementService {

    @Resource
    private HrAnnouncementMapper hrAnnouncementMapper;

    @Override
    public Long createAnnouncement(HrAnnouncementSaveReqVO createReqVO) {
        HrAnnouncementDO obj = BeanUtils.toBean(createReqVO, HrAnnouncementDO.class);
        hrAnnouncementMapper.insert(obj);
        return obj.getId();
    }

    @Override
    public void updateAnnouncement(HrAnnouncementSaveReqVO updateReqVO) {
        validateExists(updateReqVO.getId());
        HrAnnouncementDO updateObj = BeanUtils.toBean(updateReqVO, HrAnnouncementDO.class);
        hrAnnouncementMapper.updateById(updateObj);
    }

    @Override
    public void deleteAnnouncement(Long id) {
        validateExists(id);
        hrAnnouncementMapper.deleteById(id);
    }

    @Override
    public void deleteAnnouncementList(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return;
        }
        ids.forEach(this::validateExists);
        hrAnnouncementMapper.deleteBatchIds(ids);
    }

    @Override
    public HrAnnouncementDO getAnnouncement(Long id) {
        return hrAnnouncementMapper.selectById(id);
    }

    @Override
    public PageResult<HrAnnouncementDO> getAnnouncementPage(HrAnnouncementPageReqVO pageReqVO) {
        return hrAnnouncementMapper.selectPage(pageReqVO);
    }

    private void validateExists(Long id) {
        if (hrAnnouncementMapper.selectById(id) == null) {
            throw exception(HR_ANNOUNCEMENT_NOT_EXISTS);
        }
    }
}
