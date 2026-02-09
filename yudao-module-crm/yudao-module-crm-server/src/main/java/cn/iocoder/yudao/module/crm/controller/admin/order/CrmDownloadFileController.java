package cn.iocoder.yudao.module.crm.controller.admin.order;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.crm.controller.admin.order.vo.download.CrmDownloadFilePageReqVO;
import cn.iocoder.yudao.module.crm.controller.admin.order.vo.download.CrmDownloadFileRespVO;
import cn.iocoder.yudao.module.crm.dal.dataobject.order.CrmDownloadFileDO;
import cn.iocoder.yudao.module.crm.service.order.CrmDownloadFileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - CRM 下载中心")
@RestController
@RequestMapping("/crm/download-file")
@Validated
public class CrmDownloadFileController {

    @Resource
    private CrmDownloadFileService downloadFileService;

    @GetMapping("/get")
    @Operation(summary = "获得下载文件")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('crm:download-file:query')")
    public CommonResult<CrmDownloadFileRespVO> getDownloadFile(@RequestParam("id") Long id) {
        CrmDownloadFileDO downloadFile = downloadFileService.getDownloadFile(id);
        return success(BeanUtils.toBean(downloadFile, CrmDownloadFileRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得下载文件分页")
    @PreAuthorize("@ss.hasPermission('crm:download-file:query')")
    public CommonResult<PageResult<CrmDownloadFileRespVO>> getDownloadFilePage(@Valid CrmDownloadFilePageReqVO pageReqVO) {
        PageResult<CrmDownloadFileDO> pageResult = downloadFileService.getDownloadFilePage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, CrmDownloadFileRespVO.class));
    }

    @PutMapping("/increment-download-count")
    @Operation(summary = "增加下载次数")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('crm:download-file:query')")
    public CommonResult<Boolean> incrementDownloadCount(@RequestParam("id") Long id) {
        downloadFileService.incrementDownloadCount(id);
        return success(true);
    }

}
