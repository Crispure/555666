-- =====================================================
-- 酒店拼房系统 - 补充缺失的表
-- 执行日期: 2026-03-15
-- =====================================================

USE HotelShareSystem;
GO

-- =====================================================
-- 1. 联系请求表 (ContactRequest)
-- status: 0-待处理, 1-已接受, 2-已拒绝
-- =====================================================
IF OBJECT_ID('dbo.ContactRequest', 'U') IS NOT NULL DROP TABLE dbo.ContactRequest;
GO

CREATE TABLE dbo.ContactRequest (
    contact_id INT IDENTITY(1,1) PRIMARY KEY,
    request_id INT NOT NULL,
    user_id INT NOT NULL,
    message NVARCHAR(500),
    contact_info NVARCHAR(200),
    contact_info_encrypted NVARCHAR(500),
    status INT DEFAULT 0,
    create_time DATETIME DEFAULT GETDATE(),
    update_time DATETIME DEFAULT GETDATE(),
    FOREIGN KEY (request_id) REFERENCES dbo.ShareRequest(request_id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES dbo.[User](user_id) ON DELETE NO ACTION
);
GO

EXEC sp_addextendedproperty 'MS_Description', N'联系请求表', 'SCHEMA', N'dbo', 'TABLE', N'ContactRequest';
EXEC sp_addextendedproperty 'MS_Description', N'状态: 0-待处理, 1-已接受, 2-已拒绝', 'SCHEMA', N'dbo', 'TABLE', N'ContactRequest', 'COLUMN', N'status';
GO

-- =====================================================
-- 2. 拼房需求表 (ShareDemand)
-- status: 0-寻找中, 1-已匹配, 2-已关闭
-- gender_requirement: 0-不限, 1-仅男, 2-仅女
-- =====================================================
IF OBJECT_ID('dbo.ShareDemand', 'U') IS NOT NULL DROP TABLE dbo.ShareDemand;
GO

CREATE TABLE dbo.ShareDemand (
    demand_id INT IDENTITY(1,1) PRIMARY KEY,
    user_id INT NOT NULL,
    hotel_id INT,
    room_id INT,
    check_in_date DATE NOT NULL,
    check_out_date DATE NOT NULL,
    max_budget DECIMAL(10,2) CHECK (max_budget >= 0),
    gender_requirement INT DEFAULT 0,
    status INT DEFAULT 0,
    remark NVARCHAR(500),
    min_people INT DEFAULT 1,
    max_people INT DEFAULT 2,
    current_people INT DEFAULT 1,
    create_time DATETIME DEFAULT GETDATE(),
    update_time DATETIME DEFAULT GETDATE(),
    FOREIGN KEY (user_id) REFERENCES dbo.[User](user_id) ON DELETE NO ACTION,
    FOREIGN KEY (hotel_id) REFERENCES dbo.Hotel(hotel_id) ON DELETE SET NULL,
    FOREIGN KEY (room_id) REFERENCES dbo.Room(room_id) ON DELETE SET NULL,
    CONSTRAINT CHK_DemandCheckOutDate CHECK (check_out_date > check_in_date)
);
GO

EXEC sp_addextendedproperty 'MS_Description', N'拼房需求表', 'SCHEMA', N'dbo', 'TABLE', N'ShareDemand';
EXEC sp_addextendedproperty 'MS_Description', N'状态: 0-寻找中, 1-已匹配, 2-已关闭', 'SCHEMA', N'dbo', 'TABLE', N'ShareDemand', 'COLUMN', N'status';
EXEC sp_addextendedproperty 'MS_Description', N'性别要求: 0-不限, 1-仅男, 2-仅女', 'SCHEMA', N'dbo', 'TABLE', N'ShareDemand', 'COLUMN', N'gender_requirement';
GO

-- =====================================================
-- 3. 需求消息表 (DemandMessage)
-- is_read: 0-未读, 1-已读
-- =====================================================
IF OBJECT_ID('dbo.DemandMessage', 'U') IS NOT NULL DROP TABLE dbo.DemandMessage;
GO

CREATE TABLE dbo.DemandMessage (
    message_id INT IDENTITY(1,1) PRIMARY KEY,
    demand_id INT NOT NULL,
    sender_id INT NOT NULL,
    receiver_id INT NOT NULL,
    content NVARCHAR(1000) NOT NULL,
    is_read INT DEFAULT 0,
    create_time DATETIME DEFAULT GETDATE(),
    FOREIGN KEY (demand_id) REFERENCES dbo.ShareDemand(demand_id) ON DELETE CASCADE,
    FOREIGN KEY (sender_id) REFERENCES dbo.[User](user_id) ON DELETE NO ACTION,
    FOREIGN KEY (receiver_id) REFERENCES dbo.[User](user_id) ON DELETE NO ACTION
);
GO

EXEC sp_addextendedproperty 'MS_Description', N'需求消息表', 'SCHEMA', N'dbo', 'TABLE', N'DemandMessage';
EXEC sp_addextendedproperty 'MS_Description', N'是否已读: 0-未读, 1-已读', 'SCHEMA', N'dbo', 'TABLE', N'DemandMessage', 'COLUMN', N'is_read';
GO

-- =====================================================
-- 4. 通知表 (Notification)
-- type: 0-系统通知, 1-匹配通知, 2-订单通知, 3-信用通知
-- is_read: 0-未读, 1-已读
-- =====================================================
IF OBJECT_ID('dbo.Notification', 'U') IS NOT NULL DROP TABLE dbo.Notification;
GO

CREATE TABLE dbo.Notification (
    notification_id INT IDENTITY(1,1) PRIMARY KEY,
    user_id INT NOT NULL,
    type INT DEFAULT 0,
    title NVARCHAR(100) NOT NULL,
    content NVARCHAR(500),
    related_id INT,
    is_read INT DEFAULT 0,
    create_time DATETIME DEFAULT GETDATE(),
    FOREIGN KEY (user_id) REFERENCES dbo.[User](user_id) ON DELETE CASCADE
);
GO

EXEC sp_addextendedproperty 'MS_Description', N'通知表', 'SCHEMA', N'dbo', 'TABLE', N'Notification';
EXEC sp_addextendedproperty 'MS_Description', N'类型: 0-系统通知, 1-匹配通知, 2-订单通知, 3-信用通知', 'SCHEMA', N'dbo', 'TABLE', N'Notification', 'COLUMN', N'type';
EXEC sp_addextendedproperty 'MS_Description', N'是否已读: 0-未读, 1-已读', 'SCHEMA', N'dbo', 'TABLE', N'Notification', 'COLUMN', N'is_read';
GO

-- =====================================================
-- 5. 需求参与者表 (DemandParticipant)
-- status: 0-待确认, 1-已确认, 2-已取消
-- =====================================================
IF OBJECT_ID('dbo.DemandParticipant', 'U') IS NOT NULL DROP TABLE dbo.DemandParticipant;
GO

CREATE TABLE dbo.DemandParticipant (
    participant_id INT IDENTITY(1,1) PRIMARY KEY,
    demand_id INT NOT NULL,
    user_id INT NOT NULL,
    remark NVARCHAR(200),
    status INT DEFAULT 0,
    join_time DATETIME DEFAULT GETDATE(),
    FOREIGN KEY (demand_id) REFERENCES dbo.ShareDemand(demand_id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES dbo.[User](user_id) ON DELETE NO ACTION,
    CONSTRAINT UQ_DemandParticipant UNIQUE (demand_id, user_id)
);
GO

EXEC sp_addextendedproperty 'MS_Description', N'需求参与者表', 'SCHEMA', N'dbo', 'TABLE', N'DemandParticipant';
EXEC sp_addextendedproperty 'MS_Description', N'状态: 0-待确认, 1-已确认, 2-已取消', 'SCHEMA', N'dbo', 'TABLE', N'DemandParticipant', 'COLUMN', N'status';
GO

-- =====================================================
-- 6. 用户信用表 (UserCredit)
-- =====================================================
IF OBJECT_ID('dbo.UserCredit', 'U') IS NOT NULL DROP TABLE dbo.UserCredit;
GO

CREATE TABLE dbo.UserCredit (
    credit_id INT IDENTITY(1,1) PRIMARY KEY,
    user_id INT NOT NULL,
    total_credit INT DEFAULT 0,
    positive_count INT DEFAULT 0,
    negative_count INT DEFAULT 0,
    update_time DATETIME DEFAULT GETDATE(),
    FOREIGN KEY (user_id) REFERENCES dbo.[User](user_id) ON DELETE CASCADE,
    CONSTRAINT UQ_UserCredit_UserId UNIQUE (user_id)
);
GO

EXEC sp_addextendedproperty 'MS_Description', N'用户信用表', 'SCHEMA', N'dbo', 'TABLE', N'UserCredit';
GO

-- =====================================================
-- 7. 房间评价表 (RoomReview)
-- status: 0-正常, 1-已删除
-- =====================================================
IF OBJECT_ID('dbo.RoomReview', 'U') IS NOT NULL DROP TABLE dbo.RoomReview;
GO

CREATE TABLE dbo.RoomReview (
    review_id INT IDENTITY(1,1) PRIMARY KEY,
    room_id INT NOT NULL,
    user_id INT NOT NULL,
    rating INT NOT NULL CHECK (rating >= 1 AND rating <= 5),
    content NVARCHAR(1000),
    status INT DEFAULT 0,
    create_time DATETIME DEFAULT GETDATE(),
    update_time DATETIME DEFAULT GETDATE(),
    FOREIGN KEY (room_id) REFERENCES dbo.Room(room_id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES dbo.[User](user_id) ON DELETE NO ACTION
);
GO

EXEC sp_addextendedproperty 'MS_Description', N'房间评价表', 'SCHEMA', N'dbo', 'TABLE', N'RoomReview';
EXEC sp_addextendedproperty 'MS_Description', N'评分: 1-5分', 'SCHEMA', N'dbo', 'TABLE', N'RoomReview', 'COLUMN', N'rating';
GO

-- =====================================================
-- 8. 房间图片表 (RoomImage)
-- =====================================================
IF OBJECT_ID('dbo.RoomImage', 'U') IS NOT NULL DROP TABLE dbo.RoomImage;
GO

CREATE TABLE dbo.RoomImage (
    image_id INT IDENTITY(1,1) PRIMARY KEY,
    room_id INT NOT NULL,
    image_url NVARCHAR(500) NOT NULL,
    description NVARCHAR(200),
    sort_order INT DEFAULT 0,
    create_time DATETIME DEFAULT GETDATE(),
    FOREIGN KEY (room_id) REFERENCES dbo.Room(room_id) ON DELETE CASCADE
);
GO

EXEC sp_addextendedproperty 'MS_Description', N'房间图片表', 'SCHEMA', N'dbo', 'TABLE', N'RoomImage';
GO

-- =====================================================
-- 9. 举报表 (Report)
-- report_type: 0-用户, 1-帖子, 2-评论, 3-订单
-- status: 0-待处理, 1-已处理, 2-已驳回
-- =====================================================
IF OBJECT_ID('dbo.Report', 'U') IS NOT NULL DROP TABLE dbo.Report;
GO

CREATE TABLE dbo.Report (
    report_id INT IDENTITY(1,1) PRIMARY KEY,
    reporter_id INT NOT NULL,
    reported_user_id INT,
    report_type INT DEFAULT 0,
    related_id INT,
    reason INT DEFAULT 0,
    description NVARCHAR(500),
    status INT DEFAULT 0,
    handler_id INT,
    handle_result NVARCHAR(500),
    handle_time DATETIME,
    create_time DATETIME DEFAULT GETDATE(),
    FOREIGN KEY (reporter_id) REFERENCES dbo.[User](user_id) ON DELETE NO ACTION,
    FOREIGN KEY (reported_user_id) REFERENCES dbo.[User](user_id) ON DELETE SET NULL
);
GO

EXEC sp_addextendedproperty 'MS_Description', N'举报表', 'SCHEMA', N'dbo', 'TABLE', N'Report';
EXEC sp_addextendedproperty 'MS_Description', N'举报类型: 0-用户, 1-帖子, 2-评论, 3-订单', 'SCHEMA', N'dbo', 'TABLE', N'Report', 'COLUMN', N'report_type';
EXEC sp_addextendedproperty 'MS_Description', N'状态: 0-待处理, 1-已处理, 2-已驳回', 'SCHEMA', N'dbo', 'TABLE', N'Report', 'COLUMN', N'status';
GO

-- =====================================================
-- 10. 退款记录表 (RefundRecord)
-- status: 0-待处理, 1-已退款, 2-已拒绝
-- =====================================================
IF OBJECT_ID('dbo.RefundRecord', 'U') IS NOT NULL DROP TABLE dbo.RefundRecord;
GO

CREATE TABLE dbo.RefundRecord (
    refund_id INT IDENTITY(1,1) PRIMARY KEY,
    order_id INT NOT NULL,
    user_id INT NOT NULL,
    refund_no NVARCHAR(50) NOT NULL,
    refund_amount DECIMAL(10,2) NOT NULL CHECK (refund_amount >= 0),
    refund_reason NVARCHAR(500),
    status INT DEFAULT 0,
    handler_id NVARCHAR(50),
    handle_result NVARCHAR(500),
    create_time DATETIME DEFAULT GETDATE(),
    handle_time DATETIME,
    FOREIGN KEY (order_id) REFERENCES dbo.[Order](order_id) ON DELETE NO ACTION,
    FOREIGN KEY (user_id) REFERENCES dbo.[User](user_id) ON DELETE NO ACTION
);
GO

EXEC sp_addextendedproperty 'MS_Description', N'退款记录表', 'SCHEMA', N'dbo', 'TABLE', N'RefundRecord';
EXEC sp_addextendedproperty 'MS_Description', N'状态: 0-待处理, 1-已退款, 2-已拒绝', 'SCHEMA', N'dbo', 'TABLE', N'RefundRecord', 'COLUMN', N'status';
GO

-- =====================================================
-- 11. 帖子分享表 (PostShare)
-- =====================================================
IF OBJECT_ID('dbo.PostShare', 'U') IS NOT NULL DROP TABLE dbo.PostShare;
GO

CREATE TABLE dbo.PostShare (
    share_id INT IDENTITY(1,1) PRIMARY KEY,
    user_id INT NOT NULL,
    post_id INT NOT NULL,
    share_type NVARCHAR(20),
    create_time DATETIME DEFAULT GETDATE(),
    FOREIGN KEY (user_id) REFERENCES dbo.[User](user_id) ON DELETE NO ACTION,
    FOREIGN KEY (post_id) REFERENCES dbo.SharePost(post_id) ON DELETE CASCADE
);
GO

EXEC sp_addextendedproperty 'MS_Description', N'帖子分享表', 'SCHEMA', N'dbo', 'TABLE', N'PostShare';
GO

-- =====================================================
-- 12. 帖子收藏表 (PostFavorite)
-- =====================================================
IF OBJECT_ID('dbo.PostFavorite', 'U') IS NOT NULL DROP TABLE dbo.PostFavorite;
GO

CREATE TABLE dbo.PostFavorite (
    favorite_id INT IDENTITY(1,1) PRIMARY KEY,
    user_id INT NOT NULL,
    post_id INT NOT NULL,
    create_time DATETIME DEFAULT GETDATE(),
    FOREIGN KEY (user_id) REFERENCES dbo.[User](user_id) ON DELETE NO ACTION,
    FOREIGN KEY (post_id) REFERENCES dbo.SharePost(post_id) ON DELETE CASCADE,
    CONSTRAINT UQ_PostFavorite UNIQUE (user_id, post_id)
);
GO

EXEC sp_addextendedproperty 'MS_Description', N'帖子收藏表', 'SCHEMA', N'dbo', 'TABLE', N'PostFavorite';
GO

-- =====================================================
-- 13. 支付记录表 (PaymentRecord)
-- status: 0-待支付, 1-已支付, 2-已取消, 3-已退款
-- =====================================================
IF OBJECT_ID('dbo.PaymentRecord', 'U') IS NOT NULL DROP TABLE dbo.PaymentRecord;
GO

CREATE TABLE dbo.PaymentRecord (
    record_id INT IDENTITY(1,1) PRIMARY KEY,
    order_id INT NOT NULL,
    user_id INT NOT NULL,
    payment_no NVARCHAR(50) NOT NULL,
    payment_method NVARCHAR(50),
    amount DECIMAL(10,2) NOT NULL CHECK (amount >= 0),
    status INT DEFAULT 0,
    transaction_id NVARCHAR(100),
    fail_reason NVARCHAR(500),
    create_time DATETIME DEFAULT GETDATE(),
    update_time DATETIME DEFAULT GETDATE(),
    FOREIGN KEY (order_id) REFERENCES dbo.[Order](order_id) ON DELETE NO ACTION,
    FOREIGN KEY (user_id) REFERENCES dbo.[User](user_id) ON DELETE NO ACTION
);
GO

EXEC sp_addextendedproperty 'MS_Description', N'支付记录表', 'SCHEMA', N'dbo', 'TABLE', N'PaymentRecord';
EXEC sp_addextendedproperty 'MS_Description', N'状态: 0-待支付, 1-已支付, 2-已取消, 3-已退款', 'SCHEMA', N'dbo', 'TABLE', N'PaymentRecord', 'COLUMN', N'status';
GO

-- =====================================================
-- 14. 酒店评价表 (HotelReview)
-- status: 0-正常, 1-已删除
-- =====================================================
IF OBJECT_ID('dbo.HotelReview', 'U') IS NOT NULL DROP TABLE dbo.HotelReview;
GO

CREATE TABLE dbo.HotelReview (
    review_id INT IDENTITY(1,1) PRIMARY KEY,
    hotel_id INT NOT NULL,
    user_id INT NOT NULL,
    rating INT NOT NULL CHECK (rating >= 1 AND rating <= 5),
    content NVARCHAR(1000),
    status INT DEFAULT 0,
    create_time DATETIME DEFAULT GETDATE(),
    update_time DATETIME DEFAULT GETDATE(),
    FOREIGN KEY (hotel_id) REFERENCES dbo.Hotel(hotel_id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES dbo.[User](user_id) ON DELETE NO ACTION
);
GO

EXEC sp_addextendedproperty 'MS_Description', N'酒店评价表', 'SCHEMA', N'dbo', 'TABLE', N'HotelReview';
EXEC sp_addextendedproperty 'MS_Description', N'评分: 1-5分', 'SCHEMA', N'dbo', 'TABLE', N'HotelReview', 'COLUMN', N'rating';
GO

-- =====================================================
-- 15. 酒店图片表 (HotelImage)
-- =====================================================
IF OBJECT_ID('dbo.HotelImage', 'U') IS NOT NULL DROP TABLE dbo.HotelImage;
GO

CREATE TABLE dbo.HotelImage (
    image_id INT IDENTITY(1,1) PRIMARY KEY,
    hotel_id INT NOT NULL,
    image_url NVARCHAR(500) NOT NULL,
    description NVARCHAR(200),
    sort_order INT DEFAULT 0,
    create_time DATETIME DEFAULT GETDATE(),
    FOREIGN KEY (hotel_id) REFERENCES dbo.Hotel(hotel_id) ON DELETE CASCADE
);
GO

EXEC sp_addextendedproperty 'MS_Description', N'酒店图片表', 'SCHEMA', N'dbo', 'TABLE', N'HotelImage';
GO

-- =====================================================
-- 16. 信用记录表 (CreditRecord)
-- credit_type: 0-好评, 1-差评
-- related_type: 0-订单, 1-拼房
-- =====================================================
IF OBJECT_ID('dbo.CreditRecord', 'U') IS NOT NULL DROP TABLE dbo.CreditRecord;
GO

CREATE TABLE dbo.CreditRecord (
    record_id INT IDENTITY(1,1) PRIMARY KEY,
    user_id INT NOT NULL,
    from_user_id INT,
    credit_type INT DEFAULT 0,
    related_type INT DEFAULT 0,
    related_id INT,
    description NVARCHAR(500),
    credit_change INT DEFAULT 0,
    create_time DATETIME DEFAULT GETDATE(),
    FOREIGN KEY (user_id) REFERENCES dbo.[User](user_id) ON DELETE NO ACTION,
    FOREIGN KEY (from_user_id) REFERENCES dbo.[User](user_id) ON DELETE SET NULL
);
GO

EXEC sp_addextendedproperty 'MS_Description', N'信用记录表', 'SCHEMA', N'dbo', 'TABLE', N'CreditRecord';
EXEC sp_addextendedproperty 'MS_Description', N'信用类型: 0-好评, 1-差评', 'SCHEMA', N'dbo', 'TABLE', N'CreditRecord', 'COLUMN', N'credit_type';
EXEC sp_addextendedproperty 'MS_Description', N'关联类型: 0-订单, 1-拼房', 'SCHEMA', N'dbo', 'TABLE', N'CreditRecord', 'COLUMN', N'related_type';
GO

-- =====================================================
-- 创建索引以优化查询性能
-- =====================================================

-- ContactRequest 索引
CREATE INDEX IX_ContactRequest_RequestId ON dbo.ContactRequest(request_id);
CREATE INDEX IX_ContactRequest_UserId ON dbo.ContactRequest(user_id);
CREATE INDEX IX_ContactRequest_Status ON dbo.ContactRequest(status);
GO

-- ShareDemand 索引
CREATE INDEX IX_ShareDemand_UserId ON dbo.ShareDemand(user_id);
CREATE INDEX IX_ShareDemand_HotelId ON dbo.ShareDemand(hotel_id);
CREATE INDEX IX_ShareDemand_RoomId ON dbo.ShareDemand(room_id);
CREATE INDEX IX_ShareDemand_Status ON dbo.ShareDemand(status);
CREATE INDEX IX_ShareDemand_CheckInDate ON dbo.ShareDemand(check_in_date);
CREATE INDEX IX_ShareDemand_UserId_Status ON dbo.ShareDemand(user_id, status);
GO

-- DemandMessage 索引
CREATE INDEX IX_DemandMessage_DemandId ON dbo.DemandMessage(demand_id);
CREATE INDEX IX_DemandMessage_SenderId ON dbo.DemandMessage(sender_id);
CREATE INDEX IX_DemandMessage_ReceiverId ON dbo.DemandMessage(receiver_id);
GO

-- Notification 索引
CREATE INDEX IX_Notification_UserId ON dbo.Notification(user_id);
CREATE INDEX IX_Notification_IsRead ON dbo.Notification(is_read);
CREATE INDEX IX_Notification_CreateTime ON dbo.Notification(create_time DESC);
GO

-- DemandParticipant 索引
CREATE INDEX IX_DemandParticipant_DemandId ON dbo.DemandParticipant(demand_id);
CREATE INDEX IX_DemandParticipant_UserId ON dbo.DemandParticipant(user_id);
GO

-- UserCredit 索引
CREATE INDEX IX_UserCredit_UserId ON dbo.UserCredit(user_id);
GO

-- RoomReview 索引
CREATE INDEX IX_RoomReview_RoomId ON dbo.RoomReview(room_id);
CREATE INDEX IX_RoomReview_UserId ON dbo.RoomReview(user_id);
GO

-- RoomImage 索引
CREATE INDEX IX_RoomImage_RoomId ON dbo.RoomImage(room_id);
GO

-- Report 索引
CREATE INDEX IX_Report_ReporterId ON dbo.Report(reporter_id);
CREATE INDEX IX_Report_ReportedUserId ON dbo.Report(reported_user_id);
CREATE INDEX IX_Report_Status ON dbo.Report(status);
GO

-- RefundRecord 索引
CREATE INDEX IX_RefundRecord_OrderId ON dbo.RefundRecord(order_id);
CREATE INDEX IX_RefundRecord_UserId ON dbo.RefundRecord(user_id);
CREATE INDEX IX_RefundRecord_Status ON dbo.RefundRecord(status);
GO

-- PostShare 索引
CREATE INDEX IX_PostShare_UserId ON dbo.PostShare(user_id);
CREATE INDEX IX_PostShare_PostId ON dbo.PostShare(post_id);
GO

-- PostFavorite 索引
CREATE INDEX IX_PostFavorite_UserId ON dbo.PostFavorite(user_id);
CREATE INDEX IX_PostFavorite_PostId ON dbo.PostFavorite(post_id);
GO

-- PaymentRecord 索引
CREATE INDEX IX_PaymentRecord_OrderId ON dbo.PaymentRecord(order_id);
CREATE INDEX IX_PaymentRecord_UserId ON dbo.PaymentRecord(user_id);
CREATE INDEX IX_PaymentRecord_Status ON dbo.PaymentRecord(status);
GO

-- HotelReview 索引
CREATE INDEX IX_HotelReview_HotelId ON dbo.HotelReview(hotel_id);
CREATE INDEX IX_HotelReview_UserId ON dbo.HotelReview(user_id);
GO

-- HotelImage 索引
CREATE INDEX IX_HotelImage_HotelId ON dbo.HotelImage(hotel_id);
GO

-- CreditRecord 索引
CREATE INDEX IX_CreditRecord_UserId ON dbo.CreditRecord(user_id);
CREATE INDEX IX_CreditRecord_FromUserId ON dbo.CreditRecord(from_user_id);
CREATE INDEX IX_CreditRecord_CreateTime ON dbo.CreditRecord(create_time DESC);
GO

-- =====================================================
-- 初始化用户信用数据
-- =====================================================
INSERT INTO dbo.UserCredit (user_id, total_credit, positive_count, negative_count)
SELECT user_id, 0, 0, 0 FROM dbo.[User]
WHERE user_id NOT IN (SELECT user_id FROM dbo.UserCredit);
GO

PRINT '补充表创建完成！';
PRINT '新增表数量: 16';
PRINT '表名: ContactRequest, ShareDemand, DemandMessage, Notification, DemandParticipant, UserCredit, RoomReview, RoomImage, Report, RefundRecord, PostShare, PostFavorite, PaymentRecord, HotelReview, HotelImage, CreditRecord';
GO
