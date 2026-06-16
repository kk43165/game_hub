# GameHub API 接口文档

## 📋 基础信息

- **Base URL**: `http://localhost:8080/api`
- **认证方式**: JWT Bearer Token
- **数据格式**: JSON
- **API 文档**: http://localhost:8080/api/doc.html

---

## 🔐 认证接口

### 用户注册

**POST** `/auth/register`

**请求体:**
```json
{
  "username": "testuser",
  "password": "password123",
  "email": "test@example.com"
}
```

**响应:**
```json
{
  "code": 200,
  "message": "注册成功",
  "data": {
    "userId": 1,
    "username": "testuser",
    "email": "test@example.com",
    "role": "USER",
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
  }
}
```

### 用户登录

**POST** `/auth/login`

**请求体:**
```json
{
  "username": "testuser",
  "password": "password123"
}
```

**响应:**
```json
{
  "code": 200,
  "message": "登录成功",
  "data": {
    "userId": 1,
    "username": "testuser",
    "email": "test@example.com",
    "avatar": null,
    "role": "USER",
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "createdAt": "2026-06-15T10:00:00"
  }
}
```

---

## 🎮 游戏接口

### 获取游戏列表

**GET** `/games`

**查询参数:**
| 参数 | 类型 | 默认值 | 说明 |
|------|------|--------|------|
| pageNum | int | 1 | 页码 |
| pageSize | int | 20 | 每页数量 |
| keyword | string | - | 搜索关键词 |
| genre | string | - | 游戏类型筛选 |
| platform | string | - | 平台筛选 |
| sortField | string | metacritic | 排序字段 |
| sortOrder | string | desc | 排序方向 (asc/desc) |

**示例:**
```
GET /games?pageNum=1&pageSize=20&keyword=Portal&sortField=metacritic&sortOrder=desc
```

**响应:**
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "records": [
      {
        "id": 62,
        "appid": 620,
        "name": "Portal 2",
        "description": "The 'Perpetual Testing Initiative' has been expanded to Portal...",
        "genres": "[\"动作\", \"冒险\"]",
        "platforms": "[\"Windows\", \"Mac\", \"Linux\"]",
        "developers": "[\"Valve\"]",
        "publishers": "[\"Valve\"]",
        "releaseDate": "2011-04-19",
        "price": 9.99,
        "rating": 4.9,
        "metacritic": 95,
        "coverUrl": "https://shared.akamai.steamstatic.com/...",
        "screenshots": "[\"https://...\", \"https://...\"]",
        "tags": "[\"解谜\", \"第一人称\", \"合作\"]",
        "positiveRatings": 150000,
        "negativeRatings": 3000,
        "averagePlaytime": 420
      }
    ],
    "total": 122605,
    "size": 20,
    "current": 1,
    "pages": 6131
  }
}
```

### 获取游戏详情

**GET** `/games/{id}`

**路径参数:**
- `id`: 游戏 ID

**示例:**
```
GET /games/62
```

**响应:**
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "id": 62,
    "appid": 620,
    "name": "Portal 2",
    "description": "完整的游戏描述...",
    "genres": "[\"动作\", \"冒险\"]",
    "platforms": "[\"Windows\", \"Mac\", \"Linux\"]",
    "developers": "[\"Valve\"]",
    "publishers": "[\"Valve\"]",
    "releaseDate": "2011-04-19",
    "price": 9.99,
    "rating": 4.9,
    "metacritic": 95,
    "coverUrl": "https://...",
    "screenshots": "[\"https://...\", \"https://...\"]",
    "tags": "[\"解谜\", \"第一人称\"]",
    "positiveRatings": 150000,
    "negativeRatings": 3000,
    "averagePlaytime": 420,
    "createdAt": "2026-06-15T10:00:00",
    "updatedAt": "2026-06-15T10:00:00"
  }
}
```

### 获取高分游戏 Top N

**GET** `/games/top`

**查询参数:**
| 参数 | 类型 | 默认值 | 说明 |
|------|------|--------|------|
| limit | int | 10 | 返回数量 |

**示例:**
```
GET /games/top?limit=5
```

**响应:**
```json
{
  "code": 200,
  "message": "操作成功",
  "data": [
    {
      "id": 632470,
      "appid": 632470,
      "name": "Disco Elysium - The Final Cut",
      "metacritic": 97,
      "coverUrl": "https://..."
    }
  ]
}
```

### 搜索游戏

**GET** `/games/search`

**查询参数:**
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| keyword | string | 是 | 搜索关键词 |

**示例:**
```
GET /games/search?keyword=Half-Life
```

**响应:** 同游戏列表格式

---

## 📊 数据分析接口

### 获取类型分布

**GET** `/games/analytics/genre-distribution`

**响应:**
```json
{
  "code": 200,
  "message": "操作成功",
  "data": [
    { "genre": "动作", "count": 35000 },
    { "genre": "冒险", "count": 28000 },
    { "genre": "独立", "count": 22000 },
    { "genre": "策略", "count": 15000 }
  ]
}
```

### 获取评分分布

**GET** `/games/analytics/rating-distribution`

**响应:**
```json
{
  "code": 200,
  "message": "操作成功",
  "data": [
    { "score_range": "90-100", "count": 42 },
    { "score_range": "80-89", "count": 54 },
    { "score_range": "70-79", "count": 72 },
    { "score_range": "60-69", "count": 88 },
    { "score_range": "<60", "count": 108 }
  ]
}
```

### 获取年度趋势

**GET** `/games/analytics/yearly-trend`

**响应:**
```json
{
  "code": 200,
  "message": "操作成功",
  "data": [
    { "year": 2020, "count": 12000 },
    { "year": 2021, "count": 15000 },
    { "year": 2022, "count": 18000 },
    { "year": 2023, "count": 22000 }
  ]
}
```

### 获取平台分布

**GET** `/games/analytics/platform-distribution`

**响应:**
```json
{
  "code": 200,
  "message": "操作成功",
  "data": [
    { "platform": "Windows", "count": 120000 },
    { "platform": "Mac", "count": 45000 },
    { "platform": "Linux", "count": 38000 }
  ]
}
```

### 获取价格分布

**GET** `/games/analytics/price-distribution`

**响应:**
```json
{
  "code": 200,
  "message": "操作成功",
  "data": [
    { "price_range": "免费", "count": 25000 },
    { "price_range": "0-50", "count": 65000 },
    { "price_range": "50-100", "count": 25000 },
    { "price_range": "100-200", "count": 5000 },
    { "price_range": "200+", "count": 2605 }
  ]
}
```

---

## 🤖 推荐接口

> 以下接口需要登录（Authorization: Bearer token）

### 协同过滤推荐

**GET** `/recommend/collaborative`

**查询参数:**
| 参数 | 类型 | 默认值 | 说明 |
|------|------|--------|------|
| limit | int | 10 | 推荐数量 |

**响应:**
```json
{
  "code": 200,
  "message": "操作成功",
  "data": [
    {
      "id": 620,
      "appid": 620,
      "name": "Portal 2",
      "coverUrl": "https://...",
      "metacritic": 95
    }
  ]
}
```

### AI 对话推荐

**POST** `/recommend/ai`

**请求头:**
```
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

**请求体:**
```json
{
  "preference": "推荐几款剧情好的开放世界 RPG"
}
```

**响应:**
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "summary": "根据您的偏好，为您推荐以下游戏...",
    "games": [
      {
        "gameId": 632470,
        "name": "Disco Elysium",
        "coverUrl": "https://...",
        "metacritic": 97,
        "genres": "[\"角色扮演\"]",
        "reason": "剧情丰富的 RPG，拥有深刻的叙事..."
      }
    ]
  }
}
```

### 随机推荐

**GET** `/recommend/random`

**响应:**
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "id": 620,
    "appid": 620,
    "name": "Portal 2",
    "coverUrl": "https://...",
    "metacritic": 95,
    "genres": "[\"动作\", \"冒险\"]"
  }
}
```

---

## 📰 资讯接口

### 获取资讯列表

**GET** `/news`

**查询参数:**
| 参数 | 类型 | 默认值 | 说明 |
|------|------|--------|------|
| pageNum | int | 1 | 页码 |
| pageSize | int | 20 | 每页数量 |
| category | string | - | 分类筛选 |

**响应:**
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "records": [
      {
        "id": 1,
        "title": "《无畏契约》大师赛 XLG 战胜 G2 晋级",
        "source": "网游资讯",
        "url": "https://...",
        "picUrl": "https://...",
        "content": "资讯内容...",
        "category": "游戏资讯",
        "publishTime": "2026-06-15T10:00:00"
      }
    ],
    "total": 40,
    "size": 20,
    "current": 1
  }
}
```

### 获取资讯详情

**GET** `/news/{id}`

**路径参数:**
- `id`: 资讯 ID

**响应:**
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "id": 1,
    "title": "资讯标题",
    "source": "来源",
    "url": "https://...",
    "picUrl": "https://...",
    "content": "完整内容...",
    "category": "游戏资讯",
    "publishTime": "2026-06-15T10:00:00",
    "createdAt": "2026-06-15T10:00:00"
  }
}
```

### 搜索资讯

**GET** `/news/search`

**查询参数:**
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| keyword | string | 是 | 搜索关键词 |
| pageNum | int | 否 | 页码 |
| pageSize | int | 否 | 每页数量 |

**响应:** 同资讯列表格式

---

## 👤 用户接口

> 以下接口需要登录（Authorization: Bearer token）

### 获取个人信息

**GET** `/user/profile`

**响应:**
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "userId": 1,
    "username": "testuser",
    "email": "test@example.com",
    "avatar": null,
    "role": "USER",
    "createdAt": "2026-06-15T10:00:00"
  }
}
```

### 收藏游戏

**POST** `/user/favorites/{gameId}`

**路径参数:**
- `gameId`: 游戏 ID

**响应:**
```json
{
  "code": 200,
  "message": "收藏成功",
  "data": null
}
```

### 取消收藏

**DELETE** `/user/favorites/{gameId}`

**响应:**
```json
{
  "code": 200,
  "message": "取消收藏成功",
  "data": null
}
```

### 检查是否已收藏

**GET** `/user/favorites/check/{gameId}`

**响应:**
```json
{
  "code": 200,
  "message": "操作成功",
  "data": true
}
```

### 获取收藏列表

**GET** `/user/favorites`

**查询参数:**
| 参数 | 类型 | 默认值 | 说明 |
|------|------|--------|------|
| pageNum | int | 1 | 页码 |
| pageSize | int | 20 | 每页数量 |

**响应:** 同游戏列表格式

### 评分游戏

**POST** `/user/ratings/{gameId}`

**请求体:**
```json
{
  "score": 5,
  "comment": "非常好玩的游戏！"
}
```

**响应:**
```json
{
  "code": 200,
  "message": "评分成功",
  "data": null
}
```

### 获取我的评分

**GET** `/user/ratings/{gameId}`

**响应:**
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "id": 1,
    "userId": 1,
    "gameId": 620,
    "score": 5,
    "comment": "非常好玩的游戏！",
    "createdAt": "2026-06-15T10:00:00",
    "updatedAt": "2026-06-15T10:00:00"
  }
}
```

### 获取我的评分列表

**GET** `/user/ratings`

**响应:**
```json
{
  "code": 200,
  "message": "操作成功",
  "data": [
    {
      "id": 1,
      "userId": 1,
      "gameId": 620,
      "score": 5,
      "comment": "非常好玩的游戏！",
      "createdAt": "2026-06-15T10:00:00"
    }
  ]
}
```

### 记录浏览历史

**POST** `/user/history/{gameId}`

**响应:**
```json
{
  "code": 200,
  "message": "记录成功",
  "data": null
}
```

### 获取浏览历史

**GET** `/user/history`

**查询参数:**
| 参数 | 类型 | 默认值 | 说明 |
|------|------|--------|------|
| limit | int | 20 | 返回数量 |

**响应:** 同游戏列表格式

---

## ⚙️ 后台管理接口

> 以下接口需要管理员权限（Authorization: Bearer admin_token）

### 管理员账号

| 用户名 | 密码 | 权限 |
|--------|------|------|
| `admin` | `admin123` | 超级管理员，拥有所有权限 |
| `gameadmin` | `admin123` | 管理员，拥有后台管理权限 |
| `demo` | `demo123` | 管理员（演示用） |

**获取管理员 Token:**

```bash
POST /auth/login
Content-Type: application/json

{
  "username": "admin",
  "password": "admin123"
}
```

响应中的 `data.token` 即为管理员 Token，后续请求需要在 Header 中添加：

```
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

---

### 获取数据概览

**GET** `/admin/dashboard`

**响应:**
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "totalGames": 122605,
    "totalUsers": 4,
    "totalFavorites": 150,
    "totalRatings": 80,
    "totalHistory": 500,
    "gamesWithMetacritic": 4256,
    "gamesWithCover": 122525,
    "todayNewUsers": 1,
    "disabledUsers": 0
  }
}
```

### 游戏管理

**GET** `/admin/games` - 获取游戏列表  
**POST** `/admin/games` - 新增游戏  
**PUT** `/admin/games/{id}` - 修改游戏  
**DELETE** `/admin/games/{id}` - 删除游戏  
**POST** `/admin/games/import` - CSV 批量导入

### 用户管理

**GET** `/admin/users` - 获取用户列表  
**PUT** `/admin/users/{id}/status` - 禁用/启用用户  
**PUT** `/admin/users/{id}/reset-password` - 重置密码

### 资讯管理

**GET** `/admin/news` - 获取资讯列表  
**POST** `/admin/news` - 新增资讯  
**PUT** `/admin/news/{id}` - 修改资讯  
**DELETE** `/admin/news/{id}` - 删除资讯  
**POST** `/admin/news/fetch` - 从天聚数行拉取资讯

---

## 📝 错误码说明

| 错误码 | 说明 |
|--------|------|
| 200 | 成功 |
| 400 | 请求参数错误 |
| 401 | 未登录或 Token 过期 |
| 403 | 没有权限 |
| 404 | 资源不存在 |
| 500 | 服务器内部错误 |
| 1001 | 用户不存在 |
| 1002 | 用户名已存在 |
| 1003 | 密码错误 |
| 1004 | 账号已被禁用 |
| 2001 | 游戏不存在 |
| 2002 | 游戏已存在 |
| 3001 | 资讯不存在 |
| 9001 | 系统异常 |

---

## 🔧 通用响应格式

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {},
  "timestamp": 1781515153784
}
```

---

**最后更新**: 2026-06-15
