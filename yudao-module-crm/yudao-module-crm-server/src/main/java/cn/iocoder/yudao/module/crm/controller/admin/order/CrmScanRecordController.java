package cn.iocoder.yudao.module.crm.controller.admin.order;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.crm.controller.admin.order.vo.scan.CrmScanRecordPageReqVO;
import cn.iocoder.yudao.module.crm.controller.admin.order.vo.scan.CrmScanRecordRespVO;
import cn.iocoder.yudao.module.crm.dal.dataobject.order.CrmScanRecordDO;
import cn.iocoder.yudao.module.crm.service.order.CrmScanRecordService;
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

@Tag(name = "管理后台 - CRM 扫码记录")
@RestController
@RequestMapping("/crm/scan-record")
@Validated
public class CrmScanRecordController {

    @Resource
    private CrmScanRecordService scanRecordService;

    @GetMapping("/get")
    @Operation(summary = "获得扫码记录")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('crm:scan-record:query')")
    public CommonResult<CrmScanRecordRespVO> getScanRecord(@RequestParam("id") Long id) {
        CrmScanRecordDO scanRecord = scanRecordService.getScanRecord(id);
        return success(BeanUtils.toBean(scanRecord, CrmScanRecordRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得扫码记录分页")
    @PreAuthorize("@ss.hasPermission('crm:scan-record:query')")
    public CommonResult<PageResult<CrmScanRecordRespVO>> getScanRecordPage(@Valid CrmScanRecordPageReqVO pageReqVO) {
        PageResult<CrmScanRecordDO> pageResult = scanRecordService.getScanRecordPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, CrmScanRecordRespVO.class));
    }

    @GetMapping("/list-by-product-id")
    @Operation(summary = "获得产品的扫码记录列表")
    @Parameter(name = "productId", description = "产品编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('crm:scan-record:query')")
    public CommonResult<List<CrmScanRecordRespVO>> getScanRecordListByProductId(@RequestParam("productId") Long productId) {
        List<CrmScanRecordDO> list = scanRecordService.getScanRecordListByProductId(productId);
        return success(BeanUtils.toBean(list, CrmScanRecordRespVO.class));
    }

}
