package cn.iocoder.yudao.module.crm.dal.mysql.customer;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.crm.controller.admin.customer.vo.competitor.CrmCompetitorRecordPageReqVO;
import cn.iocoder.yudao.module.crm.dal.dataobject.customer.CrmCompetitorRecordDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * CRM 竞品动态 Mapper
 *
 * @author yudao
 */
@Mapper
public interface CrmCompetitorRecordMapper extends BaseMapperX<CrmCompetitorRecordDO> {

    default PageResult<CrmCompetitorRecordDO> selectPage(CrmCompetitorRecordPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<CrmCompetitorRecordDO>()
                .eqIfPresent(CrmCompetitorRecordDO::getCustomerId, reqVO.getCustomerId())
                .eqIfPresent(CrmCompetitorRecordDO::getDepartmentId, reqVO.getDepartmentId())
                .likeIfPresent(CrmCompetitorRecordDO::getCompetitorBrand, reqVO.getCompetitorBrand())
                .eqIfPresent(CrmCompetitorRecordDO::getEventType, reqVO.getEventType())
                .betweenIfPresent(CrmCompetitorRecordDO::getRecordDate, reqVO.getRecordDateStart(), reqVO.getRecordDateEnd())
                .orderByDesc(CrmCompetitorRecordDO::getId));
    }

}
