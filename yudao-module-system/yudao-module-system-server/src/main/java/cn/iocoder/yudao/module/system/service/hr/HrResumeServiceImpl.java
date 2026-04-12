package cn.iocoder.yudao.module.system.service.hr;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.system.controller.admin.hr.vo.HrResumeRespVO;
import cn.iocoder.yudao.module.system.controller.admin.hr.vo.HrResumeSaveReqVO;
import cn.iocoder.yudao.module.system.controller.admin.hr.vo.HrResumeUpdateStatusReqVO;
import cn.iocoder.yudao.module.system.dal.dataobject.hr.*;
import cn.iocoder.yudao.module.system.dal.mysql.hr.*;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.*;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.system.enums.ErrorCodeConstants.*;

@Service
@Validated
public class HrResumeServiceImpl implements HrResumeService {

    @Resource
    private HrResumeMapper resumeMapper;
    @Resource
    private HrResumeEducationMapper educationMapper;
    @Resource
    private HrResumeWorkExpMapper workExpMapper;
    @Resource
    private HrResumeProjectExpMapper projectExpMapper;
    @Resource
    private HrResumeTagMapper resumeTagMapper;
    @Resource
    private HrTagMapper tagMapper;
    @Resource
    private HrResumeFollowUpService followUpService;

    /**
     * 状态流转规则：key=当前状态, value=允许流转到的状态集合
     */
    private static final Map<Integer, Set<Integer>> STATUS_FLOW = new HashMap<>();
    static {
        STATUS_FLOW.put(0, Set.of(1, 5, 6));       // 待筛选 → 筛选通过/已淘汰/人才库
        STATUS_FLOW.put(1, Set.of(2, 5, 6));       // 筛选通过 → 面试中/已淘汰/人才库
        STATUS_FLOW.put(2, Set.of(3, 5, 6));       // 面试中 → 已发Offer/已淘汰/人才库
        STATUS_FLOW.put(3, Set.of(4, 5, 6));       // 已发Offer → 已入职/已淘汰/人才库
        STATUS_FLOW.put(5, Set.of(0, 6));           // 已淘汰 → 待筛选/人才库
        STATUS_FLOW.put(6, Set.of(0));              // 人才库 → 待筛选
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createResume(HrResumeSaveReqVO createReqVO) {
        // 1. 手机号去重
        HrResumeDO existing = resumeMapper.selectByPhone(createReqVO.getPhone());
        if (existing != null) {
            throw exception(HR_RESUME_PHONE_DUPLICATE);
        }
        // 2. 插入主表
        HrResumeDO resume = BeanUtils.toBean(createReqVO, HrResumeDO.class);
        resume.setStatus(0); // 默认待筛选
        resumeMapper.insert(resume);
        // 3. 插入子表
        saveSubTables(resume.getId(), createReqVO);
        return resume.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateResume(HrResumeSaveReqVO updateReqVO) {
        HrResumeDO existResume = resumeMapper.selectById(updateReqVO.getId());
        if (existResume == null) {
            throw exception(HR_RESUME_NOT_EXISTS);
        }
        // 手机号去重（排除自身）
        HrResumeDO phoneCheck = resumeMapper.selectByPhone(updateReqVO.getPhone());
        if (phoneCheck != null && !phoneCheck.getId().equals(updateReqVO.getId())) {
            throw exception(HR_RESUME_PHONE_DUPLICATE);
        }
        // 更新主表
        HrResumeDO updateObj = BeanUtils.toBean(updateReqVO, HrResumeDO.class);
        resumeMapper.updateById(updateObj);
        // 更新子表（先删后插）
        saveSubTables(updateReqVO.getId(), updateReqVO);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteResume(Long id) {
        if (resumeMapper.selectById(id) == null) {
            throw exception(HR_RESUME_NOT_EXISTS);
        }
        resumeMapper.deleteById(id);
        educationMapper.deleteByResumeId(id);
        workExpMapper.deleteByResumeId(id);
        projectExpMapper.deleteByResumeId(id);
        resumeTagMapper.deleteByResumeId(id);
    }

    @Override
    public HrResumeDO getResume(Long id) {
        return resumeMapper.selectById(id);
    }

    @Override
    public HrResumeRespVO getResumeDetail(Long id) {
        HrResumeDO resume = resumeMapper.selectById(id);
        if (resume == null) {
            throw exception(HR_RESUME_NOT_EXISTS);
        }
        HrResumeRespVO respVO = BeanUtils.toBean(resume, HrResumeRespVO.class);

        // 教育经历
        List<HrResumeEducationDO> educations = educationMapper.selectByResumeId(id);
        respVO.setEducations(BeanUtils.toBean(educations, HrResumeRespVO.Education.class));

        // 工作经历
        List<HrResumeWorkExpDO> workExps = workExpMapper.selectByResumeId(id);
        respVO.setWorkExps(BeanUtils.toBean(workExps, HrResumeRespVO.WorkExp.class));

        // 项目经历
        List<HrResumeProjectExpDO> projectExps = projectExpMapper.selectByResumeId(id);
        respVO.setProjectExps(BeanUtils.toBean(projectExps, HrResumeRespVO.ProjectExp.class));

        // 标签
        List<HrResumeTagDO> resumeTags = resumeTagMapper.selectByResumeId(id);
        if (!resumeTags.isEmpty()) {
            List<Long> tagIds = resumeTags.stream().map(HrResumeTagDO::getTagId).collect(Collectors.toList());
            List<HrTagDO> tags = tagMapper.selectBatchIds(tagIds);
            respVO.setTags(BeanUtils.toBean(tags, HrResumeRespVO.Tag.class));
        } else {
            respVO.setTags(new ArrayList<>());
        }

        return respVO;
    }

    @Override
    public PageResult<HrResumeDO> getResumePage(PageParam pageParam, String name, String phone,
                                                  Integer source, Integer status, Integer highestEducation,
                                                  Long talentPoolId) {
        return resumeMapper.selectPage(pageParam, name, phone, source, status, highestEducation, talentPoolId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateResumeStatus(HrResumeUpdateStatusReqVO reqVO) {
        HrResumeDO resume = resumeMapper.selectById(reqVO.getId());
        if (resume == null) {
            throw exception(HR_RESUME_NOT_EXISTS);
        }
        // 校验状态流转
        Integer oldStatus = resume.getStatus();
        Integer newStatus = reqVO.getStatus();
        Set<Integer> allowed = STATUS_FLOW.get(oldStatus);
        if (allowed == null || !allowed.contains(newStatus)) {
            throw exception(HR_RESUME_STATUS_FLOW_INVALID);
        }
        // 更新
        HrResumeDO updateObj = new HrResumeDO();
        updateObj.setId(reqVO.getId());
        updateObj.setStatus(newStatus);
        if (newStatus == 5) { // 已淘汰
            updateObj.setEliminateReason(reqVO.getEliminateReason());
        }
        if (newStatus == 6) { // 人才库
            updateObj.setTalentPoolId(reqVO.getTalentPoolId());
        }
        resumeMapper.updateById(updateObj);
        // 记录跟进
        followUpService.createFollowUp(reqVO.getId(), 1, null, oldStatus, newStatus);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void moveToTalentPool(Long id, Long talentPoolId) {
        HrResumeDO resume = resumeMapper.selectById(id);
        if (resume == null) {
            throw exception(HR_RESUME_NOT_EXISTS);
        }
        Integer oldStatus = resume.getStatus();
        HrResumeDO updateObj = new HrResumeDO();
        updateObj.setId(id);
        updateObj.setStatus(6);
        updateObj.setTalentPoolId(talentPoolId);
        resumeMapper.updateById(updateObj);
        followUpService.createFollowUp(id, 1, "移入人才库", oldStatus, 6);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void activateResume(Long id) {
        HrResumeDO resume = resumeMapper.selectById(id);
        if (resume == null) {
            throw exception(HR_RESUME_NOT_EXISTS);
        }
        HrResumeDO updateObj = new HrResumeDO();
        updateObj.setId(id);
        updateObj.setStatus(0); // 待筛选
        updateObj.setTalentPoolId(null);
        resumeMapper.updateById(updateObj);
        followUpService.createFollowUp(id, 1, "从人才库激活", 6, 0);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchTag(List<Long> resumeIds, List<Long> tagIds) {
        for (Long resumeId : resumeIds) {
            // 获取已有标签
            List<HrResumeTagDO> existTags = resumeTagMapper.selectByResumeId(resumeId);
            Set<Long> existTagIds = existTags.stream().map(HrResumeTagDO::getTagId).collect(Collectors.toSet());
            // 新增缺少的标签
            for (Long tagId : tagIds) {
                if (!existTagIds.contains(tagId)) {
                    HrResumeTagDO tagDO = new HrResumeTagDO();
                    tagDO.setResumeId(resumeId);
                    tagDO.setTagId(tagId);
                    resumeTagMapper.insert(tagDO);
                }
            }
        }
    }

    @Override
    public Boolean checkDuplicate(String phone, Long excludeId) {
        HrResumeDO existing = resumeMapper.selectByPhone(phone);
        if (existing == null) {
            return false;
        }
        return !existing.getId().equals(excludeId);
    }

    /**
     * 保存子表数据（先删后插）
     */
    private void saveSubTables(Long resumeId, HrResumeSaveReqVO reqVO) {
        // 教育经历
        educationMapper.deleteByResumeId(resumeId);
        if (reqVO.getEducations() != null) {
            for (HrResumeSaveReqVO.Education edu : reqVO.getEducations()) {
                HrResumeEducationDO eduDO = BeanUtils.toBean(edu, HrResumeEducationDO.class);
                eduDO.setResumeId(resumeId);
                educationMapper.insert(eduDO);
            }
        }
        // 工作经历
        workExpMapper.deleteByResumeId(resumeId);
        if (reqVO.getWorkExps() != null) {
            for (HrResumeSaveReqVO.WorkExp work : reqVO.getWorkExps()) {
                HrResumeWorkExpDO workDO = BeanUtils.toBean(work, HrResumeWorkExpDO.class);
                workDO.setResumeId(resumeId);
                workExpMapper.insert(workDO);
            }
        }
        // 项目经历
        projectExpMapper.deleteByResumeId(resumeId);
        if (reqVO.getProjectExps() != null) {
            for (HrResumeSaveReqVO.ProjectExp proj : reqVO.getProjectExps()) {
                HrResumeProjectExpDO projDO = BeanUtils.toBean(proj, HrResumeProjectExpDO.class);
                projDO.setResumeId(resumeId);
                projectExpMapper.insert(projDO);
            }
        }
        // 标签
        resumeTagMapper.deleteByResumeId(resumeId);
        if (reqVO.getTagIds() != null) {
            for (Long tagId : reqVO.getTagIds()) {
                HrResumeTagDO tagDO = new HrResumeTagDO();
                tagDO.setResumeId(resumeId);
                tagDO.setTagId(tagId);
                resumeTagMapper.insert(tagDO);
            }
        }
    }

}
