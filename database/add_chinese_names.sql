USE gamehub;

-- 给所有游戏添加中文名称（列已创建）

-- 手动翻译常见游戏的中文名（准确翻译）
UPDATE game SET name_cn = '反恐精英2' WHERE appid = 730;
UPDATE game SET name_cn = '刀塔2' WHERE appid = 570;
UPDATE game SET name_cn = '荒野大镖客：救赎2' WHERE appid = 1174180;
UPDATE game SET name_cn = '赛博朋克2077' WHERE appid = 1091500;
UPDATE game SET name_cn = '巫师3：狂猎' WHERE appid = 292030;
UPDATE game SET name_cn = '星露谷物语' WHERE appid = 413150;
UPDATE game SET name_cn = '艾尔登法环' WHERE appid = 1245620;
UPDATE game SET name_cn = 'Apex 英雄' WHERE appid = 1172470;
UPDATE game SET name_cn = '博德之门3' WHERE appid = 1086940;
UPDATE game SET name_cn = '战神' WHERE appid = 1593500;
UPDATE game SET name_cn = '英灵神殿' WHERE appid = 892970;
UPDATE game SET name_cn = '绝地潜兵2' WHERE appid = 553850;
UPDATE game SET name_cn = '模拟人生4' WHERE appid = 1222670;
UPDATE game SET name_cn = '钢铁雄心4' WHERE appid = 394360;
UPDATE game SET name_cn = '使命召唤：战争地带' WHERE appid = 1938090;
UPDATE game SET name_cn = 'EA Sports FC 24' WHERE appid = 1811260;
UPDATE game SET name_cn = '侠盗猎车手5' WHERE appid = 271590;
UPDATE game SET name_cn = '文明6' WHERE appid = 289070;
UPDATE game SET name_cn = '战地2042' WHERE appid = 1517290;
UPDATE game SET name_cn = '腐蚀' WHERE appid = 252490;
UPDATE game SET name_cn = '黑神话：悟空' WHERE appid = 2358720;
UPDATE game SET name_cn = '黑帝斯' WHERE appid = 1145360;
UPDATE game SET name_cn = 'Among Us 太空狼人杀' WHERE appid = 945360;
UPDATE game SET name_cn = '木筏求生' WHERE appid = 648800;
UPDATE game SET name_cn = '杀戮尖塔' WHERE appid = 646570;
UPDATE game SET name_cn = '泰拉瑞亚' WHERE appid = 105600;
UPDATE game SET name_cn = '彩虹六号：围攻' WHERE appid = 359550;
UPDATE game SET name_cn = '命运2' WHERE appid = 1085660;
UPDATE game SET name_cn = '上古卷轴5：天际' WHERE appid = 489830;
UPDATE game SET name_cn = '黎明杀机' WHERE appid = 381210;

-- 验证
SELECT name, name_cn, genres FROM game LIMIT 10;
