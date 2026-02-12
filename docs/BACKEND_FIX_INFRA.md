# 后端修改说明 - 会议室审批功能

## 修改概述

为会议室添加"需要审批"功能，需要修改infra模块的相关Java类。

## 已修改的文件

### 1. MeetingRoomDO.java（数据库实体类）

**文件路径**：
```
yudao-module-infra/yudao-module-infra-server/src/main/java/cn/iocoder/yudao/module/infra/dal/dataobject/meeting/MeetingRoomDO.java
```

**修改内容**：
```java
/** 设备（投影/白板/电话等） */
private String equipment;

/** 是否需要审批（false=否 true=是） */  // ← 新增
private Boolean needApproval;              // ← 新增

/** 状态（0=禁用 1=启用） */
private Integer status;
```

### 2. MeetingRoomRespVO.java（响应VO）

**文件路径**：
```
yudao-module-infra/yudao-module-infra-server/src/main/java/cn/iocoder/yudao/module/infra/controller/admin/meeting/vo/MeetingRoomRespVO.java
```

**修改内容**：
```java
@Schema(description = "设备")
private String equipment;

@Schema(description = "是否需要审批")  // ← 新增
private Boolean needApproval;          // ← 新增

@Schema(description = "状态")
private Integer status;
```

### 3. MeetingRoomSaveReqVO.java（保存请求VO）

**文件路径**：
```
yudao-module-infra/yudao-module-infra-server/src/main/java/cn/iocoder/yudao/module/infra/controller/admin/meeting/vo/MeetingRoomSaveReqVO.java
```

**修改内容**：
```java
@Schema(description = "设备")
private String equipment;

@Schema(description = "是否需要审批")  // ← 新增
private Boolean needApproval;          // ← 新增

@Schema(description = "状态 0=禁用 1=启用", requiredMode = Schema.RequiredMode.REQUIRED)
@NotNull(message = "状态不能为空")
private Integer status;
```

## 字段说明

- **字段名**：`needApproval`
- **Java类型**：`Boolean`
- **数据库字段**：`need_approval`（bit(1)）
- **默认值**：`false`（不需要审批）
- **说明**：
  - `false` = 不需要审批，用户可直接预订
  - `true` = 需要审批，预订后需等待审批通过

## 映射关系

### MyBatis Plus 自动映射

MyBatis Plus 会自动处理驼峰命名和下划线命名的转换：

```
Java字段（驼峰）    →    数据库字段（下划线）
needApproval       →    need_approval
```

不需要额外配置 `@TableField` 注解（除非有特殊需求）。

### 类型转换

```
数据库类型         →    Java类型
bit(1)            →    Boolean
b'0'              →    false
b'1'              →    true
```

## 编译和重启

### 1. 编译项目

```bash
cd /Users/ray/Documents/yudao-cloud

# 方式A：Maven编译
mvn clean compile

# 方式B：完整打包
mvn clean package -DskipTests
```

### 2. 重启服务

#### 开发环境（IDE）
- IntelliJ IDEA：点击 🔄 Restart 按钮
- Eclipse：Stop → Start

#### 生产环境
```bash
# 停止旧服务
kill -9 $(ps aux | grep 'yudao-server' | grep -v grep | awk '{print $2}')

# 启动新服务
java -jar target/yudao-server.jar
```

### 3. 验证服务启动

```bash
# 检查服务是否启动
curl http://localhost:48080/admin-api/infra/meeting-room/page?pageNo=1&pageSize=10

# 或访问 Swagger 文档
# http://localhost:48080/doc.html
```

## 验证修改

### 1. Swagger API 文档

访问 Swagger 文档：`http://localhost:48080/doc.html`

查找 `MeetingRoomRespVO` 和 `MeetingRoomSaveReqVO`，应该看到 `needApproval` 字段。

### 2. 测试API

#### 测试创建接口

```bash
curl -X POST http://localhost:48080/admin-api/infra/meeting-room/create \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -d '{
    "name": "测试会议室",
    "capacity": 10,
    "needApproval": true,
    "status": 0
  }'
```

#### 测试查询接口

```bash
curl http://localhost:48080/admin-api/infra/meeting-room/page?pageNo=1&pageSize=10 \
  -H "Authorization: Bearer YOUR_TOKEN"
```

**预期返回**：
```json
{
  "code": 0,
  "data": {
    "list": [
      {
        "id": 1,
        "name": "审批会议室A",
        "needApproval": true,  // ← 应该有这个字段
        "status": 0
      }
    ]
  }
}
```

## 常见问题

### Q1: 编译报错？

**错误**：`cannot find symbol: needApproval`

**原因**：
1. Service层可能有用到此字段的地方
2. Mapper XML可能需要更新

**解决**：
- 全局搜索项目中使用到 `MeetingRoomDO` 的地方
- 确保没有手动排除 `needApproval` 字段

### Q2: 保存时字段没有入库？

**检查Mapper**：
```xml
<!-- MeetingRoomMapper.xml -->
<insert id="insert">
  INSERT INTO meeting_room (
    name, location, capacity, equipment, 
    need_approval,  <!-- 确保这行存在 -->
    status, sort, remark, ...
  ) VALUES (
    #{name}, #{location}, #{capacity}, #{equipment},
    #{needApproval},  <!-- 确保这行存在 -->
    #{status}, #{sort}, #{remark}, ...
  )
</insert>
```

如果使用MyBatis Plus，通常不需要手动配置。

### Q3: API返回null？

**原因**：数据库字段值为 NULL

**解决**：
```sql
-- 设置默认值
UPDATE meeting_room 
SET need_approval = b'0' 
WHERE need_approval IS NULL;
```

## 完整修改清单

### 后端（已完成 ✅）
- ✅ `MeetingRoomDO.java` - 实体类
- ✅ `MeetingRoomRespVO.java` - 响应VO
- ✅ `MeetingRoomSaveReqVO.java` - 保存请求VO

### 数据库（需要确认 ⏳）
- ⏳ 添加 `need_approval` 字段
- ⏳ 设置"审批会议室A"的值为 1

### 前端（已完成 ✅）
- ✅ API类型定义
- ✅ 表单页面
- ✅ 预订页面

### 服务重启（待执行 📌）
- 📌 重新编译后端
- 📌 重启后端服务
- 📌 重启前端服务
- 📌 清除浏览器缓存

## 下一步操作

1. **编译后端项目**
   ```bash
   cd /Users/ray/Documents/yudao-cloud
   mvn clean compile
   ```

2. **重启后端服务**（在IDE中或命令行）

3. **确认数据库**
   ```sql
   SELECT name, need_approval FROM meeting_room WHERE name = '审批会议室A';
   -- 如果是 0，改为 1
   UPDATE meeting_room SET need_approval = b'1' WHERE name = '审批会议室A';
   ```

4. **测试前端**
   - 刷新会议室预订页面
   - 应该看到橙色"审核"标签

---

**更新时间**: 2026-02-12  
**修改模块**: yudao-module-infra  
**影响范围**: 会议室管理和预订功能
