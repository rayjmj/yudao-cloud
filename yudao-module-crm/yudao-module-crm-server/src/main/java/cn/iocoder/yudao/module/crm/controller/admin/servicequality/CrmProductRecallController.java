package cn.iocoder.yudao.module.crm.controller.admin.servicequality;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.crm.controller.admin.servicequality.vo.ServiceProductRecallPageReqVO;
import cn.iocoder.yudao.module.crm.controller.admin.servicequality.vo.ServiceProductRecallRespVO;
import cn.iocoder.yudao.module.crm.controller.admin.servicequality.vo.ServiceProductRecallSaveReqVO;
import cn.iocoder.yudao.module.crm.dal.dataobject.servicequality.ServiceProductRecallDO;
import cn.iocoder.yudao.module.crm.service.servicequality.ServiceProductRecallService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 产品召回")
@RestController
@RequestMapping("/crm/product-recall")
public class CrmProductRecallController {

    @Resource
    private ServiceProductRecallService recallService;

    @PostMapping("/create")
    @Operation(summary = "创建产品召回")
    @PreAuthorize("@ss.hasPermission('crm:product-recall:create')")
    public CommonResult<Long> createRecall(@Valid @RequestBody ServiceProductRecallSaveReqVO createReqVO) {
        return success(recallService.createRecall(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新产品召回")
    @PreAuthorize("@ss.hasPermission('crm:product-recall:update')")
    public CommonResult<Boolean> updateRecall(@Valid @RequestBody ServiceProductRecallSaveReqVO updateReqVO) {
        recallService.updateRecall(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除产品召回")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('crm:product-recall:delete')")
    public CommonResult<Boolean> deleteRecall(@RequestParam("id") Long id) {
        recallService.deleteRecall(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得产品召回")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('crm:product-recall:query')")
    public CommonResult<ServiceProductRecallRespVO> getRecall(@RequestParam("id") Long id) {
        ServiceProductRecallDO recall = recallService.getRecall(id);
        return success(BeanUtils.toBean(recall, ServiceProductRecallRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得产品召回分页")
    @PreAuthorize("@ss.hasPermission('crm:product-recall:query')")
    public CommonResult<PageResult<ServiceProductRecallRespVO>> getRecallPage(@Valid ServiceProductRecallPageReqVO pageReqVO) {
        PageResult<ServiceProductRecallDO> pageResult = recallService.getRecallPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, ServiceProductRecallRespVO.class));
    }

}
