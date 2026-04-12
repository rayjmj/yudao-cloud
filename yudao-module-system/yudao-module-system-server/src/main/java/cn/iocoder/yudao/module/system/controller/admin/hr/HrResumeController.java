package cn.iocoder.yudao.module.system.controller.admin.hr;

import cn.iocoder.yudao.framework.apilog.core.annotation.ApiAccessLog;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;
import cn.iocoder.yudao.module.system.controller.admin.hr.vo.HrResumeExportRespVO;
import cn.iocoder.yudao.module.system.controller.admin.hr.vo.HrResumeRespVO;
import cn.iocoder.yudao.module.system.controller.admin.hr.vo.HrResumeSaveReqVO;
import cn.iocoder.yudao.module.system.controller.admin.hr.vo.HrResumeUpdateStatusReqVO;
import cn.iocoder.yudao.module.system.dal.dataobject.hr.HrResumeDO;
import cn.iocoder.yudao.module.system.service.hr.HrResumeParseService;
import cn.iocoder.yudao.module.system.service.hr.HrResumeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import static cn.iocoder.yudao.framework.apilog.core.enums.OperateTypeEnum.EXPORT;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 简历管理")
@RestController
@RequestMapping("/system/hr-resume")
public class HrResumeController {

    @Resource
    private HrResumeService resumeService;

    @Resource
    private HrResumeParseService resumeParseService;

    @PostMapping("/create")
    @Operation(summary = "创建简历")
    @PreAuthorize("@ss.hasPermission('hr:resume:create')")
    public CommonResult<Long> createResume(@Valid @RequestBody HrResumeSaveReqVO createReqVO) {
        return success(resumeService.createResume(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新简历")
    @PreAuthorize("@ss.hasPermission('hr:resume:update')")
    public CommonResult<Boolean> updateResume(@Valid @RequestBody HrResumeSaveReqVO updateReqVO) {
        resumeService.updateResume(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除简历")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('hr:resume:delete')")
    public CommonResult<Boolean> deleteResume(@RequestParam("id") Long id) {
        resumeService.deleteResume(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得简历详情")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('hr:resume:query')")
    public CommonResult<HrResumeRespVO> getResume(@RequestParam("id") Long id) {
        return success(resumeService.getResumeDetail(id));
    }

    @GetMapping("/page")
    @Operation(summary = "获得简历分页")
    @PreAuthorize("@ss.hasPermission('hr:resume:query')")
    public CommonResult<PageResult<HrResumeRespVO>> getResumePage(PageParam pageParam,
            @RequestParam(value = "name", required = false) String name,
            @RequestParam(value = "phone", required = false) String phone,
            @RequestParam(value = "source", required = false) Integer source,
            @RequestParam(value = "status", required = false) Integer status,
            @RequestParam(value = "highestEducation", required = false) Integer highestEducation,
            @RequestParam(value = "talentPoolId", required = false) Long talentPoolId) {
        PageResult<HrResumeDO> pageResult = resumeService.getResumePage(pageParam, name, phone,
                source, status, highestEducation, talentPoolId);
        return success(BeanUtils.toBean(pageResult, HrResumeRespVO.class));
    }

    @PutMapping("/update-status")
    @Operation(summary = "更新简历状态")
    @PreAuthorize("@ss.hasPermission('hr:resume:update-status')")
    public CommonResult<Boolean> updateResumeStatus(@Valid @RequestBody HrResumeUpdateStatusReqVO reqVO) {
        resumeService.updateResumeStatus(reqVO);
        return success(true);
    }

    @PutMapping("/move-to-talent-pool")
    @Operation(summary = "移入人才库")
    @PreAuthorize("@ss.hasPermission('hr:resume:update-status')")
    public CommonResult<Boolean> moveToTalentPool(@RequestParam("id") Long id,
                                                   @RequestParam(value = "talentPoolId", required = false) Long talentPoolId) {
        resumeService.moveToTalentPool(id, talentPoolId);
        return success(true);
    }

    @PutMapping("/activate")
    @Operation(summary = "从人才库激活简历")
    @Parameter(name = "id", description = "简历编号", required = true)
    @PreAuthorize("@ss.hasPermission('hr:resume:update')")
    public CommonResult<Boolean> activateResume(@RequestParam("id") Long id) {
        resumeService.activateResume(id);
        return success(true);
    }

    @PutMapping("/batch-tag")
    @Operation(summary = "批量设置标签")
    @PreAuthorize("@ss.hasPermission('hr:resume:update')")
    public CommonResult<Boolean> batchTag(@RequestParam("resumeIds") List<Long> resumeIds,
                                           @RequestParam("tagIds") List<Long> tagIds) {
        resumeService.batchTag(resumeIds, tagIds);
        return success(true);
    }

    @GetMapping("/check-duplicate")
    @Operation(summary = "检查手机号是否重复")
    @PreAuthorize("@ss.hasPermission('hr:resume:query')")
    public CommonResult<Boolean> checkDuplicate(@RequestParam("phone") String phone,
                                                 @RequestParam(value = "excludeId", required = false) Long excludeId) {
        return success(resumeService.checkDuplicate(phone, excludeId));
    }

    @PostMapping("/parse-file")
    @Operation(summary = "AI解析简历文件")
    @PreAuthorize("@ss.hasPermission('hr:resume:create')")
    public CommonResult<HrResumeSaveReqVO> parseResumeFile(@RequestParam("file") MultipartFile file) {
        return success(resumeParseService.parseResumeFile(file));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出简历 Excel")
    @PreAuthorize("@ss.hasPermission('hr:resume:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportExcel(HttpServletResponse response,
                            @RequestParam(value = "name", required = false) String name,
                            @RequestParam(value = "phone", required = false) String phone,
                            @RequestParam(value = "source", required = false) Integer source,
                            @RequestParam(value = "status", required = false) Integer status,
                            @RequestParam(value = "highestEducation", required = false) Integer highestEducation) throws IOException {
        PageParam pageParam = new PageParam();
        pageParam.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<HrResumeDO> list = resumeService.getResumePage(pageParam, name, phone,
                source, status, highestEducation, null).getList();
        // 转换字典值为中文名称
        List<HrResumeExportRespVO> exportList = list.stream().map(item -> {
            HrResumeExportRespVO vo = BeanUtils.toBean(item, HrResumeExportRespVO.class);
            vo.setGenderName(GENDER_MAP.getOrDefault(item.getGender(), "未知"));
            vo.setHighestEducationName(EDUCATION_MAP.getOrDefault(item.getHighestEducation(), ""));
            vo.setSourceName(SOURCE_MAP.getOrDefault(item.getSource(), ""));
            vo.setStatusName(STATUS_MAP.getOrDefault(item.getStatus(), ""));
            vo.setJobStatusName(JOB_STATUS_MAP.getOrDefault(item.getJobStatus(), ""));
            return vo;
        }).toList();
        ExcelUtils.write(response, "简历数据.xls", "简历列表", HrResumeExportRespVO.class, exportList);
    }

    // ===== 字典映射 =====
    private static final Map<Integer, String> GENDER_MAP = Map.of(1, "男", 2, "女");
    private static final Map<Integer, String> EDUCATION_MAP = Map.of(
            1, "初中及以下", 2, "高中/中专", 3, "大专", 4, "本科", 5, "硕士", 6, "博士");
    private static final Map<Integer, String> SOURCE_MAP = Map.of(
            1, "BOSS直聘", 2, "拉勾", 3, "猎聘", 4, "前程无忧", 5, "智联招聘",
            6, "内推", 7, "自投", 8, "猎头", 9, "其他");
    private static final Map<Integer, String> STATUS_MAP = Map.of(
            0, "待筛选", 1, "初筛通过", 2, "面试中", 3, "已发Offer",
            4, "已入职", 5, "已淘汰", 6, "人才库");
    private static final Map<Integer, String> JOB_STATUS_MAP = Map.of(
            1, "在职-看机会", 2, "离职-随时到岗", 3, "在职-不考虑");

}
