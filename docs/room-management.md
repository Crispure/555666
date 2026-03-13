# 房间管理功能文档

## 1. 功能概述

房间管理模块负责酒店房间信息的管理，包括房间的增删改查、房间状态管理、价格管理等。

## 2. 功能列表

### 2.1 获取房间列表
- **功能描述**: 获取酒店房间列表（分页）
- **API**: `GET /api/room/list`
- **权限**: 公开
- **输入参数**:
  | 参数名 | 类型 | 必填 | 说明 |
  |--------|------|------|------|
  | current | Long | 否 | 当前页码，默认1 |
  | size | Long | 否 | 每页数量，默认10 |
  | hotelId | Integer | 否 | 酒店ID筛选 |

### 2.2 获取房间详情
- **功能描述**: 获取房间详细信息
- **API**: `GET /api/room/{id}`
- **权限**: 公开
- **返回数据**: 房间完整信息，包含酒店信息

### 2.3 搜索房间
- **功能描述**: 根据条件搜索房间
- **API**: `POST /api/room/search`
- **权限**: 公开
- **输入参数**:
  | 参数名 | 类型 | 必填 | 说明 |
  |--------|------|------|------|
  | city | String | 否 | 城市 |
  | checkInDate | String | 否 | 入住日期 |
  | checkOutDate | String | 否 | 退房日期 |
  | minPrice | BigDecimal | 否 | 最低价格 |
  | maxPrice | BigDecimal | 否 | 最高价格 |
  | roomType | String | 否 | 房间类型 |
  | current | Long | 否 | 当前页码 |
  | size | Long | 否 | 每页数量 |

### 2.4 管理员添加房间
- **功能描述**: 管理员添加新房间
- **API**: `POST /api/admin/room`
- **权限**: 管理员
- **输入参数**:
  | 参数名 | 类型 | 必填 | 说明 |
  |--------|------|------|------|
  | hotelId | Integer | 是 | 所属酒店ID |
  | roomType | String | 是 | 房间类型 |
  | price | BigDecimal | 是 | 价格 |
  | maxOccupancy | Integer | 是 | 最大入住人数 |
  | facilities | String | 否 | 设施信息（JSON） |
  | images | String | 否 | 图片URL（JSON数组） |
  | status | Integer | 否 | 状态，默认1 |

### 2.5 管理员更新房间
- **功能描述**: 管理员更新房间信息
- **API**: `PUT /api/admin/room/{id}`
- **权限**: 管理员

### 2.6 管理员删除房间
- **功能描述**: 管理员删除房间
- **API**: `DELETE /api/admin/room/{id}`
- **权限**: 管理员
- **业务规则**: 删除前检查是否有关联订单

### 2.7 获取房间入住率统计
- **功能描述**: 获取房间入住率统计数据
- **API**: `GET /api/admin/stats/occupancy`
- **权限**: 管理员
- **返回数据**:
  - 总房间数
  - 已入住房间数
  - 入住率

## 3. 数据库设计

### Room表
| 字段名 | 类型 | 说明 |
|--------|------|------|
| room_id | INT | 主键，自增 |
| hotel_id | INT | 外键，关联酒店 |
| room_type | VARCHAR(50) | 房间类型 |
| price | DECIMAL(10,2) | 价格 |
| max_occupancy | INT | 最大入住人数 |
| facilities | NVARCHAR(MAX) | 设施信息（JSON） |
| images | NVARCHAR(MAX) | 图片URL（JSON数组） |
| status | INT | 状态（0:不可用, 1:可用） |
| create_time | DATETIME | 创建时间 |
| update_time | DATETIME | 更新时间 |

## 4. 业务规则

1. **房间状态管理**:
   - 可用：可以预订
   - 不可用：维护中或已下线

2. **价格规则**:
   - 价格必须大于0
   - 支持动态定价

3. **入住人数限制**:
   - 最大入住人数必须大于0
   - 预订时检查人数限制

## 5. 错误码

| 错误码 | 说明 |
|--------|------|
| 200 | 成功 |
| 400 | 参数错误 |
| 404 | 房间不存在 |
| 409 | 房间已被预订 |
| 500 | 服务器错误 |
