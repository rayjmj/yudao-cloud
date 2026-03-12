# 会议录制实现说明

## 一、存储配置（云盘独立路径）

录制文件保存到 Web 端配置的云盘存储（OSS），但使用**独立路径** `meeting-recordings/{tenantId}/{meetingId}/`，**不写入** `infra_file` 表，因此**不会显示**在企业云盘模块的任何文件夹中，仅作为独立存储位置。

### 配置方式

在 `application.yaml` 中配置 `yudao.livekit.recording`：

```yaml
yudao:
  livekit:
    enabled: true
    server-url: ws://localhost:7880
    api-key: devkey
    api-secret: your-secret
    recording:
      s3-enabled: true
      access-key: ${OSS_ACCESS_KEY}
      secret: ${OSS_SECRET}
      region: oss-cn-hangzhou
      endpoint: https://oss-cn-hangzhou.aliyuncs.com
      bucket: your-bucket
      path-prefix: meeting-recordings
```

- 路径格式：`{path-prefix}/{tenantId}/{meetingId}/{egressId}.mp4`
- 不配置 S3 时，Egress 使用默认本地输出（filepath），需自行部署 webhook 获取 file_url

## 二、后端已实现

- **LiveKitTokenService**：`createEgressToken(roomName)`，生成带 `roomRecord` 权限的 Token
- **LiveKitEgressService**：`StartRoomCompositeEgress`、`StopEgress`、`ListEgress`
- **MeetingService**：`startRecording`、`stopRecording`、`getRecordingStatus`、`getMeetingRecordings`
- **MeetingController**：`POST /system/meeting/recording/start`、`/stop`，`GET /system/meeting/recording/status`、`/recordings`

## 三、前端已实现

- `startRecording`、`stopRecording`、`getRecordingStatus`、`getMeetingRecordings` API 封装
- online-room 录制按钮（主持人可见）
- online-detail 录制文件区域（下载、分享）
