package cn.iocoder.yudao.module.databi.controller.admin.folder;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.databi.controller.admin.folder.vo.FolderSaveReqVO;
import cn.iocoder.yudao.module.databi.dal.dataobject.folder.FolderDO;
import cn.iocoder.yudao.module.databi.service.folder.FolderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - DataBI 文件夹")
@RestController
@RequestMapping("/databi/folder")
@Validated
public class FolderController {

    @Resource
    private FolderService folderService;

    @PostMapping("/create")
    @Operation(summary = "创建文件夹")
    @PreAuthorize("@ss.hasPermission('databi:folder:create')")
    public CommonResult<Long> createFolder(@Valid @RequestBody FolderSaveReqVO createReqVO) {
        return success(folderService.createFolder(BeanUtils.toBean(createReqVO, FolderDO.class)));
    }

    @PutMapping("/update")
    @Operation(summary = "更新文件夹")
    @PreAuthorize("@ss.hasPermission('databi:folder:update')")
    public CommonResult<Boolean> updateFolder(@Valid @RequestBody FolderSaveReqVO updateReqVO) {
        folderService.updateFolder(BeanUtils.toBean(updateReqVO, FolderDO.class));
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除文件夹")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('databi:folder:delete')")
    public CommonResult<Boolean> deleteFolder(@RequestParam("id") Long id) {
        folderService.deleteFolder(id);
        return success(true);
    }

    @GetMapping("/tree")
    @Operation(summary = "获得文件夹树")
    @Parameter(name = "resourceType", description = "资源类型", required = true, example = "1")
    @PreAuthorize("@ss.hasPermission('databi:folder:query')")
    public CommonResult<List<Map<String, Object>>> getFolderTree(@RequestParam("resourceType") Integer resourceType) {
        return success(folderService.getTree(resourceType));
    }

}
