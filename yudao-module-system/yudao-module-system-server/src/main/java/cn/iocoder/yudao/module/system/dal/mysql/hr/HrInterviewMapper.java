package cn.iocoder.yudao.module.system.dal.mysql.hr;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.system.dal.dataobject.hr.HrInterviewDO;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface HrInterviewMapper extends BaseMapperX<HrInterviewDO> {
    default List<HrInterviewDO> selectListByCandidateId(Long candidateId) {
        return selectList(HrInterviewDO::getCandidateId, candidateId);
    }
}
