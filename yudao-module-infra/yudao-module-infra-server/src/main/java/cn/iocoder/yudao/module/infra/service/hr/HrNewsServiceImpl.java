package cn.iocoder.yudao.module.infra.service.hr;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.infra.controller.admin.hr.vo.HrNewsPageReqVO;
import cn.iocoder.yudao.module.infra.controller.admin.hr.vo.HrNewsSaveReqVO;
import cn.iocoder.yudao.module.infra.dal.dataobject.hr.HrNewsDO;
import cn.iocoder.yudao.module.infra.dal.mysql.hr.HrNewsMapper;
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
import static cn.iocoder.yudao.module.infra.enums.ErrorCodeConstants.HR_NEWS_NOT_EXISTS;

/**
 * HR 新闻 Service 实现类
 */
@Service
@Validated
@Slf4j
public class HrNewsServiceImpl implements HrNewsService {

    @Resource
    private HrNewsMapper hrNewsMapper;

    @Resource
    private AppPushApi appPushApi;

    @Resource
    private NotifyMessageSendApi notifyMessageSendApi;

    @Override
    public Long createNews(HrNewsSaveReqVO createReqVO) {
        HrNewsDO obj = BeanUtils.toBean(createReqVO, HrNewsDO.class);
        hrNewsMapper.insert(obj);
        if (obj.getStatus() != null && obj.getStatus() == 1) {
            sendNewsPush(obj);
        }
        return obj.getId();
    }

    @Override
    public void updateNews(HrNewsSaveReqVO updateReqVO) {
        validateExists(updateReqVO.getId());
        HrNewsDO old = hrNewsMapper.selectById(updateReqVO.getId());
        HrNewsDO updateObj = BeanUtils.toBean(updateReqVO, HrNewsDO.class);
        hrNewsMapper.updateById(updateObj);
        // 仅当从未发布(0)变为已发布(1)时推送，避免编辑已发布资讯时重复推送
        if (updateObj.getStatus() != null && updateObj.getStatus() == 1
                && (old.getStatus() == null || old.getStatus() != 1)) {
            sendNewsPush(updateObj);
        }
    }

    @Override
    public void deleteNews(Long id) {
        validateExists(id);
        hrNewsMapper.deleteById(id);
    }

    @Override
    public void deleteNewsList(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return;
        }
        ids.forEach(this::validateExists);
        hrNewsMapper.deleteBatchIds(ids);
    }

    @Override
    public HrNewsDO getNews(Long id) {
        return hrNewsMapper.selectById(id);
    }

    @Override
    public PageResult<HrNewsDO> getNewsPage(HrNewsPageReqVO pageReqVO) {
        return hrNewsMapper.selectPage(pageReqVO);
    }

    private void validateExists(Long id) {
        if (hrNewsMapper.selectById(id) == null) {
            throw exception(HR_NEWS_NOT_EXISTS);
        }
    }

    private void sendNewsPush(HrNewsDO obj) {
        String title = obj.getTitle() != null ? obj.getTitle() : "新资讯";
        try {
            Map<String, Object> notifyParams = new HashMap<>();
            notifyParams.put("newsId", obj.getId());
            notifyParams.put("title", title);
            NotifySendToAllAdminsReqDTO notifyReq = new NotifySendToAllAdminsReqDTO();
            notifyReq.setTemplateCode("news_published");
            notifyReq.setTemplateParams(notifyParams);
            notifyMessageSendApi.sendToAllAdmins(notifyReq).checkError();
        } catch (Exception e) {
            log.warn("[HrNewsServiceImpl] 资讯站内信失败 newsId={}", obj.getId(), e);
        }
        try {
            Map<String, String> data = new HashMap<>();
            data.put("newsId", String.valueOf(obj.getId()));
            AppPushSendToAllReqDTO req = new AppPushSendToAllReqDTO();
            req.setTitle("新资讯");
            req.setBody(title);
            req.setData(data);
            req.setCategory(PushCategoryConstants.ANNOUNCEMENT_NEWS);
            appPushApi.sendPushToAllAdmins(req);
        } catch (Exception e) {
            log.warn("[HrNewsServiceImpl] 资讯推送失败 newsId={}", obj.getId(), e);
        }
    }
}
