package cn.iocoder.yudao.module.infra.service.hr;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.infra.controller.admin.hr.vo.HrNewsPageReqVO;
import cn.iocoder.yudao.module.infra.controller.admin.hr.vo.HrNewsSaveReqVO;
import cn.iocoder.yudao.module.infra.dal.dataobject.hr.HrNewsDO;

import jakarta.validation.Valid;
import java.util.List;

/**
 * HR 新闻 Service 接口
 */
public interface HrNewsService {

    Long createNews(@Valid HrNewsSaveReqVO createReqVO);

    void updateNews(@Valid HrNewsSaveReqVO updateReqVO);

    void deleteNews(Long id);

    void deleteNewsList(List<Long> ids);

    HrNewsDO getNews(Long id);

    PageResult<HrNewsDO> getNewsPage(HrNewsPageReqVO pageReqVO);
}
