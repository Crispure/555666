-- 为 ShareDemand 表添加 tags 字段，用于存储用户偏好标签
-- 执行时间: 2024
-- 描述: 支持智能匹配系统的标签筛选功能

ALTER TABLE ShareDemand ADD COLUMN tags VARCHAR(500) DEFAULT NULL COMMENT '偏好标签，逗号分隔';

-- 为 InterestTag 表添加一些默认的偏好标签（如果不存在）
INSERT IGNORE INTO InterestTag (tagName, createTime) VALUES 
('不抽烟', NOW()),
('早起', NOW()),
('打游戏', NOW()),
('保持安静', NOW()),
('爱干净', NOW()),
('不熬夜', NOW()),
('无宠物', NOW());
