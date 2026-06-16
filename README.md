<div align="center">

# 🎮 GameHub

### 游戏信息聚合与数据分析平台

**基于 12万+ Steam 游戏数据，提供游戏查询、数据分析、AI 智能推荐的一站式游戏平台**

[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-2.7-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Vue](https://img.shields.io/badge/Vue-3-42b883.svg)](https://vuejs.org)
[![MySQL](https://img.shields.io/badge/MySQL-8.0-4479a1.svg)](https://www.mysql.com)
[![License](https://img.shields.io/badge/License-MIT-blue.svg)](./LICENSE)

[快速开始](#-快速开始) • [功能演示](#-功能演示) • [技术架构](#-技术架构) • [API 文档](#-api-文档)

</div>

---

## 📖 项目简介

GameHub 是一个面向游戏玩家的信息聚合与数据分析平台，作为 2027 届信息管理与信息系统专业本科毕业设计项目开发。

平台整合了 **122,605 款** Steam 游戏的完整数据，通过数据可视化、智能推荐算法和大语言模型 API，为玩家提供个性化的游戏发现体验，同时为游戏市场研究提供数据分析支持。

### ✨ 核心功能

| 功能 | 说明 |
|------|------|
| 🎮 **游戏库** | 12万+ Steam 游戏数据，支持多维度筛选与搜索 |
| 📊 **数据分析** | 5 个维度的可视化分析 + 赛博朋克风格数据大屏 |
| 🤖 **AI 推荐** | 协同过滤算法 + 通义千问大模型对话式推荐 |
| 📰 **资讯聚合** | 天聚数行 API 实时拉取游戏/电竞资讯 |
| 👤 **用户系统** | 注册登录、收藏、评分、浏览历史 |
| ⚙️ **后台管理** | 游戏/用户/资讯管理 + 数据概览看板 |

## 🌟 项目亮点

- **海量数据** — 整合 12万+ Steam 游戏真实数据，涵盖评分、价格、类型、平台等多维信息
- **智能推荐** — 融合协同过滤算法与通义千问大模型，支持自然语言对话式游戏推荐
- **数据可视化** — 5 个维度的 ECharts 交互图表 + 赛博朋克风格全屏数据大屏
- **中文优化** — 游戏类型、平台等分类信息已全部翻译为中文，贴合国内用户习惯
- **完整生态** — 前台展示 + 后台管理 + API 文档 + 数据导入工具，开箱即用
- **响应式设计** — 深色主题 UI，支持多种屏幕尺寸

## 📦 数据来源

| 数据源 | 内容 | 说明 |
|--------|------|------|
| [Kaggle Steam Dataset](https://www.kaggle.com/datasets/fronkongames/steam-games-dataset) | 122,605 款游戏 | 包含名称、描述、评分、价格、截图等完整信息 |
| [天聚数行 API](https://www.tianapi.com/) | 游戏/电竞资讯 | 实时拉取最新游戏新闻和电竞赛事 |
| [通义千问 API](https://bailian.console.aliyun.com/) | AI 智能推荐 | 基于大语言模型的自然语言推荐 |

## 🛠️ 技术架构

```
┌─────────────────────────────────────────────────────────┐
│                    GameHub 平台架构                       │
├─────────────────────────────────────────────────────────┤
│                                                         │
│   前端 (Vue 3 + Vite)                                   │
│   ├── Element Plus (UI 组件)                             │
│   ├── ECharts 5 (数据可视化)                              │
│   ├── Pinia (状态管理)                                   │
│   └── Axios (HTTP 请求)                                 │
│                                                         │
│   ↕ RESTful API (JWT 认证)                              │
│                                                         │
│   后端 (Spring Boot 2.7)                                │
│   ├── MyBatis Plus (ORM)                                │
│   ├── Redis (缓存)                                      │
│   ├── Knife4j (API 文档)                                │
│   └── 通义千问 API (AI 推荐)                             │
│                                                         │
│   ↕                                                      │
│                                                         │
│   数据层                                                │
│   ├── MySQL 8.0 (12万+ 游戏数据)                         │
│   ├── Kaggle Steam Dataset (数据源)                      │
│   └── 天聚数行 API (资讯数据)                             │
│                                                         │
└─────────────────────────────────────────────────────────┘
```

### 技术栈详情

### 后端
- **框架**: Spring Boot 2.7
- **ORM**: MyBatis Plus 3.5
- **数据库**: MySQL 8.0
- **缓存**: Redis
- **认证**: JWT
- **文档**: Knife4j (Swagger)
- **AI**: 通义千问 API

### 前端
- **框架**: Vue 3 + Vite
- **状态管理**: Pinia
- **UI 组件**: Element Plus
- **图表**: ECharts 5
- **HTTP**: Axios

### 数据源
- **Kaggle Steam Games Dataset** - 122,605 款游戏
- **天聚数行 API** - 游戏/电竞资讯
- **通义千问 API** - AI 推荐

## 🚀 快速开始

### 环境要求

| 软件 | 版本 | 说明 |
|------|------|------|
| JDK | 17+ | 后端运行环境 |
| Maven | 3.6+ | 后端构建工具 |
| Node.js | 16+ | 前端运行环境 |
| MySQL | 8.0+ | 数据库 |
| Redis | 6+ | 缓存（可选） |

### 一键启动

**Windows 用户：**
```bash
# 双击运行
start.bat

# 或命令行运行
./start.bat
```

**手动启动：**

1. **启动 MySQL**
```bash
# 确保 MySQL 服务已启动
net start mysql
```

2. **启动后端**
```bash
cd backend
mvn spring-boot:run
```

3. **启动前端**
```bash
cd frontend
npm run dev
```

### 访问地址

| 服务 | 地址 |
|------|------|
| 前端页面 | http://localhost:5173 |
| 后端 API | http://localhost:8080/api |
| API 文档 | http://localhost:8080/api/doc.html |
| 后台管理 | http://localhost:5173/admin |

### 测试账号

| 角色 | 用户名 | 密码 | 权限说明 |
|------|--------|------|---------|
| **超级管理员** | `admin` | `admin123` | 拥有所有权限，包括系统配置 |
| **管理员** | `gameadmin` | `admin123` | 拥有后台管理权限 |
| **管理员** | `demo` | `demo123` | 拥有后台管理权限（演示用） |
| **普通用户** | `testuser` | `test123` | 只能使用前台功能 |

**登录后台管理**: http://localhost:5173/admin

## 📁 项目结构

```
gamehub/
├── backend/                    # 后端 Spring Boot 项目
│   ├── src/main/java/
│   │   └── com/gamehub/
│   │       ├── config/         # 配置类
│   │       ├── controller/     # 控制器
│   │       ├── service/        # 服务层
│   │       ├── mapper/         # 数据访问层
│   │       ├── entity/         # 实体类
│   │       ├── dto/            # 数据传输对象
│   │       ├── vo/             # 视图对象
│   │       ├── common/         # 通用类
│   │       └── utils/          # 工具类
│   ├── src/main/resources/
│   │   └── application.yml     # 应用配置
│   └── pom.xml                 # Maven 配置
│
├── frontend/                   # 前端 Vue 3 项目
│   ├── src/
│   │   ├── api/                # API 接口
│   │   ├── components/         # 组件
│   │   ├── layout/             # 布局
│   │   ├── router/             # 路由
│   │   ├── store/              # 状态管理
│   │   ├── views/              # 页面
│   │   └── utils/              # 工具
│   ├── package.json
│   └── vite.config.js
│
├── database/                   # 数据库脚本
│   ├── init.sql                # 建表脚本
│   ├── test_data.sql           # 测试数据
│   ├── import_data_v2.py       # Kaggle 数据导入脚本
│   ├── translate_cn.sql        # 中文翻译脚本
│   └── kaggle_data/            # Kaggle 数据集
│       └── games.csv           # 12万+ 游戏数据
│
├── docs/                       # 文档
│   ├── README.md               # 项目说明
│   ├── DEPLOY.md               # 部署指南
│   ├── API.md                  # API 文档
│   ├── DATABASE.md             # 数据库设计
│   └── USER_MANUAL.md          # 用户手册
│
├── start.bat                   # 一键启动脚本
├── stop.bat                    # 停止脚本
└── PROGRESS.md                 # 开发进度日志
```

## 📊 数据统计

| 数据类型 | 数量 |
|---------|------|
| 游戏总数 | 122,605 |
| 有 Metacritic 评分 | 4,256 |
| 有封面图片 | 122,525 |
| 游戏资讯 | 20+ |
| 电竞资讯 | 20+ |

## 📝 开发日志

详细的开发进度和变更记录请查看 [PROGRESS.md](./PROGRESS.md)

## 👨‍💻 作者

- **专业**: 信息管理与信息系统
- **年级**: 2027 届
- **指导教师**: （待填写）

## 📄 许可证

本项目基于 [MIT License](./LICENSE) 开源。

## 🏷️ 主题标签

`spring-boot` `vue3` `mysql` `echarts` `game-platform` `data-analysis` `recommendation-system` `ai` `graduation-project`

## 🔗 相关链接

- [Vue 3 文档](https://cn.vuejs.org)
- [Spring Boot 文档](https://spring.io/projects/spring-boot)
- [Element Plus 文档](https://element-plus.org)
- [ECharts 文档](https://echarts.apache.org/zh)
- [Kaggle 数据集](https://www.kaggle.com/datasets/fronkongames/steam-games-dataset)

---

**最后更新**: 2026-06-15
