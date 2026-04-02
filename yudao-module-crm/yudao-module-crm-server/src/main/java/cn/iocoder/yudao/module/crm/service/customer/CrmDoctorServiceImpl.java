package cn.iocoder.yudao.module.crm.service.customer;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.crm.controller.admin.customer.vo.doctor.CrmDoctorPageReqVO;
import cn.iocoder.yudao.module.crm.controller.admin.customer.vo.doctor.CrmDoctorSaveReqVO;
import cn.iocoder.yudao.module.crm.dal.dataobject.customer.CrmDoctorDO;
import cn.iocoder.yudao.module.crm.dal.mysql.customer.CrmDoctorMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.crm.enums.ErrorCodeConstants.DOCTOR_NOT_EXISTS;

/**
 * CRM 医师/KOL Service 实现类
 *
 * @author yudao
 */
@Service
@Validated
public class CrmDoctorServiceImpl implements CrmDoctorService {

    @Resource
    private CrmDoctorMapper doctorMapper;

    @Override
    public Long createDoctor(CrmDoctorSaveReqVO createReqVO) {
        CrmDoctorDO doctor = BeanUtils.toBean(createReqVO, CrmDoctorDO.class);
        doctorMapper.insert(doctor);
        return doctor.getId();
    }

    @Override
    public void updateDoctor(CrmDoctorSaveReqVO updateReqVO) {
        validateDoctorExists(updateReqVO.getId());
        CrmDoctorDO updateObj = BeanUtils.toBean(updateReqVO, CrmDoctorDO.class);
        doctorMapper.updateById(updateObj);
    }

    @Override
    public void deleteDoctor(Long id) {
        validateDoctorExists(id);
        doctorMapper.deleteById(id);
    }

    @Override
    public CrmDoctorDO getDoctor(Long id) {
        return doctorMapper.selectById(id);
    }

    @Override
    public PageResult<CrmDoctorDO> getDoctorPage(CrmDoctorPageReqVO pageReqVO) {
        return doctorMapper.selectPage(pageReqVO);
    }

    private CrmDoctorDO validateDoctorExists(Long id) {
        CrmDoctorDO doctor = doctorMapper.selectById(id);
        if (doctor == null) {
            throw exception(DOCTOR_NOT_EXISTS);
        }
        return doctor;
    }

}
