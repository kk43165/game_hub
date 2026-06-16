"""
GameHub 数据导入脚本 v2
匹配 Kaggle Steam Games Dataset (fronkongames) 的列名格式
"""
import os
import sys
import json
import re
import time
import pandas as pd
import pymysql

# 设置输出编码为 UTF-8
if sys.stdout.encoding != 'utf-8':
    import io
    sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8')
from datetime import datetime

DB_CONFIG = {
    'host': 'localhost', 'port': 3306,
    'user': 'root', 'password': '123456',
    'database': 'gamehub', 'charset': 'utf8mb4'
}

CSV_FILE = 'kaggle_data/games.csv'
BATCH_SIZE = 500


def safe_json(value):
    if pd.isna(value) or value == '' or value is None:
        return []
    if isinstance(value, list):
        return value
    if isinstance(value, str):
        try:
            return json.loads(value)
        except:
            return [v.strip() for v in re.split(r'[,;|]', value) if v.strip()]
    return []


def safe_date(val):
    if pd.isna(val) or val == '' or val is None:
        return None
    for fmt in ['%Y-%m-%d', '%b %d, %Y', '%d %b, %Y', '%Y-%m', '%Y']:
        try:
            return datetime.strptime(str(val).strip(), fmt).strftime('%Y-%m-%d')
        except:
            continue
    m = re.search(r'(\d{4})', str(val))
    return f"{m.group(1)}-01-01" if m else None


def safe_int(val, default=0):
    if pd.isna(val): return default
    try: return int(float(val))
    except: return default


def safe_float(val, default=0.0):
    if pd.isna(val): return default
    try: return round(float(val), 2)
    except: return default


def main():
    print("=" * 55)
    print("  GameHub Kaggle 数据导入工具 v2")
    print("=" * 55)

    # 连接数据库
    try:
        conn = pymysql.connect(**DB_CONFIG)
        print("✅ 数据库连接成功")
    except Exception as e:
        print(f"❌ 数据库连接失败: {e}")
        return

    # 加载 CSV
    csv_path = os.path.join(os.path.dirname(__file__), CSV_FILE)
    if not os.path.exists(csv_path):
        print(f"❌ CSV 文件不存在: {csv_path}")
        conn.close()
        return

    print(f"📂 正在加载 CSV: {csv_path}")
    try:
        df = pd.read_csv(csv_path, low_memory=False, on_bad_lines='skip')
    except:
        df = pd.read_csv(csv_path, low_memory=False, encoding='latin1', on_bad_lines='skip')
    # 重置索引让 AppID 成为普通列
    df = df.reset_index()

    # 由于 CSV 数据行比表头多一列，所有列都偏移了一位
    # 正确映射（使用列索引）：
    # cols[0]=index(真实AppID), cols[1]=AppID列(游戏名), cols[2]=Name列(发售日)...
    # cols[19]=Linux列(Metacritic评分), cols[20]=Metacritic score列(Metacritic URL)...
    cols = list(df.columns)
    print(f"✅ 加载成功，共 {len(df)} 条")
    print(f"   首行验证: AppID={df.iloc[0][cols[1]]}, Metacritic={df.iloc[0][cols[19]]}")

    # 先清空旧数据
    cursor = conn.cursor()
    cursor.execute("SET FOREIGN_KEY_CHECKS = 0")
    cursor.execute("TRUNCATE TABLE game")
    cursor.execute("SET FOREIGN_KEY_CHECKS = 1")
    conn.commit()
    print("🗑️ 已清空旧游戏数据")

    # 准备插入 SQL
    insert_sql = """
    INSERT INTO game (appid, name, description, genres, platforms, developers,
        publishers, release_date, price, rating, metacritic, cover_url,
        screenshots, tags, positive_ratings, negative_ratings, average_playtime)
    VALUES (%(appid)s, %(name)s, %(description)s, %(genres)s, %(platforms)s,
        %(developers)s, %(publishers)s, %(release_date)s, %(price)s, %(rating)s,
        %(metacritic)s, %(cover_url)s, %(screenshots)s, %(tags)s,
        %(positive_ratings)s, %(negative_ratings)s, %(average_playtime)s)
    """

    total = len(df)
    success = 0
    failed = 0
    skipped = 0
    start_time = time.time()

    print(f"\n🚀 开始导入 {total} 条数据...\n")

    for idx, row in df.iterrows():
        try:
            # 使用列索引访问数据（因为列名错位）
            appid = safe_int(row[cols[1]], 0)  # AppID 列（索引1）= 游戏名
            name = str(row[cols[2]]).strip()  # Name 列（索引2）= 发售日

            # 等等，这里搞反了！让我重新确认：
            # cols[0] = index = 真实 AppID
            # cols[1] = AppID 列 = 游戏名
            # cols[2] = Name 列 = 发售日
            # 所以应该用 cols[0] 作为 appid，cols[1] 作为 name
            appid = safe_int(row[cols[0]], 0)  # index 列 = 真实 AppID
            name = str(row[cols[1]]).strip()  # AppID 列 = 游戏名

            if appid == 0 or not name or name in ('nan', 'None', ''):
                skipped += 1
                if skipped <= 5:
                    print(f"   ⏭️ 跳过 [{idx}]: appid={row[cols[0]]}->{appid}, name='{str(row[cols[1]])[:30]}'")
                continue

            # 平台（cols[16]=Windows, cols[17]=Mac, cols[18]=Linux）
            platforms = []
            if row[cols[16]] == True or row[cols[16]] == 1 or str(row[cols[16]]).lower() == 'true':
                platforms.append('Windows')
            if row[cols[17]] == True or row[cols[17]] == 1 or str(row[cols[17]]).lower() == 'true':
                platforms.append('Mac')
            if row[cols[18]] == True or row[cols[18]] == 1 or str(row[cols[18]]).lower() == 'true':
                platforms.append('Linux')
            if not platforms:
                platforms = ['Windows']

            record = {
                'appid': appid,
                'name': name[:250],
                'description': str(row[cols[9]] if not pd.isna(row[cols[9]]) else '')[:2000],  # About the game (索引9)
                'genres': json.dumps(safe_json(row[cols[36]]), ensure_ascii=False)[:500],  # Genres (索引36)
                'platforms': json.dumps(platforms, ensure_ascii=False)[:500],
                'developers': json.dumps(safe_json(row[cols[33]]), ensure_ascii=False)[:500],  # Developers (索引33)
                'publishers': json.dumps(safe_json(row[cols[34]]), ensure_ascii=False)[:500],  # Publishers (索引34)
                'release_date': safe_date(row[cols[2]]),  # Name 列 = 发售日 (索引2)
                'price': safe_float(row[cols[7]]),  # Price (索引7)
                'rating': safe_float(row[cols[22]]) if safe_float(row[cols[22]]) > 0 else None,  # User score (索引22)
                'metacritic': safe_int(row[cols[20]]) if safe_int(row[cols[20]]) > 0 else None,  # Metacritic score (索引20)
                'cover_url': str(row[cols[13]] if not pd.isna(row[cols[13]]) else '')[:500],  # Header image (索引13)
                'screenshots': json.dumps(safe_json(row[cols[38]]), ensure_ascii=False)[:5000],  # Screenshots (索引38)
                'tags': json.dumps(safe_json(row[cols[37]]), ensure_ascii=False)[:1000],  # Tags (索引37)
                'positive_ratings': safe_int(row[cols[23]]),  # Positive (索引23)
                'negative_ratings': safe_int(row[cols[24]]),  # Negative (索引24)
                'average_playtime': safe_int(row[cols[29]]),  # Average playtime forever (索引29)
            }

            cursor.execute(insert_sql, record)
            success += 1

            if success % BATCH_SIZE == 0:
                conn.commit()
                elapsed = time.time() - start_time
                speed = success / elapsed if elapsed > 0 else 0
                eta = (total - success) / speed if speed > 0 else 0
                pct = success * 100 // total
                print(f"   进度: {success}/{total} ({pct}%) | {speed:.0f} 条/秒 | 剩余 {eta:.0f}s")

        except pymysql.err.IntegrityError as e:
            skipped += 1
            if skipped <= 5:
                print(f"   ⚠️ 重复跳过 [{idx}]: appid={appid}, {str(e)[:80]}")
        except Exception as e:
            failed += 1
            if failed <= 10:
                print(f"   ❌ [{idx}] appid={appid} name={name[:20]}: {str(e)[:100]}")

    # 最后提交
    conn.commit()
    cursor.close()
    conn.close()

    elapsed = time.time() - start_time
    print(f"\n{'='*55}")
    print(f"  导入完成！")
    print(f"  成功: {success:,} 条")
    print(f"  跳过: {skipped:,} 条")
    print(f"  失败: {failed:,} 条")
    print(f"  耗时: {elapsed:.1f} 秒")
    print(f"{'='*55}")


if __name__ == '__main__':
    main()
