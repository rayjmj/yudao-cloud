package cn.iocoder.yudao.module.system.api.sign;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.system.api.sign.dto.ElectronicSignRecordRespDTO;
import cn.iocoder.yudao.module.system.enums.ApiConstants;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = ApiConstants.NAME)
@Tag(name = "RPC 服务 - 电子签章")
public interface ElectronicSignApi {

    String PREFIX = ApiConstants.PREFIX + "/electronic-sign";

    @PostMapping(PREFIX + "/create-flow")
    @Operation(summary = "创建签署流程")
    @Parameters({
            @Parameter(name = "bizType", description = "业务类型", required = true),
            @Parameter(name = "bizId", description = "业务ID", required = true),
            @Parameter(name = "documentUrl", description = "待签文件URL", required = true)
    })
    CommonResult<Long> createSignFlow(@RequestParam("bizType") String bizType,
                                      @RequestParam("bizId") Long bizId,
                                      @RequestParam("documentUrl") String documentUrl);

    @PutMapping(PREFIX + "/complete")
    @Operation(summary = "完成签署")
    @Parameters({
            @Parameter(name = "id", description = "签署记录编号", required = true),
            @Parameter(name = "signedUrl", description = "签署完成文件URL")
    })
    CommonResult<Boolean> completeSign(@RequestParam("id") Long id,
                                       @RequestParam(value = "signedUrl", required = false) String signedUrl);

    @GetMapping(PREFIX + "/get-by-biz")
    @Operation(summary = "根据业务类型和ID获得签署记录")
    @Parameters({
            @Parameter(name = "bizType", description = "业务类型", required = true),
            @Parameter(name = "bizId", description = "业务ID", required = true)
    })
    CommonResult<ElectronicSignRecordRespDTO> getSignRecordByBiz(@RequestParam("bizType") String bizType,
                                                                  @RequestParam("bizId") Long bizId);

}
