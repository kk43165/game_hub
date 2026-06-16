USE gamehub;

-- ============ 第一步：创建 genres 中文映射表 ============
DROP TABLE IF EXISTS genre_cn;
CREATE TABLE genre_cn (
    en_name VARCHAR(50) PRIMARY KEY,
    cn_name VARCHAR(50) NOT NULL
);

INSERT INTO genre_cn VALUES
('Action', '动作'),
('Adventure', '冒险'),
('RPG', '角色扮演'),
('Strategy', '策略'),
('Simulation', '模拟'),
('Sports', '体育'),
('Racing', '竞速'),
('Shooter', '射击'),
('Puzzle', '益智'),
('Indie', '独立'),
('Horror', '恐怖'),
('Platformer', '平台跳跃'),
('Free to Play', '免费'),
('Multiplayer', '多人'),
('Story Rich', '剧情丰富'),
('Open World', '开放世界'),
('Souls-like', '类魂'),
('Battle Royale', '大逃杀'),
('MOBA', 'MOBA'),
('Card Game', '卡牌'),
('Roguelike', 'Roguelike'),
('Farming', '农场经营'),
('Sandbox', '沙盒'),
('Tactical', '战术'),
('4X', '4X策略'),
('Grand Strategy', '大战略'),
('Life Sim', '生活模拟'),
('Football', '足球'),
('Survival', '生存'),
('Turn-Based', '回合制'),
('Party', '派对');

-- ============ 第二步：翻译 genres 字段 ============
-- 使用 REPLACE 将 JSON 中的英文类型替换为中文
-- 添加一列备份原始英文类型（如果不存在）
SET @exists = (SELECT COUNT(*) FROM information_schema.columns WHERE table_schema='gamehub' AND table_name='game' AND column_name='genres_en');
SET @sql = IF(@exists = 0, 'ALTER TABLE game ADD COLUMN genres_en VARCHAR(500)', 'SELECT 1');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 备份原始英文类型
UPDATE game SET genres_en = genres WHERE genres_en IS NULL OR genres_en = '';

-- 翻译所有已知的英文类型
UPDATE game SET genres = REPLACE(genres, '"Action"', '"动作"');
UPDATE game SET genres = REPLACE(genres, '"Adventure"', '"冒险"');
UPDATE game SET genres = REPLACE(genres, '"RPG"', '"角色扮演"');
UPDATE game SET genres = REPLACE(genres, '"Strategy"', '"策略"');
UPDATE game SET genres = REPLACE(genres, '"Simulation"', '"模拟"');
UPDATE game SET genres = REPLACE(genres, '"Sports"', '"体育"');
UPDATE game SET genres = REPLACE(genres, '"Racing"', '"竞速"');
UPDATE game SET genres = REPLACE(genres, '"Shooter"', '"射击"');
UPDATE game SET genres = REPLACE(genres, '"Puzzle"', '"益智"');
UPDATE game SET genres = REPLACE(genres, '"Indie"', '"独立"');
UPDATE game SET genres = REPLACE(genres, '"Horror"', '"恐怖"');
UPDATE game SET genres = REPLACE(genres, '"Platformer"', '"平台跳跃"');
UPDATE game SET genres = REPLACE(genres, '"Free to Play"', '"免费"');
UPDATE game SET genres = REPLACE(genres, '"Multiplayer"', '"多人"');
UPDATE game SET genres = REPLACE(genres, '"Story Rich"', '"剧情丰富"');
UPDATE game SET genres = REPLACE(genres, '"Open World"', '"开放世界"');
UPDATE game SET genres = REPLACE(genres, '"Souls-like"', '"类魂"');
UPDATE game SET genres = REPLACE(genres, '"Battle Royale"', '"大逃杀"');
UPDATE game SET genres = REPLACE(genres, '"MOBA"', '"MOBA"');
UPDATE game SET genres = REPLACE(genres, '"Card Game"', '"卡牌"');
UPDATE game SET genres = REPLACE(genres, '"Roguelike"', '"Roguelike"');
UPDATE game SET genres = REPLACE(genres, '"Farming"', '"农场经营"');
UPDATE game SET genres = REPLACE(genres, '"Sandbox"', '"沙盒"');
UPDATE game SET genres = REPLACE(genres, '"Tactical"', '"战术"');
UPDATE game SET genres = REPLACE(genres, '"4X"', '"4X策略"');
UPDATE game SET genres = REPLACE(genres, '"Grand Strategy"', '"大战略"');
UPDATE game SET genres = REPLACE(genres, '"Life Sim"', '"生活模拟"');
UPDATE game SET genres = REPLACE(genres, '"Football"', '"足球"');
UPDATE game SET genres = REPLACE(genres, '"Survival"', '"生存"');
UPDATE game SET genres = REPLACE(genres, '"Turn-Based"', '"回合制"');
UPDATE game SET genres = REPLACE(genres, '"Party"', '"派对"');

-- ============ 第三步：翻译 platforms 字段 ============
UPDATE game SET platforms = REPLACE(platforms, '"PC"', '"Windows"');
UPDATE game SET platforms = REPLACE(platforms, '"PlayStation"', '"PlayStation"');
UPDATE game SET platforms = REPLACE(platforms, '"Xbox"', '"Xbox"');
UPDATE game SET platforms = REPLACE(platforms, '"Nintendo Switch"', '"Switch"');
UPDATE game SET platforms = REPLACE(platforms, '"macOS"', '"Mac"');
UPDATE game SET platforms = REPLACE(platforms, '"Linux"', '"Linux"');

-- ============ 验证结果 ============
SELECT name, genres, platforms FROM game LIMIT 10;
