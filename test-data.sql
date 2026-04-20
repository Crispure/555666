-- ============================================
-- 智能匹配算法测试数据生成脚本
-- 数据库：SQL Server
-- 执行前请先备份数据库
-- ============================================

-- 变量声明
DECLARE @HotelId1 INT = 1
DECLARE @HotelId2 INT = 1
DECLARE @RoomId1 INT = 1
DECLARE @RoomId2 INT = 1

-- 检查是否存在酒店数据，如果没有则使用默认值
IF EXISTS (SELECT TOP 1 hotel_id FROM Hotel)
BEGIN
    SELECT TOP 1 @HotelId1 = hotel_id FROM Hotel
    SELECT TOP 1 @RoomId1 = room_id FROM Room WHERE hotel_id = @HotelId1
END

PRINT '使用酒店ID: ' + CAST(@HotelId1 AS VARCHAR)
PRINT '使用房间ID: ' + CAST(@RoomId1 AS VARCHAR)

-- ============================================
-- 第一步：插入3个测试用户
-- ============================================

-- 测试用户1：高信用分、高预算
INSERT INTO [User] (username, password, phone, email, gender, age, avatar, role, status, credit_score, create_time, update_time)
VALUES ('test_user_001', 'e10adc3949ba59abbe56e057f20f883e', '13800138001', 'test001@test.com', 'M', 28, NULL, 0, 1, 95, GETDATE(), GETDATE())

DECLARE @UserId1 INT = SCOPE_IDENTITY()
PRINT '创建测试用户1成功，ID: ' + CAST(@UserId1 AS VARCHAR)

-- 测试用户2：中等信用分、中等预算
INSERT INTO [User] (username, password, phone, email, gender, age, avatar, role, status, credit_score, create_time, update_time)
VALUES ('test_user_002', 'e10adc3949ba59abbe56e057f20f883e', '13800138002', 'test002@test.com', 'F', 25, NULL, 0, 1, 78, GETDATE(), GETDATE())

DECLARE @UserId2 INT = SCOPE_IDENTITY()
PRINT '创建测试用户2成功，ID: ' + CAST(@UserId2 AS VARCHAR)

-- 测试用户3：低信用分、低预算
INSERT INTO [User] (username, password, phone, email, gender, age, avatar, role, status, credit_score, create_time, update_time)
VALUES ('test_user_003', 'e10adc3949ba59abbe56e057f20f883e', '13800138003', 'test003@test.com', 'M', 22, NULL, 0, 1, 65, GETDATE(), GETDATE())

DECLARE @UserId3 INT = SCOPE_IDENTITY()
PRINT '创建测试用户3成功，ID: ' + CAST(@UserId3 AS VARCHAR)

-- ============================================
-- 第二步：插入3条拼房需求（ShareDemand）
-- 日期范围：2026-04-21 到 2026-04-22
-- ============================================

-- 需求1：高预算用户的需求（用户1）
INSERT INTO ShareDemand (user_id, hotel_id, room_id, check_in_date, check_out_date, max_budget, gender_requirement, status, remark, min_people, max_people, current_people, create_time, update_time)
VALUES (@UserId1, @HotelId1, @RoomId1, '2026-04-21', '2026-04-22', 800.00, 0, 0, '希望找一位爱干净、作息规律的室友，可以一起分摊房费', 2, 2, 1, GETDATE(), GETDATE())

PRINT '创建需求1成功'

-- 需求2：中等预算用户的需求（用户2）
INSERT INTO ShareDemand (user_id, hotel_id, room_id, check_in_date, check_out_date, max_budget, gender_requirement, status, remark, min_people, max_people, current_people, create_time, update_time)
VALUES (@UserId2, @HotelId1, @RoomId1, '2026-04-21', '2026-04-23', 500.00, 1, 0, '女生优先，安静不吵闹，晚上11点前休息', 2, 2, 1, GETDATE(), GETDATE())

PRINT '创建需求2成功'

-- 需求3：低预算用户的需求（用户3）
INSERT INTO ShareDemand (user_id, hotel_id, room_id, check_in_date, check_out_date, max_budget, gender_requirement, status, remark, min_people, max_people, current_people, create_time, update_time)
VALUES (@UserId3, @HotelId1, @RoomId1, '2026-04-20', '2026-04-22', 300.00, 0, 0, '学生党，预算有限，希望找个室友一起省钱', 2, 2, 1, GETDATE(), GETDATE())

PRINT '创建需求3成功'

-- ============================================
-- 验证插入结果
-- ============================================

PRINT ''
PRINT '========== 测试数据创建完成 =========='
PRINT ''

SELECT '测试用户列表' AS info
SELECT user_id, username, gender, age, credit_score FROM [User] WHERE username LIKE 'test_user%'

SELECT '测试需求列表' AS info
SELECT d.demand_id, u.username, u.credit_score, d.check_in_date, d.check_out_date, d.max_budget, d.status, d.remark
FROM ShareDemand d
JOIN [User] u ON d.user_id = u.user_id
WHERE u.username LIKE 'test_user%'

PRINT ''
PRINT '测试数据已准备就绪！'
PRINT '请使用日期 2026-04-21 到 2026-04-22 进行智能匹配测试'
