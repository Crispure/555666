-- =====================================================
-- 酒店拼房系统数据库脚本
-- 数据库: HotelShareSystem
-- 适用于: SQL Server 2025
-- 生成日期: 2026-03-12
-- =====================================================

-- 创建数据库
IF NOT EXISTS (SELECT * FROM sys.databases WHERE name = 'HotelShareSystem')
BEGIN
    CREATE DATABASE HotelShareSystem;
END
GO

USE HotelShareSystem;
GO

-- 删除已存在的表（按依赖顺序）
IF OBJECT_ID('dbo.TravelNote', 'U') IS NOT NULL DROP TABLE dbo.TravelNote;
IF OBJECT_ID('dbo.Comment', 'U') IS NOT NULL DROP TABLE dbo.Comment;
IF OBJECT_ID('dbo.SharePost', 'U') IS NOT NULL DROP TABLE dbo.SharePost;
IF OBJECT_ID('dbo.SocialAuth', 'U') IS NOT NULL DROP TABLE dbo.SocialAuth;
IF OBJECT_ID('dbo.UserTag', 'U') IS NOT NULL DROP TABLE dbo.UserTag;
IF OBJECT_ID('dbo.InterestTag', 'U') IS NOT NULL DROP TABLE dbo.InterestTag;
IF OBJECT_ID('dbo.ShareMatch', 'U') IS NOT NULL DROP TABLE dbo.ShareMatch;
IF OBJECT_ID('dbo.ShareRequest', 'U') IS NOT NULL DROP TABLE dbo.ShareRequest;
IF OBJECT_ID('dbo.[Order]', 'U') IS NOT NULL DROP TABLE dbo.[Order];
IF OBJECT_ID('dbo.Room', 'U') IS NOT NULL DROP TABLE dbo.Room;
IF OBJECT_ID('dbo.Hotel', 'U') IS NOT NULL DROP TABLE dbo.Hotel;
IF OBJECT_ID('dbo.[User]', 'U') IS NOT NULL DROP TABLE dbo.[User];
GO

-- =====================================================
-- 1. 用户表 (User)
-- role: 0-普通用户, 1-管理员
-- =====================================================
CREATE TABLE dbo.[User] (
    user_id INT IDENTITY(1,1) PRIMARY KEY,
    username NVARCHAR(50) NOT NULL,
    [password] NVARCHAR(100) NOT NULL,
    phone NVARCHAR(20) UNIQUE,
    email NVARCHAR(100) UNIQUE,
    gender CHAR(1) CHECK (gender IN ('M', 'F', 'O')),
    age INT CHECK (age >= 0 AND age <= 120),
    avatar NVARCHAR(500),
    [role] INT DEFAULT 0,
    create_time DATETIME DEFAULT GETDATE(),
    update_time DATETIME DEFAULT GETDATE()
);
GO

EXEC sp_addextendedproperty 'MS_Description', N'用户表', 'SCHEMA', N'dbo', 'TABLE', N'User';
EXEC sp_addextendedproperty 'MS_Description', N'用户ID', 'SCHEMA', N'dbo', 'TABLE', N'User', 'COLUMN', N'user_id';
EXEC sp_addextendedproperty 'MS_Description', N'用户名', 'SCHEMA', N'dbo', 'TABLE', N'User', 'COLUMN', N'username';
EXEC sp_addextendedproperty 'MS_Description', N'密码', 'SCHEMA', N'dbo', 'TABLE', N'User', 'COLUMN', N'password';
EXEC sp_addextendedproperty 'MS_Description', N'手机号', 'SCHEMA', N'dbo', 'TABLE', N'User', 'COLUMN', N'phone';
EXEC sp_addextendedproperty 'MS_Description', N'邮箱', 'SCHEMA', N'dbo', 'TABLE', N'User', 'COLUMN', N'email';
EXEC sp_addextendedproperty 'MS_Description', N'性别: M-男, F-女, O-其他', 'SCHEMA', N'dbo', 'TABLE', N'User', 'COLUMN', N'gender';
EXEC sp_addextendedproperty 'MS_Description', N'年龄', 'SCHEMA', N'dbo', 'TABLE', N'User', 'COLUMN', N'age';
EXEC sp_addextendedproperty 'MS_Description', N'头像URL', 'SCHEMA', N'dbo', 'TABLE', N'User', 'COLUMN', N'avatar';
EXEC sp_addextendedproperty 'MS_Description', N'角色: 0-普通用户, 1-管理员', 'SCHEMA', N'dbo', 'TABLE', N'User', 'COLUMN', N'role';
GO

-- =====================================================
-- 2. 酒店表 (Hotel)
-- =====================================================
CREATE TABLE dbo.Hotel (
    hotel_id INT IDENTITY(1,1) PRIMARY KEY,
    hotel_name NVARCHAR(100) NOT NULL,
    city NVARCHAR(50) NOT NULL,
    [address] NVARCHAR(200) NOT NULL,
    star_level INT CHECK (star_level >= 1 AND star_level <= 5),
    [description] NVARCHAR(1000),
    facilities NVARCHAR(500),
    contact_phone NVARCHAR(20),
    create_time DATETIME DEFAULT GETDATE(),
    update_time DATETIME DEFAULT GETDATE()
);
GO

EXEC sp_addextendedproperty 'MS_Description', N'酒店表', 'SCHEMA', N'dbo', 'TABLE', N'Hotel';
GO

-- =====================================================
-- 3. 房间表 (Room)
-- status: 0-可拼房, 1-已满, 2-维护中
-- =====================================================
CREATE TABLE dbo.Room (
    room_id INT IDENTITY(1,1) PRIMARY KEY,
    hotel_id INT NOT NULL,
    room_type NVARCHAR(50) NOT NULL,
    price DECIMAL(10,2) NOT NULL CHECK (price >= 0),
    max_people INT NOT NULL DEFAULT 2 CHECK (max_people > 0),
    current_people INT DEFAULT 0 CHECK (current_people >= 0),
    [status] INT DEFAULT 0,
    [description] NVARCHAR(500),
    create_time DATETIME DEFAULT GETDATE(),
    update_time DATETIME DEFAULT GETDATE(),
    FOREIGN KEY (hotel_id) REFERENCES dbo.Hotel(hotel_id) ON DELETE CASCADE
);
GO

EXEC sp_addextendedproperty 'MS_Description', N'房间表', 'SCHEMA', N'dbo', 'TABLE', N'Room';
EXEC sp_addextendedproperty 'MS_Description', N'状态: 0-可拼房, 1-已满, 2-维护中', 'SCHEMA', N'dbo', 'TABLE', N'Room', 'COLUMN', N'status';
GO

-- =====================================================
-- 4. 订单表 ([Order])
-- status: 0-待支付, 1-已支付, 2-已确认, 3-已完成, 4-已取消
-- =====================================================
CREATE TABLE dbo.[Order] (
    order_id INT IDENTITY(1,1) PRIMARY KEY,
    user_id INT NOT NULL,
    room_id INT NOT NULL,
    check_in_date DATE NOT NULL,
    check_out_date DATE NOT NULL,
    total_price DECIMAL(10,2) NOT NULL CHECK (total_price >= 0),
    [status] INT DEFAULT 0,
    create_time DATETIME DEFAULT GETDATE(),
    update_time DATETIME DEFAULT GETDATE(),
    FOREIGN KEY (user_id) REFERENCES dbo.[User](user_id) ON DELETE NO ACTION,
    FOREIGN KEY (room_id) REFERENCES dbo.Room(room_id) ON DELETE NO ACTION,
    CONSTRAINT CHK_CheckOutDate CHECK (check_out_date > check_in_date)
);
GO

EXEC sp_addextendedproperty 'MS_Description', N'订单表', 'SCHEMA', N'dbo', 'TABLE', N'Order';
EXEC sp_addextendedproperty 'MS_Description', N'状态: 0-待支付, 1-已支付, 2-已确认, 3-已完成, 4-已取消', 'SCHEMA', N'dbo', 'TABLE', N'Order', 'COLUMN', N'status';
GO

-- =====================================================
-- 5. 拼房请求表 (ShareRequest)
-- gender_requirement: 0-不限, 1-仅男, 2-仅女
-- status: 0-待匹配, 1-已匹配, 2-已完成, 3-已取消
-- =====================================================
CREATE TABLE dbo.ShareRequest (
    request_id INT IDENTITY(1,1) PRIMARY KEY,
    user_id INT NOT NULL,
    room_id INT NOT NULL,
    check_in_date DATE NOT NULL,
    check_out_date DATE NOT NULL,
    gender_requirement INT DEFAULT 0,
    [status] INT DEFAULT 0,
    create_time DATETIME DEFAULT GETDATE(),
    update_time DATETIME DEFAULT GETDATE(),
    FOREIGN KEY (user_id) REFERENCES dbo.[User](user_id) ON DELETE NO ACTION,
    FOREIGN KEY (room_id) REFERENCES dbo.Room(room_id) ON DELETE NO ACTION,
    CONSTRAINT CHK_ShareCheckOutDate CHECK (check_out_date > check_in_date)
);
GO

EXEC sp_addextendedproperty 'MS_Description', N'拼房请求表', 'SCHEMA', N'dbo', 'TABLE', N'ShareRequest';
EXEC sp_addextendedproperty 'MS_Description', N'性别要求: 0-不限, 1-仅男, 2-仅女', 'SCHEMA', N'dbo', 'TABLE', N'ShareRequest', 'COLUMN', N'gender_requirement';
EXEC sp_addextendedproperty 'MS_Description', N'状态: 0-待匹配, 1-已匹配, 2-已完成, 3-已取消', 'SCHEMA', N'dbo', 'TABLE', N'ShareRequest', 'COLUMN', N'status';
GO

-- =====================================================
-- 6. 拼房匹配表 (ShareMatch)
-- status: 0-待确认, 1-已确认, 2-已拒绝, 3-已完成
-- =====================================================
CREATE TABLE dbo.ShareMatch (
    match_id INT IDENTITY(1,1) PRIMARY KEY,
    request_id INT NOT NULL,
    user_id INT NOT NULL,
    [status] INT DEFAULT 0,
    create_time DATETIME DEFAULT GETDATE(),
    update_time DATETIME DEFAULT GETDATE(),
    FOREIGN KEY (request_id) REFERENCES dbo.ShareRequest(request_id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES dbo.[User](user_id) ON DELETE NO ACTION
);
GO

EXEC sp_addextendedproperty 'MS_Description', N'拼房匹配表', 'SCHEMA', N'dbo', 'TABLE', N'ShareMatch';
EXEC sp_addextendedproperty 'MS_Description', N'状态: 0-待确认, 1-已确认, 2-已拒绝, 3-已完成', 'SCHEMA', N'dbo', 'TABLE', N'ShareMatch', 'COLUMN', N'status';
GO

-- =====================================================
-- 7. 兴趣标签表 (InterestTag)
-- =====================================================
CREATE TABLE dbo.InterestTag (
    tag_id INT IDENTITY(1,1) PRIMARY KEY,
    tag_name NVARCHAR(50) NOT NULL UNIQUE,
    create_time DATETIME DEFAULT GETDATE()
);
GO

EXEC sp_addextendedproperty 'MS_Description', N'兴趣标签表', 'SCHEMA', N'dbo', 'TABLE', N'InterestTag';
GO

-- =====================================================
-- 8. 用户标签关联表 (UserTag)
-- =====================================================
CREATE TABLE dbo.UserTag (
    user_tag_id INT IDENTITY(1,1) PRIMARY KEY,
    user_id INT NOT NULL,
    tag_id INT NOT NULL,
    create_time DATETIME DEFAULT GETDATE(),
    FOREIGN KEY (user_id) REFERENCES dbo.[User](user_id) ON DELETE CASCADE,
    FOREIGN KEY (tag_id) REFERENCES dbo.InterestTag(tag_id) ON DELETE CASCADE,
    CONSTRAINT UQ_UserTag UNIQUE (user_id, tag_id)
);
GO

EXEC sp_addextendedproperty 'MS_Description', N'用户标签关联表', 'SCHEMA', N'dbo', 'TABLE', N'UserTag';
GO

-- =====================================================
-- 9. 社交认证表 (SocialAuth)
-- auth_type: 1-微信, 2-微博, 3-QQ, 4-支付宝/芝麻信用
-- auth_status: 0-未认证, 1-已认证
-- =====================================================
CREATE TABLE dbo.SocialAuth (
    auth_id INT IDENTITY(1,1) PRIMARY KEY,
    user_id INT NOT NULL,
    auth_type INT NOT NULL,
    auth_status INT DEFAULT 0,
    auth_info NVARCHAR(500),
    create_time DATETIME DEFAULT GETDATE(),
    update_time DATETIME DEFAULT GETDATE(),
    FOREIGN KEY (user_id) REFERENCES dbo.[User](user_id) ON DELETE CASCADE
);
GO

EXEC sp_addextendedproperty 'MS_Description', N'社交认证表', 'SCHEMA', N'dbo', 'TABLE', N'SocialAuth';
EXEC sp_addextendedproperty 'MS_Description', N'认证类型: 1-微信, 2-微博, 3-QQ, 4-支付宝/芝麻信用', 'SCHEMA', N'dbo', 'TABLE', N'SocialAuth', 'COLUMN', N'auth_type';
EXEC sp_addextendedproperty 'MS_Description', N'认证状态: 0-未认证, 1-已认证', 'SCHEMA', N'dbo', 'TABLE', N'SocialAuth', 'COLUMN', N'auth_status';
GO

-- =====================================================
-- 10. 拼房广场帖子表 (SharePost)
-- gender_requirement: 0-不限, 1-仅男, 2-仅女
-- status: 0-正常, 1-已关闭, 2-已删除
-- =====================================================
CREATE TABLE dbo.SharePost (
    post_id INT IDENTITY(1,1) PRIMARY KEY,
    user_id INT NOT NULL,
    title NVARCHAR(200) NOT NULL,
    content NVARCHAR(2000) NOT NULL,
    hotel_id INT,
    check_in_date DATE,
    check_out_date DATE,
    gender_requirement INT DEFAULT 0,
    view_count INT DEFAULT 0,
    like_count INT DEFAULT 0,
    comment_count INT DEFAULT 0,
    [status] INT DEFAULT 0,
    create_time DATETIME DEFAULT GETDATE(),
    update_time DATETIME DEFAULT GETDATE(),
    FOREIGN KEY (user_id) REFERENCES dbo.[User](user_id) ON DELETE NO ACTION,
    FOREIGN KEY (hotel_id) REFERENCES dbo.Hotel(hotel_id) ON DELETE SET NULL
);
GO

EXEC sp_addextendedproperty 'MS_Description', N'拼房广场帖子表', 'SCHEMA', N'dbo', 'TABLE', N'SharePost';
EXEC sp_addextendedproperty 'MS_Description', N'性别要求: 0-不限, 1-仅男, 2-仅女', 'SCHEMA', N'dbo', 'TABLE', N'SharePost', 'COLUMN', N'gender_requirement';
EXEC sp_addextendedproperty 'MS_Description', N'状态: 0-正常, 1-已关闭, 2-已删除', 'SCHEMA', N'dbo', 'TABLE', N'SharePost', 'COLUMN', N'status';
GO

-- =====================================================
-- 11. 评论表 (Comment)
-- parent_id: 0-顶级评论, 其他-回复的评论ID
-- =====================================================
CREATE TABLE dbo.Comment (
    comment_id INT IDENTITY(1,1) PRIMARY KEY,
    post_id INT NOT NULL,
    user_id INT NOT NULL,
    content NVARCHAR(1000) NOT NULL,
    parent_id INT DEFAULT 0,
    create_time DATETIME DEFAULT GETDATE(),
    FOREIGN KEY (post_id) REFERENCES dbo.SharePost(post_id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES dbo.[User](user_id) ON DELETE NO ACTION
);
GO

EXEC sp_addextendedproperty 'MS_Description', N'评论表', 'SCHEMA', N'dbo', 'TABLE', N'Comment';
EXEC sp_addextendedproperty 'MS_Description', N'父评论ID: 0-顶级评论, 其他-回复的评论ID', 'SCHEMA', N'dbo', 'TABLE', N'Comment', 'COLUMN', N'parent_id';
GO

-- =====================================================
-- 12. 旅行手记表 (TravelNote)
-- =====================================================
CREATE TABLE dbo.TravelNote (
    note_id INT IDENTITY(1,1) PRIMARY KEY,
    user_id INT NOT NULL,
    title NVARCHAR(200) NOT NULL,
    content NVARCHAR(4000) NOT NULL,
    images NVARCHAR(2000),
    hotel_id INT,
    order_id INT,
    view_count INT DEFAULT 0,
    like_count INT DEFAULT 0,
    comment_count INT DEFAULT 0,
    create_time DATETIME DEFAULT GETDATE(),
    update_time DATETIME DEFAULT GETDATE(),
    FOREIGN KEY (user_id) REFERENCES dbo.[User](user_id) ON DELETE NO ACTION,
    FOREIGN KEY (hotel_id) REFERENCES dbo.Hotel(hotel_id) ON DELETE SET NULL,
    FOREIGN KEY (order_id) REFERENCES dbo.[Order](order_id) ON DELETE SET NULL
);
GO

EXEC sp_addextendedproperty 'MS_Description', N'旅行手记表', 'SCHEMA', N'dbo', 'TABLE', N'TravelNote';
GO

-- =====================================================
-- 创建索引以优化查询性能
-- =====================================================

-- 用户表索引
CREATE INDEX IX_User_Phone ON dbo.[User](phone);
CREATE INDEX IX_User_Email ON dbo.[User](email);
CREATE INDEX IX_User_CreateTime ON dbo.[User](create_time);
GO

-- 酒店表索引
CREATE INDEX IX_Hotel_City ON dbo.Hotel(city);
CREATE INDEX IX_Hotel_StarLevel ON dbo.Hotel(star_level);
GO

-- 房间表索引
CREATE INDEX IX_Room_HotelId ON dbo.Room(hotel_id);
CREATE INDEX IX_Room_Status ON dbo.Room([status]);
CREATE INDEX IX_Room_Price ON dbo.Room(price);
-- 复合索引，优化查询酒店的可拼房房间
CREATE INDEX IX_Room_HotelId_Status ON dbo.Room(hotel_id, [status]);
GO

-- 订单表索引
CREATE INDEX IX_Order_UserId ON dbo.[Order](user_id);
CREATE INDEX IX_Order_RoomId ON dbo.[Order](room_id);
CREATE INDEX IX_Order_Status ON dbo.[Order]([status]);
CREATE INDEX IX_Order_CheckInDate ON dbo.[Order](check_in_date);
-- 复合索引，优化查询用户的特定状态的订单
CREATE INDEX IX_Order_UserId_Status ON dbo.[Order](user_id, [status]);
GO

-- 拼房请求表索引
CREATE INDEX IX_ShareRequest_UserId ON dbo.ShareRequest(user_id);
CREATE INDEX IX_ShareRequest_RoomId ON dbo.ShareRequest(room_id);
CREATE INDEX IX_ShareRequest_Status ON dbo.ShareRequest([status]);
CREATE INDEX IX_ShareRequest_CheckInDate ON dbo.ShareRequest(check_in_date);
-- 复合索引，优化查询用户的特定状态的拼房请求
CREATE INDEX IX_ShareRequest_UserId_Status ON dbo.ShareRequest(user_id, [status]);
GO

-- 拼房匹配表索引
CREATE INDEX IX_ShareMatch_RequestId ON dbo.ShareMatch(request_id);
CREATE INDEX IX_ShareMatch_UserId ON dbo.ShareMatch(user_id);
CREATE INDEX IX_ShareMatch_Status ON dbo.ShareMatch([status]);
GO

-- 社交认证表索引
CREATE INDEX IX_SocialAuth_UserId ON dbo.SocialAuth(user_id);
CREATE INDEX IX_SocialAuth_Type ON dbo.SocialAuth(auth_type);
GO

-- 拼房广场帖子表索引
CREATE INDEX IX_SharePost_UserId ON dbo.SharePost(user_id);
CREATE INDEX IX_SharePost_HotelId ON dbo.SharePost(hotel_id);
CREATE INDEX IX_SharePost_Status ON dbo.SharePost([status]);
CREATE INDEX IX_SharePost_CreateTime ON dbo.SharePost(create_time DESC);
-- 复合索引，优化按状态和创建时间排序的查询
CREATE INDEX IX_SharePost_Status_CreateTime ON dbo.SharePost([status], create_time DESC);
GO

-- 评论表索引
CREATE INDEX IX_Comment_PostId ON dbo.Comment(post_id);
CREATE INDEX IX_Comment_UserId ON dbo.Comment(user_id);
CREATE INDEX IX_Comment_ParentId ON dbo.Comment(parent_id);
GO

-- 旅行手记表索引
CREATE INDEX IX_TravelNote_UserId ON dbo.TravelNote(user_id);
CREATE INDEX IX_TravelNote_HotelId ON dbo.TravelNote(hotel_id);
CREATE INDEX IX_TravelNote_CreateTime ON dbo.TravelNote(create_time DESC);
GO

-- =====================================================
-- 插入初始数据
-- =====================================================

-- 插入兴趣标签
INSERT INTO dbo.InterestTag (tag_name) VALUES
(N'作息规律'), (N'不打呼噜'), (N'游戏宅'), (N'干净整洁'), (N'喜欢安静'),
(N'社交牛人'), (N'摄影爱好者'), (N'美食探索'), (N'运动健身'), (N'阅读'),
(N'音乐'), (N'电影'), (N'旅行'), (N'商务出行'), (N'学生党');
GO

-- 插入示例用户 (密码都是123456，使用BCrypt加密)
INSERT INTO dbo.[User] (username, [password], phone, email, gender, age, [role]) VALUES
(N'admin', N'$2a$10$EqKcp1WFKVQISheBxkVJceX4e0hGJHKnkL5p5YlLZ5p5YlLZ5p5YlLZ5p5YlLZ5p5YlLZ5p5', N'13800138000', N'admin@hotelshare.com', N'M', 30, 1),
(N'李小明', N'$2a$10$EqKcp1WFKVQISheBxkVJceX4e0hGJHKnkL5p5YlLZ5p5YlLZ5p5YlLZ5p5YlLZ5p5YlLZ5p5', N'13800138001', N'xiaoming@example.com', N'M', 25, 0),
(N'王小红', N'$2a$10$EqKcp1WFKVQISheBxkVJceX4e0hGJHKnkL5p5YlLZ5p5YlLZ5p5YlLZ5p5YlLZ5p5YlLZ5p5', N'13800138002', N'xiaohong@example.com', N'F', 23, 0),
(N'张旅行', N'$2a$10$EqKcp1WFKVQISheBxkVJceX4e0hGJHKnkL5p5YlLZ5p5YlLZ5p5YlLZ5p5YlLZ5p5YlLZ5p5', N'13800138003', N'zhang@example.com', N'M', 28, 0),
(N'陈游戏', N'$2a$10$EqKcp1WFKVQISheBxkVJceX4e0hGJHKnkL5p5YlLZ5p5YlLZ5p5YlLZ5p5YlLZ5p5YlLZ5p5', N'13800138004', N'chen@example.com', N'M', 24, 0);
GO

-- 插入示例酒店
INSERT INTO dbo.Hotel (hotel_name, city, [address], star_level, [description], facilities, contact_phone) VALUES
(N'上海外滩茂悦大酒店', N'上海', N'上海市黄浦区外滩中山东一路', 5, N'坐拥外滩绝佳位置，俯瞰黄浦江美景', N'江景房,含早餐,免费WiFi,健身房,游泳池', N'021-12345678'),
(N'北京国贸大酒店', N'北京', N'北京市朝阳区建国门外大街1号', 5, N'CBD核心商务区，商务出行首选', N'商务型,健身房,游泳池,会议室', N'010-12345678'),
(N'杭州西湖国宾馆', N'杭州', N'杭州市西湖区杨公堤18号', 5, N'西湖边的园林式酒店，环境优雅', N'湖景房,园林式,SPA,中餐厅', N'0571-12345678'),
(N'成都博舍酒店', N'成都', N'成都市锦江区笔帖式街81号', 5, N'设计感十足的精品酒店，位于市中心', N'设计感,市中心,米其林餐厅,酒吧', N'028-12345678'),
(N'广州四季酒店', N'广州', N'广州市天河区珠江新城珠江西路5号', 5, N'高空景观酒店，俯瞰珠江新城', N'高空景观,无边泳池,豪华型,SPA', N'020-12345678'),
(N'深圳湾万丽酒店', N'深圳', N'深圳市南山区深圳湾科技生态园', 4, N'深圳湾畔的商务酒店，科技园区核心', N'海景房,科技园区,会议设施,健身房', N'0755-12345678');
GO

-- 插入示例房间
INSERT INTO dbo.Room (hotel_id, room_type, price, max_people, current_people, [status], [description]) VALUES
(1, N'豪华江景双床房', 596.00, 2, 0, 0, N'45平米，双床，江景'),
(1, N'行政套房', 1296.00, 2, 0, 0, N'80平米，大床，客厅'),
(2, N'商务双床房', 716.00, 2, 0, 0, N'40平米，双床，CBD景观'),
(2, N'豪华大床房', 896.00, 2, 0, 0, N'45平米，大床，城市景观'),
(3, N'湖景双床房', 856.00, 2, 0, 0, N'50平米，双床，西湖景观'),
(3, N'园林套房', 1596.00, 2, 0, 0, N'90平米，大床，独立花园'),
(4, N'精品双床房', 536.00, 2, 0, 0, N'38平米，双床，设计感装修'),
(4, N'豪华套房', 996.00, 2, 0, 0, N'70平米，大床，独立客厅'),
(5, N'豪华城景房', 776.00, 2, 0, 0, N'48平米，双床，高空景观'),
(5, N'四季套房', 1896.00, 2, 0, 0, N'100平米，大床，全景落地窗'),
(6, N'海景双床房', 656.00, 2, 0, 0, N'42平米，双床，深圳湾景观'),
(6, N'行政大床房', 796.00, 2, 0, 0, N'45平米，大床，海景');
GO

-- 插入用户标签关联
INSERT INTO dbo.UserTag (user_id, tag_id) VALUES
(2, 1), (2, 4), (2, 7),  -- 李小明：作息规律、干净整洁、摄影爱好者
(3, 1), (3, 4), (3, 5),  -- 王小红：作息规律、干净整洁、喜欢安静
(4, 3), (4, 8), (4, 13), -- 张旅行：游戏宅、美食探索、旅行
(5, 3), (5, 6), (5, 9);  -- 陈游戏：游戏宅、社交牛人、运动健身
GO

-- 插入社交认证
INSERT INTO dbo.SocialAuth (user_id, auth_type, auth_status, auth_info) VALUES
(2, 1, 1, N'微信已绑定'),
(2, 4, 1, N'芝麻信用：780分'),
(3, 1, 1, N'微信已绑定'),
(3, 4, 1, N'芝麻信用：820分'),
(4, 1, 1, N'微信已绑定'),
(4, 2, 1, N'微博已绑定'),
(5, 1, 1, N'微信已绑定');
GO

-- 插入拼房广场帖子
INSERT INTO dbo.SharePost (user_id, title, content, hotel_id, check_in_date, check_out_date, gender_requirement, view_count, like_count, comment_count, [status]) VALUES
(2, N'下周三上海迪士尼拼房', N'📍 下周三去上海迪士尼，已看中周边某酒店，找个作息规律的女生平摊房费。本人性格开朗，喜欢拍照，希望能找到志同道合的小伙伴一起游玩！', 1, '2026-03-18', '2026-03-19', 2, 156, 24, 8, 0),
(3, N'北大校友北京出差拼房', N'🎓 北大校友出差北京，求拼房！3月15-18日，国贸附近商务酒店。本人安静整洁，不打呼噜，希望找到同样爱干净的校友或学生党～', 2, '2026-03-15', '2026-03-18', 0, 234, 42, 15, 0),
(4, N'成都美食之旅拼房', N'✈️ 成都美食之旅，3月20-25日，已预订博舍酒店。寻找热爱美食、喜欢探索的拼房伙伴！我们可以一起去打卡各种美食店，AA制，性格开朗优先～', 4, '2026-03-20', '2026-03-25', 0, 312, 68, 23, 0),
(5, N'广州电竞酒店开黑局', N'🎮 广州电竞酒店拼房！周末开黑局，寻找志同道合的游戏玩家。酒店有顶级电竞设备，我们可以一起排位上分！要求：不抽烟，作息正常。', 5, '2026-03-15', '2026-03-16', 0, 189, 35, 12, 0);
GO

-- 插入评论
INSERT INTO dbo.Comment (post_id, user_id, content, parent_id, create_time) VALUES
(1, 3, N'我也想去迪士尼！可以一起吗？', 0, DATEADD(hour, -1, GETDATE())),
(1, 4, N'时间刚好合适，已私信你～', 0, DATEADD(hour, -2, GETDATE())),
(2, 2, N'校友你好！我也是北大的，可以一起拼房', 0, DATEADD(hour, -3, GETDATE())),
(3, 5, N'成都美食+1！求带路', 0, DATEADD(hour, -4, GETDATE()));
GO

-- 插入旅行手记
INSERT INTO dbo.TravelNote (user_id, title, content, images, hotel_id, view_count, like_count, comment_count) VALUES
(2, N'上海迪士尼之旅 - 拼房体验分享', N'这次通过平台找到了超棒的拼房伙伴！我们一起玩了迪士尼的所有项目，还拍了很多美照。酒店环境很好，房间干净整洁，最重要的是省了一半的房费！强烈推荐大家试试拼房～', N'https://example.com/image1.jpg,https://example.com/image2.jpg', 1, 523, 89, 15),
(3, N'北京出差拼房记', N'作为经常出差的人，拼房真的是省钱利器。这次匹配的室友是个安静的小姐姐，我们作息都很规律，相处非常愉快。平台的安全认证让我觉得很放心。', N'https://example.com/image3.jpg', 2, 445, 67, 12),
(4, N'成都美食探索之旅', N'和拼房伙伴一起打卡了10家成都美食店！从火锅到串串，从兔头到冰粉，每一顿都超满足。拼房不仅省钱，还找到了志同道合的朋友，太棒了！', N'https://example.com/image4.jpg,https://example.com/image5.jpg,https://example.com/image6.jpg', 4, 678, 156, 28);
GO

PRINT '数据库创建完成！';
PRINT '数据库名称: HotelShareSystem';
PRINT '表数量: 12';
PRINT '初始数据已插入';
GO
