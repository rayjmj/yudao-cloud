package cn.iocoder.yudao.module.erp.dal.mysql.finance;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.erp.controller.admin.finance.vo.fiscalyear.ErpFiscalYearPageReqVO;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpFiscalYearDO;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface ErpFiscalYearMapper extends BaseMapperX<ErpFiscalYearDO> {

    default PageResult<ErpFiscalYearDO> selectPage(ErpFiscalYearPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<ErpFiscalYearDO>()
                .likeIfPresent(ErpFiscalYearDO::getName, reqVO.getName())
                .eqIfPresent(ErpFiscalYearDO::getClosed, reqVO.getClosed())
                .orderByDesc(ErpFiscalYearDO::getStartDate));
    }

    default List<ErpFiscalYearDO> selectListByDateOverlap(LocalDate startDate, LocalDate endDate, Long excludeId) {
        LambdaQueryWrapperX<ErpFiscalYearDO> wrapper = new LambdaQueryWrapperX<>();
        wrapper.le(ErpFiscalYearDO::getStartDate, endDate);
        wrapper.ge(ErpFiscalYearDO::getEndDate, startDate);
        if (excludeId != null) {
            wrapper.ne(ErpFiscalYearDO::getId, excludeId);
        }
        return selectList(wrapper);
    }

}
