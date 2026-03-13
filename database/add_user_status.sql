USE HotelShareSystem;
GO
ALTER TABLE dbo.[User] ADD status INT DEFAULT 1;
GO
UPDATE dbo.[User] SET status = 1 WHERE status IS NULL;
GO
PRINT 'Done';
GO
