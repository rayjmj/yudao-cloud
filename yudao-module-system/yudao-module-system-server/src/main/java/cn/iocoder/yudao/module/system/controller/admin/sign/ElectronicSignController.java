package cn.iocoder.yudao.module.system.controller.admin.sign;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.system.dal.dataobject.sign.ElectronicSignRecordDO;
import cn.iocoder.yudao.module.system.service.sign.ElectronicSignService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 电子签章")
@RestController
@RequestMapping("/system/electronic-sign-record")
@Validated
public class ElectronicSignController {

    @Resource
    private ElectronicSignService signService;

    @PostMapping("/create")
    @Operation(summary = "创建签署记录")
    @PreAuthorize("@ss.hasPermission('system:electronic-sign-record:create')")
    public CommonResult<Long> createSignRecord(@RequestBody ElectronicSignRecordDO record) {
        return success(signService.createSignRecord(record));
    }

    @PutMapping("/update")
    @Operation(summary = "更新签署记录")
    @PreAuthorize("@ss.hasPermission('system:electronic-sign-record:update')")
    public CommonResult<Boolean> updateSignRecord(@RequestBody ElectronicSignRecordDO record) {
        signService.updateSignRecord(record);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除签署记录")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('system:electronic-sign-record:delete')")
    public CommonResult<Boolean> deleteSignRecord(@RequestParam("id") Long id) {
        signService.deleteSignRecord(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得签署记录")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('system:electronic-sign-record:query')")
    public CommonResult<ElectronicSignRecordDO> getSignRecord(@RequestParam("id") Long id) {
        return success(signService.getSignRecord(id));
    }

    @GetMapping("/get-by-biz")
    @Operation(summary = "根据业务类型和ID获得签署记录")
    @PreAuthorize("@ss.hasPermission('system:electronic-sign-record:query')")
    public CommonResult<ElectronicSignRecordDO> getSignRecordByBiz(
            @RequestParam("bizType") String bizType,
            @RequestParam("bizId") Long bizId) {
        return success(signService.getSignRecordByBiz(bizType, bizId));
    }

    @GetMapping("/page")
    @Operation(summary = "获得签署记录分页")
    @PreAuthorize("@ss.hasPermission('system:electronic-sign-record:query')")
    public CommonResult<PageResult<ElectronicSignRecordDO>> getSignRecordPage(
            PageParam pageParam,
            @RequestParam(value = "bizType", required = false) String bizType,
            @RequestParam(value = "status", required = false) Integer status) {
        return success(signService.getSignRecordPage(pageParam, bizType, status));
    }

    @PutMapping("/sign")
    @Operation(summary = "发起签署")
    @Parameter(name = "id", description = "签署记录编号", required = true)
    @PreAuthorize("@ss.hasPermission('system:electronic-sign-record:sign')")
    public CommonResult<Boolean> signDocument(@RequestParam("id") Long id,
                                              @RequestParam("userId") Long userId) {
        signService.signDocument(id, userId);
        return success(true);
    }

    @PutMapping("/complete")
    @Operation(summary = "完成签署（第三方回调）")
    @PreAuthorize("@ss.hasPermission('system:electronic-sign-record:sign')")
    public CommonResult<Boolean> completeSign(@RequestParam("id") Long id,
                                              @RequestParam(value = "signedUrl", required = false) String signedUrl) {
        signService.completeSign(id, signedUrl);
        return success(true);
    }

    @PutMapping("/cancel")
    @Operation(summary = "撤回签署")
    @Parameter(name = "id", description = "签署记录编号", required = true)
    @PreAuthorize("@ss.hasPermission('system:electronic-sign-record:cancel')")
    public CommonResult<Boolean> cancelSign(@RequestParam("id") Long id) {
        signService.cancelSign(id);
        return success(true);
    }

    @PostMapping("/create-flow")
    @Operation(summary = "创建签署流程（简化版）")
    @PreAuthorize("@ss.hasPermission('system:electronic-sign-record:create')")
    public CommonResult<Long> createSignFlow(@RequestParam("bizType") String bizType,
                                             @RequestParam("bizId") Long bizId,
                                             @RequestParam("documentUrl") String documentUrl) {
        return success(signService.createSignFlow(bizType, bizId, documentUrl));
    }
}
