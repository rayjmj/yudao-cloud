package cn.iocoder.yudao.module.system.controller.admin.hr;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.system.controller.admin.hr.vo.HrTalentPoolRespVO;
import cn.iocoder.yudao.module.system.controller.admin.hr.vo.HrTalentPoolSaveReqVO;
import cn.iocoder.yudao.module.system.service.hr.HrTalentPoolService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 人才库分组")
@RestController
@RequestMapping("/system/hr-talent-pool")
public class HrTalentPoolController {

    @Resource
    private HrTalentPoolService talentPoolService;

    @PostMapping("/create")
    @Operation(summary = "创建人才库分组")
    @PreAuthorize("@ss.hasPermission('hr:talent-pool:create')")
    public CommonResult<Long> createTalentPool(@Valid @RequestBody HrTalentPoolSaveReqVO createReqVO) {
        return success(talentPoolService.createTalentPool(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新人才库分组")
    @PreAuthorize("@ss.hasPermission('hr:talent-pool:update')")
    public CommonResult<Boolean> updateTalentPool(@Valid @RequestBody HrTalentPoolSaveReqVO updateReqVO) {
        talentPoolService.updateTalentPool(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除人才库分组")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('hr:talent-pool:delete')")
    public CommonResult<Boolean> deleteTalentPool(@RequestParam("id") Long id) {
        talentPoolService.deleteTalentPool(id);
        return success(true);
    }

    @GetMapping("/tree")
    @Operation(summary = "获得人才库分组树")
    @PreAuthorize("@ss.hasPermission('hr:talent-pool:query')")
    public CommonResult<List<HrTalentPoolRespVO>> getTalentPoolTree() {
        return success(talentPoolService.getTalentPoolTree());
    }

}
