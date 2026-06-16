"""
从天聚数行 API 拉取游戏资讯和电竞资讯
"""
import json
import time
import requests
import pymysql
from datetime import datetime

API_KEY = "ca48034b757b2709c1025d6f6a1a8ebf"

# 天聚数行接口
API_ENDPOINTS = {
    '游戏资讯': 'https://apis.tianapi.com/game/index',
    '电竞资讯': 'https://apis.tianapi.com/esports/index',
    'IT资讯': 'https://apis.tianapi.com/it/index',
    '科技资讯': 'https://apis.tianapi.com/tech/index'
}

DB_CONFIG = {
    'host': 'localhost',
    'port': 3306,
    'user': 'root',
    'password': '123456',
    'database': 'gamehub',
    'charset': 'utf8mb4'
}


def fetch_news(api_name, api_url, num=30):
    """拉取资讯数据"""
    print(f"\n{'='*50}")
    print(f"📡 拉取: {api_name}")
    print(f"   URL: {api_url}")
    print(f"{'='*50}")

    params = {
        'key': API_KEY,
        'num': num
    }

    try:
        response = requests.get(api_url, params=params, timeout=15)
        data = response.json()

        if data.get('code') != 200:
            print(f"  ❌ API 返回错误: {data.get('msg', '未知错误')}")
            return []

        news_list = data.get('result', {}).get('newslist', [])
        print(f"  ✅ 获取到 {len(news_list)} 条资讯")

        return [(api_name, item) for item in news_list]

    except Exception as e:
        print(f"  ❌ 请求失败: {e}")
        return []


def save_news_to_db(news_items):
    """保存资讯到数据库"""
    conn = pymysql.connect(**DB_CONFIG)
    cursor = conn.cursor()

    success = 0
    failed = 0

    for category, item in news_items:
        try:
            # 检查是否已存在（根据标题去重）
            title = item.get('title', '').strip()
            if not title:
                continue

            cursor.execute(
                "SELECT id FROM news WHERE title = %s",
                (title,)
            )
            if cursor.fetchone():
                print(f"  ⏭️  已存在: {title[:30]}...")
                continue

            # 解析时间
            ctime = item.get('ctime', '')
            publish_time = None
            if ctime:
                try:
                    publish_time = datetime.strptime(ctime, '%Y-%m-%d %H:%M:%S')
                except:
                    publish_time = datetime.now()
            else:
                publish_time = datetime.now()

            # 插入数据
            cursor.execute("""
                INSERT INTO news (title, source, url, pic_url, content, category, publish_time)
                VALUES (%s, %s, %s, %s, %s, %s, %s)
            """, (
                title,
                item.get('source', ''),
                item.get('url', ''),
                item.get('picUrl', ''),
                item.get('description', ''),
                category,
                publish_time
            ))
            success += 1
            print(f"  ✅ 新增: {title[:30]}...")

        except Exception as e:
            failed += 1
            print(f"  ❌ 保存失败: {e}")

    conn.commit()
    cursor.close()
    conn.close()

    return success, failed


def main():
    print("=" * 60)
    print("  GameHub 资讯数据拉取工具")
    print("  天聚数行 API Key: " + API_KEY[:10] + "...")
    print("=" * 60)

    all_news = []

    # 拉取各类资讯
    for api_name, api_url in API_ENDPOINTS.items():
        news = fetch_news(api_name, api_url, num=20)
        all_news.extend(news)
        time.sleep(0.5)  # 避免请求过快

    print(f"\n{'='*60}")
    print(f"📊 共获取 {len(all_news)} 条资讯")
    print(f"{'='*60}")

    # 保存到数据库
    if all_news:
        success, failed = save_news_to_db(all_news)
        print(f"\n{'='*60}")
        print(f"💾 数据库写入完成")
        print(f"   新增: {success} 条")
        print(f"   失败: {failed} 条")
        print(f"{'='*60}")


if __name__ == '__main__':
    main()
