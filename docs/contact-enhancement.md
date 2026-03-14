# 联系拼房人模块功能完善文档

## 文档信息
- **版本**: 1.0
- **创建日期**: 2026-03-13
- **最后更新**: 2026-03-13

## 1. 概述

本文档描述联系拼房人模块的功能完善，包括实时通知、隐私保护和举报功能。

## 2. 实时通知功能

### 2.1 功能描述
使用WebSocket实现实时消息推送，当用户收到新的联系请求、请求被处理时，系统实时通知用户。

### 2.2 技术方案
使用Spring WebSocket实现实时通信。

### 2.3 通知类型
1. **新联系请求通知**
   - 触发时机：有人向你的拼房需求发送联系请求
   - 通知内容：联系人用户名、留言摘要、时间

2. **请求处理结果通知**
   - 触发时机：你发送的联系请求被接受或拒绝
   - 通知内容：处理结果、对方联系方式（接受时）

3. **系统通知**
   - 触发时机：系统公告、活动通知等
   - 通知内容：通知标题、内容、时间

### 2.4 数据库设计

#### 通知表（Notification）
```sql
CREATE TABLE Notification (
    notification_id INT PRIMARY KEY IDENTITY(1,1),
    user_id INT NOT NULL,                    -- 接收通知的用户ID
    type INT NOT NULL,                       -- 通知类型：1-新联系请求，2-请求处理结果，3-系统通知
    title NVARCHAR(100),                     -- 通知标题
    content NVARCHAR(500),                   -- 通知内容
    related_id INT,                          -- 关联ID（联系请求ID等）
    is_read INT DEFAULT 0,                   -- 是否已读：0-未读，1-已读
    create_time DATETIME DEFAULT GETDATE(),
    FOREIGN KEY (user_id) REFERENCES [User](user_id)
);

CREATE INDEX IX_Notification_UserId ON Notification(user_id);
CREATE INDEX IX_Notification_IsRead ON Notification(is_read);
```

### 2.5 API接口设计

#### 2.5.1 WebSocket连接
```
WebSocket URL: ws://localhost:8080/ws
连接参数: token (JWT Token)
```

#### 2.5.2 获取通知列表
```
GET /api/notification/list
请求参数:
  - current: 当前页码
  - size: 每页数量
  - unreadOnly: 是否只显示未读（可选）

响应:
{
  "code": 200,
  "data": {
    "records": [
      {
        "notificationId": 1,
        "type": 1,
        "title": "新的联系请求",
        "content": "用户张三想联系您的拼房需求",
        "relatedId": 123,
        "isRead": 0,
        "createTime": "2026-03-13 12:00:00"
      }
    ],
    "total": 10,
    "unreadCount": 5
  }
}
```

#### 2.5.3 标记通知为已读
```
PUT /api/notification/{id}/read
响应:
{
  "code": 200,
  "message": "success"
}
```

#### 2.5.4 标记所有通知为已读
```
PUT /api/notification/read-all
响应:
{
  "code": 200,
  "message": "success"
}
```

#### 2.5.5 获取未读通知数量
```
GET /api/notification/unread-count
响应:
{
  "code": 200,
  "data": {
    "count": 5
  }
}
```

## 3. 隐私保护功能

### 3.1 功能描述
对用户的联系方式进行加密存储，只有被接受的联系人才能查看解密后的联系方式。

### 3.2 技术方案
使用AES对称加密算法对联系方式进行加密存储。

### 3.3 加密流程
1. 用户发送联系请求时，联系方式使用AES加密后存储
2. 联系请求被接受后，系统返回解密后的联系方式给双方
3. 未被接受的联系请求，联系方式显示为"******"

### 3.4 数据库修改
在ContactRequest表中添加加密相关字段：
```sql
ALTER TABLE ContactRequest ADD contact_info_encrypted NVARCHAR(200);  -- 加密后的联系方式
ALTER TABLE ContactRequest ADD encryption_key NVARCHAR(100);          -- 加密密钥（可选，使用统一密钥）
```

### 3.5 API接口设计

#### 3.5.1 发送联系请求（修改）
```
POST /api/contact/send
请求体:
{
  "requestId": 1,
  "message": "您好，我想和您拼房",
  "contactInfo": "13800138000"  // 明文联系方式，后端自动加密
}

响应:
{
  "code": 200,
  "message": "success"
}
```

#### 3.5.2 获取收到的联系请求（修改）
```
GET /api/contact/received
响应:
{
  "code": 200,
  "data": [
    {
      "contactId": 1,
      "requestId": 1,
      "userId": 2,
      "username": "李四",
      "message": "您好，我想和您拼房",
      "contactInfo": "******",        // 未接受时显示星号
      "contactInfoDecrypted": null,   // 未接受时为null
      "status": 0,
      "createTime": "2026-03-13 12:00:00"
    }
  ]
}
```

#### 3.5.3 获取发出的联系请求（修改）
```
GET /api/contact/sent
响应:
{
  "code": 200,
  "data": [
    {
      "contactId": 1,
      "requestId": 1,
      "hotelName": "上海外滩茂悦大酒店",
      "ownerName": "张三",
      "message": "您好，我想和您拼房",
      "status": 1,
      "ownerContact": "13900139000",  // 接受后显示对方联系方式
      "createTime": "2026-03-13 12:00:00"
    }
  ]
}
```

## 4. 举报功能

### 4.1 功能描述
用户可以举报不当的联系请求、帖子或评论，管理员可以处理举报。

### 4.2 举报类型
1. **联系请求举报** - 举报不当的联系请求
2. **帖子举报** - 举报不当的拼房帖子
3. **评论举报** - 举报不当的评论
4. **用户举报** - 举报不当行为的用户

### 4.3 举报原因
- 垃圾信息/广告
- 虚假信息
- 骚扰行为
- 不当内容
- 欺诈行为
- 其他

### 4.4 数据库设计

#### 举报表（Report）
```sql
CREATE TABLE Report (
    report_id INT PRIMARY KEY IDENTITY(1,1),
    reporter_id INT NOT NULL,                -- 举报人ID
    reported_user_id INT,                    -- 被举报用户ID
    report_type INT NOT NULL,                -- 举报类型：1-联系请求，2-帖子，3-评论，4-用户
    related_id INT,                          -- 关联ID（联系请求ID、帖子ID等）
    reason INT NOT NULL,                     -- 举报原因：1-垃圾信息，2-虚假信息，3-骚扰，4-不当内容，5-欺诈，6-其他
    description NVARCHAR(500),               -- 详细描述
    status INT DEFAULT 0,                    -- 处理状态：0-待处理，1-已处理-有效，2-已处理-无效
    handler_id INT,                          -- 处理人ID
    handle_result NVARCHAR(200),             -- 处理结果
    handle_time DATETIME,                    -- 处理时间
    create_time DATETIME DEFAULT GETDATE(),
    FOREIGN KEY (reporter_id) REFERENCES [User](user_id),
    FOREIGN KEY (reported_user_id) REFERENCES [User](user_id)
);

CREATE INDEX IX_Report_ReporterId ON Report(reporter_id);
CREATE INDEX IX_Report_ReportedUserId ON Report(reported_user_id);
CREATE INDEX IX_Report_Status ON Report(status);
```

### 4.5 API接口设计

#### 4.5.1 提交举报
```
POST /api/report/submit
请求体:
{
  "reportedUserId": 2,           // 被举报用户ID（可选）
  "reportType": 1,               // 举报类型
  "relatedId": 123,              // 关联ID
  "reason": 3,                   // 举报原因
  "description": "详细描述..."   // 详细描述（可选）
}

响应:
{
  "code": 200,
  "message": "举报提交成功"
}
```

#### 4.5.2 获取举报列表（管理员）
```
GET /api/admin/report/list
请求参数:
  - current: 当前页码
  - size: 每页数量
  - status: 处理状态筛选（可选）

响应:
{
  "code": 200,
  "data": {
    "records": [
      {
        "reportId": 1,
        "reporterId": 1,
        "reporterName": "张三",
        "reportedUserId": 2,
        "reportedUserName": "李四",
        "reportType": 1,
        "relatedId": 123,
        "reason": 3,
        "description": "骚扰行为",
        "status": 0,
        "createTime": "2026-03-13 12:00:00"
      }
    ],
    "total": 10
  }
}
```

#### 4.5.3 处理举报（管理员）
```
PUT /api/admin/report/{id}/handle
请求体:
{
  "status": 1,                    // 1-有效，2-无效
  "handleResult": "已警告用户"    // 处理结果
}

响应:
{
  "code": 200,
  "message": "处理成功"
}
```

#### 4.5.4 检查是否已举报
```
GET /api/report/check
请求参数:
  - reportType: 举报类型
  - relatedId: 关联ID

响应:
{
  "code": 200,
  "data": {
    "hasReported": false
  }
}
```

## 5. 前端页面设计

### 5.1 通知中心
- 在导航栏添加通知图标（显示未读数量）
- 点击显示通知下拉列表
- 通知中心页面（查看所有通知）
- 实时推送新通知提示

### 5.2 联系方式显示
- 未接受的联系请求显示"******"
- 接受后显示完整联系方式
- 添加复制联系方式按钮

### 5.3 举报功能
- 在联系请求、帖子、评论处添加"举报"按钮
- 举报弹窗（选择举报原因、填写详细描述）
- 举报成功提示

## 6. 业务规则

### 6.1 通知规则
1. 用户收到新联系请求时，实时推送通知
2. 联系请求被处理时，实时推送通知给发起者
3. 通知保留30天，逾期自动删除
4. 用户可以删除通知

### 6.2 隐私保护规则
1. 联系方式必须加密存储
2. 只有被接受的联系人才能查看联系方式
3. 管理员不能查看用户联系方式
4. 联系方式格式验证（手机号、微信号）

### 6.3 举报规则
1. 每个用户对同一内容只能举报一次
2. 举报后管理员在24小时内处理
3. 有效举报：警告用户、封禁用户
4. 恶意举报：警告举报人
5. 举报记录保留90天

## 7. 错误码

| 错误码 | 说明 |
|--------|------|
| 200 | 成功 |
| 400 | 参数错误 |
| 401 | 未登录 |
| 403 | 无权限 |
| 404 | 资源不存在 |
| 409 | 已举报过该内容 |
| 500 | 服务器错误 |

## 8. 开发计划

### 8.1 后端开发
1. 创建Notification实体类和Mapper
2. 创建Report实体类和Mapper
3. 实现WebSocket配置和处理器
4. 实现通知服务
5. 实现加密工具类
6. 修改ContactRequestService（加密联系方式）
7. 实现举报服务
8. 编写单元测试

### 8.2 前端开发
1. 集成WebSocket客户端
2. 实现通知中心UI
3. 修改联系方式显示逻辑
4. 实现举报弹窗
5. 集成测试

### 8.3 数据库
1. 创建Notification表
2. 创建Report表
3. 修改ContactRequest表（添加加密字段）

## 9. 验收标准

### 9.1 实时通知
- [ ] 用户收到新联系请求时实时收到通知
- [ ] 联系请求被处理时实时收到通知
- [ ] 通知列表正确显示
- [ ] 未读通知数量正确显示
- [ ] 可以标记通知为已读

### 9.2 隐私保护
- [ ] 联系方式加密存储
- [ ] 未接受的联系请求显示"******"
- [ ] 接受后双方可以查看联系方式
- [ ] 联系方式格式正确

### 9.3 举报功能
- [ ] 可以提交举报
- [ ] 不能重复举报同一内容
- [ ] 管理员可以查看举报列表
- [ ] 管理员可以处理举报
- [ ] 举报记录正确保存
