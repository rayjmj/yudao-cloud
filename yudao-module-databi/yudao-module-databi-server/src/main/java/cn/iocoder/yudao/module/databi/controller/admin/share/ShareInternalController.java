package cn.iocoder.yudao.module.databi.controller.admin.share;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.databi.controller.admin.share.vo.ShareInternalSaveReqVO;
import cn.iocoder.yudao.module.databi.dal.dataobject.share.ShareInternalDO;
import cn.iocoder.yudao.module.databi.service.share.ShareService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - DataBI 内部分享")
@RestController
@RequestMapping("/databi/share-internal")
@Validated
public class ShareInternalController {

    @Resource
    private ShareService shareService;

    @PostMapping("/save-batch")
    @Operation(summary = "批量保存内部分享")
    @PreAuthorize("@ss.hasPermission('databi:share:create')")
    public CommonResult<Boolean> saveInternalShareBatch(@Valid @RequestBody List<ShareInternalSaveReqVO> reqVOs) {
        shareService.saveInternalShareBatch(BeanUtils.toBean(reqVOs, ShareInternalDO.class));
        return success(true);
    }

    @GetMapping("/list")
    @Operation(summary = "获得内部分享列表")
    @Parameters({
            @Parameter(name = "resourceType", description = "资源类型", required = true, example = "1"),
            @Parameter(name = "resourceId", description = "资源编号", required = true, example = "1024")
    })
    @PreAuthorize("@ss.hasPermission('databi:share:query')")
    public CommonResult<List<ShareInternalDO>> getInternalShareList(@RequestParam("resourceType") Integer resourceType,
                                                                    @RequestParam("resourceId") Long resourceId) {
        return success(shareService.getInternalShares(resourceType, resourceId));
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除内部分享")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('databi:share:delete')")
    public CommonResult<Boolean> deleteInternalShare(@RequestParam("id") Long id) {
        shareService.deleteInternalShare(id);
        return success(true);
    }

}
