package cn.iocoder.yudao.module.report.dal.mysql.lreport;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.report.dal.dataobject.lreport.LreportTemplateVersionDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface LreportTemplateVersionMapper extends BaseMapperX<LreportTemplateVersionDO> {

    /** 查询报表的所有版本历史（版本号倒序） */
    default List<LreportTemplateVersionDO> selectByTemplateId(Long templateId) {
        return selectList(new LambdaQueryWrapperX<LreportTemplateVersionDO>()
                .eq(LreportTemplateVersionDO::getTemplateId, templateId)
                .orderByDesc(LreportTemplateVersionDO::getVersion));
    }

    /** 查询指定版本 */
    default LreportTemplateVersionDO selectByTemplateIdAndVersion(Long templateId, Integer version) {
        return selectOne(new LambdaQueryWrapperX<LreportTemplateVersionDO>()
                .eq(LreportTemplateVersionDO::getTemplateId, templateId)
                .eq(LreportTemplateVersionDO::getVersion, version));
    }
}
