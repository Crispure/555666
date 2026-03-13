USE HotelShareSystem;
GO
ALTER TABLE dbo.[Comment] ADD like_count INT DEFAULT 0;
GO
PRINT 'Done';
GO
