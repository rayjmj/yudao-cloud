package cn.iocoder.yudao.module.crm.service.customer;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.crm.controller.admin.customer.vo.competitor.CrmCompetitorRecordPageReqVO;
import cn.iocoder.yudao.module.crm.controller.admin.customer.vo.competitor.CrmCompetitorRecordSaveReqVO;
import cn.iocoder.yudao.module.crm.dal.dataobject.customer.CrmCompetitorRecordDO;
import jakarta.validation.Valid;

/**
 * CRM 竞品动态 Service 接口
 *
 * @author yudao
 */
public interface CrmCompetitorRecordService {

    /**
     * 创建竞品动态记录
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createCompetitorRecord(@Valid CrmCompetitorRecordSaveReqVO createReqVO);

    /**
     * 更新竞品动态记录
     *
     * @param updateReqVO 更新信息
     */
    void updateCompetitorRecord(@Valid CrmCompetitorRecordSaveReqVO updateReqVO);

    /**
     * 删除竞品动态记录
     *
     * @param id 编号
     */
    void deleteCompetitorRecord(Long id);

    /**
     * 获得竞品动态记录
     *
     * @param id 编号
     * @return 竞品动态记录
     */
    CrmCompetitorRecordDO getCompetitorRecord(Long id);

    /**
     * 获得竞品动态记录分页
     *
     * @param pageReqVO 分页查询
     * @return 竞品动态记录分页
     */
    PageResult<CrmCompetitorRecordDO> getCompetitorRecordPage(CrmCompetitorRecordPageReqVO pageReqVO);

}
