package cn.iocoder.yudao.module.databi.controller.admin.alert;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.databi.controller.admin.alert.vo.AlertLogPageReqVO;
import cn.iocoder.yudao.module.databi.controller.admin.alert.vo.AlertRulePageReqVO;
import cn.iocoder.yudao.module.databi.controller.admin.alert.vo.AlertRuleRespVO;
import cn.iocoder.yudao.module.databi.controller.admin.alert.vo.AlertRuleSaveReqVO;
import cn.iocoder.yudao.module.databi.dal.dataobject.alert.AlertLogDO;
import cn.iocoder.yudao.module.databi.dal.dataobject.alert.AlertRuleDO;
import cn.iocoder.yudao.module.databi.service.alert.AlertLogService;
import cn.iocoder.yudao.module.databi.service.alert.AlertRuleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - DataBI 数据告警")
@RestController
@RequestMapping("/databi/alert")
@Validated
public class AlertController {

    @Resource
    private AlertRuleService alertRuleService;

    @Resource
    private AlertLogService alertLogService;

    @PostMapping("/create")
    @Operation(summary = "创建告警规则")
    @PreAuthorize("@ss.hasPermission('databi:alert:create')")
    public CommonResult<Long> createAlertRule(@Valid @RequestBody AlertRuleSaveReqVO createReqVO) {
        return success(alertRuleService.createAlertRule(BeanUtils.toBean(createReqVO, AlertRuleDO.class)));
    }

    @PutMapping("/update")
    @Operation(summary = "更新告警规则")
    @PreAuthorize("@ss.hasPermission('databi:alert:update')")
    public CommonResult<Boolean> updateAlertRule(@Valid @RequestBody AlertRuleSaveReqVO updateReqVO) {
        alertRuleService.updateAlertRule(BeanUtils.toBean(updateReqVO, AlertRuleDO.class));
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除告警规则")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('databi:alert:delete')")
    public CommonResult<Boolean> deleteAlertRule(@RequestParam("id") Long id) {
        alertRuleService.deleteAlertRule(id);
        return success(true);
    }

    @GetMapping("/page")
    @Operation(summary = "获得告警规则分页")
    @PreAuthorize("@ss.hasPermission('databi:alert:query')")
    public CommonResult<PageResult<AlertRuleRespVO>> getAlertRulePage(@Valid AlertRulePageReqVO pageReqVO) {
        PageResult<AlertRuleDO> pageResult = alertRuleService.getAlertRulePage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, AlertRuleRespVO.class));
    }

    @PostMapping("/test")
    @Operation(summary = "测试告警规则")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('databi:alert:update')")
    public CommonResult<Boolean> testAlertRule(@RequestParam("id") Long id) {
        // TODO: 实现告警规则测试逻辑
        return success(true);
    }

    @GetMapping("/log/page")
    @Operation(summary = "获得告警日志分页")
    @PreAuthorize("@ss.hasPermission('databi:alert:query')")
    public CommonResult<PageResult<AlertLogDO>> getAlertLogPage(@Valid AlertLogPageReqVO pageReqVO) {
        return success(alertLogService.getPage(pageReqVO.getRuleId(), pageReqVO));
    }

}
