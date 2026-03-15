-- =====================================================
-- 酒店拼房系统 - 数据库表结构初始化脚本
-- 适用于 SQL Server 数据库
-- =====================================================

-- DemandMessage 表 - 聊天消息表
IF NOT EXISTS (SELECT * FROM sys.objects WHERE object_id = OBJECT_ID(N'[dbo].[DemandMessage]') AND type in (N'U'))
BEGIN
    CREATE TABLE [dbo].[DemandMessage] (
        [message_id] INT IDENTITY(1,1) PRIMARY KEY,
        [demand_id] INT NOT NULL,                   
        [sender_id] INT NOT NULL,                   
        [receiver_id] INT NOT NULL,                 
        [content] NVARCHAR(MAX) NOT NULL,           
        [is_read] TINYINT DEFAULT 0,                
        [create_time] DATETIME DEFAULT GETDATE()    
    );
    CREATE INDEX idx_demand_message ON [dbo].[DemandMessage]([demand_id], [create_time]);
    PRINT 'DemandMessage 表创建成功';
END
GO
