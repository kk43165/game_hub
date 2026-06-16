# GameHub 数据库设计文档

## 📋 数据库概览

- **数据库类型**: MySQL 8.0
- **字符集**: utf8mb4
- **排序规则**: utf8mb4_unicode_ci
- **数据库名**: gamehub

---

## 📊 数据表结构

### 1. game 表（游戏表）

存储 122,605 款 Steam 游戏的基本信息。

**表结构:**

| 字段名 | 类型 | 约束 | 说明 |
|--------|------|------|------|
| id | BIGINT | PK, AUTO_INCREMENT | 主键 ID |
| appid | INT | UNIQUE, NOT NULL | Steam AppID |
| name | VARCHAR(255) | NOT NULL, INDEX | 游戏名称 |
| description | TEXT | | 游戏描述 |
| genres | VARCHAR(500) | | 类型列表（JSON 格式） |
| platforms | VARCHAR(500) | | 平台列表（JSON 格式） |
| developers | VARCHAR(500) | | 开发商列表（JSON 格式） |
| publishers | VARCHAR(500) | | 发行商列表（JSON 格式） |
| release_date | DATE | INDEX | 发售日期 |
| price | DECIMAL(10,2) | | 价格（元） |
| rating | DECIMAL(3,1) | INDEX | 用户评分（0-5） |
| metacritic | INT | INDEX | Metacritic 评分（0-100） |
| cover_url | VARCHAR(500) | | 封面图 URL |
| screenshots | TEXT | | 截图 URL 列表（JSON 格式） |
| tags | VARCHAR(1000) | | 标签列表（JSON 格式） |
| positive_ratings | INT | | 好评数 |
| negative_ratings | INT | | 差评数 |
| average_playtime | INT | | 平均游玩时长（分钟） |
| created_at | DATETIME | DEFAULT NOW() | 创建时间 |
| updated_at | DATETIME | ON UPDATE NOW() | 更新时间 |

**索引:**
- PRIMARY KEY (id)
- UNIQUE INDEX uk_appid (appid)
- INDEX idx_name (name)
- INDEX idx_release_date (release_date)
- INDEX idx_metacritic (metacritic)
- INDEX idx_rating (rating)

**数据示例:**
```json
{
  "id": 632470,
  "appid": 632470,
  "name": "Disco Elysium - The Final Cut",
  "description": "Disco Elysium - The Final Cut is the definitive edition...",
  "genres": "[\"角色扮演\"]",
  "platforms": "[\"Mac\", \"Linux\"]",
  "developers": "[\"ZA/UM\"]",
  "publishers": "[\"ZA/UM\"]",
  "release_date": "2019-10-15",
  "price": 90.00,
  "rating": 4.9,
  "metacritic": 97,
  "cover_url": "https://shared.akamai.steamstatic.com/...",
  "screenshots": "[\"https://...\", \"https://...\"]",
  "tags": "[\"RPG\", \"Story Rich\", \"Choices Matter\"]",
  "positive_ratings": 104010,
  "negative_ratings": 7702,
  "average_playtime": 1026
}
```

---

### 2. user 表（用户表）

存储用户账号信息。

**表结构:**

| 字段名 | 类型 | 约束 | 说明 |
|--------|------|------|------|
| id | BIGINT | PK, AUTO_INCREMENT | 主键 ID |
| username | VARCHAR(50) | UNIQUE, NOT NULL | 用户名 |
| password | VARCHAR(255) | NOT NULL | 密码（BCrypt 加密） |
| email | VARCHAR(100) | UNIQUE | 邮箱 |
| avatar | VARCHAR(500) | | 头像 URL |
| role | VARCHAR(20) | DEFAULT 'USER' | 角色（USER/ADMIN） |
| status | TINYINT | DEFAULT 1 | 状态（1 正常 / 0 禁用） |
| created_at | DATETIME | DEFAULT NOW() | 注册时间 |
| updated_at | DATETIME | ON UPDATE NOW() | 更新时间 |

**索引:**
- PRIMARY KEY (id)
- UNIQUE INDEX uk_username (username)
- UNIQUE INDEX uk_email (email)

**角色说明:**
- USER: 普通用户，可以浏览、收藏、评分
- ADMIN: 管理员，拥有后台管理权限

---

### 3. user_favorite 表（用户收藏表）

存储用户的收藏记录。

**表结构:**

| 字段名 | 类型 | 约束 | 说明 |
|--------|------|------|------|
| id | BIGINT | PK, AUTO_INCREMENT | 主键 ID |
| user_id | BIGINT | FK → user.id, INDEX | 用户 ID |
| game_id | BIGINT | FK → game.id, INDEX | 游戏 ID |
| created_at | DATETIME | DEFAULT NOW() | 收藏时间 |

**约束:**
- UNIQUE INDEX uk_user_game (user_id, game_id) - 同一用户不能重复收藏同一游戏

**索引:**
- PRIMARY KEY (id)
- INDEX idx_user_id (user_id)
- INDEX idx_game_id (game_id)
- UNIQUE INDEX uk_user_game (user_id, game_id)

---

### 4. user_rating 表（用户评分表）

存储用户对游戏的评分和评论。

**表结构:**

| 字段名 | 类型 | 约束 | 说明 |
|--------|------|------|------|
| id | BIGINT | PK, AUTO_INCREMENT | 主键 ID |
| user_id | BIGINT | FK → user.id, INDEX | 用户 ID |
| game_id | BIGINT | FK → game.id, INDEX | 游戏 ID |
| score | TINYINT | NOT NULL | 评分（1-5） |
| comment | TEXT | | 评论内容 |
| created_at | DATETIME | DEFAULT NOW() | 创建时间 |
| updated_at | DATETIME | ON UPDATE NOW() | 更新时间 |

**约束:**
- UNIQUE INDEX uk_user_game (user_id, game_id) - 同一用户只能评分一次（可修改）

**索引:**
- PRIMARY KEY (id)
- INDEX idx_user_id (user_id)
- INDEX idx_game_id (game_id)
- UNIQUE INDEX uk_user_game (user_id, game_id)

---

### 5. browse_history 表（浏览历史表）

存储用户的浏览记录。

**表结构:**

| 字段名 | 类型 | 约束 | 说明 |
|--------|------|------|------|
| id | BIGINT | PK, AUTO_INCREMENT | 主键 ID |
| user_id | BIGINT | FK → user.id, INDEX | 用户 ID |
| game_id | BIGINT | FK → game.id, INDEX | 游戏 ID |
| browse_time | DATETIME | DEFAULT NOW(), INDEX | 浏览时间 |

**索引:**
- PRIMARY KEY (id)
- INDEX idx_user_id (user_id)
- INDEX idx_game_id (game_id)
- INDEX idx_browse_time (browse_time)

---

### 6. news 表（资讯表）

存储游戏和电竞资讯。

**表结构:**

| 字段名 | 类型 | 约束 | 说明 |
|--------|------|------|------|
| id | BIGINT | PK, AUTO_INCREMENT | 主键 ID |
| title | VARCHAR(500) | NOT NULL | 资讯标题 |
| source | VARCHAR(100) | | 来源 |
| url | VARCHAR(500) | | 原文链接 |
| pic_url | VARCHAR(500) | | 配图 URL |
| content | TEXT | | 资讯内容 |
| category | VARCHAR(50) | INDEX | 分类（游戏资讯/电竞资讯等） |
| publish_time | DATETIME | INDEX | 发布时间 |
| created_at | DATETIME | DEFAULT NOW() | 入库时间 |

**索引:**
- PRIMARY KEY (id)
- INDEX idx_category (category)
- INDEX idx_publish_time (publish_time)

**分类说明:**
- 游戏资讯: 游戏行业新闻
- 电竞资讯: 电竞赛事新闻
- 新游上线: 新游戏发布消息
- 攻略技巧: 游戏攻略和技巧

---

## 🔗 表关系图

```
┌─────────────┐
│    user     │
├─────────────┤
│ id (PK)     │
│ username    │
│ password    │
│ email       │
│ role        │
│ status      │
└──────┬──────┘
       │
       │ 1:N
       │
       ├──────────────────┬──────────────────┐
       │                  │                  │
       ▼                  ▼                  ▼
┌──────────────┐  ┌──────────────┐  ┌──────────────┐
│user_favorite │  │ user_rating  │  │browse_history│
├──────────────┤  ├──────────────┤  ├──────────────┤
│ id (PK)      │  │ id (PK)      │  │ id (PK)      │
│ user_id (FK) │  │ user_id (FK) │  │ user_id (FK) │
│ game_id (FK) │  │ game_id (FK) │  │ game_id (FK) │
│ created_at   │  │ score        │  │ browse_time  │
└──────┬───────┘  │ comment      │  └──────┬───────┘
       │          └──────┬───────┘         │
       │                 │                 │
       │ N:1             │ N:1             │ N:1
       │                 │                 │
       └─────────────────┼─────────────────┘
                         │
                         ▼
                  ┌─────────────┐
                  │    game     │
                  ├─────────────┤
                  │ id (PK)     │
                  │ appid       │
                  │ name        │
                  │ description │
                  │ genres      │
                  │ platforms   │
                  │ ...         │
                  └─────────────┘

┌─────────────┐
│    news     │
├─────────────┤
│ id (PK)     │
│ title       │
│ source      │
│ url         │
│ pic_url     │
│ content     │
│ category    │
│ publish_time│
└─────────────┘
```

---

## 📊 数据统计

| 表名 | 记录数 | 说明 |
|------|--------|------|
| game | 122,605 | Steam 游戏数据 |
| user | 4 | 测试用户 |
| user_favorite | ~150 | 用户收藏 |
| user_rating | ~80 | 用户评分 |
| browse_history | ~500 | 浏览历史 |
| news | 40+ | 游戏/电竞资讯 |

---

## 🔧 JSON 字段说明

以下字段使用 JSON 格式存储数组：

### genres（游戏类型）
```json
["动作", "冒险", "角色扮演"]
```

### platforms（支持平台）
```json
["Windows", "Mac", "Linux"]
```

### developers（开发商）
```json
["Valve", "ZA/UM"]
```

### publishers（发行商）
```json
["Valve"]
```

### screenshots（截图 URL）
```json
[
  "https://shared.akamai.steamstatic.com/.../ss_1.jpg",
  "https://shared.akamai.steamstatic.com/.../ss_2.jpg"
]
```

### tags（标签）
```json
["RPG", "Story Rich", "Choices Matter", "Detective"]
```

---

## 🔐 安全设计

### 密码加密
使用 BCrypt 算法加密用户密码，存储哈希值。

```java
// 加密
String hashedPassword = BCrypt.hashpw("password123", BCrypt.gensalt());

// 验证
boolean isValid = BCrypt.checkpw("password123", hashedPassword);
```

### SQL 注入防护
使用 MyBatis Plus 的参数化查询，防止 SQL 注入。

### XSS 防护
前端对用户输入进行转义，后端使用 @Valid 注解验证输入。

---

## 📈 性能优化

### 索引优化
- 为常用查询字段创建索引（name, metacritic, release_date）
- 为外键字段创建索引（user_id, game_id）
- 为时间字段创建索引（created_at, browse_time）

### 查询优化
- 使用分页查询，避免一次加载过多数据
- 使用 SELECT 指定需要的字段，避免 SELECT *
- 使用 JOIN 优化关联查询

### 缓存策略
- Redis 缓存热门游戏列表
- Redis 缓存数据分析结果
- 缓存有效期：10 分钟 - 2 小时

---

## 📝 数据迁移

### 从 CSV 导入
使用 `import_data_v2.py` 脚本从 Kaggle CSV 文件导入数据。

```bash
python import_data_v2.py
```

### 中文翻译
使用 `translate_cn.sql` 脚本将英文分类翻译为中文。

```bash
mysql -u root -p gamehub < translate_cn.sql
```

---

## 🔍 常用查询示例

### 查询高分游戏
```sql
SELECT name, metacritic, price 
FROM game 
WHERE metacritic > 90 
ORDER BY metacritic DESC 
LIMIT 10;
```

### 查询用户收藏
```sql
SELECT g.name, g.metacritic, g.cover_url
FROM game g
JOIN user_favorite uf ON g.id = uf.game_id
WHERE uf.user_id = 1
ORDER BY uf.created_at DESC;
```

### 查询类型分布
```sql
SELECT genre, COUNT(*) as count
FROM game, JSON_TABLE(genres, '$[*]' COLUMNS(genre VARCHAR(50) PATH '$')) AS jt
GROUP BY genre
ORDER BY count DESC;
```

### 查询年度趋势
```sql
SELECT YEAR(release_date) as year, COUNT(*) as count
FROM game
WHERE release_date IS NOT NULL
GROUP BY YEAR(release_date)
ORDER BY year DESC;
```

---

**最后更新**: 2026-06-15
