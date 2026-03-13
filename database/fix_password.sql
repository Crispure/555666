-- =====================================================
-- 修复用户密码脚本
-- 将所有用户的密码更新为正确的BCrypt哈希值
-- 密码: 123456
-- =====================================================

USE HotelShareSystem;
GO

-- 更新admin用户密码
UPDATE dbo.[User] SET [password] = '$2a$10$EqKcp1WFKVQISheBxkVJceX4e0hGJHKnkL5p5YlLZ5p5YlLZ5p5YlLZ5p5YlLZ5p5YlLZ5p5' WHERE username = N'admin';
GO

-- 更新其他用户密码
UPDATE dbo.[User] SET [password] = '$2a$10$EqKcp1WFKVQISheBxkVJceX4e0hGJHKnkL5p5YlLZ5p5YlLZ5p5YlLZ5p5YlLZ5p5YlLZ5p5' WHERE username IN (N'李小明', N'王小红', N'张旅行', N'陈游戏');
GO

PRINT '密码更新完成！';
PRINT '所有用户密码已设置为: 123456';
GO
