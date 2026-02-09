package cn.iocoder.yudao.module.bpm.dal.mysql.report;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.bpm.controller.admin.report.vo.BpmReportTemplatePageReqVO;
import cn.iocoder.yudao.module.bpm.dal.dataobject.report.BpmReportTemplateDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 汇报模板 Mapper
 */
@Mapper
public interface BpmReportTemplateMapper extends BaseMapperX<BpmReportTemplateDO> {

    default PageResult<BpmReportTemplateDO> selectPage(BpmReportTemplatePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<BpmReportTemplateDO>()
                .likeIfPresent(BpmReportTemplateDO::getName, reqVO.getName())
                .eqIfPresent(BpmReportTemplateDO::getType, reqVO.getType())
                .eqIfPresent(BpmReportTemplateDO::getStatus, reqVO.getStatus())
                .orderByAsc(BpmReportTemplateDO::getSort)
                .orderByDesc(BpmReportTemplateDO::getId));
    }

    default List<BpmReportTemplateDO> selectListByStatus(Integer status) {
        return selectList(new LambdaQueryWrapperX<BpmReportTemplateDO>()
                .eq(BpmReportTemplateDO::getStatus, status)
                .orderByAsc(BpmReportTemplateDO::getSort));
    }

}
