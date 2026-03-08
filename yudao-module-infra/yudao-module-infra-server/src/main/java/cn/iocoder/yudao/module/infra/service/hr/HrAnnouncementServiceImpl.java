package cn.iocoder.yudao.module.infra.service.hr;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.infra.controller.admin.hr.vo.HrAnnouncementPageReqVO;
import cn.iocoder.yudao.module.infra.controller.admin.hr.vo.HrAnnouncementSaveReqVO;
import cn.iocoder.yudao.module.infra.dal.dataobject.hr.HrAnnouncementDO;
import cn.iocoder.yudao.module.infra.dal.mysql.hr.HrAnnouncementMapper;
import cn.iocoder.yudao.module.system.api.notify.NotifyMessageSendApi;
import cn.iocoder.yudao.module.system.api.notify.dto.NotifySendToAllAdminsReqDTO;
import cn.iocoder.yudao.module.system.api.push.AppPushApi;
import cn.iocoder.yudao.module.system.api.push.PushCategoryConstants;
import cn.iocoder.yudao.module.system.api.push.dto.AppPushSendToAllReqDTO;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.infra.enums.ErrorCodeConstants.HR_ANNOUNCEMENT_NOT_EXISTS;

/**
 * HR 公告 Service 实现类
 */
@Service
@Validated
@Slf4j
public class HrAnnouncementServiceImpl implements HrAnnouncementService {

    @Resource
    private HrAnnouncementMapper hrAnnouncementMapper;

    @Resource
    private AppPushApi appPushApi;

    @Resource
    private NotifyMessageSendApi notifyMessageSendApi;

    @Override
    public Long createAnnouncement(HrAnnouncementSaveReqVO createReqVO) {
        HrAnnouncementDO obj = BeanUtils.toBean(createReqVO, HrAnnouncementDO.class);
        hrAnnouncementMapper.insert(obj);
        if (obj.getStatus() != null && obj.getStatus() == 1) {
            sendAnnouncementPush(obj);
        }
        return obj.getId();
    }

    @Override
    public void updateAnnouncement(HrAnnouncementSaveReqVO updateReqVO) {
        validateExists(updateReqVO.getId());
        HrAnnouncementDO old = hrAnnouncementMapper.selectById(updateReqVO.getId());
        HrAnnouncementDO updateObj = BeanUtils.toBean(updateReqVO, HrAnnouncementDO.class);
        hrAnnouncementMapper.updateById(updateObj);
        // 仅当从未发布(0)变为已发布(1)时推送，避免编辑已发布公告时重复推送
        if (updateObj.getStatus() != null && updateObj.getStatus() == 1
                && (old.getStatus() == null || old.getStatus() != 1)) {
            sendAnnouncementPush(updateObj);
        }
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

    private HrAnnouncementDO validateExists(Long id) {
        HrAnnouncementDO obj = hrAnnouncementMapper.selectById(id);
        if (obj == null) {
            throw exception(HR_ANNOUNCEMENT_NOT_EXISTS);
        }
        return obj;
    }

    private void sendAnnouncementPush(HrAnnouncementDO obj) {
        String title = obj.getTitle() != null ? obj.getTitle() : "新公告";
        try {
            Map<String, Object> notifyParams = new HashMap<>();
            notifyParams.put("announcementId", obj.getId());
            notifyParams.put("title", title);
            NotifySendToAllAdminsReqDTO notifyReq = new NotifySendToAllAdminsReqDTO();
            notifyReq.setTemplateCode("announcement_published");
            notifyReq.setTemplateParams(notifyParams);
            notifyMessageSendApi.sendToAllAdmins(notifyReq).checkError();
        } catch (Exception e) {
            log.warn("[HrAnnouncementServiceImpl] 公告站内信失败 announcementId={}", obj.getId(), e);
        }
        try {
            Map<String, String> data = new HashMap<>();
            data.put("announcementId", String.valueOf(obj.getId()));
            AppPushSendToAllReqDTO req = new AppPushSendToAllReqDTO();
            req.setTitle("新公告");
            req.setBody(title);
            req.setData(data);
            req.setCategory(PushCategoryConstants.ANNOUNCEMENT_NEWS);
            appPushApi.sendPushToAllAdmins(req);
        } catch (Exception e) {
            log.warn("[HrAnnouncementServiceImpl] 公告推送失败 announcementId={}", obj.getId(), e);
        }
    }
}
