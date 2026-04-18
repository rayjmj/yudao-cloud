package cn.iocoder.yudao.module.databi.controller.admin.entry;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.databi.controller.admin.entry.vo.*;
import cn.iocoder.yudao.module.databi.dal.dataobject.entry.EntryFormDO;
import cn.iocoder.yudao.module.databi.dal.dataobject.entry.EntryRecordDO;
import cn.iocoder.yudao.module.databi.dal.dataobject.entry.EntryTaskDO;
import cn.iocoder.yudao.module.databi.service.entry.EntryFormService;
import cn.iocoder.yudao.module.databi.service.entry.EntryRecordService;
import cn.iocoder.yudao.module.databi.service.entry.EntryTaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

@Tag(name = "管理后台 - DataBI 数据录入")
@RestController
@RequestMapping("/databi/entry")
@Validated
public class EntryController {

    @Resource
    private EntryFormService entryFormService;

    @Resource
    private EntryTaskService entryTaskService;

    @Resource
    private EntryRecordService entryRecordService;

    // ========== 表单管理 ==========

    @PostMapping("/form/create")
    @Operation(summary = "创建录入表单")
    @PreAuthorize("@ss.hasPermission('databi:entry:create')")
    public CommonResult<Long> createForm(@Valid @RequestBody EntryFormSaveReqVO createReqVO) {
        return success(entryFormService.createEntryForm(BeanUtils.toBean(createReqVO, EntryFormDO.class)));
    }

    @PutMapping("/form/update")
    @Operation(summary = "更新录入表单")
    @PreAuthorize("@ss.hasPermission('databi:entry:update')")
    public CommonResult<Boolean> updateForm(@Valid @RequestBody EntryFormSaveReqVO updateReqVO) {
        entryFormService.updateEntryForm(BeanUtils.toBean(updateReqVO, EntryFormDO.class));
        return success(true);
    }

    @DeleteMapping("/form/delete")
    @Operation(summary = "删除录入表单")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('databi:entry:delete')")
    public CommonResult<Boolean> deleteForm(@RequestParam("id") Long id) {
        entryFormService.deleteEntryForm(id);
        return success(true);
    }

    @GetMapping("/form/get")
    @Operation(summary = "获得录入表单")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('databi:entry:query')")
    public CommonResult<EntryFormRespVO> getForm(@RequestParam("id") Long id) {
        EntryFormDO form = entryFormService.getEntryForm(id);
        return success(BeanUtils.toBean(form, EntryFormRespVO.class));
    }

    @GetMapping("/form/page")
    @Operation(summary = "获得录入表单分页")
    @PreAuthorize("@ss.hasPermission('databi:entry:query')")
    public CommonResult<PageResult<EntryFormRespVO>> getFormPage(@Valid EntryFormPageReqVO pageReqVO) {
        PageResult<EntryFormDO> pageResult = entryFormService.getEntryFormPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, EntryFormRespVO.class));
    }

    // ========== 任务管理 ==========

    @PostMapping("/task/create")
    @Operation(summary = "创建录入任务")
    @PreAuthorize("@ss.hasPermission('databi:entry:create')")
    public CommonResult<Long> createTask(@Valid @RequestBody EntryTaskSaveReqVO createReqVO) {
        return success(entryTaskService.createEntryTask(BeanUtils.toBean(createReqVO, EntryTaskDO.class)));
    }

    // ========== 数据提交 ==========

    @PostMapping("/submit")
    @Operation(summary = "提交录入数据")
    @PreAuthorize("@ss.hasPermission('databi:entry:create')")
    public CommonResult<Long> submit(@Valid @RequestBody EntryRecordSubmitReqVO reqVO) {
        return success(entryRecordService.submit(reqVO.getTaskId(), reqVO.getFormId(),
                reqVO.getSubmitData(), getLoginUserId()));
    }

    @GetMapping("/record/page")
    @Operation(summary = "获得录入记录分页")
    @PreAuthorize("@ss.hasPermission('databi:entry:query')")
    public CommonResult<PageResult<EntryRecordDO>> getRecordPage(@Valid EntryRecordPageReqVO pageReqVO) {
        return success(entryRecordService.getPage(pageReqVO.getTaskId(), pageReqVO.getFormId(), pageReqVO));
    }

}
