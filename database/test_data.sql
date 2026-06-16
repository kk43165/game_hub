-- ============================================
-- GameHub 测试数据
-- 用于快速测试，无需下载 Kaggle 数据集
-- 包含 30 款知名游戏 + 2 条资讯 + 1 个测试用户
-- ============================================

USE gamehub;

-- ============ 游戏测试数据 ============
INSERT INTO game (appid, name, description, genres, platforms, developers, publishers, release_date, price, rating, metacritic, cover_url, positive_ratings, negative_ratings, average_playtime) VALUES
(730, 'Counter-Strike 2', '免费的第一人称射击游戏', '["Action", "Free to Play", "Multiplayer"]', '["PC"]', '["Valve"]', '["Valve"]', '2023-09-27', 0, 4.5, 86, 'https://cdn.akamai.steamstatic.com/steam/apps/730/header.jpg', 5000000, 200000, 1200),
(570, 'Dota 2', '经典的 MOBA 游戏', '["Action", "Free to Play", "Strategy", "MOBA"]', '["PC", "macOS", "Linux"]', '["Valve"]', '["Valve"]', '2013-07-09', 0, 4.3, 90, 'https://cdn.akamai.steamstatic.com/steam/apps/570/header.jpg', 2000000, 100000, 2400),
(1174180, 'Red Dead Redemption 2', '开放世界西部冒险巨作', '["Action", "Adventure", "Open World"]', '["PC"]', '["Rockstar Games"]', '["Rockstar Games"]', '2019-12-05', 249, 4.8, 93, 'https://cdn.akamai.steamstatic.com/steam/apps/1174180/header.jpg', 400000, 20000, 1800),
(1091500, 'Cyberpunk 2077', '赛博朋克开放世界 RPG', '["Action", "RPG", "Open World"]', '["PC"]', '["CD PROJEKT RED"]', '["CD PROJEKT RED"]', '2020-12-10', 298, 4.2, 86, 'https://cdn.akamai.steamstatic.com/steam/apps/1091500/header.jpg', 600000, 80000, 1500),
(292030, 'The Witcher 3: Wild Hunt', '开放世界 RPG 经典之作', '["Action", "RPG", "Open World", "Story Rich"]', '["PC"]', '["CD PROJEKT RED"]', '["CD PROJEKT RED"]', '2015-05-18', 127, 4.9, 93, 'https://cdn.akamai.steamstatic.com/steam/apps/292030/header.jpg', 800000, 30000, 2100),
(413150, 'Stardew Valley', '休闲农场模拟经营游戏', '["Indie", "Simulation", "Farming"]', '["PC", "macOS", "Linux"]', '["ConcernedApe"]', '["ConcernedApe"]', '2016-02-26', 48, 4.9, 89, 'https://cdn.akamai.steamstatic.com/steam/apps/413150/header.jpg', 700000, 10000, 3000),
(1245620, 'Elden Ring', '开放世界魂类 RPG', '["Action", "RPG", "Open World", "Souls-like"]', '["PC"]', '["FromSoftware Inc."]','["BANDAI NAMCO Entertainment"]', '2022-02-25', 298, 4.7, 96, 'https://cdn.akamai.steamstatic.com/steam/apps/1245620/header.jpg', 500000, 40000, 1600),
(1172470, 'Apex Legends', '免费大逃杀射击游戏', '["Action", "Free to Play", "Battle Royale"]', '["PC"]', '["Respawn Entertainment"]', '["Electronic Arts"]', '2020-11-04', 0, 4.1, 79, 'https://cdn.akamai.steamstatic.com/steam/apps/1172470/header.jpg', 800000, 150000, 900),
(1086940, 'Baldur''s Gate 3', 'DND 风格回合制 RPG', '["RPG", "Strategy", "Turn-Based"]', '["PC", "macOS"]', '["Larian Studios"]', '["Larian Studios"]', '2023-08-03', 298, 4.9, 96, 'https://cdn.akamai.steamstatic.com/steam/apps/1086940/header.jpg', 400000, 15000, 2500),
(1593500, 'God of War', '北欧神话动作冒险', '["Action", "Adventure"]', '["PC"]', '["Santa Monica Studio"]', '["PlayStation PC LLC"]', '2022-01-14', 279, 4.8, 93, 'https://cdn.akamai.steamstatic.com/steam/apps/1593500/header.jpg', 200000, 8000, 1200),
(892970, 'Valheim', '维京生存建造游戏', '["Action", "Adventure", "Indie", "Survival"]', '["PC", "Linux"]', '["Iron Gate AB"]', '["Coffee Stain Publishing"]', '2021-02-02', 70, 4.6, 80, 'https://cdn.akamai.steamstatic.com/steam/apps/892970/header.jpg', 350000, 15000, 1800),
(553850, 'Helldivers 2', '合作射击游戏', '["Action", "Multiplayer", "Shooter"]', '["PC"]', '["Arrowhead Game Studios"]', '["PlayStation PC LLC"]', '2024-02-08', 198, 4.3, 82, 'https://cdn.akamai.steamstatic.com/steam/apps/553850/header.jpg', 450000, 60000, 800),
(1222670, 'The Sims 4', '人生模拟经典', '["Simulation", "Life Sim"]', '["PC", "macOS"]', '["Maxis"]', '["Electronic Arts"]', '2022-10-18', 0, 4.0, 70, 'https://cdn.akamai.steamstatic.com/steam/apps/1222670/header.jpg', 300000, 100000, 2000),
(394360, 'Hearts of Iron IV', '二战大战略游戏', '["Strategy", "Grand Strategy", "Simulation"]', '["PC", "macOS", "Linux"]', '["Paradox Development Studio"]', '["Paradox Interactive"]', '2016-06-06', 112, 4.5, 83, 'https://cdn.akamai.steamstatic.com/steam/apps/394360/header.jpg', 150000, 10000, 4000),
(1938090, 'Call of Duty: Warzone', '免费大逃杀射击', '["Action", "Free to Play", "Battle Royale", "Shooter"]', '["PC"]', '["Activision"]', '["Activision"]', '2022-11-16', 0, 3.8, 72, 'https://cdn.akamai.steamstatic.com/steam/apps/1938090/header.jpg', 500000, 200000, 600),
(1811260, 'EA SPORTS FC 24', '足球模拟游戏', '["Sports", "Simulation", "Football"]', '["PC"]', '["EA Vancouver"]', '["Electronic Arts"]', '2023-09-29', 248, 3.5, 65, 'https://cdn.akamai.steamstatic.com/steam/apps/1811260/header.jpg', 100000, 80000, 900),
(271590, 'Grand Theft Auto V', '开放世界犯罪冒险', '["Action", "Adventure", "Open World"]', '["PC"]', '["Rockstar North"]', '["Rockstar Games"]', '2015-04-14', 118, 4.5, 96, 'https://cdn.akamai.steamstatic.com/steam/apps/271590/header.jpg', 1500000, 100000, 1500),
(289070, 'Civilization VI', '4X 回合制策略游戏', '["Strategy", "Turn-Based", "4X"]', '["PC", "macOS", "Linux"]', '["Firaxis Games"]', '["2K"]', '2016-10-21', 199, 4.4, 88, 'https://cdn.akamai.steamstatic.com/steam/apps/289070/header.jpg', 200000, 20000, 3500),
(1517290, 'Battlefield 2042', '大规模多人射击', '["Action", "Shooter", "Multiplayer"]', '["PC"]', '["DICE"]', '["Electronic Arts"]', '2021-11-19', 298, 3.2, 68, 'https://cdn.akamai.steamstatic.com/steam/apps/1517290/header.jpg', 120000, 90000, 700),
(252490, 'Rust', '多人在线生存游戏', '["Action", "Adventure", "Indie", "Survival"]', '["PC", "macOS", "Linux"]', '["Facepunch Studios"]', '["Facepunch Studios"]', '2018-02-08', 116, 4.3, 73, 'https://cdn.akamai.steamstatic.com/steam/apps/252490/header.jpg', 500000, 60000, 2200),
(2358720, 'Black Myth: Wukong', '西游记题材动作 RPG', '["Action", "RPG", "Souls-like"]', '["PC"]', '["Game Science"]', '["Game Science"]', '2024-08-20', 268, 4.7, 82, 'https://cdn.akamai.steamstatic.com/steam/apps/2358720/header.jpg', 350000, 20000, 1400),
(1145360, 'Hades', 'Roguelike 动作游戏', '["Action", "Indie", "Roguelike"]', '["PC", "macOS"]', '["Supergiant Games"]', '["Supergiant Games"]', '2020-09-17', 92, 4.9, 93, 'https://cdn.akamai.steamstatic.com/steam/apps/1145360/header.jpg', 200000, 5000, 1200),
(945360, 'Among Us', '社交推理派对游戏', '["Casual", "Multiplayer", "Party"]', '["PC"]', '["InnerSloth"]', '["InnerSloth"]', '2018-11-16', 22, 4.5, 85, 'https://cdn.akamai.steamstatic.com/steam/apps/945360/header.jpg', 600000, 30000, 400),
(648800, 'Raft', '海上生存建造游戏', '["Adventure", "Indie", "Survival"]', '["PC"]', '["Redbeet Interactive"]', '["Axolot Games"]', '2022-06-20', 68, 4.6, 79, 'https://cdn.akamai.steamstatic.com/steam/apps/648800/header.jpg', 150000, 8000, 1000),
(646570, 'Slay the Spire', '卡牌 Roguelike 游戏', '["Indie", "Strategy", "Card Game", "Roguelike"]', '["PC", "macOS", "Linux"]', '["MegaCrit"]', '["MegaCrit"]', '2019-01-23', 80, 4.9, 89, 'https://cdn.akamai.steamstatic.com/steam/apps/646570/header.jpg', 180000, 3000, 1500),
(105600, 'Terraria', '2D 沙盒冒险游戏', '["Action", "Adventure", "Indie", "Sandbox"]', '["PC", "macOS", "Linux"]', '["Re-Logic"]', '["Re-Logic"]', '2011-05-16', 36, 4.9, 83, 'https://cdn.akamai.steamstatic.com/steam/apps/105600/header.jpg', 900000, 20000, 2800),
(359550, 'Tom Clancys Rainbow Six Siege', '战术射击游戏', '["Action", "Shooter", "Tactical"]', '["PC"]', '["Ubisoft Montreal"]', '["Ubisoft"]', '2015-12-01', 88, 4.2, 79, 'https://cdn.akamai.steamstatic.com/steam/apps/359550/header.jpg', 700000, 150000, 1100),
(1085660, 'Destiny 2', '免费多人射击 MMORPG', '["Action", "Free to Play", "MMORPG", "Shooter"]', '["PC"]', '["Bungie"]', '["Bungie"]', '2019-10-01', 0, 4.0, 76, 'https://cdn.akamai.steamstatic.com/steam/apps/1085660/header.jpg', 400000, 120000, 1600),
(489830, 'The Elder Scrolls V: Skyrim SE', '经典开放世界 RPG', '["Action", "RPG", "Open World"]', '["PC"]', '["Bethesda Game Studios"]', '["Bethesda Softworks"]', '2016-10-27', 165, 4.7, 86, 'https://cdn.akamai.steamstatic.com/steam/apps/489830/header.jpg', 300000, 15000, 2500),
(381210, 'Dead by Daylight', '非对称多人恐怖游戏', '["Action", "Horror", "Multiplayer"]', '["PC"]', '["Behaviour Interactive"]', '["Behaviour Interactive"]', '2016-06-14', 136, 4.3, 77, 'https://cdn.akamai.steamstatic.com/steam/apps/381210/header.jpg', 350000, 40000, 1300);

-- ============ 资讯测试数据 ============
INSERT INTO news (title, source, url, pic_url, content, category, publish_time) VALUES
('Black Myth: Wukong 全球销量突破 2000 万份', '游戏日报', 'https://www.gamersky.com', 'https://cdn.akamai.steamstatic.com/steam/apps/2358720/header.jpg', '国产 3A 大作《黑神话：悟空》自 2024 年 8 月发售以来，全球累计销量已突破 2000 万份，成为中国游戏产业的里程碑。', '行业新闻', '2026-06-10 10:00:00'),
('GTA 6 确认 2025 年发售，预告片播放量破纪录', 'IGN 中国', 'https://cn.ign.com', 'https://cdn.akamai.steamstatic.com/steam/apps/271590/header.jpg', 'Rockstar Games 确认《GTA 6》将于 2025 年发售，其预告片在 YouTube 上的 24 小时播放量打破吉尼斯世界纪录。', '新游上线', '2026-06-08 15:30:00'),
('2026 英雄联盟全球总决赛将在上海举办', '电竞世界', 'https://www.esports.cn', 'https://via.placeholder.com/300x200?text=LOL+Worlds', '拳头游戏宣布 2026 年英雄联盟全球总决赛将在中国上海举办，这是继 S10 后再次落地中国。', '电竞赛事', '2026-06-05 09:00:00'),
('Steam 夏季特卖开启：数千款游戏打折', 'Steam 官方', 'https://store.steampowered.com', 'https://via.placeholder.com/300x200?text=Steam+Sale', 'Steam 2026 年夏季特卖活动正式开启，数千款游戏参与折扣，多款 3A 大作低至 3 折。', '行业新闻', '2026-06-12 08:00:00'),
('新手指南：如何在 Baldur''s Gate 3 中构建强力队伍', '游民星空', 'https://www.gamersky.com', 'https://cdn.akamai.steamstatic.com/steam/apps/1086940/header.jpg', '本文详细介绍《博德之门 3》中的职业搭配和队伍构建策略，帮助新手玩家快速上手这款复杂的 DND 风格 RPG。', '攻略技巧', '2026-06-03 14:00:00');

-- ============ 测试用户 ============
-- 超级管理员 admin，密码: admin123（BCrypt 加密）
-- 管理员 gameadmin，密码: admin123（BCrypt 加密）
-- 管理员 demo，密码: demo123（BCrypt 加密）
-- 普通用户 testuser，密码: test123（BCrypt 加密）

INSERT INTO user (username, password, email, role, status) VALUES
('admin', '$2b$12$SHGy4d68QiqUP9jB5jvlUOuUzNpZNwMu.YYGJfBvjcFuaicSEDxFa', 'admin@gamehub.com', 'ADMIN', 1),
('gameadmin', '$2b$12$SHGy4d68QiqUP9jB5jvlUOuUzNpZNwMu.YYGJfBvjcFuaicSEDxFa', 'gameadmin@gamehub.com', 'ADMIN', 1),
('demo', '$2b$12$tVb70xz2bO2L7UAd5BiPJewFp92zVTy/cdrSW8gy66rHQwYxPl9Ka', 'demo@gamehub.com', 'ADMIN', 1),
('testuser', '$2b$12$lDk7p8y2/N63V7f3e0rdwuZWObPgMze4cuOrqjNGCFqPOMikCDwoG', 'test@gamehub.com', 'USER', 1);

SELECT '测试数据导入完成！' AS message;
SELECT CONCAT('游戏总数: ', COUNT(*)) AS info FROM game;
SELECT CONCAT('资讯总数: ', COUNT(*)) AS info FROM news;
SELECT CONCAT('用户总数: ', COUNT(*)) AS info FROM user;
