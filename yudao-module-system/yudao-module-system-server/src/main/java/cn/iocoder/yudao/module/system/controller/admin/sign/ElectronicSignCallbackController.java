package cn.iocoder.yudao.module.system.controller.admin.sign;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.system.dal.dataobject.sign.ElectronicSignRecordDO;
import cn.iocoder.yudao.module.system.service.sign.ElectronicSignService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.annotation.security.PermitAll;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

/**
 * 电子签章第三方回调 Controller
 *
 * 接收 e签宝/法大大/上上签 等第三方平台的签署结果通知
 * 此接口不需要鉴权，由第三方平台直接调用
 */
@Tag(name = "管理后台 - 电子签章回调")
@RestController
@RequestMapping("/system/electronic-sign/callback")
@Validated
@Slf4j
public class ElectronicSignCallbackController {

    @Resource
    private ElectronicSignService signService;

    private static final ObjectMapper JSON_MAPPER = new ObjectMapper();

    /**
     * e签宝回调
     *
     * e签宝签署完成后，会 POST 通知签署结果
     * 标准回调字段：flowId, flowStatus, signedFileUrl, etc.
     */
    @PostMapping("/esign")
    @Operation(summary = "e签宝签署结果回调")
    @PermitAll
    public CommonResult<Boolean> esignCallback(@RequestBody String body) {
        log.info("[esignCallback] 收到 e签宝回调: {}", body);
        try {
            JsonNode json = JSON_MAPPER.readTree(body);
            String flowId = json.has("flowId") ? json.get("flowId").asText() : null;
            int flowStatus = json.has("flowStatus") ? json.get("flowStatus").asInt() : -1;
            String signedFileUrl = json.has("signedFileUrl") ? json.get("signedFileUrl").asText() : null;

            if (flowId == null) {
                log.warn("[esignCallback] 缺少 flowId，忽略回调");
                return success(false);
            }

            // 通过 flowId 查找签署记录
            ElectronicSignRecordDO record = signService.getSignRecordByFlowId(flowId);
            if (record == null) {
                log.warn("[esignCallback] 未找到签署记录，flowId={}", flowId);
                return success(false);
            }

            // e签宝 flowStatus: 2=已完成, 3=已拒签, 5=已过期, 7=已撤回
            if (flowStatus == 2) {
                signService.completeSign(record.getId(), signedFileUrl);
            } else if (flowStatus == 3 || flowStatus == 5) {
                signService.rejectSign(record.getId());
            } else if (flowStatus == 7) {
                signService.cancelSign(record.getId());
            }
            return success(true);
        } catch (Exception e) {
            log.error("[esignCallback] 处理 e签宝回调异常", e);
            return success(false);
        }
    }

    /**
     * 法大大回调
     */
    @PostMapping("/fadada")
    @Operation(summary = "法大大签署结果回调")
    @PermitAll
    public CommonResult<Boolean> fadadaCallback(@RequestBody String body) {
        log.info("[fadadaCallback] 收到法大大回调: {}", body);
        try {
            JsonNode json = JSON_MAPPER.readTree(body);
            String transactionId = json.has("transaction_id") ? json.get("transaction_id").asText() : null;
            String status = json.has("status") ? json.get("status").asText() : null;
            String downloadUrl = json.has("download_url") ? json.get("download_url").asText() : null;

            if (transactionId == null) {
                log.warn("[fadadaCallback] 缺少 transaction_id，忽略回调");
                return success(false);
            }

            ElectronicSignRecordDO record = signService.getSignRecordByFlowId(transactionId);
            if (record == null) {
                log.warn("[fadadaCallback] 未找到签署记录，flowId={}", transactionId);
                return success(false);
            }

            // 法大大 status: 2=签署完成, 4=签署拒绝, 5=签署已过期
            if ("2".equals(status)) {
                signService.completeSign(record.getId(), downloadUrl);
            } else if ("4".equals(status) || "5".equals(status)) {
                signService.rejectSign(record.getId());
            }
            return success(true);
        } catch (Exception e) {
            log.error("[fadadaCallback] 处理法大大回调异常", e);
            return success(false);
        }
    }

    /**
     * 通用回调（适用于上上签或其他平台）
     *
     * 标准参数：flowId, status (completed/rejected/canceled), signedUrl
     */
    @PostMapping("/generic")
    @Operation(summary = "通用签署结果回调")
    @PermitAll
    public CommonResult<Boolean> genericCallback(
            @RequestParam("flowId") String flowId,
            @RequestParam("status") String status,
            @RequestParam(value = "signedUrl", required = false) String signedUrl) {
        log.info("[genericCallback] flowId={}, status={}, signedUrl={}", flowId, status, signedUrl);

        ElectronicSignRecordDO record = signService.getSignRecordByFlowId(flowId);
        if (record == null) {
            log.warn("[genericCallback] 未找到签署记录，flowId={}", flowId);
            return success(false);
        }

        switch (status) {
            case "completed":
                signService.completeSign(record.getId(), signedUrl);
                break;
            case "rejected":
                signService.rejectSign(record.getId());
                break;
            case "canceled":
                signService.cancelSign(record.getId());
                break;
            default:
                log.warn("[genericCallback] 未知状态: {}", status);
        }
        return success(true);
    }

}
