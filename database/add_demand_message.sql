-- 消息表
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
    FOREIGN KEY (sender_id) REFERENCES dbo.[User](user_id) ON DELETE CASCADE,
    FOREIGN KEY (receiver_id) REFERENCES dbo.[User](user_id) ON DELETE CASCADE
);
GO

CREATE INDEX idx_message_demand ON dbo.DemandMessage(demand_id);
CREATE INDEX idx_message_receiver ON dbo.DemandMessage(receiver_id, is_read);
GO

EXEC sp_addextendedproperty 'MS_Description', N'拼房需求消息表', 'SCHEMA', N'dbo', 'TABLE', N'DemandMessage';
EXEC sp_addextendedproperty 'MS_Description', N'消息ID', 'SCHEMA', N'dbo', 'TABLE', N'DemandMessage', 'COLUMN', N'message_id';
EXEC sp_addextendedproperty 'MS_Description', N'需求ID', 'SCHEMA', N'dbo', 'TABLE', N'DemandMessage', 'COLUMN', N'demand_id';
EXEC sp_addextendedproperty 'MS_Description', N'发送者ID', 'SCHEMA', N'dbo', 'TABLE', N'DemandMessage', 'COLUMN', N'sender_id';
EXEC sp_addextendedproperty 'MS_Description', N'接收者ID', 'SCHEMA', N'dbo', 'TABLE', N'DemandMessage', 'COLUMN', N'receiver_id';
EXEC sp_addextendedproperty 'MS_Description', N'消息内容', 'SCHEMA', N'dbo', 'TABLE', N'DemandMessage', 'COLUMN', N'content';
EXEC sp_addextendedproperty 'MS_Description', N'是否已读: 0-未读, 1-已读', 'SCHEMA', N'dbo', 'TABLE', N'DemandMessage', 'COLUMN', N'is_read';
EXEC sp_addextendedproperty 'MS_Description', N'创建时间', 'SCHEMA', N'dbo', 'TABLE', N'DemandMessage', 'COLUMN', N'create_time';
GO
