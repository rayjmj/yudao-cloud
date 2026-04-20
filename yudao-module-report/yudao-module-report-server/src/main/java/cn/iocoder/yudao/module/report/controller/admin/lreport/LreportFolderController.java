package cn.iocoder.yudao.module.report.controller.admin.lreport;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.report.dal.dataobject.lreport.LreportFolderDO;
import cn.iocoder.yudao.module.report.dal.dataobject.lreport.LreportTemplateDO;
import cn.iocoder.yudao.module.report.dal.mysql.lreport.LreportFolderMapper;
import cn.iocoder.yudao.module.report.dal.mysql.lreport.LreportTemplateMapper;
import com.luck.report.core.exception.ReportException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - LuckReport 报表文件夹")
@RestController
@RequestMapping("/report/lreport/folder")
@Validated
@Slf4j
public class LreportFolderController {

    @Resource(name = "lreportFolderMapper") private LreportFolderMapper folderMapper;
    @Resource(name = "lreportTemplateMapper") private LreportTemplateMapper templateMapper;

    @GetMapping("/list")
    @Operation(summary = "获取所有文件夹（树形结构由前端组装）")
    @PreAuthorize("@ss.hasPermission('databi:lreport:query')")
    public CommonResult<List<LreportFolderDO>> list() {
        return success(folderMapper.selectAll());
    }

    @PostMapping
    @Operation(summary = "新建文件夹")
    @PreAuthorize("@ss.hasPermission('databi:lreport:design')")
    public CommonResult<LreportFolderDO> create(@RequestBody LreportFolderDO folder) {
        folder.setId(null);
        if (folder.getParentId() == null) folder.setParentId(0L);
        if (folder.getSort() == null) folder.setSort(0);
        folderMapper.insert(folder);
        return success(folder);
    }

    @PutMapping("/{id}")
    @Operation(summary = "重命名文件夹")
    @Parameter(name = "id", description = "文件夹ID", required = true)
    @PreAuthorize("@ss.hasPermission('databi:lreport:design')")
    public CommonResult<Boolean> rename(@PathVariable Long id, @RequestParam String name) {
        LreportFolderDO folder = folderMapper.selectById(id);
        if (folder == null) throw new ReportException("文件夹不存在");
        folder.setName(name);
        folderMapper.updateById(folder);
        return success(true);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除文件夹（文件夹内报表移至根目录）")
    @Parameter(name = "id", description = "文件夹ID", required = true)
    @PreAuthorize("@ss.hasPermission('databi:lreport:design')")
    public CommonResult<Boolean> delete(@PathVariable Long id) {
        // 将该文件夹内报表移至根目录
        templateMapper.selectList(null).stream()
            .filter(t -> id.equals(t.getFolderId()))
            .forEach(t -> { t.setFolderId(null); templateMapper.updateById(t); });
        folderMapper.deleteById(id);
        return success(true);
    }

    @PutMapping("/move-report/{templateId}")
    @Operation(summary = "将报表移入文件夹（folderId=null 表示移至根目录）")
    @PreAuthorize("@ss.hasPermission('databi:lreport:design')")
    public CommonResult<Boolean> moveReport(
            @PathVariable Long templateId,
            @RequestParam(required = false) Long folderId) {
        LreportTemplateDO template = templateMapper.selectById(templateId);
        if (template == null) throw new ReportException("报表不存在");
        template.setFolderId(folderId);
        templateMapper.updateById(template);
        return success(true);
    }
}
