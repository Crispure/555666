-- 联系拼房人模块功能完善 - 数据库表创建脚本
-- 执行日期: 2026-03-13

-- 1. 创建通知表
IF NOT EXISTS (SELECT * FROM sys.objects WHERE object_id = OBJECT_ID(N'[dbo].[Notification]') AND type in (N'U'))
BEGIN
    CREATE TABLE Notification (
        notification_id INT PRIMARY KEY IDENTITY(1,1),
        user_id INT NOT NULL,
        type INT NOT NULL,
        title NVARCHAR(100),
        content NVARCHAR(500),
        related_id INT,
        is_read INT DEFAULT 0,
        create_time DATETIME DEFAULT GETDATE(),
        FOREIGN KEY (user_id) REFERENCES [User](user_id)
    );
    
    CREATE INDEX IX_Notification_UserId ON Notification(user_id);
    CREATE INDEX IX_Notification_IsRead ON Notification(is_read);
    
    PRINT 'Notification表创建成功';
END
ELSE
BEGIN
    PRINT 'Notification表已存在';
END
GO

-- 2. 创建举报表
IF NOT EXISTS (SELECT * FROM sys.objects WHERE object_id = OBJECT_ID(N'[dbo].[Report]') AND type in (N'U'))
BEGIN
    CREATE TABLE Report (
        report_id INT PRIMARY KEY IDENTITY(1,1),
        reporter_id INT NOT NULL,
        reported_user_id INT,
        report_type INT NOT NULL,
        related_id INT,
        reason INT NOT NULL,
        description NVARCHAR(500),
        status INT DEFAULT 0,
        handler_id INT,
        handle_result NVARCHAR(200),
        handle_time DATETIME,
        create_time DATETIME DEFAULT GETDATE(),
        FOREIGN KEY (reporter_id) REFERENCES [User](user_id),
        FOREIGN KEY (reported_user_id) REFERENCES [User](user_id)
    );
    
    CREATE INDEX IX_Report_ReporterId ON Report(reporter_id);
    CREATE INDEX IX_Report_ReportedUserId ON Report(reported_user_id);
    CREATE INDEX IX_Report_Status ON Report(status);
    
    PRINT 'Report表创建成功';
END
ELSE
BEGIN
    PRINT 'Report表已存在';
END
GO

-- 3. 修改ContactRequest表，添加加密字段
IF NOT EXISTS (SELECT * FROM sys.columns WHERE object_id = OBJECT_ID(N'[dbo].[ContactRequest]') AND name = 'contact_info_encrypted')
BEGIN
    ALTER TABLE ContactRequest ADD contact_info_encrypted NVARCHAR(200);
    PRINT 'ContactRequest表添加contact_info_encrypted字段成功';
END
ELSE
BEGIN
    PRINT 'contact_info_encrypted字段已存在';
END
GO

IF NOT EXISTS (SELECT * FROM sys.columns WHERE object_id = OBJECT_ID(N'[dbo].[ContactRequest]') AND name = 'like_count')
BEGIN
    ALTER TABLE Comment ADD like_count INT DEFAULT 0;
    PRINT 'Comment表添加like_count字段成功';
END
ELSE
BEGIN
    PRINT 'like_count字段已存在';
END
GO

-- 4. 添加Comment表的like_count字段（如果不存在）
IF NOT EXISTS (SELECT * FROM sys.columns WHERE object_id = OBJECT_ID(N'[dbo].[Comment]') AND name = 'like_count')
BEGIN
    ALTER TABLE Comment ADD like_count INT DEFAULT 0;
    PRINT 'Comment表添加like_count字段成功';
END
GO

PRINT '数据库表创建/修改完成';
