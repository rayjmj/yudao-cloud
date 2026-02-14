package cn.iocoder.yudao.module.infra.dal.mysql.hr;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.infra.controller.admin.hr.vo.HrAnnouncementPageReqVO;
import cn.iocoder.yudao.module.infra.dal.dataobject.hr.HrAnnouncementDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * HR 公告 Mapper
 */
@Mapper
public interface HrAnnouncementMapper extends BaseMapperX<HrAnnouncementDO> {

    default PageResult<HrAnnouncementDO> selectPage(HrAnnouncementPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<HrAnnouncementDO>()
                .likeIfPresent(HrAnnouncementDO::getTitle, reqVO.getTitle())
                .eqIfPresent(HrAnnouncementDO::getStatus, reqVO.getStatus())
                .orderByDesc(HrAnnouncementDO::getId));
    }
}
