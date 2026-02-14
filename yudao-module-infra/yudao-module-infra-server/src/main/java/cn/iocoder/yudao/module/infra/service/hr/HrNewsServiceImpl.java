package cn.iocoder.yudao.module.infra.service.hr;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.infra.controller.admin.hr.vo.HrNewsPageReqVO;
import cn.iocoder.yudao.module.infra.controller.admin.hr.vo.HrNewsSaveReqVO;
import cn.iocoder.yudao.module.infra.dal.dataobject.hr.HrNewsDO;
import cn.iocoder.yudao.module.infra.dal.mysql.hr.HrNewsMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.infra.enums.ErrorCodeConstants.HR_NEWS_NOT_EXISTS;

/**
 * HR 新闻 Service 实现类
 */
@Service
@Validated
public class HrNewsServiceImpl implements HrNewsService {

    @Resource
    private HrNewsMapper hrNewsMapper;

    @Override
    public Long createNews(HrNewsSaveReqVO createReqVO) {
        HrNewsDO obj = BeanUtils.toBean(createReqVO, HrNewsDO.class);
        hrNewsMapper.insert(obj);
        return obj.getId();
    }

    @Override
    public void updateNews(HrNewsSaveReqVO updateReqVO) {
        validateExists(updateReqVO.getId());
        HrNewsDO updateObj = BeanUtils.toBean(updateReqVO, HrNewsDO.class);
        hrNewsMapper.updateById(updateObj);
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
}
