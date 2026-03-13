# 会议录制实现说明

## 一、存储配置（复用 Web 端文件配置）

录制文件保存到 **Web 端「文件配置」主配置** 的 S3 存储（阿里云、腾讯云、MinIO 等），使用**独立路径** `meeting-recordings/{tenantId}/{meetingId}/`，**不写入** `infra_file` 表，因此**不会显示**在企业云盘模块的任何文件夹中，仅作为独立存储位置。

### 配置方式

1. **Web 端文件配置**：在「基础设施 → 文件中心 → 文件配置」中配置 S3 存储（阿里云、腾讯云、MinIO 等），并设为**主配置**。会议录制将自动使用该配置的 accessKey、bucket、endpoint 等。

2. **LiveKit 基础配置**（`application.yaml`）：

```yaml
yudao:
  livekit:
    enabled: true
    server-url: ws://localhost:7880
    api-key: devkey
    api-secret: your-secret
    recording:
      path-prefix: meeting-recordings  # 可选，默认 meeting-recordings
```

- 路径格式：`{path-prefix}/{tenantId}/{meetingId}/{egressId}.mp4`
- 主配置非 S3 时，Egress 使用默认本地输出（filepath），需自行部署 webhook 获取 file_url

## 二、后端已实现

- **LiveKitTokenService**：`createEgressToken(roomName)`，生成带 `roomRecord` 权限的 Token
- **LiveKitEgressService**：`StartRoomCompositeEgress`、`StopEgress`、`ListEgress`
- **MeetingService**：`startRecording`、`stopRecording`、`getRecordingStatus`、`getMeetingRecordings`
- **MeetingController**：`POST /system/meeting/recording/start`、`/stop`，`GET /system/meeting/recording/status`、`/recordings`

## 三、前端已实现

- `startRecording`、`stopRecording`、`getRecordingStatus`、`getMeetingRecordings` API 封装
- online-room 录制按钮（主持人可见）
- online-detail 录制文件区域（下载、分享）
