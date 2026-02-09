package cn.iocoder.yudao.module.bpm.controller.admin.attendance;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.bpm.service.attendance.BpmAttendanceMachineAdapterService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.annotation.security.PermitAll;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.io.BufferedReader;
import java.io.IOException;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

/**
 * 考勤机通用 Webhook 回调接口
 *
 * <p>支持海康威视、大华、以及其他支持 HTTP Webhook 的考勤/门禁设备。</p>
 *
 * <h3>海康威视设备配置方式：</h3>
 * <ol>
 *   <li>登录设备 Web 管理页面（默认 http://设备IP）</li>
 *   <li>进入「网络」→「高级配置」→「HTTP 监听」</li>
 *   <li>监听地址填：http://你的域名/attendance/webhook/{设备序列号}</li>
 *   <li>勾选「门禁事件」和「考勤事件」</li>
 * </ol>
 *
 * <h3>大华设备配置方式：</h3>
 * <ol>
 *   <li>登录设备 Web 管理页面</li>
 *   <li>进入「网络设置」→「报警中心」→「HTTP 报警」</li>
 *   <li>报警地址填：http://你的域名/attendance/webhook/{设备序列号}</li>
 *   <li>勾选「门禁事件」</li>
 * </ol>
 *
 * <h3>支持的 Webhook 设备（对齐企业微信 67+ 款）：</h3>
 * <ul>
 *   <li><b>海康威视（8款）</b>：DS-K1T671M/MF（人脸）、DS-K1T341AM（指纹+人脸）、DS-K1A802MF（门禁考勤一体）等</li>
 *   <li><b>大华股份（8款）</b>：ASI7214Y（人脸）、ASI7213Y-V3（人脸+指纹）、ASC2202A-D（门禁控制器）等</li>
 *   <li><b>得力 Deli（19款）</b>：D系列/E系列/T系列，HTTP 回调推送事件</li>
 *   <li><b>宇泛 UNIUBI（5款）</b>：UF系列人脸门禁一体机，HTTP 回调推送</li>
 *   <li><b>安威士 ANVIZ（5款）</b>：FacePass/FaceDeep 系列，HTTP Webhook 推送</li>
 *   <li><b>宇视科技 Uniview（4款）</b>：HMS系列门禁一体机，HTTP 事件推送</li>
 *   <li><b>应人 PRESP（1款）</b>：HTTP Webhook 推送</li>
 *   <li>其他支持 HTTP 回调/Webhook 的智能门禁/考勤设备</li>
 * </ul>
 */
@Tag(name = "考勤机 - Webhook 回调接口")
@RestController
@RequestMapping("/attendance/webhook")
@Validated
@Slf4j
public class BpmAttendanceMachineWebhookController {

    @Resource
    private BpmAttendanceMachineAdapterService adapterService;

    /**
     * 通用 Webhook 回调入口
     * URL 格式：/attendance/webhook/{serialNumber}
     *
     * 设备将事件 POST 到此地址，系统根据设备品牌自动选择解析方式
     */
    @PostMapping("/{serialNumber}")
    @PermitAll
    @Operation(summary = "考勤机 Webhook 回调（海康/大华/通用）")
    public CommonResult<Boolean> onWebhook(
            @PathVariable("serialNumber") String serialNumber,
            @RequestParam(value = "eventType", required = false, defaultValue = "attendance") String eventType,
            HttpServletRequest request) {

        String body = readBody(request);
        log.info("[Webhook] 收到回调 SN={} eventType={} bodyLen={}", serialNumber, eventType, body.length());

        int count = adapterService.processWebhookEvent(serialNumber, eventType, body);
        log.info("[Webhook] 处理结果 SN={} 成功条数={}", serialNumber, count);

        return success(true);
    }

    /**
     * Webhook 心跳/验证接口
     * 部分设备在配置 Webhook 时会先发 GET 请求验证连通性
     */
    @GetMapping("/{serialNumber}")
    @PermitAll
    @Operation(summary = "Webhook 连通性验证")
    public CommonResult<Boolean> verifyWebhook(@PathVariable("serialNumber") String serialNumber) {
        log.info("[Webhook] 连通性验证 SN={}", serialNumber);
        adapterService.onDeviceHeartbeat(serialNumber, "webhook");
        return success(true);
    }

    private String readBody(HttpServletRequest request) {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = request.getReader()) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (sb.length() > 0) sb.append("\n");
                sb.append(line);
            }
        } catch (IOException e) {
            log.error("[Webhook] 读取请求体失败", e);
        }
        return sb.toString();
    }

}
