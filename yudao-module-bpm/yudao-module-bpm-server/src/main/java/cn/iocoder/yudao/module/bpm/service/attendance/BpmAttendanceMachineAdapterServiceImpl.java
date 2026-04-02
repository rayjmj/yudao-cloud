package cn.iocoder.yudao.module.bpm.service.attendance;

import cn.iocoder.yudao.module.bpm.dal.dataobject.attendance.BpmAttendanceMachineDO;
import cn.iocoder.yudao.module.bpm.dal.dataobject.attendance.BpmAttendanceRecordDO;
import cn.iocoder.yudao.module.bpm.dal.mysql.attendance.BpmAttendanceMachineMapper;
import cn.iocoder.yudao.module.bpm.dal.mysql.attendance.BpmAttendanceRecordMapper;
import cn.iocoder.yudao.module.system.api.user.AdminUserApi;
import cn.iocoder.yudao.module.system.api.user.dto.AdminUserRespDTO;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * 考勤机协议适配器 Service 实现
 *
 * 核心能力：将不同品牌/协议的打卡数据统一转换为系统标准的 BpmAttendanceRecordDO
 */
@Service
@Validated
@Slf4j
public class BpmAttendanceMachineAdapterServiceImpl implements BpmAttendanceMachineAdapterService {

    @Resource
    private BpmAttendanceMachineMapper machineMapper;

    @Resource
    private BpmAttendanceRecordMapper attendanceRecordMapper;

    @Resource
    private AdminUserApi adminUserApi;

    private static final DateTimeFormatter DATETIME_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final ObjectMapper JSON_MAPPER = new ObjectMapper();

    // ===================== 中控 ZKTeco ADMS 协议处理 =====================

    /**
     * 处理中控 ATTLOG 格式数据
     *
     * 格式：每行一条记录，字段用制表符(\t)分隔
     * PIN\tTIMESTAMP\tSTATUS\tVERIFY\tWORKCODE\tRESERVED1\tRESERVED2
     *
     * STATUS 对照表（中控标准定义）：
     *   0 = Check-In（上班签到）   → 系统 type=1
     *   1 = Check-Out（下班签退）  → 系统 type=2
     *   2 = Break-Out（外出）      → 系统 type=3
     *   3 = Break-In（外出返回）   → 系统 type=4
     *   4 = OT-In（加班开始）      → 系统 type=1
     *   5 = OT-Out（加班结束）     → 系统 type=2
     *
     * VERIFY 对照表（验证方式）：
     *   0 = 密码        → verifyMode=0
     *   1 = 指纹        → verifyMode=1
     *   2 = 刷卡        → verifyMode=3
     *   15 = 人脸识别    → verifyMode=2
     */
    @Override
    public int processZktecoAttlog(String serialNumber, String attlogData) {
        BpmAttendanceMachineDO machine = machineMapper.selectBySerialNumber(serialNumber);
        if (machine == null) {
            log.warn("[ZKTeco] 未注册的设备 SN={}", serialNumber);
            return 0;
        }

        String[] lines = attlogData.split("\n");
        int successCount = 0;

        for (String line : lines) {
            line = line.trim();
            if (line.isEmpty()) continue;

            try {
                String[] fields = line.split("\t");
                if (fields.length < 4) {
                    log.warn("[ZKTeco] 数据格式不正确: {}", line);
                    continue;
                }

                // 解析字段
                String pin = fields[0].trim();              // 用户编号（PIN/工号）
                String timestamp = fields[1].trim();        // 打卡时间
                int zkStatus = Integer.parseInt(fields[2].trim()); // 中控状态码
                int zkVerify = Integer.parseInt(fields[3].trim()); // 验证方式

                // PIN → 系统用户 ID
                Long userId = resolveUserId(machine, pin);
                if (userId == null) {
                    log.warn("[ZKTeco] 无法映射用户 PIN={} SN={}", pin, serialNumber);
                    continue;
                }

                // 解析打卡时间
                LocalDateTime checkTime = LocalDateTime.parse(timestamp, DATETIME_FMT);
                LocalDate attendanceDate = checkTime.toLocalDate();

                // 中控状态 → 系统打卡类型
                int type = mapZkStatusToType(zkStatus);

                // 中控验证方式 → 可读标签
                String verifyLabel = mapZkVerifyMode(zkVerify);

                // 构建打卡记录
                BpmAttendanceRecordDO record = BpmAttendanceRecordDO.builder()
                        .userId(userId)
                        .groupId(machine.getGroupId())
                        .attendanceDate(attendanceDate)
                        .type(type)
                        .checkTime(checkTime)
                        .status(0) // 默认正常，后续由日汇总任务重新计算
                        .latitude(machine.getLatitude())
                        .longitude(machine.getLongitude())
                        .address(machine.getLocation())
                        .locationResult(0) // 考勤机固定地点 = 范围内
                        .deviceId(serialNumber)
                        .remark("考勤机[" + machine.getName() + "] " + verifyLabel)
                        .source(1) // 1=考勤机
                        .build();

                attendanceRecordMapper.insert(record);
                successCount++;

            } catch (DateTimeParseException e) {
                log.warn("[ZKTeco] 时间解析失败: {}", line, e);
            } catch (NumberFormatException e) {
                log.warn("[ZKTeco] 数字解析失败: {}", line, e);
            } catch (Exception e) {
                log.error("[ZKTeco] 处理记录异常: {}", line, e);
            }
        }

        // 更新设备同步时间
        updateMachineSyncStatus(machine.getId(), successCount + " 条记录同步成功");

        return successCount;
    }

    // ===================== 海康/大华 Webhook 处理 =====================

    /**
     * 处理海康威视/大华 HTTP Webhook 事件
     *
     * 海康标准事件格式（简化）：
     * {
     *   "ipAddress": "192.168.1.100",
     *   "dateTime": "2026-02-07T09:00:00+08:00",
     *   "eventType": "AccessControllerEvent",
     *   "AccessControllerEvent": {
     *     "employeeNoString": "10001",
     *     "name": "张三",
     *     "currentVerifyMode": "face",
     *     "attendanceStatus": "checkIn",
     *     "pictureURL": "http://..."
     *   }
     * }
     *
     * 大华标准事件格式（简化）：
     * {
     *   "method": "client.notifyEventStream",
     *   "params": {
     *     "events": [{
     *       "Code": "AccessControl",
     *       "Data": {
     *         "UserID": "10001",
     *         "UTC": 1738886400,
     *         "Method": 6,
     *         "CardNo": ""
     *       }
     *     }]
     *   }
     * }
     */
    @Override
    public int processWebhookEvent(String serialNumber, String eventType, String eventData) {
        BpmAttendanceMachineDO machine = machineMapper.selectBySerialNumber(serialNumber);
        if (machine == null) {
            log.warn("[Webhook] 未注册的设备 SN={}", serialNumber);
            return 0;
        }

        try {
            JsonNode root = JSON_MAPPER.readTree(eventData);
            String brand = machine.getBrand();

            if ("hikvision".equals(brand)) {
                return processHikvisionEvent(machine, root);
            } else if ("dahua".equals(brand)) {
                return processDahuaEvent(machine, root);
            } else if ("deli".equals(brand)) {
                return processDeliEvent(machine, root);
            } else if ("uniubi".equals(brand)) {
                return processUniubiEvent(machine, root);
            } else if ("anviz".equals(brand)) {
                return processAnvizEvent(machine, root);
            } else if ("uniview".equals(brand)) {
                return processUnivewEvent(machine, root);
            } else {
                // 通用 Webhook 处理（天敏/科密/浩顺/应人等品牌均走此通道）
                return processGenericWebhookEvent(machine, root);
            }

        } catch (Exception e) {
            log.error("[Webhook] 处理事件异常 SN={}", serialNumber, e);
            return 0;
        }
    }

    /**
     * 处理海康威视门禁/考勤事件
     */
    private int processHikvisionEvent(BpmAttendanceMachineDO machine, JsonNode root) {
        JsonNode event = root.path("AccessControllerEvent");
        if (event.isMissingNode()) {
            event = root; // 有些版本直接在根节点
        }

        String employeeNo = event.path("employeeNoString").asText(null);
        if (employeeNo == null) employeeNo = event.path("employeeNo").asText(null);
        if (employeeNo == null) {
            log.warn("[Hikvision] 缺少员工编号");
            return 0;
        }

        Long userId = resolveUserId(machine, employeeNo);
        if (userId == null) return 0;

        String dateTimeStr = root.path("dateTime").asText(null);
        LocalDateTime checkTime = dateTimeStr != null ?
                LocalDateTime.parse(dateTimeStr.substring(0, 19)) : LocalDateTime.now();

        // 海康的 attendanceStatus: checkIn / checkOut / breakOut / breakIn
        String attendanceStatus = event.path("attendanceStatus").asText("checkIn");
        int type = "checkOut".equals(attendanceStatus) ? 2 :
                   "breakOut".equals(attendanceStatus) ? 3 :
                   "breakIn".equals(attendanceStatus) ? 4 : 1;

        String verifyMode = event.path("currentVerifyMode").asText("");
        String photoUrl = event.path("pictureURL").asText(null);

        return insertMachineRecord(machine, userId, checkTime, type, "海康 " + verifyMode, photoUrl);
    }

    /**
     * 处理大华门禁/考勤事件
     */
    private int processDahuaEvent(BpmAttendanceMachineDO machine, JsonNode root) {
        JsonNode events = root.path("params").path("events");
        if (!events.isArray() || events.isEmpty()) return 0;

        int count = 0;
        for (JsonNode evt : events) {
            JsonNode data = evt.path("Data");
            String userIdStr = data.path("UserID").asText(null);
            if (userIdStr == null) continue;

            Long userId = resolveUserId(machine, userIdStr);
            if (userId == null) continue;

            // 大华用 UTC 时间戳
            long utc = data.path("UTC").asLong(0);
            LocalDateTime checkTime = utc > 0 ?
                    LocalDateTime.ofEpochSecond(utc, 0, java.time.ZoneOffset.ofHours(8)) :
                    LocalDateTime.now();

            // Method: 1=卡, 4=密码, 5=指纹, 6=人脸
            int method = data.path("Method").asInt(0);
            String verifyLabel = method == 5 ? "指纹" : method == 6 ? "人脸" : method == 1 ? "刷卡" : "其他";

            count += insertMachineRecord(machine, userId, checkTime,
                    checkTime.getHour() < 12 ? 1 : 2, "大华 " + verifyLabel, null);
        }
        return count;
    }

    /**
     * 处理得力（Deli）考勤事件
     *
     * 得力考勤机 HTTP 回调格式：
     * {
     *   "deviceSn": "DELI_SN_001",
     *   "personId": "10001",
     *   "personName": "张三",
     *   "passTime": "2026-02-07 09:00:00",
     *   "passType": 1,
     *   "verifyType": "face",
     *   "captureUrl": "http://..."
     * }
     */
    private int processDeliEvent(BpmAttendanceMachineDO machine, JsonNode root) {
        String personId = root.path("personId").asText(null);
        if (personId == null) personId = root.path("userId").asText(null);
        if (personId == null) {
            log.warn("[Deli] 缺少人员编号");
            return 0;
        }

        Long userId = resolveUserId(machine, personId);
        if (userId == null) return 0;

        String timeStr = root.path("passTime").asText(null);
        if (timeStr == null) timeStr = root.path("checkTime").asText(null);
        LocalDateTime checkTime = timeStr != null ? LocalDateTime.parse(timeStr, DATETIME_FMT) : LocalDateTime.now();

        int passType = root.path("passType").asInt(0);
        int type = passType == 2 ? 2 : 1; // 1=进, 2=出
        String verifyType = root.path("verifyType").asText("face");
        String photoUrl = root.path("captureUrl").asText(null);

        return insertMachineRecord(machine, userId, checkTime, type, "得力 " + verifyType, photoUrl);
    }

    /**
     * 处理宇泛（UNIUBI）考勤事件
     *
     * 宇泛设备回调格式：
     * {
     *   "deviceKey": "UF_SN_001",
     *   "personType": 1,
     *   "personId": "10001",
     *   "showTime": "2026-02-07 09:00:00",
     *   "type": 1,
     *   "recType": 1,
     *   "path": "http://..."
     * }
     */
    private int processUniubiEvent(BpmAttendanceMachineDO machine, JsonNode root) {
        String personId = root.path("personId").asText(null);
        if (personId == null) return 0;

        Long userId = resolveUserId(machine, personId);
        if (userId == null) return 0;

        String timeStr = root.path("showTime").asText(null);
        LocalDateTime checkTime = timeStr != null ? LocalDateTime.parse(timeStr, DATETIME_FMT) : LocalDateTime.now();

        int recType = root.path("recType").asInt(1);
        int type = recType == 2 ? 2 : 1;
        String photoUrl = root.path("path").asText(null);

        return insertMachineRecord(machine, userId, checkTime, type, "宇泛人脸", photoUrl);
    }

    /**
     * 处理安威士（ANVIZ）考勤事件
     *
     * 安威士设备回调格式：
     * {
     *   "DeviceID": "ANVIZ_001",
     *   "Records": [{
     *     "UserID": "10001",
     *     "CheckTime": "2026-02-07 09:00:00",
     *     "CheckType": 1,
     *     "VerifyMode": 15
     *   }]
     * }
     */
    private int processAnvizEvent(BpmAttendanceMachineDO machine, JsonNode root) {
        JsonNode records = root.path("Records");
        if (!records.isArray()) return 0;

        int count = 0;
        for (JsonNode rec : records) {
            String userIdStr = rec.path("UserID").asText(null);
            if (userIdStr == null) continue;

            Long userId = resolveUserId(machine, userIdStr);
            if (userId == null) continue;

            String timeStr = rec.path("CheckTime").asText(null);
            LocalDateTime checkTime = timeStr != null ? LocalDateTime.parse(timeStr, DATETIME_FMT) : LocalDateTime.now();

            int checkType = rec.path("CheckType").asInt(1);
            int verifyMode = rec.path("VerifyMode").asInt(0);
            String verifyLabel = verifyMode == 15 ? "人脸" : verifyMode == 1 ? "指纹" : "其他";

            count += insertMachineRecord(machine, userId, checkTime,
                    checkType == 1 ? 1 : 2, "安威士 " + verifyLabel, null);
        }
        return count;
    }

    /**
     * 处理宇视科技（Uniview）考勤事件
     *
     * 宇视设备回调格式（类海康）：
     * {
     *   "deviceId": "UNIVIEW_001",
     *   "eventTime": "2026-02-07T09:00:00",
     *   "events": [{
     *     "employeeId": "10001",
     *     "type": "entry",
     *     "method": "face"
     *   }]
     * }
     */
    private int processUnivewEvent(BpmAttendanceMachineDO machine, JsonNode root) {
        JsonNode events = root.path("events");
        if (!events.isArray()) {
            // 单事件格式回退
            String empId = root.path("employeeId").asText(null);
            if (empId == null) return processGenericWebhookEvent(machine, root);

            Long userId = resolveUserId(machine, empId);
            if (userId == null) return 0;

            String timeStr = root.path("eventTime").asText(null);
            LocalDateTime checkTime = timeStr != null ?
                    LocalDateTime.parse(timeStr.substring(0, 19)) : LocalDateTime.now();
            String evtType = root.path("type").asText("entry");
            return insertMachineRecord(machine, userId, checkTime,
                    "exit".equals(evtType) ? 2 : 1, "宇视 " + root.path("method").asText(""), null);
        }

        int count = 0;
        String eventTime = root.path("eventTime").asText(null);
        LocalDateTime baseTime = eventTime != null ?
                LocalDateTime.parse(eventTime.substring(0, 19)) : LocalDateTime.now();

        for (JsonNode evt : events) {
            String empId = evt.path("employeeId").asText(null);
            if (empId == null) continue;

            Long userId = resolveUserId(machine, empId);
            if (userId == null) continue;

            String evtType = evt.path("type").asText("entry");
            String method = evt.path("method").asText("");
            count += insertMachineRecord(machine, userId, baseTime,
                    "exit".equals(evtType) ? 2 : 1, "宇视 " + method, null);
        }
        return count;
    }

    /**
     * 通用 Webhook 事件处理（天敏/科密/浩顺/应人等品牌通用）
     * 期望 JSON 格式：{ "userId": 123, "checkTime": "2026-02-07 09:00:00", "type": 1 }
     * 也兼容：{ "personId": "10001", "passTime": "...", "passType": 1 }
     */
    private int processGenericWebhookEvent(BpmAttendanceMachineDO machine, JsonNode root) {
        // 兼容多种字段名称：userId / personId / UserID / employeeNo / PIN
        String userIdStr = null;
        for (String field : new String[]{"userId", "personId", "UserID", "employeeNo", "PIN", "user_id"}) {
            if (root.has(field)) {
                userIdStr = root.get(field).asText(null);
                if (userIdStr != null) break;
            }
        }
        if (userIdStr == null) {
            log.warn("[Generic] 无法找到用户标识字段");
            return 0;
        }

        Long userId = resolveUserId(machine, userIdStr);
        if (userId == null) return 0;

        // 兼容多种时间字段名称
        String timeStr = null;
        for (String field : new String[]{"checkTime", "passTime", "CheckTime", "showTime", "eventTime", "timestamp", "time"}) {
            timeStr = root.path(field).asText(null);
            if (timeStr != null && !timeStr.isEmpty()) break;
        }
        LocalDateTime checkTime;
        try {
            checkTime = timeStr != null ? LocalDateTime.parse(timeStr, DATETIME_FMT) : LocalDateTime.now();
        } catch (DateTimeParseException e) {
            try {
                checkTime = LocalDateTime.parse(timeStr.substring(0, 19)); // ISO 格式兼容
            } catch (Exception ex) {
                checkTime = LocalDateTime.now();
            }
        }

        // 兼容多种类型字段
        int type = 0;
        for (String field : new String[]{"type", "passType", "CheckType", "recType"}) {
            if (root.has(field)) {
                type = root.get(field).asInt(0);
                break;
            }
        }
        if (type == 0) type = checkTime.getHour() < 12 ? 1 : 2;

        String brand = machine.getBrand() != null ? machine.getBrand() : "通用";
        String photoUrl = root.path("captureUrl").asText(root.path("photoUrl").asText(null));

        return insertMachineRecord(machine, userId, checkTime, type, brand + " Webhook", photoUrl);
    }

    // ===================== 心跳处理 =====================

    @Override
    public void onDeviceHeartbeat(String serialNumber, String protocol) {
        BpmAttendanceMachineDO machine = machineMapper.selectBySerialNumber(serialNumber);
        if (machine == null) {
            log.info("[Heartbeat] 收到未注册设备心跳 SN={}, 协议={}", serialNumber, protocol);
            return;
        }
        BpmAttendanceMachineDO update = new BpmAttendanceMachineDO();
        update.setId(machine.getId());
        update.setLastHeartbeatTime(LocalDateTime.now());
        update.setStatus(0); // 在线
        machineMapper.updateById(update);
    }

    // ===================== 内部工具方法 =====================

    /**
     * 将设备上的用户编号（PIN/工号）映射为系统用户 ID
     *
     * 根据设备配置的 userMappingType 决定映射方式：
     * - user_id: PIN 直接就是系统用户 ID
     * - work_no: PIN 是员工工号（对应系统 username），通过 AdminUserApi 查询
     */
    private Long resolveUserId(BpmAttendanceMachineDO machine, String pin) {
        try {
            if ("work_no".equals(machine.getUserMappingType())) {
                // 工号模式：PIN 对应系统用户的 username 字段
                AdminUserRespDTO user = adminUserApi.getUserByUsername(pin).getCheckedData();
                if (user != null) {
                    return user.getId();
                }
                log.warn("[resolveUserId] 未找到工号对应的用户, machineId={}, pin={}", machine.getId(), pin);
                return null;
            }
            // 默认: PIN 就是用户 ID
            return Long.parseLong(pin);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /**
     * 中控状态码 → 系统打卡类型
     */
    private int mapZkStatusToType(int zkStatus) {
        switch (zkStatus) {
            case 0: case 4: return 1; // Check-In / OT-In → 上班
            case 1: case 5: return 2; // Check-Out / OT-Out → 下班
            case 2: return 3;         // Break-Out → 外出
            case 3: return 4;         // Break-In → 外出返回
            default: return 1;        // 默认上班
        }
    }

    /**
     * 中控验证方式 → 可读标签
     */
    private String mapZkVerifyMode(int zkVerify) {
        switch (zkVerify) {
            case 0: return "密码验证";
            case 1: return "指纹识别";
            case 2: return "刷卡";
            case 15: return "人脸识别";
            default: return "验证方式" + zkVerify;
        }
    }

    /**
     * 统一插入打卡记录
     */
    private int insertMachineRecord(BpmAttendanceMachineDO machine, Long userId,
                                    LocalDateTime checkTime, int type, String verifyLabel, String photoUrl) {
        try {
            BpmAttendanceRecordDO record = BpmAttendanceRecordDO.builder()
                    .userId(userId)
                    .groupId(machine.getGroupId())
                    .attendanceDate(checkTime.toLocalDate())
                    .type(type)
                    .checkTime(checkTime)
                    .status(0)
                    .latitude(machine.getLatitude())
                    .longitude(machine.getLongitude())
                    .address(machine.getLocation())
                    .locationResult(0)
                    .deviceId(machine.getSerialNumber())
                    .photoUrl(photoUrl)
                    .remark("考勤机[" + machine.getName() + "] " + verifyLabel)
                    .source(1)
                    .build();
            attendanceRecordMapper.insert(record);
            return 1;
        } catch (Exception e) {
            log.error("[Adapter] 插入记录失败 userId={}", userId, e);
            return 0;
        }
    }

    /**
     * 更新设备同步状态
     */
    private void updateMachineSyncStatus(Long machineId, String result) {
        BpmAttendanceMachineDO update = new BpmAttendanceMachineDO();
        update.setId(machineId);
        update.setLastSyncTime(LocalDateTime.now());
        update.setLastSyncResult(result);
        update.setLastHeartbeatTime(LocalDateTime.now());
        update.setStatus(0);
        machineMapper.updateById(update);
    }

}
