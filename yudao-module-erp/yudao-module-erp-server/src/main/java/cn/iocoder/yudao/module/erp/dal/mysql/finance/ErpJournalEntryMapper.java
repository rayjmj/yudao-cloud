package cn.iocoder.yudao.module.erp.dal.mysql.finance;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.erp.controller.admin.finance.vo.journal.ErpJournalEntryPageReqVO;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpJournalEntryDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ErpJournalEntryMapper extends BaseMapperX<ErpJournalEntryDO> {

    default PageResult<ErpJournalEntryDO> selectPage(ErpJournalEntryPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<ErpJournalEntryDO>()
                .likeIfPresent(ErpJournalEntryDO::getNo, reqVO.getNo())
                .eqIfPresent(ErpJournalEntryDO::getVoucherType, reqVO.getVoucherType())
                .eqIfPresent(ErpJournalEntryDO::getStatus, reqVO.getStatus())
                .eqIfPresent(ErpJournalEntryDO::getFiscalYearId, reqVO.getFiscalYearId())
                .geIfPresent(ErpJournalEntryDO::getPostingDate, reqVO.getPostingDateStart())
                .leIfPresent(ErpJournalEntryDO::getPostingDate, reqVO.getPostingDateEnd())
                .orderByDesc(ErpJournalEntryDO::getId));
    }

    default ErpJournalEntryDO selectByNo(String no) {
        return selectOne(ErpJournalEntryDO::getNo, no);
    }

}
