package cn.iocoder.yudao.module.infra.controller.admin.cloud;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils;
import cn.iocoder.yudao.module.infra.controller.admin.cloud.vo.transfer.CloudTransferRecordCreateReqVO;
import cn.iocoder.yudao.module.infra.controller.admin.cloud.vo.transfer.CloudTransferRecordPageReqVO;
import cn.iocoder.yudao.module.infra.controller.admin.cloud.vo.transfer.CloudTransferRecordRespVO;
import cn.iocoder.yudao.module.infra.dal.dataobject.cloud.CloudTransferRecordDO;
import cn.iocoder.yudao.module.infra.service.cloud.CloudTransferRecordService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 云盘传输记录")
@RestController
@RequestMapping("/infra/cloud/transfer-record")
@Validated
public class CloudTransferRecordController {

    @Resource
    private CloudTransferRecordService transferRecordService;

    @PostMapping("/create")
    @Operation(summary = "创建传输记录")
    @PreAuthorize("@ss.hasPermission('infra:cloud:file:query')")
    public CommonResult<Long> createTransferRecord(@Valid @RequestBody CloudTransferRecordCreateReqVO createReqVO) {
        return success(transferRecordService.createTransferRecord(createReqVO));
    }

    @GetMapping("/my-page")
    @Operation(summary = "获得当前用户的传输记录分页")
    @PreAuthorize("@ss.hasPermission('infra:cloud:file:query')")
    public CommonResult<PageResult<CloudTransferRecordRespVO>> getTransferRecordMyPage(
            @Valid CloudTransferRecordPageReqVO pageReqVO) {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        PageResult<CloudTransferRecordDO> pageResult = transferRecordService.getTransferRecordPage(pageReqVO, userId);
        return success(BeanUtils.toBean(pageResult, CloudTransferRecordRespVO.class));
    }

    @DeleteMapping("/clear")
    @Operation(summary = "清空当前用户的传输记录")
    @Parameter(name = "type", description = "传输类型：1-下载 2-上传（不传=全部清空）")
    @PreAuthorize("@ss.hasPermission('infra:cloud:file:query')")
    public CommonResult<Boolean> clearTransferRecords(
            @RequestParam(value = "type", required = false) Integer type) {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        transferRecordService.clearTransferRecords(userId, type);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除指定传输记录")
    @Parameter(name = "ids", description = "记录编号列表", required = true)
    @PreAuthorize("@ss.hasPermission('infra:cloud:file:query')")
    public CommonResult<Boolean> deleteTransferRecords(
            @RequestParam("ids") List<Long> ids) {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        transferRecordService.deleteTransferRecords(userId, ids);
        return success(true);
    }

}
