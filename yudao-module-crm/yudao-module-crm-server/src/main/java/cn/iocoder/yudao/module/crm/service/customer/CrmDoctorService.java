package cn.iocoder.yudao.module.crm.service.customer;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.crm.controller.admin.customer.vo.doctor.CrmDoctorPageReqVO;
import cn.iocoder.yudao.module.crm.controller.admin.customer.vo.doctor.CrmDoctorSaveReqVO;
import cn.iocoder.yudao.module.crm.dal.dataobject.customer.CrmDoctorDO;
import jakarta.validation.Valid;

/**
 * CRM 医师/KOL Service 接口
 *
 * @author yudao
 */
public interface CrmDoctorService {

    /**
     * 创建医师/KOL
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createDoctor(@Valid CrmDoctorSaveReqVO createReqVO);

    /**
     * 更新医师/KOL
     *
     * @param updateReqVO 更新信息
     */
    void updateDoctor(@Valid CrmDoctorSaveReqVO updateReqVO);

    /**
     * 删除医师/KOL
     *
     * @param id 编号
     */
    void deleteDoctor(Long id);

    /**
     * 获得医师/KOL
     *
     * @param id 编号
     * @return 医师/KOL
     */
    CrmDoctorDO getDoctor(Long id);

    /**
     * 获得医师/KOL 分页
     *
     * @param pageReqVO 分页查询
     * @return 医师/KOL 分页
     */
    PageResult<CrmDoctorDO> getDoctorPage(CrmDoctorPageReqVO pageReqVO);

}
