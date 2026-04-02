package cn.iocoder.yudao.module.bpm.controller.admin.oa;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.bpm.controller.admin.oa.vo.BpmOaSealRespVO;
import cn.iocoder.yudao.module.bpm.controller.admin.oa.vo.BpmOaSealSaveReqVO;
import cn.iocoder.yudao.module.bpm.dal.dataobject.oa.BpmOaSealDO;
import cn.iocoder.yudao.module.bpm.service.oa.BpmOaSealService;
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

@Tag(name = "管理后台 - OA 用印管理")
@RestController
@RequestMapping("/bpm/oa/seal")
@Validated
public class BpmOaSealController {

    @Resource
    private BpmOaSealService sealService;

    @PostMapping("/create")
    @PreAuthorize("@ss.hasPermission('bpm:oa-seal:create')")
    @Operation(summary = "创建用印申请")
    public CommonResult<Long> createSeal(@Valid @RequestBody BpmOaSealSaveReqVO reqVO) {
        BpmOaSealDO seal = BeanUtils.toBean(reqVO, BpmOaSealDO.class);
        return success(sealService.createSeal(seal));
    }

    @PutMapping("/update")
    @PreAuthorize("@ss.hasPermission('bpm:oa-seal:update')")
    @Operation(summary = "更新用印申请")
    public CommonResult<Boolean> updateSeal(@Valid @RequestBody BpmOaSealSaveReqVO reqVO) {
        BpmOaSealDO seal = BeanUtils.toBean(reqVO, BpmOaSealDO.class);
        sealService.updateSeal(seal);
        return success(true);
    }

    @DeleteMapping("/delete")
    @PreAuthorize("@ss.hasPermission('bpm:oa-seal:delete')")
    @Operation(summary = "删除用印申请")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    public CommonResult<Boolean> deleteSeal(@RequestParam("id") Long id) {
        sealService.deleteSeal(id);
        return success(true);
    }

    @GetMapping("/get")
    @PreAuthorize("@ss.hasPermission('bpm:oa-seal:query')")
    @Operation(summary = "获得用印申请")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    public CommonResult<BpmOaSealRespVO> getSeal(@RequestParam("id") Long id) {
        BpmOaSealDO seal = sealService.getSeal(id);
        return success(BeanUtils.toBean(seal, BpmOaSealRespVO.class));
    }

    @GetMapping("/page")
    @PreAuthorize("@ss.hasPermission('bpm:oa-seal:query')")
    @Operation(summary = "获得用印申请分页")
    public CommonResult<PageResult<BpmOaSealRespVO>> getSealPage(
            @RequestParam(defaultValue = "1") Integer pageNo,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status) {
        PageResult<BpmOaSealDO> pageResult = sealService.getSealPage(pageNo, pageSize, getLoginUserId(), status);
        return success(BeanUtils.toBean(pageResult, BpmOaSealRespVO.class));
    }
}
