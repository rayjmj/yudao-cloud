package cn.iocoder.yudao.module.databi.controller.admin.share;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.databi.controller.admin.share.vo.ShareAccessReqVO;
import cn.iocoder.yudao.module.databi.controller.admin.share.vo.ShareLinkRespVO;
import cn.iocoder.yudao.module.databi.controller.admin.share.vo.ShareLinkSaveReqVO;
import cn.iocoder.yudao.module.databi.dal.dataobject.share.ShareLinkDO;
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
import java.util.Map;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - DataBI 分享链接")
@RestController
@RequestMapping("/databi/share")
@Validated
public class ShareController {

    @Resource
    private ShareService shareService;

    @PostMapping("/create")
    @Operation(summary = "创建分享链接")
    @PreAuthorize("@ss.hasPermission('databi:share:create')")
    public CommonResult<Long> createShareLink(@Valid @RequestBody ShareLinkSaveReqVO createReqVO) {
        return success(shareService.createShareLink(BeanUtils.toBean(createReqVO, ShareLinkDO.class)));
    }

    @PutMapping("/update")
    @Operation(summary = "更新分享链接")
    @PreAuthorize("@ss.hasPermission('databi:share:update')")
    public CommonResult<Boolean> updateShareLink(@Valid @RequestBody ShareLinkSaveReqVO updateReqVO) {
        shareService.updateShareLink(BeanUtils.toBean(updateReqVO, ShareLinkDO.class));
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除分享链接")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('databi:share:delete')")
    public CommonResult<Boolean> deleteShareLink(@RequestParam("id") Long id) {
        shareService.deleteShareLink(id);
        return success(true);
    }

    @GetMapping("/list")
    @Operation(summary = "获得分享链接列表")
    @Parameters({
            @Parameter(name = "resourceType", description = "资源类型", required = true, example = "1"),
            @Parameter(name = "resourceId", description = "资源编号", required = true, example = "1024")
    })
    @PreAuthorize("@ss.hasPermission('databi:share:query')")
    public CommonResult<List<ShareLinkRespVO>> getShareLinkList(@RequestParam("resourceType") Integer resourceType,
                                                                @RequestParam("resourceId") Long resourceId) {
        List<ShareLinkDO> list = shareService.getShareLinkList(resourceType, resourceId);
        return success(BeanUtils.toBean(list, ShareLinkRespVO.class));
    }

    @PostMapping("/public/access")
    @Operation(summary = "公开访问分享内容")
    public CommonResult<Map<String, Object>> publicAccess(@Valid @RequestBody ShareAccessReqVO reqVO) {
        return success(shareService.publicAccess(reqVO.getToken(), reqVO.getPassword()));
    }

}
