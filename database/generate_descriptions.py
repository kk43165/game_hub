"""
使用通义千问 API 为所有游戏生成高质量中文描述
"""
import json
import time
import requests
import pymysql

API_KEY = "sk-bc040ba29f8b44f2ac3ce111635deb4c"
API_URL = "https://dashscope.aliyuncs.com/compatible-mode/v1/chat/completions"
MODEL = "qwen-plus"

DB_CONFIG = {
    'host': 'localhost',
    'port': 3306,
    'user': 'root',
    'password': '123456',
    'database': 'gamehub',
    'charset': 'utf8mb4'
}


def get_all_games():
    conn = pymysql.connect(**DB_CONFIG)
    cursor = conn.cursor(pymysql.cursors.DictCursor)
    cursor.execute("SELECT id, appid, name, genres, platforms, developers, publishers, release_date, price, metacritic FROM game")
    games = cursor.fetchall()
    cursor.close()
    conn.close()
    return games


def generate_description(game):
    genres = game.get('genres', '[]')
    platforms = game.get('platforms', '[]')
    developers = game.get('developers', '[]')
    publishers = game.get('publishers', '[]')

    prompt = f"""请为以下游戏撰写一段专业、生动的中文描述（200-350字），适合展示在游戏信息平台上。

游戏信息：
- 名称：{game['name']}
- 类型：{genres}
- 平台：{platforms}
- 开发商：{developers}
- 发行商：{publishers}
- 发售日期：{game.get('release_date', '未知')}
- Metacritic评分：{game.get('metacritic', '未知')}

要求：
1. 第一段介绍游戏的核心玩法和特色（2-3句）
2. 第二段描述游戏的世界观/故事背景/独特卖点（2-3句）
3. 第三段提及游戏的影响力和适合的玩家群体（1-2句）
4. 语言专业但不枯燥，能吸引玩家兴趣
5. 只输出描述文本，不要任何标题、标签或格式标记"""

    try:
        response = requests.post(
            API_URL,
            headers={
                "Authorization": f"Bearer {API_KEY}",
                "Content-Type": "application/json"
            },
            json={
                "model": MODEL,
                "messages": [
                    {"role": "user", "content": prompt}
                ],
                "temperature": 0.7,
                "max_tokens": 600
            },
            timeout=30
        )
        result = response.json()
        content = result['choices'][0]['message']['content'].strip()
        return content
    except Exception as e:
        print(f"  ❌ API 调用失败: {e}")
        return None


def update_description(game_id, description):
    conn = pymysql.connect(**DB_CONFIG)
    cursor = conn.cursor()
    cursor.execute("UPDATE game SET description = %s WHERE id = %s", (description, game_id))
    conn.commit()
    cursor.close()
    conn.close()


def main():
    print("=" * 60)
    print("  GameHub 游戏描述 AI 生成器")
    print("=" * 60)
    print()

    games = get_all_games()
    print(f"📋 共 {len(games)} 款游戏需要生成描述\n")

    success = 0
    failed = 0

    for i, game in enumerate(games, 1):
        name = game['name']
        print(f"[{i}/{len(games)}] 生成中: {name}...", end=" ")

        desc = generate_description(game)
        if desc:
            update_description(game['id'], desc)
            success += 1
            print(f"✅ ({len(desc)} 字)")
        else:
            failed += 1
            print("❌ 失败")

        # 避免 API 限流
        time.sleep(1)

    print()
    print("=" * 60)
    print(f"  完成！成功: {success}, 失败: {failed}")
    print("=" * 60)


if __name__ == '__main__':
    main()
