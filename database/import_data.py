"""
GameHub 数据导入脚本
将 Kaggle Steam Games Dataset CSV 导入 MySQL 数据库

使用方法:
1. 从 https://www.kaggle.com/datasets/fronkongames/steam-games-dataset 下载 CSV
2. 将 CSV 文件放到 database/ 目录下
3. 安装依赖: pip install pandas pymysql
4. 运行脚本: python import_data.py
"""

import os
import json
import re
import time
import pandas as pd
import pymysql
from datetime import datetime

# ============================================
# 配置区域（请根据实际情况修改）
# ============================================
DB_CONFIG = {
    'host': 'localhost',
    'port': 3306,
    'user': 'root',
    'password': '123456',  # 请修改为你的 MySQL 密码
    'database': 'gamehub',
    'charset': 'utf8mb4'
}

# CSV 文件路径
CSV_FILE = 'kaggle_data/games.csv'  # 解压后的 Kaggle CSV 文件

# 每批导入数量
BATCH_SIZE = 500


# ============================================
# 工具函数
# ============================================

def safe_parse_json(value):
    """安全解析 JSON 字符串"""
    if pd.isna(value) or value == '' or value is None:
        return []
    try:
        if isinstance(value, list):
            return value
        if isinstance(value, str):
            # 尝试解析 JSON
            return json.loads(value)
    except (json.JSONDecodeError, ValueError):
        # 如果不是合法 JSON，尝试按分隔符分割
        if isinstance(value, str):
            return [v.strip() for v in re.split(r'[,;|]', value) if v.strip()]
    return []


def safe_date(date_str):
    """安全解析日期"""
    if pd.isna(date_str) or date_str == '' or date_str is None:
        return None
    try:
        # 尝试多种日期格式
        for fmt in ['%Y-%m-%d', '%Y-%m', '%Y', '%b %d, %Y', '%d %b, %Y']:
            try:
                return datetime.strptime(str(date_str).strip(), fmt).strftime('%Y-%m-%d')
            except ValueError:
                continue
        # 尝试提取年份
        year_match = re.search(r'(\d{4})', str(date_str))
        if year_match:
            return f"{year_match.group(1)}-01-01"
    except Exception:
        pass
    return None


def safe_int(value, default=0):
    """安全转换为整数"""
    if pd.isna(value) or value == '' or value is None:
        return default
    try:
        return int(float(value))
    except (ValueError, TypeError):
        return default


def safe_float(value, default=None):
    """安全转换为浮点数"""
    if pd.isna(value) or value == '' or value is None:
        return default
    try:
        return float(value)
    except (ValueError, TypeError):
        return default


def cents_to_yuan(cents):
    """将美分转换为元（价格处理）"""
    if pd.isna(cents) or cents == '' or cents is None:
        return 0.0
    try:
        return round(float(cents) / 100, 2)
    except (ValueError, TypeError):
        return 0.0


def build_platforms(row):
    """从 windows/mac/linux 字段构建平台列表"""
    platforms = []
    if row.get('windows') == True or row.get('windows') == 'True' or row.get('windows') == 1:
        platforms.append('PC')
    if row.get('mac') == True or row.get('mac') == 'True' or row.get('mac') == 1:
        platforms.append('macOS')
    if row.get('linux') == True or row.get('linux') == 'True' or row.get('linux') == 1:
        platforms.append('Linux')
    return platforms


# ============================================
# 主流程
# ============================================

def connect_db():
    """连接数据库"""
    try:
        conn = pymysql.connect(**DB_CONFIG)
        print("✅ 数据库连接成功")
        return conn
    except Exception as e:
        print(f"❌ 数据库连接失败: {e}")
        print("请检查 database/init.sql 是否已执行，以及 DB_CONFIG 配置是否正确")
        return None


def load_csv():
    """加载 CSV 文件"""
    csv_path = os.path.join(os.path.dirname(__file__), CSV_FILE)
    if not os.path.exists(csv_path):
        print(f"❌ CSV 文件不存在: {csv_path}")
        print(f"请从 https://www.kaggle.com/datasets/fronkongames/steam-games-dataset 下载")
        print(f"并将文件命名为 '{CSV_FILE}' 放到 database/ 目录下")
        return None

    print(f"📂 正在加载 CSV 文件: {csv_path}")
    # 尝试不同编码
    for enc in ['utf-8', 'latin1', 'cp1252']:
        try:
            df = pd.read_csv(csv_path, low_memory=False, encoding=enc)
            print(f"✅ CSV 加载成功（编码: {enc}），共 {len(df)} 条数据")
            print(f"   列名: {list(df.columns)[:8]}...")
            return df
        except UnicodeDecodeError:
            continue
        except Exception as e:
            print(f"❌ 读取失败: {e}")
            return None
    print("❌ 无法识别文件编码")
    return None


def clean_data(df):
    """清洗数据"""
    print("🔧 正在清洗数据...")

    records = []
    skipped = 0

    for idx, row in df.iterrows():
        try:
            # 跳过无 appid 的数据
            appid = safe_int(row.get('appid'), 0)
            if appid == 0:
                skipped += 1
                continue

            # 跳过无名称的数据
            name = str(row.get('name', '')).strip()
            if not name or name == 'nan' or name == 'None':
                skipped += 1
                continue

            # 解析各字段
            genres = safe_parse_json(row.get('genres'))
            platforms = build_platforms(row) if 'windows' in row else safe_parse_json(row.get('platforms'))
            developers = safe_parse_json(row.get('developers'))
            publishers = safe_parse_json(row.get('publishers'))
            tags = safe_parse_json(row.get('tags'))
            screenshots = safe_parse_json(row.get('screenshots'))

            # 如果没有平台数据，默认设为 PC
            if not platforms:
                platforms = ['PC']

            # 处理价格（如果是美分）
            price = safe_float(row.get('price_initial'))
            if price and price > 100:  # 可能是美分
                price = cents_to_yuan(price)
            else:
                price = safe_float(row.get('price'), 0.0) or 0.0

            # 评分处理
            metacritic = safe_int(row.get('metacritic_score') or row.get('metacritic'))
            rating = safe_float(row.get('rating'))

            # 日期处理
            release_date = safe_date(row.get('date') or row.get('release_date'))

            # 封面图
            cover_url = str(row.get('header_image') or row.get('cover_url') or '')

            # 好评差评
            positive_ratings = safe_int(row.get('positive_ratings'))
            negative_ratings = safe_int(row.get('negative_ratings'))

            # 游玩时长
            average_playtime = safe_int(row.get('average_playtime') or row.get('median_playtime'))

            # 描述
            description = str(row.get('description', '') or '')
            if description in ['nan', 'None']:
                description = ''

            record = {
                'appid': appid,
                'name': name[:255],  # 限制长度
                'description': description[:2000] if description else '',
                'genres': json.dumps(genres, ensure_ascii=False)[:500] if genres else '[]',
                'platforms': json.dumps(platforms, ensure_ascii=False)[:500] if platforms else '["PC"]',
                'developers': json.dumps(developers, ensure_ascii=False)[:500] if developers else '[]',
                'publishers': json.dumps(publishers, ensure_ascii=False)[:500] if publishers else '[]',
                'release_date': release_date,
                'price': price,
                'rating': rating,
                'metacritic': metacritic if metacritic else None,
                'cover_url': cover_url[:500] if cover_url else '',
                'screenshots': json.dumps(screenshots, ensure_ascii=False)[:5000] if screenshots else '[]',
                'tags': json.dumps(tags, ensure_ascii=False)[:1000] if tags else '[]',
                'positive_ratings': positive_ratings,
                'negative_ratings': negative_ratings,
                'average_playtime': average_playtime
            }

            records.append(record)

        except Exception as e:
            skipped += 1
            if skipped <= 10:  # 只打印前10个错误
                print(f"   ⚠️  第 {idx} 行处理失败: {e}")

    print(f"✅ 数据清洗完成: 有效 {len(records)} 条, 跳过 {skipped} 条")
    return records


def import_to_db(conn, records):
    """批量导入数据库"""
    print(f"📦 开始导入数据库（每批 {BATCH_SIZE} 条）...")

    cursor = conn.cursor()

    # 先清空现有数据
    cursor.execute("SET FOREIGN_KEY_CHECKS = 0")
    cursor.execute("TRUNCATE TABLE game")
    cursor.execute("SET FOREIGN_KEY_CHECKS = 1")
    conn.commit()
    print("   已清空旧数据")

    # 插入 SQL
    insert_sql = """
    INSERT INTO game (
        appid, name, description, genres, platforms,
        developers, publishers, release_date, price,
        rating, metacritic, cover_url, screenshots,
        tags, positive_ratings, negative_ratings, average_playtime
    ) VALUES (
        %(appid)s, %(name)s, %(description)s, %(genres)s, %(platforms)s,
        %(developers)s, %(publishers)s, %(release_date)s, %(price)s,
        %(rating)s, %(metacritic)s, %(cover_url)s, %(screenshots)s,
        %(tags)s, %(positive_ratings)s, %(negative_ratings)s, %(average_playtime)s
    )
    """

    total = len(records)
    success = 0
    failed = 0
    start_time = time.time()

    for i in range(0, total, BATCH_SIZE):
        batch = records[i:i + BATCH_SIZE]
        try:
            cursor.executemany(insert_sql, batch)
            conn.commit()
            success += len(batch)
        except Exception as e:
            conn.rollback()
            # 逐条重试
            for record in batch:
                try:
                    cursor.execute(insert_sql, record)
                    conn.commit()
                    success += 1
                except Exception as e2:
                    failed += 1
                    if 'Duplicate entry' in str(e2):
                        pass  # 重复数据跳过
                    elif failed <= 5:
                        print(f"   ⚠️  导入失败: {e2}")

        # 打印进度
        progress = min(i + BATCH_SIZE, total)
        elapsed = time.time() - start_time
        speed = progress / elapsed if elapsed > 0 else 0
        eta = (total - progress) / speed if speed > 0 else 0
        print(f"   进度: {progress}/{total} ({progress*100//total}%) | "
              f"速度: {speed:.0f} 条/秒 | "
              f"预计剩余: {eta:.0f} 秒")

    cursor.close()

    elapsed = time.time() - start_time
    print(f"\n✅ 导入完成!")
    print(f"   总数据: {total} 条")
    print(f"   成功: {success} 条")
    print(f"   失败: {failed} 条")
    print(f"   耗时: {elapsed:.1f} 秒")

    return success


def print_stats(conn):
    """打印导入统计"""
    print("\n📊 数据统计:")
    cursor = conn.cursor()

    stats = [
        ("游戏总数", "SELECT COUNT(*) FROM game"),
        ("有 Metacritic 评分", "SELECT COUNT(*) FROM game WHERE metacritic IS NOT NULL"),
        ("有价格信息", "SELECT COUNT(*) FROM game WHERE price > 0"),
        ("有封面图", "SELECT COUNT(*) FROM game WHERE cover_url != '' AND cover_url IS NOT NULL"),
        ("免费游戏", "SELECT COUNT(*) FROM game WHERE price = 0 OR price IS NULL"),
        ("PC 游戏", "SELECT COUNT(*) FROM game WHERE platforms LIKE '%PC%'"),
    ]

    for name, sql in stats:
        cursor.execute(sql)
        count = cursor.fetchone()[0]
        print(f"   {name}: {count:,}")

    # 类型 Top 10
    print("\n   游戏类型 Top 10:")
    cursor.execute("""
        SELECT genre, COUNT(*) as cnt
        FROM game, JSON_TABLE(genres, '$[*]' COLUMNS(genre VARCHAR(100) PATH '$')) AS jt
        GROUP BY genre ORDER BY cnt DESC LIMIT 10
    """)
    for genre, cnt in cursor.fetchall():
        print(f"     {genre}: {cnt:,}")

    cursor.close()


def main():
    """主函数"""
    print("=" * 50)
    print("  GameHub 数据导入工具")
    print("=" * 50)
    print()

    # 1. 连接数据库
    conn = connect_db()
    if not conn:
        return

    try:
        # 2. 加载 CSV
        df = load_csv()
        if df is None:
            return

        # 3. 清洗数据
        records = clean_data(df)
        if not records:
            print("❌ 没有有效数据可导入")
            return

        # 4. 导入数据库
        import_to_db(conn, records)

        # 5. 打印统计
        print_stats(conn)

        print("\n" + "=" * 50)
        print("  🎉 数据导入全部完成！")
        print("=" * 50)

    finally:
        conn.close()
        print("\n数据库连接已关闭")


if __name__ == '__main__':
    main()
