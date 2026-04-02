package cn.iocoder.yudao.module.system.controller.admin.oa;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.system.controller.admin.oa.vo.*;
import cn.iocoder.yudao.module.system.dal.dataobject.oa.OaFixedAssetDO;
import cn.iocoder.yudao.module.system.service.oa.OaFixedAssetService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 固定资产")
@RestController
@RequestMapping("/system/oa-fixed-asset")
@Validated
public class OaFixedAssetController {
    @Resource
    private OaFixedAssetService assetService;

    @PostMapping("/create")
    @Operation(summary = "创建固定资产")
    @PreAuthorize("@ss.hasPermission('system:oa-asset:create')")
    public CommonResult<Long> createAsset(@Valid @RequestBody OaFixedAssetSaveReqVO vo) {
        return success(assetService.createAsset(BeanUtils.toBean(vo, OaFixedAssetDO.class)));
    }

    @PutMapping("/update")
    @Operation(summary = "更新固定资产")
    @PreAuthorize("@ss.hasPermission('system:oa-asset:update')")
    public CommonResult<Boolean> updateAsset(@Valid @RequestBody OaFixedAssetSaveReqVO vo) {
        assetService.updateAsset(BeanUtils.toBean(vo, OaFixedAssetDO.class));
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除固定资产")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('system:oa-asset:delete')")
    public CommonResult<Boolean> deleteAsset(@RequestParam("id") Long id) {
        assetService.deleteAsset(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得固定资产")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('system:oa-asset:query')")
    public CommonResult<OaFixedAssetRespVO> getAsset(@RequestParam("id") Long id) {
        return success(BeanUtils.toBean(assetService.getAsset(id), OaFixedAssetRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得固定资产分页")
    @PreAuthorize("@ss.hasPermission('system:oa-asset:query')")
    public CommonResult<PageResult<OaFixedAssetRespVO>> getAssetPage(
            @RequestParam(value = "pageNo", defaultValue = "1") Integer pageNo,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
            @RequestParam(value = "assetName", required = false) String assetName,
            @RequestParam(value = "status", required = false) Integer status) {
        PageResult<OaFixedAssetDO> pageResult = assetService.getAssetPage(pageNo, pageSize, assetName, status);
        return success(BeanUtils.toBean(pageResult, OaFixedAssetRespVO.class));
    }
}
