package cn.iocoder.yudao.module.report.dal.mysql.lreport;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.report.dal.dataobject.lreport.LreportAccessLogDO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface LreportAccessLogMapper extends BaseMapperX<LreportAccessLogDO> {

    /** 查询指定报表近 N 天的访问次数 */
    @Select("SELECT COUNT(*) FROM lreport_access_log " +
            "WHERE template_id = #{templateId} " +
            "AND access_time >= DATE_SUB(NOW(), INTERVAL #{days} DAY)")
    long countRecentAccess(@Param("templateId") Long templateId, @Param("days") int days);
}
