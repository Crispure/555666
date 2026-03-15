-- =====================================================
-- DemandMessage 表 - 聊天消息表
-- 数据库名称: HotelShareSystem（来自 application.properties）
-- =====================================================

-- 强制切换到正确的数据库
USE [HotelShareSystem];
GO

-- 检查如果表不存在，才创建
IF NOT EXISTS (SELECT * FROM sys.objects WHERE object_id = OBJECT_ID(N'[dbo].[DemandMessage]') AND type in (N'U'))
BEGIN
    CREATE TABLE DemandMessage (
        message_id INT IDENTITY(1,1) PRIMARY KEY,
        demand_id INT NOT NULL,                   
        sender_id INT NOT NULL,                   
        receiver_id INT NOT NULL,                 
        content NVARCHAR(MAX) NOT NULL,           
        is_read TINYINT DEFAULT 0,                
        create_time DATETIME DEFAULT GETDATE()    
    );

    CREATE INDEX idx_demand_message_demand ON DemandMessage(demand_id);
    CREATE INDEX idx_demand_message_sender ON DemandMessage(sender_id);
    CREATE INDEX idx_demand_message_receiver ON DemandMessage(receiver_id);
    
    PRINT '表 DemandMessage 创建成功！';
END
ELSE
BEGIN
    PRINT '表 DemandMessage 已经存在，无需重复创建。';
END
GO

-- 验证表是否存在
SELECT TABLE_NAME FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_NAME = 'DemandMessage';
GO
