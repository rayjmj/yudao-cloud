package cn.iocoder.yudao.module.bpm.controller.admin.attendance;

import cn.iocoder.yudao.module.bpm.service.attendance.BpmAttendanceMachineAdapterService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.annotation.security.PermitAll;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.io.BufferedReader;
import java.io.IOException;

/**
 * 中控智慧（ZKTeco）ADMS 协议适配器
 *
 * <p>ADMS（Automatic Data Master Server）是中控考勤机的标准云推送协议。
 * 考勤机配置服务端地址后，会定时向此接口推送打卡数据和心跳。</p>
 *
 * <h3>中控设备端配置方式：</h3>
 * <ol>
 *   <li>在设备上进入「通讯设置」→「云服务器设置」</li>
 *   <li>服务器地址填：http://你的域名/attendance/adms/cdata</li>
 *   <li>启用推送功能</li>
 * </ol>
 *
 * <h3>ADMS 协议交互流程：</h3>
 * <ol>
 *   <li>设备上电后发送 GET /cdata?SN=xxx&options=all 进行握手</li>
 *   <li>服务端返回指令（如 GET ATTLOG、CHECK）</li>
 *   <li>设备根据指令推送考勤记录（POST body 为制表符分隔的文本）</li>
 *   <li>设备定时发送心跳保持在线</li>
 * </ol>
 *
 * <h3>支持的 ADMS 协议设备（对齐企业微信 67+ 款）：</h3>
 * <ul>
 *   <li><b>ZKTeco 熵基（10款）</b>：K28/K40/K50、MB10-VL/MB20-VL、SpeedFace-V5L/H5、ProFace X、uFace 202/402、iClock 560/990</li>
 *   <li><b>得力 Deli（19款）</b>：D1/D2/D3/D5（人脸）、E1/E2/E3（指纹+人脸）、T1/T2/T5（考勤门禁一体）等，部分型号支持 ADMS</li>
 *   <li><b>天敏 10moons（3款）</b>：DK39/DK66/FK50，支持 ADMS 协议</li>
 *   <li><b>科密 Comet（2款）</b>：DF80/DF200，兼容 ADMS 协议</li>
 *   <li><b>浩顺 Hysoon（2款）</b>：F19/F60，兼容 ADMS 协议</li>
 *   <li>其他支持 ADMS（中控 Push）协议的 OEM/兼容设备</li>
 * </ul>
 */
@Tag(name = "考勤机 - 中控 ADMS 协议接口")
@RestController
@RequestMapping("/attendance/adms")
@Validated
@Slf4j
public class BpmAttendanceMachineAdmsController {

    @Resource
    private BpmAttendanceMachineAdapterService adapterService;

    /**
     * ADMS 协议核心入口 - 同时处理 GET（握手/指令获取）和 POST（数据推送）
     *
     * GET 请求参数示例：
     *   /cdata?SN=XXXX&options=all&pushver=2.4.1&language=83
     *
     * POST 请求参数示例：
     *   /cdata?SN=XXXX&table=ATTLOG&Stamp=0
     *   Body 内容（制表符分隔）：
     *   1\t2026-02-07 09:00:00\t1\t15\t0\t1\t0
     *   解释：PIN\t打卡时间\t验证方式\tINOUT状态\tworkcode\treserved1\treserved2
     */
    @RequestMapping(value = "/cdata", method = {RequestMethod.GET, RequestMethod.POST})
    @PermitAll
    @Operation(summary = "中控 ADMS 协议数据交互入口")
    public String handleCdata(
            @RequestParam(value = "SN", required = false) String serialNumber,
            @RequestParam(value = "options", required = false) String options,
            @RequestParam(value = "table", required = false) String table,
            @RequestParam(value = "Stamp", required = false) String stamp,
            @RequestParam(value = "pushver", required = false) String pushVer,
            HttpServletRequest request,
            HttpServletResponse response) {

        String method = request.getMethod();
        log.info("[ADMS] {} SN={} options={} table={} stamp={}", method, serialNumber, options, table, stamp);

        if (serialNumber == null || serialNumber.isEmpty()) {
            response.setStatus(400);
            return "ERR: Missing SN";
        }

        try {
            // ── GET 请求：设备握手 / 获取指令 ──
            if ("GET".equalsIgnoreCase(method)) {
                return handleAdmsGet(serialNumber, options, table, stamp);
            }

            // ── POST 请求：设备推送数据 ──
            if ("POST".equalsIgnoreCase(method)) {
                String body = readRequestBody(request);
                return handleAdmsPost(serialNumber, table, stamp, body);
            }
        } catch (Exception e) {
            log.error("[ADMS] 处理异常 SN={}", serialNumber, e);
            response.setStatus(500);
            return "ERR: " + e.getMessage();
        }

        return "OK";
    }

    /**
     * GET 处理：设备首次连接握手、获取指令
     */
    private String handleAdmsGet(String sn, String options, String table, String stamp) {
        // 设备首次连接（options=all）：返回指令让设备推送考勤记录
        if ("all".equals(options)) {
            log.info("[ADMS] 设备握手 SN={}", sn);
            // 更新设备心跳
            adapterService.onDeviceHeartbeat(sn, "adms");
            // 返回指令：请求设备上传考勤记录
            // GET ATTLOG FROM 0 - 表示获取所有考勤记录
            // CHECK - 心跳检查
            return "GET ATTLOG FROM " + (stamp != null ? stamp : "0") + "\r\n";
        }

        // 设备请求获取更多指令
        if ("ATTLOG".equals(table)) {
            // 告诉设备继续发送考勤记录
            return "OK";
        }

        // 心跳
        adapterService.onDeviceHeartbeat(sn, "adms");
        return "OK";
    }

    /**
     * POST 处理：接收考勤机推送的打卡数据
     *
     * ATTLOG 格式（制表符分隔，每行一条记录）：
     * PIN\tTIMESTAMP\tSTATUS\tVERIFY\tWORKCODE\tRESERVED1\tRESERVED2
     *
     * 字段说明：
     * - PIN: 用户在设备上的编号（通常对应工号）
     * - TIMESTAMP: 打卡时间 yyyy-MM-dd HH:mm:ss
     * - STATUS: 考勤状态（0=Check-In, 1=Check-Out, 2=Break-Out, 3=Break-In, 4=OT-In, 5=OT-Out）
     * - VERIFY: 验证方式（1=指纹, 2=刷卡, 15=人脸）
     * - WORKCODE: 工作代码
     */
    private String handleAdmsPost(String sn, String table, String stamp, String body) {
        if ("ATTLOG".equals(table)) {
            log.info("[ADMS] 收到考勤记录 SN={}, 数据长度={}", sn, body != null ? body.length() : 0);
            if (body != null && !body.trim().isEmpty()) {
                int result = adapterService.processZktecoAttlog(sn, body);
                log.info("[ADMS] 处理考勤记录 SN={}, 成功条数={}", sn, result);
            }
            return "OK";
        }

        if ("OPERLOG".equals(table)) {
            // 操作日志（如用户登记指纹/人脸），暂时只记录日志
            log.info("[ADMS] 收到操作日志 SN={}", sn);
            return "OK";
        }

        // 其他类型数据
        log.info("[ADMS] 收到未知类型数据 SN={} table={}", sn, table);
        return "OK";
    }

    /**
     * 读取 HTTP 请求体
     */
    private String readRequestBody(HttpServletRequest request) throws IOException {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = request.getReader()) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (sb.length() > 0) sb.append("\n");
                sb.append(line);
            }
        }
        return sb.toString();
    }

    /**
     * 设备首次注册接口（可选）- 部分中控设备支持
     */
    @GetMapping("/getrequest")
    @PermitAll
    @Operation(summary = "中控设备初始化请求")
    public String getRequest(@RequestParam(value = "SN", required = false) String serialNumber) {
        log.info("[ADMS] 设备初始化请求 SN={}", serialNumber);
        if (serialNumber != null) {
            adapterService.onDeviceHeartbeat(serialNumber, "adms");
        }
        return "OK";
    }

    /**
     * 设备信息上报接口
     */
    @PostMapping("/devicecmd")
    @PermitAll
    @Operation(summary = "中控设备指令响应")
    public String deviceCmd(
            @RequestParam(value = "SN", required = false) String serialNumber,
            HttpServletRequest request) {
        log.info("[ADMS] 设备指令响应 SN={}", serialNumber);
        return "OK";
    }

}
