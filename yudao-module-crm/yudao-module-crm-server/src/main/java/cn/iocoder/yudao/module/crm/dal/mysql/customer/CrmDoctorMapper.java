package cn.iocoder.yudao.module.crm.dal.mysql.customer;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.crm.controller.admin.customer.vo.doctor.CrmDoctorPageReqVO;
import cn.iocoder.yudao.module.crm.dal.dataobject.customer.CrmDoctorDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * CRM 医师/KOL Mapper
 *
 * @author yudao
 */
@Mapper
public interface CrmDoctorMapper extends BaseMapperX<CrmDoctorDO> {

    default PageResult<CrmDoctorDO> selectPage(CrmDoctorPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<CrmDoctorDO>()
                .eqIfPresent(CrmDoctorDO::getCustomerId, reqVO.getCustomerId())
                .eqIfPresent(CrmDoctorDO::getDepartmentId, reqVO.getDepartmentId())
                .likeIfPresent(CrmDoctorDO::getName, reqVO.getName())
                .eqIfPresent(CrmDoctorDO::getKolLevel, reqVO.getKolLevel())
                .orderByDesc(CrmDoctorDO::getId));
    }

}
