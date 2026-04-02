package cn.iocoder.yudao.module.erp.controller.admin.stock;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.erp.dal.dataobject.stock.ErpStockTransferSuggestionDO;
import cn.iocoder.yudao.module.erp.service.stock.ErpStockTransferSuggestionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - ERP 库存调拨建议")
@RestController
@RequestMapping("/erp/stock-transfer-suggestion")
@Validated
public class ErpStockTransferSuggestionController {

    @Resource
    private ErpStockTransferSuggestionService transferSuggestionService;

    @GetMapping("/pending-list")
    @Operation(summary = "获得待处理的调拨建议列表")
    @PreAuthorize("@ss.hasPermission('erp:stock-move:query')")
    public CommonResult<List<ErpStockTransferSuggestionDO>> getPendingSuggestions() {
        return success(transferSuggestionService.getPendingSuggestions());
    }

    @PutMapping("/accept")
    @Operation(summary = "采纳调拨建议")
    @Parameter(name = "id", description = "建议编号", required = true)
    @PreAuthorize("@ss.hasPermission('erp:stock-move:create')")
    public CommonResult<Boolean> acceptSuggestion(@RequestParam("id") Long id) {
        transferSuggestionService.acceptSuggestion(id);
        return success(true);
    }

    @PutMapping("/ignore")
    @Operation(summary = "忽略调拨建议")
    @Parameter(name = "id", description = "建议编号", required = true)
    @PreAuthorize("@ss.hasPermission('erp:stock-move:update')")
    public CommonResult<Boolean> ignoreSuggestion(@RequestParam("id") Long id) {
        transferSuggestionService.ignoreSuggestion(id);
        return success(true);
    }

    @PostMapping("/generate")
    @Operation(summary = "手动触发调拨建议生成")
    @PreAuthorize("@ss.hasPermission('erp:stock-move:create')")
    public CommonResult<Boolean> generateSuggestions() {
        transferSuggestionService.generateTransferSuggestions();
        return success(true);
    }

}
