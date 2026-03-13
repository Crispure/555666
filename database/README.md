# 酒店拼房系统数据库配置指南

## 数据库信息

- **数据库类型**: SQL Server
- **数据库名称**: HotelShareSystem
- **默认端口**: 1433

## 快速开始

### 1. 安装 SQL Server

如果你还没有安装 SQL Server，可以下载：
- [SQL Server 2022 Express](https://www.microsoft.com/zh-cn/sql-server/sql-server-downloads) (免费版)
- 或者使用 Docker: `docker run -e "ACCEPT_EULA=Y" -e "SA_PASSWORD=YourStrong@Passw0rd" -p 1433:1433 -d mcr.microsoft.com/mssql/server:2022-latest`

### 2. 执行数据库脚本

#### 方式一：使用 SQL Server Management Studio (SSMS)

1. 打开 SSMS
2. 连接到你的 SQL Server 实例
3. 点击 "文件" -> "打开" -> "文件"
4. 选择 `hotel_share_system.sql`
5. 点击 "执行" 按钮

#### 方式二：使用 sqlcmd 命令行

```bash
sqlcmd -S localhost -U sa -P 123456 -i hotel_share_system.sql
```

#### 方式三：使用 PowerShell

```powershell
Invoke-Sqlcmd -ServerInstance "localhost" -Database "master" -Username "sa" -Password "123456" -InputFile "hotel_share_system.sql"
```

### 3. 配置应用程序

确保 `application.properties` 中的数据库连接信息正确：

```properties
spring.datasource.url=jdbc:sqlserver://localhost:1433;databaseName=HotelShareSystem
spring.datasource.username=sa
spring.datasource.password=你的密码
spring.datasource.driver-class-name=com.microsoft.sqlserver.jdbc.SQLServerDriver
```

### 4. 添加 SQL Server JDBC 驱动

确保 `pom.xml` 中包含 SQL Server 驱动依赖：

```xml
<dependency>
    <groupId>com.microsoft.sqlserver</groupId>
    <artifactId>mssql-jdbc</artifactId>
    <scope>runtime</scope>
</dependency>
```

## 数据库表结构

### 核心表

| 表名 | 说明 | 主要字段 |
|------|------|----------|
| User | 用户表 | user_id, username, phone, email, gender, age |
| Hotel | 酒店表 | hotel_id, hotel_name, city, address, star_level |
| Room | 房间表 | room_id, hotel_id, room_type, price, max_people |
| Order | 订单表 | order_id, user_id, room_id, check_in_date, total_price |

### 拼房相关表

| 表名 | 说明 | 主要字段 |
|------|------|----------|
| ShareRequest | 拼房请求表 | request_id, user_id, room_id, gender_requirement |
| ShareMatch | 拼房匹配表 | match_id, request_id, user_id, status |
| SharePost | 拼房广场帖子表 | post_id, user_id, title, content, view_count |
| Comment | 评论表 | comment_id, post_id, user_id, content |

### 信任背书表

| 表名 | 说明 | 主要字段 |
|------|------|----------|
| SocialAuth | 社交认证表 | auth_id, user_id, auth_type, auth_status |
| InterestTag | 兴趣标签表 | tag_id, tag_name |
| UserTag | 用户标签关联表 | user_tag_id, user_id, tag_id |
| TravelNote | 旅行手记表 | note_id, user_id, title, content, images |

## 初始数据

脚本执行后会自动插入以下初始数据：

### 用户
- admin (管理员)
- 李小明、王小红、张旅行、陈游戏 (测试用户)

### 酒店
- 上海外滩茂悦大酒店
- 北京国贸大酒店
- 杭州西湖国宾馆
- 成都博舍酒店
- 广州四季酒店
- 深圳湾万丽酒店

### 兴趣标签
作息规律、不打呼噜、游戏宅、干净整洁、喜欢安静、社交牛人、摄影爱好者、美食探索、运动健身、阅读、音乐、电影、旅行、商务出行、学生党

### 拼房广场帖子
4 条示例拼房帖子，包含评论数据

## 常用查询示例

### 查询所有酒店
```sql
SELECT * FROM Hotel;
```

### 查询可拼房的房间
```sql
SELECT r.*, h.hotel_name 
FROM Room r 
JOIN Hotel h ON r.hotel_id = h.hotel_id 
WHERE r.status = 0 AND r.current_people < r.max_people;
```

### 查询用户的拼房请求
```sql
SELECT sr.*, h.hotel_name, r.room_type
FROM ShareRequest sr
JOIN Room r ON sr.room_id = r.room_id
JOIN Hotel h ON r.hotel_id = h.hotel_id
WHERE sr.user_id = 1;
```

### 查询拼房广场帖子（带用户信息）
```sql
SELECT sp.*, u.username, u.avatar
FROM SharePost sp
JOIN [User] u ON sp.user_id = u.user_id
WHERE sp.status = 0
ORDER BY sp.create_time DESC;
```

### 查询用户的信任认证
```sql
SELECT sa.*, u.username
FROM SocialAuth sa
JOIN [User] u ON sa.user_id = u.user_id
WHERE sa.user_id = 1 AND sa.auth_status = 1;
```

## 故障排除

### 1. 连接失败

**问题**: `com.microsoft.sqlserver.jdbc.SQLServerException: 登录失败`

**解决**:
- 检查 SQL Server 是否正在运行
- 确认用户名和密码正确
- 确保 SQL Server 允许远程连接

### 2. 端口被占用

**问题**: `Port 1433 is already in use`

**解决**:
```sql
-- 更改 SQL Server 端口
EXEC xp_instance_regwrite 
    N'HKEY_LOCAL_MACHINE', 
    N'Software\Microsoft\MSSQLServer\MSSQLServer\SuperSocketNetLib\Tcp', 
    N'TcpPort', 
    REG_SZ, 
    N'1434'
```

### 3. 数据库已存在

脚本中已包含 `IF EXISTS` 检查，会自动删除并重新创建表。

## 备份与恢复

### 备份数据库
```sql
BACKUP DATABASE HotelShareSystem 
TO DISK = 'D:\Backup\HotelShareSystem.bak'
```

### 恢复数据库
```sql
RESTORE DATABASE HotelShareSystem 
FROM DISK = 'D:\Backup\HotelShareSystem.bak'
```

## 联系方式

如有问题，请联系开发团队。
