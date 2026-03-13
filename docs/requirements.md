# 酒店拼房系统 - 剩余功能需求文档

## 文档信息
- **版本**: 1.0
- **创建日期**: 2026-03-13
- **最后更新**: 2026-03-13

## 1. 概述

本文档描述酒店拼房系统剩余功能模块的需求，主要包括拼房需求评论模块和联系拼房人模块。

## 2. 拼房需求评论模块

### 2.1 功能描述
用户可以对拼房广场中的拼房需求帖子发表评论，进行交流互动。

### 2.2 功能需求

#### 2.2.1 发表评论
- **用户角色**: 已登录用户
- **功能描述**: 用户可以在拼房需求详情页面发表评论
- **输入项**:
  - 评论内容（必填，最多500字）
- **业务规则**:
  - 用户必须登录才能发表评论
  - 评论内容不能为空
  - 评论内容长度限制在500字以内
  - 支持回复他人的评论

#### 2.2.2 查看评论列表
- **用户角色**: 所有用户
- **功能描述**: 查看某个拼房需求的所有评论
- **显示内容**:
  - 评论者用户名
  - 评论内容
  - 评论时间
  - 被回复的用户（如果是回复评论）
- **排序规则**: 按时间倒序排列

#### 2.2.3 删除评论
- **用户角色**: 评论发布者、管理员
- **功能描述**: 删除自己发表的评论或管理员删除不当评论
- **业务规则**:
  - 用户只能删除自己的评论
  - 管理员可以删除任何评论
  - 删除评论后，相关回复也会被删除

### 2.3 API接口设计

#### 2.3.1 发表评论
```
POST /api/comment/create
请求体:
{
  "postId": 1,
  "content": "这个拼房需求不错，我也想去",
  "parentId": null  // 如果是回复评论，填写父评论ID
}
响应:
{
  "code": 200,
  "message": "success",
  "data": null
}
```

#### 2.3.2 获取评论列表
```
GET /api/post/{postId}/comments
响应:
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "commentId": 1,
      "userId": 1,
      "username": "张三",
      "content": "评论内容",
      "createTime": "2026-03-13 12:00:00",
      "parentId": null,
      "replies": []
    }
  ]
}
```

#### 2.3.3 删除评论
```
DELETE /api/comment/{commentId}
响应:
{
  "code": 200,
  "message": "success",
  "data": null
}
```

## 3. 联系拼房人模块

### 3.1 功能描述
用户可以通过系统联系拼房需求的发布者，表达拼房意向。

### 3.2 功能需求

#### 3.2.1 发送联系请求
- **用户角色**: 已登录用户
- **功能描述**: 用户可以向拼房需求发布者发送联系请求
- **输入项**:
  - 联系留言（必填，最多200字）
  - 联系方式（选填，手机号或微信号）
- **业务规则**:
  - 用户不能联系自己发布的拼房需求
  - 同一拼房需求只能发送一次联系请求
  - 联系请求需要发布者确认后才能查看联系方式

#### 3.2.2 查看收到的联系请求
- **用户角色**: 拼房需求发布者
- **功能描述**: 查看他人发来的联系请求
- **显示内容**:
  - 联系人用户名
  - 联系留言
  - 联系方式（确认后可见）
  - 请求时间
  - 请求状态

#### 3.2.3 处理联系请求
- **用户角色**: 拼房需求发布者
- **功能描述**: 接受或拒绝联系请求
- **业务规则**:
  - 接受后，双方可以查看对方的联系方式
  - 拒绝后，联系人将收到拒绝通知
  - 可以同时接受多个联系请求

#### 3.2.4 查看已发送的联系请求
- **用户角色**: 已登录用户
- **功能描述**: 查看自己发送的联系请求及处理状态
- **显示内容**:
  - 拼房需求信息
  - 联系留言
  - 请求状态（待处理、已接受、已拒绝）
  - 对方联系方式（接受后可见）

### 3.3 API接口设计

#### 3.3.1 发送联系请求
```
POST /api/contact/send
请求体:
{
  "requestId": 1,
  "message": "您好，我想和您拼房",
  "contactInfo": "13800138000"
}
响应:
{
  "code": 200,
  "message": "success",
  "data": null
}
```

#### 3.3.2 获取收到的联系请求
```
GET /api/contact/received
响应:
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "contactId": 1,
      "requestId": 1,
      "userId": 2,
      "username": "李四",
      "message": "您好，我想和您拼房",
      "contactInfo": "13800138000",
      "status": 0,
      "createTime": "2026-03-13 12:00:00"
    }
  ]
}
```

#### 3.3.3 处理联系请求
```
PUT /api/contact/{contactId}/handle
请求体:
{
  "status": 1  // 1: 接受, 2: 拒绝
}
响应:
{
  "code": 200,
  "message": "success",
  "data": null
}
```

#### 3.3.4 获取已发送的联系请求
```
GET /api/contact/sent
响应:
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "contactId": 1,
      "requestId": 1,
      "hotelName": "上海外滩茂悦大酒店",
      "ownerName": "张三",
      "message": "您好，我想和您拼房",
      "status": 1,
      "ownerContact": "13900139000",
      "createTime": "2026-03-13 12:00:00"
    }
  ]
}
```

## 4. 数据库设计

### 4.1 评论表（Comment）- 已存在
该表已在数据库中创建，包含以下字段：
- comment_id: 评论ID
- post_id: 帖子ID
- user_id: 用户ID
- content: 评论内容
- parent_id: 父评论ID
- create_time: 创建时间

### 4.2 联系请求表（ContactRequest）- 新增
需要创建新表存储联系请求信息：

```sql
CREATE TABLE ContactRequest (
    contact_id INT PRIMARY KEY IDENTITY(1,1),
    request_id INT NOT NULL,              -- 拼房请求ID
    user_id INT NOT NULL,                 -- 发起联系的用户ID
    message NVARCHAR(200),                -- 联系留言
    contact_info NVARCHAR(50),            -- 联系方式
    status INT DEFAULT 0,                 -- 状态：0-待处理，1-已接受，2-已拒绝
    create_time DATETIME DEFAULT GETDATE(),
    update_time DATETIME DEFAULT GETDATE(),
    FOREIGN KEY (request_id) REFERENCES ShareRequest(request_id),
    FOREIGN KEY (user_id) REFERENCES [User](user_id)
);

CREATE INDEX IX_ContactRequest_RequestId ON ContactRequest(request_id);
CREATE INDEX IX_ContactRequest_UserId ON ContactRequest(user_id);
CREATE INDEX IX_ContactRequest_Status ON ContactRequest(status);
```

## 5. 前端页面设计

### 5.1 评论功能
- 在拼房广场帖子详情页面添加评论区
- 评论输入框
- 评论列表展示
- 回复评论功能
- 删除评论功能

### 5.2 联系拼房人功能
- 在帖子详情页面添加"联系TA"按钮
- 联系请求弹窗
- 我的联系请求页面（收到的和发出的）

## 6. 安全性考虑

### 6.1 评论模块
- 防止XSS攻击：对评论内容进行转义
- 防止垃圾评论：限制评论频率
- 敏感词过滤：过滤不当言论

### 6.2 联系模块
- 隐私保护：联系方式仅在接受后可见
- 防骚扰：限制联系请求频率
- 举报功能：用户可以举报不当行为

## 7. 验收标准

### 7.1 评论模块
- [ ] 用户可以成功发表评论
- [ ] 评论列表正确显示
- [ ] 用户可以回复评论
- [ ] 用户可以删除自己的评论
- [ ] 评论内容正确过滤XSS

### 7.2 联系模块
- [ ] 用户可以发送联系请求
- [ ] 发布者可以查看收到的联系请求
- [ ] 发布者可以接受/拒绝联系请求
- [ ] 用户可以查看已发送的联系请求状态
- [ ] 接受后双方可以查看联系方式

## 8. 开发计划

### 8.1 后端开发
1. 创建ContactRequest实体类和Mapper
2. 实现评论相关API接口
3. 实现联系请求相关API接口
4. 编写单元测试

### 8.2 前端开发
1. 在square.html中添加评论功能
2. 创建联系请求弹窗组件
3. 创建我的联系请求页面
4. 集成测试

### 8.3 数据库
1. 执行ContactRequest表创建脚本
2. 添加必要的索引

## 9. 附录

### 9.1 状态码定义
- 评论/联系请求状态：
  - 0: 待处理
  - 1: 已接受/已确认
  - 2: 已拒绝/已取消

### 9.2 错误码定义
- 40001: 参数错误
- 40003: 无权限
- 40004: 资源不存在
- 50001: 服务器内部错误
