package cn.iocoder.yudao.module.infra.service.hr;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.infra.controller.admin.hr.vo.HrAnnouncementPageReqVO;
import cn.iocoder.yudao.module.infra.controller.admin.hr.vo.HrAnnouncementSaveReqVO;
import cn.iocoder.yudao.module.infra.dal.dataobject.hr.HrAnnouncementDO;

import jakarta.validation.Valid;
import java.util.List;

/**
 * HR 公告 Service 接口
 */
public interface HrAnnouncementService {

    Long createAnnouncement(@Valid HrAnnouncementSaveReqVO createReqVO);

    void updateAnnouncement(@Valid HrAnnouncementSaveReqVO updateReqVO);

    void deleteAnnouncement(Long id);

    void deleteAnnouncementList(List<Long> ids);

    HrAnnouncementDO getAnnouncement(Long id);

    PageResult<HrAnnouncementDO> getAnnouncementPage(HrAnnouncementPageReqVO pageReqVO);
}
