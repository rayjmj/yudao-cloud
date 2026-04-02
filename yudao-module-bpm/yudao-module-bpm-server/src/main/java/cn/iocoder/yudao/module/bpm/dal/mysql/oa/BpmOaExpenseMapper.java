package cn.iocoder.yudao.module.bpm.dal.mysql.oa;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.bpm.dal.dataobject.oa.BpmOaExpenseDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface BpmOaExpenseMapper extends BaseMapperX<BpmOaExpenseDO> {
    default PageResult<BpmOaExpenseDO> selectPage(Integer pageNo, Integer pageSize, Long userId, Integer status) {
        PageParam pageParam = new PageParam();
        pageParam.setPageNo(pageNo);
        pageParam.setPageSize(pageSize);
        return selectPage(pageParam, new LambdaQueryWrapperX<BpmOaExpenseDO>()
                .eqIfPresent(BpmOaExpenseDO::getUserId, userId)
                .eqIfPresent(BpmOaExpenseDO::getStatus, status)
                .orderByDesc(BpmOaExpenseDO::getId));
    }
}
