package cn.iocoder.yudao.module.system.service.hr;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.system.controller.admin.hr.vo.HrResumeSaveReqVO;
import cn.iocoder.yudao.module.system.controller.admin.hr.vo.HrResumeRespVO;
import cn.iocoder.yudao.module.system.controller.admin.hr.vo.HrResumeUpdateStatusReqVO;
import cn.iocoder.yudao.module.system.dal.dataobject.hr.HrResumeDO;

import java.util.List;

public interface HrResumeService {

    /**
     * 创建简历
     */
    Long createResume(HrResumeSaveReqVO createReqVO);

    /**
     * 更新简历
     */
    void updateResume(HrResumeSaveReqVO updateReqVO);

    /**
     * 删除简历
     */
    void deleteResume(Long id);

    /**
     * 获得简历
     */
    HrResumeDO getResume(Long id);

    /**
     * 获得简历详情（含子表）
     */
    HrResumeRespVO getResumeDetail(Long id);

    /**
     * 获得简历分页
     */
    PageResult<HrResumeDO> getResumePage(PageParam pageParam, String name, String phone,
                                          Integer source, Integer status, Integer highestEducation,
                                          Long talentPoolId);

    /**
     * 更新简历状态
     */
    void updateResumeStatus(HrResumeUpdateStatusReqVO reqVO);

    /**
     * 移入人才库
     */
    void moveToTalentPool(Long id, Long talentPoolId);

    /**
     * 从人才库激活（恢复为待筛选）
     */
    void activateResume(Long id);

    /**
     * 批量设置标签
     */
    void batchTag(List<Long> resumeIds, List<Long> tagIds);

    /**
     * 检查手机号是否重复
     */
    Boolean checkDuplicate(String phone, Long excludeId);

}
