# 酒店管理功能文档

## 1. 功能概述

酒店管理模块负责系统中酒店信息的管理，包括酒店的增删改查、酒店搜索、酒店详情展示等功能。

## 2. 功能列表

### 2.1 获取酒店列表
- **功能描述**: 分页获取酒店列表
- **API**: `GET /api/hotel/list`
- **权限**: 公开
- **输入参数**:
  | 参数名 | 类型 | 必填 | 说明 |
  |--------|------|------|------|
  | current | Long | 否 | 当前页码，默认1 |
  | size | Long | 否 | 每页数量，默认10 |
  | city | String | 否 | 城市筛选 |
  | starLevel | Integer | 否 | 星级筛选 |
- **返回数据**: 分页酒店列表

### 2.2 获取酒店详情
- **功能描述**: 获取酒店详细信息及房间列表
- **API**: `GET /api/hotel/{id}`
- **权限**: 公开
- **返回数据**: 酒店详情 + 房间列表

### 2.3 搜索酒店
- **功能描述**: 根据条件搜索酒店
- **API**: `POST /api/hotel/search`
- **权限**: 公开
- **输入参数**:
  | 参数名 | 类型 | 必填 | 说明 |
  |--------|------|------|------|
  | keyword | String | 否 | 关键词（酒店名/城市） |
  | city | String | 否 | 城市 |
  | starLevel | Integer | 否 | 星级 |
  | minPrice | Double | 否 | 最低价格 |
  | maxPrice | Double | 否 | 最高价格 |
  | checkInDate | String | 否 | 入住日期 |
  | checkOutDate | String | 否 | 退房日期 |
  | sortBy | String | 否 | 排序字段 |
  | sortOrder | String | 否 | 排序方式（asc/desc） |

### 2.4 管理员添加酒店
- **功能描述**: 管理员添加新酒店
- **API**: `POST /api/admin/hotel`
- **权限**: 管理员
- **输入参数**:
  | 参数名 | 类型 | 必填 | 说明 |
  |--------|------|------|------|
  | hotelName | String | 是 | 酒店名称 |
  | city | String | 是 | 城市 |
  | address | String | 是 | 详细地址 |
  | starLevel | Integer | 是 | 星级（1-5） |
  | description | String | 否 | 酒店描述 |
  | facilities | String | 否 | 设施（JSON） |
  | images | String | 否 | 图片（JSON数组） |
  | phone | String | 否 | 联系电话 |

### 2.5 管理员更新酒店
- **功能描述**: 管理员更新酒店信息
- **API**: `PUT /api/admin/hotel/{id}`
- **权限**: 管理员
- **可更新字段**: 所有字段

### 2.6 管理员删除酒店
- **功能描述**: 管理员删除酒店
- **API**: `DELETE /api/admin/hotel/{id}`
- **权限**: 管理员
- **业务规则**: 删除酒店前检查是否有关联订单

### 2.7 获取热门酒店
- **功能描述**: 获取热门酒店推荐
- **API**: `GET /api/hotel/hot`
- **权限**: 公开
- **返回数据**: 前10热门酒店

### 2.8 获取城市列表
- **功能描述**: 获取所有酒店所在城市
- **API**: `GET /api/hotel/cities`
- **权限**: 公开

## 3. 数据库设计

### Hotel表
| 字段名 | 类型 | 说明 |
|--------|------|------|
| hotel_id | INT | 主键，自增 |
| hotel_name | NVARCHAR(100) | 酒店名称 |
| city | NVARCHAR(50) | 城市 |
| address | NVARCHAR(200) | 详细地址 |
| star_level | INT | 星级（1-5） |
| description | NVARCHAR(500) | 酒店描述 |
| facilities | NVARCHAR(MAX) | 设施（JSON） |
| images | NVARCHAR(MAX) | 图片（JSON数组） |
| phone | VARCHAR(20) | 联系电话 |
| rating | DECIMAL(2,1) | 评分（0-5） |
| status | INT | 状态（0:下架, 1:正常） |
| create_time | DATETIME | 创建时间 |
| update_time | DATETIME | 更新时间 |

## 4. 索引设计

```sql
CREATE INDEX IX_Hotel_City ON Hotel(city);
CREATE INDEX IX_Hotel_StarLevel ON Hotel(star_level);
CREATE INDEX IX_Hotel_Status ON Hotel(status);
CREATE INDEX IX_Hotel_Rating ON Hotel(rating DESC);
```

## 5. 业务规则

1. 酒店名称在同一城市内不能重复
2. 星级范围1-5
3. 删除酒店时需检查是否有关联房间和订单
4. 图片存储为JSON数组格式
5. 设施信息存储为JSON对象格式

## 6. 错误码

| 错误码 | 说明 |
|--------|------|
| 200 | 成功 |
| 400 | 参数错误 |
| 404 | 酒店不存在 |
| 409 | 酒店名称已存在 |
| 500 | 服务器错误 |
