package cn.iocoder.yudao.module.report.controller.app.lreport;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.report.controller.admin.lreport.vo.LreportShareInfoRespVO;
import cn.iocoder.yudao.module.report.service.lreport.LreportShareService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.annotation.security.PermitAll;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "公开接口 - LuckReport 报表分享预览")
@RestController
@RequestMapping("/report/lreport/share")
@Validated
@Slf4j
public class AppLreportShareController {

    @Resource
    private LreportShareService shareService;

    @GetMapping("/{token}")
    @Operation(summary = "获取分享报表信息（无需登录）")
    @Parameter(name = "token", description = "分享 token", required = true)
    @PermitAll
    public CommonResult<LreportShareInfoRespVO> getShareInfo(@PathVariable String token) {
        return success(shareService.getShareInfo(token));
    }

    @PostMapping("/{token}/verify")
    @Operation(summary = "验证分享密码（无需登录）")
    @Parameter(name = "token", description = "分享 token", required = true)
    @PermitAll
    public CommonResult<LreportShareInfoRespVO> verifyPassword(
            @PathVariable String token,
            @RequestParam String password) {
        return success(shareService.verifySharePassword(token, password));
    }
}
