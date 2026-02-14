package cn.iocoder.yudao.module.infra.dal.mysql.hr;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.infra.controller.admin.hr.vo.HrNewsPageReqVO;
import cn.iocoder.yudao.module.infra.dal.dataobject.hr.HrNewsDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * HR 新闻 Mapper
 */
@Mapper
public interface HrNewsMapper extends BaseMapperX<HrNewsDO> {

    default PageResult<HrNewsDO> selectPage(HrNewsPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<HrNewsDO>()
                .likeIfPresent(HrNewsDO::getTitle, reqVO.getTitle())
                .eqIfPresent(HrNewsDO::getStatus, reqVO.getStatus())
                .orderByDesc(HrNewsDO::getId));
    }
}
