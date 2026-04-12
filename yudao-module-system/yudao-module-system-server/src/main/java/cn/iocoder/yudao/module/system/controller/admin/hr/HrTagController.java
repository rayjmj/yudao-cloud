package cn.iocoder.yudao.module.system.controller.admin.hr;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.system.controller.admin.hr.vo.HrTagRespVO;
import cn.iocoder.yudao.module.system.controller.admin.hr.vo.HrTagSaveReqVO;
import cn.iocoder.yudao.module.system.dal.dataobject.hr.HrTagDO;
import cn.iocoder.yudao.module.system.service.hr.HrTagService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 简历标签")
@RestController
@RequestMapping("/system/hr-tag")
public class HrTagController {

    @Resource
    private HrTagService tagService;

    @PostMapping("/create")
    @Operation(summary = "创建标签")
    @PreAuthorize("@ss.hasPermission('hr:resume-tag:create')")
    public CommonResult<Long> createTag(@Valid @RequestBody HrTagSaveReqVO createReqVO) {
        return success(tagService.createTag(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新标签")
    @PreAuthorize("@ss.hasPermission('hr:resume-tag:update')")
    public CommonResult<Boolean> updateTag(@Valid @RequestBody HrTagSaveReqVO updateReqVO) {
        tagService.updateTag(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除标签")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('hr:resume-tag:delete')")
    public CommonResult<Boolean> deleteTag(@RequestParam("id") Long id) {
        tagService.deleteTag(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得标签")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('hr:resume-tag:query')")
    public CommonResult<HrTagRespVO> getTag(@RequestParam("id") Long id) {
        HrTagDO tag = tagService.getTag(id);
        return success(BeanUtils.toBean(tag, HrTagRespVO.class));
    }

    @GetMapping("/list")
    @Operation(summary = "获得标签列表")
    @PreAuthorize("@ss.hasPermission('hr:resume-tag:query')")
    public CommonResult<List<HrTagRespVO>> getTagList() {
        List<HrTagDO> list = tagService.getTagList();
        return success(BeanUtils.toBean(list, HrTagRespVO.class));
    }

}
