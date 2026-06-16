# 数据库目录

## 文件说明

| 文件 | 说明 |
|------|------|
| `init.sql` | 数据库初始化脚本（建表语句） |
| `import_data.py` | 数据导入脚本（CSV → MySQL） |
| `steam_games.csv` | Kaggle 数据集（需自行下载） |

## 使用步骤

### 第一步：初始化数据库

```bash
mysql -u root -p < init.sql
```

或登录 MySQL 后手动执行：
```sql
source /path/to/init.sql;
```

### 第二步：下载数据集

访问 Kaggle 下载 Steam Games Dataset：
https://www.kaggle.com/datasets/fronkongames/steam-games-dataset

下载后解压，将 `steam_games.csv` 放到本目录下。

### 第三步：运行导入脚本

```bash
# 安装依赖
pip install pandas pymysql

# 修改脚本中的数据库密码（DB_CONFIG.password）

# 运行导入
python import_data.py
```

### 导入效果

脚本会自动完成：
- ✅ CSV 数据清洗（处理缺失值、异常值）
- ✅ 字段映射与格式转换（JSON 字段、日期、价格等）
- ✅ 批量导入 MySQL（每批 500 条，带进度显示）
- ✅ 导入统计报告（总数、类型分布等）

## CSV 字段映射

| CSV 字段 | 数据库字段 | 处理方式 |
|----------|-----------|---------|
| appid | appid | 直接使用 |
| name | name | 去除空值，限长 255 |
| description | description | 限长 2000 |
| genres | genres | 转为 JSON 数组 |
| windows/mac/linux | platforms | 合并为平台列表 |
| developers | developers | 转为 JSON 数组 |
| publishers | publishers | 转为 JSON 数组 |
| tags | tags | 转为 JSON 数组 |
| date | release_date | 日期格式标准化 |
| price_initial | price | 美分转元 |
| metacritic_score | metacritic | 整数 |
| header_image | cover_url | 直接使用 |
| screenshots | screenshots | 转为 JSON 数组 |
| positive_ratings | positive_ratings | 整数 |
| negative_ratings | negative_ratings | 整数 |
| average_playtime | average_playtime | 整数（分钟） |

## 常见问题

**Q: 导入失败提示 "Duplicate entry"**
A: 正常现象，说明有重复的 appid，脚本会自动跳过。

**Q: 导入后数据量少于 CSV 行数**
A: 部分数据缺少 appid 或 name，脚本会自动过滤。

**Q: 数据库连接失败**
A: 检查 `import_data.py` 中的 `DB_CONFIG` 配置是否正确（host/port/user/password/database）。
