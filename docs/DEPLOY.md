# GameHub 部署指南

## 📋 目录

1. [环境准备](#环境准备)
2. [数据库配置](#数据库配置)
3. [后端部署](#后端部署)
4. [前端部署](#前端部署)
5. [数据导入](#数据导入)
6. [生产部署](#生产部署)
7. [常见问题](#常见问题)

---

## 环境准备

### 必需软件

#### 1. JDK 17+

**Windows:**
```bash
# 下载地址: https://adoptium.net/
# 或使用 scoop 安装
scoop install openjdk17
```

**验证安装:**
```bash
java -version
```

#### 2. Maven 3.6+

**Windows:**
```bash
# 下载地址: https://maven.apache.org/download.cgi
# 或使用 scoop 安装
scoop install maven
```

**验证安装:**
```bash
mvn -version
```

#### 3. Node.js 16+

**Windows:**
```bash
# 下载地址: https://nodejs.org/
# 或使用 scoop 安装
scoop install nodejs
```

**验证安装:**
```bash
node -v
npm -v
```

#### 4. MySQL 8.0+

**Windows:**
```bash
# 下载地址: https://dev.mysql.com/downloads/mysql/
# 安装时设置 root 密码（建议: 123456）
```

**验证安装:**
```bash
mysql --version
```

#### 5. Redis 6+（可选）

**Windows:**
```bash
# 下载地址: https://github.com/microsoftarchive/redis/releases
# 或使用 scoop 安装
scoop install redis
```

---

## 数据库配置

### 1. 创建数据库

```bash
mysql -u root -p
```

```sql
CREATE DATABASE gamehub CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE gamehub;
```

### 2. 执行建表脚本

```bash
mysql -u root -p gamehub < database/init.sql
```

### 3. 导入测试数据（可选）

```bash
mysql -u root -p gamehub < database/test_data.sql
```

### 4. 导入 Kaggle 游戏数据

**第一步：下载数据集**

从 Kaggle 下载 Steam Games Dataset:
- 地址: https://www.kaggle.com/datasets/fronkongames/steam-games-dataset
- 将下载的 ZIP 文件放到 `database/` 目录

**第二步：解压数据集**

```bash
cd database
unzip steam-games-dataset.zip -d kaggle_data
```

**第三步：安装 Python 依赖**

```bash
pip install pandas pymysql
```

**第四步：运行导入脚本**

```bash
cd database
python import_data_v2.py
```

导入过程约需 2-3 分钟，将导入 12万+ 游戏数据。

### 5. 应用中文翻译

```bash
mysql -u root -p gamehub < database/translate_cn.sql
```

### 6. 验证数据

```bash
mysql -u root -p gamehub -e "SELECT COUNT(*) as total_games FROM game;"
```

应显示 122,605 条记录。

---

## 后端部署

### 1. 配置数据库连接

编辑 `backend/src/main/resources/application.yml`:

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/gamehub?useUnicode=true&characterEncoding=utf-8&serverTimezone=Asia/Shanghai
    username: root
    password: 你的MySQL密码    # ← 修改这里
  
  redis:
    host: localhost
    port: 6379
    # password:                # 如果有密码，取消注释并填写
```

### 2. 配置 API Key（可选）

**通义千问 API（AI 推荐功能）:**

```yaml
gamehub:
  external-api:
    qwen:
      api-key: 你的通义千问API Key
      base-url: https://dashscope.aliyuncs.com/compatible-mode/v1
      model: qwen-plus
```

**天聚数行 API（资讯功能）:**

```yaml
gamehub:
  external-api:
    tianapi:
      key: 你的天聚数行API Key
      base-url: https://apis.tianapi.com
```

### 3. 启动后端

```bash
cd backend
mvn spring-boot:run
```

首次启动会下载依赖，约需 5-10 分钟。

启动成功后会看到:
```
Started GamehubApplication in xx seconds
```

### 4. 验证后端

访问 http://localhost:8080/api/doc.html 查看 API 文档。

### 5. 初始化数据

导入测试数据（包含管理员账号）：

```bash
cd database
mysql -u root -p gamehub < test_data.sql
```

**默认管理员账号：**

| 角色 | 用户名 | 密码 | 说明 |
|------|--------|------|------|
| 超级管理员 | `admin` | `admin123` | 拥有所有权限 |
| 管理员 | `gameadmin` | `admin123` | 后台管理权限 |
| 管理员 | `demo` | `demo123` | 演示用管理员 |
| 普通用户 | `testuser` | `test123` | 前台用户 |

**登录后台管理**: http://localhost:5173/admin

### 6. 导入完整游戏数据（可选）

如需导入 12万+ 游戏数据：

```bash
# 1. 下载 Kaggle 数据集
# 访问: https://www.kaggle.com/datasets/fronkongames/steam-games-dataset
# 下载 ZIP 文件到 database/ 目录

# 2. 解压数据集
cd database
unzip steam-games-dataset.zip -d kaggle_data

# 3. 运行导入脚本
python import_data.py

# 4. 应用中文翻译
mysql -u root -p gamehub < translate_cn.sql
```

---

## 前端部署

### 1. 安装依赖

```bash
cd frontend
npm install
```

### 2. 启动开发服务器

```bash
npm run dev
```

启动成功后会看到:
```
VITE v5.x.x  ready in xxx ms
➜  Local:   http://localhost:5173/
```

### 3. 访问前端

打开浏览器访问 http://localhost:5173

---

## 数据导入

### 完整数据导入流程

```bash
# 1. 进入数据库目录
cd database

# 2. 解压数据集（如果还没解压）
unzip steam-games-dataset.zip -d kaggle_data

# 3. 运行导入脚本
python import_data_v2.py

# 4. 应用中文翻译
mysql -u root -p gamehub < translate_cn.sql

# 5. 验证数据
mysql -u root -p gamehub -e "
SELECT 
  COUNT(*) as total_games,
  COUNT(CASE WHEN metacritic > 0 THEN 1 END) as with_score
FROM game;
"
```

### 资讯数据拉取

```bash
cd database
python fetch_tianapi_news.py
```

会拉取 40 条游戏/电竞资讯。

---

## 生产部署

### 后端打包

```bash
cd backend
mvn clean package -DskipTests
```

生成的 JAR 文件在 `target/gamehub-api-1.0.0.jar`

### 运行 JAR

```bash
java -jar target/gamehub-api-1.0.0.jar \
  --spring.datasource.password=生产环境密码 \
  --server.port=8080
```

### 前端打包

```bash
cd frontend
npm run build
```

生成的静态文件在 `dist/` 目录。

### Nginx 配置

```nginx
server {
    listen 80;
    server_name yourdomain.com;

    # 前端静态文件
    location / {
        root /path/to/frontend/dist;
        try_files $uri $uri/ /index.html;
    }

    # 后端 API 反向代理
    location /api/ {
        proxy_pass http://127.0.0.1:8080/api/;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
    }
}
```

---

## 常见问题

### Q1: Maven 下载依赖很慢

**A:** 配置阿里云 Maven 镜像

编辑 `~/.m2/settings.xml`:

```xml
<settings>
  <mirrors>
    <mirror>
      <id>aliyunmaven</id>
      <mirrorOf>central</mirrorOf>
      <name>阿里云公共仓库</name>
      <url>https://maven.aliyun.com/repository/public</url>
    </mirror>
  </mirrors>
</settings>
```

### Q2: npm install 很慢

**A:** 使用淘宝镜像

```bash
npm config set registry https://registry.npmmirror.com
npm install
```

### Q3: MySQL 连接失败

**A:** 检查:
1. MySQL 服务是否启动: `net start mysql`
2. 用户名密码是否正确
3. 数据库是否存在: `SHOW DATABASES;`

### Q4: 前端页面空白

**A:** 检查:
1. 后端是否启动
2. 浏览器控制台是否有错误
3. API 地址是否正确（默认 http://localhost:8080/api）

### Q5: AI 推荐功能不能用

**A:** 检查:
1. 是否配置了通义千问 API Key
2. API Key 是否有效
3. 查看后端日志是否有错误

### Q6: 导入数据失败

**A:** 检查:
1. CSV 文件是否正确解压
2. Python 依赖是否安装: `pip install pandas pymysql`
3. MySQL 是否启动且数据库存在

### Q7: 端口被占用

**A:** 修改端口

后端 (`application.yml`):
```yaml
server:
  port: 8081  # 改成其他端口
```

前端 (`vite.config.js`):
```javascript
server: {
  port: 5174  // 改成其他端口
}
```

---

## 技术支持

如有问题，请查看:
1. 后端日志: `backend/logs/`
2. 前端控制台: 浏览器 F12
3. MySQL 日志: MySQL 安装目录下的 `data/` 目录

---

**最后更新**: 2026-06-15
