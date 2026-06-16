package com.gamehub.service.impl;

import cn.hutool.http.HttpRequest;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.gamehub.entity.Game;
import com.gamehub.entity.UserFavorite;
import com.gamehub.entity.UserRating;
import com.gamehub.mapper.GameMapper;
import com.gamehub.mapper.UserFavoriteMapper;
import com.gamehub.mapper.UserRatingMapper;
import com.gamehub.service.RecommendService;
import com.gamehub.vo.GameVO;
import com.gamehub.vo.RecommendVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 推荐服务实现
 * 包含：协同过滤推荐、AI 对话推荐、随机推荐
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RecommendServiceImpl implements RecommendService {

    private final GameMapper gameMapper;
    private final UserFavoriteMapper favoriteMapper;
    private final UserRatingMapper ratingMapper;

    @Value("${gamehub.external-api.qwen.api-key:}")
    private String qwenApiKey;

    @Value("${gamehub.external-api.qwen.base-url:https://dashscope.aliyuncs.com/compatible-mode/v1}")
    private String qwenBaseUrl;

    @Value("${gamehub.external-api.qwen.model:qwen-turbo}")
    private String qwenModel;

    // ============ 协同过滤推荐 ============

    @Override
    public List<GameVO> collaborativeFilterRecommend(Long userId, int limit) {
        // 1. 获取用户行为数据（收藏 + 评分）
        List<Long> favoriteGameIds = favoriteMapper.selectList(
                new LambdaQueryWrapper<UserFavorite>().eq(UserFavorite::getUserId, userId)
        ).stream().map(UserFavorite::getGameId).collect(Collectors.toList());

        List<UserRating> userRatings = ratingMapper.selectList(
                new LambdaQueryWrapper<UserRating>().eq(UserRating::getUserId, userId)
        );

        // 用户交互过的游戏ID集合
        Set<Long> interactedIds = new HashSet<>(favoriteGameIds);
        userRatings.forEach(r -> interactedIds.add(r.getGameId()));

        if (interactedIds.isEmpty()) {
            // 冷启动：返回热门高分游戏
            return getHotGames(limit);
        }

        // 2. 获取用户交互过的游戏的类型（构建用户偏好画像）
        Map<String, Integer> genrePreference = new HashMap<>();
        for (Long gameId : interactedIds) {
            Game game = gameMapper.selectById(gameId);
            if (game != null && game.getGenres() != null) {
                try {
                    JSONArray genres = JSONUtil.parseArray(game.getGenres());
                    for (int i = 0; i < genres.size(); i++) {
                        String genre = genres.getStr(i);
                        genrePreference.merge(genre, 1, Integer::sum);
                    }
                } catch (Exception ignored) {}
            }
        }

        // 3. 基于类型偏好推荐未交互过的高分游戏
        List<Game> candidates = gameMapper.selectList(
                new LambdaQueryWrapper<Game>()
                        .isNotNull(Game::getMetacritic)
                        .ge(Game::getMetacritic, 70)
                        .orderByDesc(Game::getMetacritic)
                        .last("LIMIT 500")
        );

        // 4. 对候选游戏评分（基于类型匹配度）
        List<GameVO> scored = candidates.stream()
                .filter(g -> !interactedIds.contains(g.getId()))
                .map(g -> {
                    GameVO vo = toGameVO(g);
                    int matchScore = 0;
                    if (g.getGenres() != null) {
                        try {
                            JSONArray genres = JSONUtil.parseArray(g.getGenres());
                            for (int i = 0; i < genres.size(); i++) {
                                matchScore += genrePreference.getOrDefault(genres.getStr(i), 0);
                            }
                        } catch (Exception ignored) {}
                    }
                    // 综合分 = 匹配度 * 10 + Metacritic 评分
                    return new AbstractMap.SimpleEntry<>(vo, matchScore * 10 + (g.getMetacritic() != null ? g.getMetacritic() : 0));
                })
                .sorted((a, b) -> b.getValue() - a.getValue())
                .limit(limit)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());

        return scored;
    }

    private List<GameVO> getHotGames(int limit) {
        return gameMapper.selectList(
                new LambdaQueryWrapper<Game>()
                        .isNotNull(Game::getMetacritic)
                        .orderByDesc(Game::getMetacritic)
                        .last("LIMIT " + limit)
        ).stream().map(this::toGameVO).collect(Collectors.toList());
    }

    // ============ AI 对话式推荐 ============

    @Override
    public RecommendVO aiRecommend(Long userId, String preference) {
        RecommendVO result = new RecommendVO();

        try {
            // 1. 从数据库获取一些游戏数据作为上下文
            List<Game> games = gameMapper.selectList(
                    new LambdaQueryWrapper<Game>()
                            .isNotNull(Game::getMetacritic)
                            .ge(Game::getMetacritic, 60)
                            .orderByDesc(Game::getMetacritic)
                            .last("LIMIT 100")
            );

            // 2. 构建游戏列表摘要（精简，控制 token）
            StringBuilder gameContext = new StringBuilder();
            for (Game g : games) {
                gameContext.append(String.format("- [ID:%d] %s | 评分:%d | 类型:%s | 价格:%s\n",
                        g.getId(), g.getName(),
                        g.getMetacritic() != null ? g.getMetacritic() : 0,
                        g.getGenres() != null ? g.getGenres() : "未知",
                        g.getPrice() != null && g.getPrice().doubleValue() > 0 ? "¥" + g.getPrice() : "免费"
                ));
            }

            // 3. 构建 Prompt
            String systemPrompt = "你是一个专业的游戏推荐助手。根据用户的偏好描述，从提供的游戏列表中推荐最合适的 3-5 款游戏。\n" +
                    "请严格按照以下 JSON 格式返回（不要包含其他内容）：\n" +
                    "{\"games\":[{\"gameId\":游戏ID,\"name\":\"游戏名\",\"reason\":\"推荐理由（50字以内）\"}],\"summary\":\"总体推荐说明（100字以内）\"}";

            String userPrompt = String.format("用户的偏好描述：%s\n\n可选游戏列表：\n%s\n\n请推荐最匹配的游戏。", preference, gameContext);

            // 4. 调用通义千问 API
            String apiResult = callQwenApi(systemPrompt, userPrompt);
            log.info("AI 推荐 API 返回: {}", apiResult);

            // 5. 解析返回结果
            JSONObject json = JSONUtil.parseObj(apiResult);
            JSONArray gameArray = json.getJSONArray("games");
            String summary = json.getStr("summary", "根据您的偏好，为您推荐以下游戏。");

            List<RecommendVO.RecommendItem> items = new ArrayList<>();
            if (gameArray != null) {
                for (int i = 0; i < gameArray.size(); i++) {
                    JSONObject item = gameArray.getJSONObject(i);
                    Long gameId = item.getLong("gameId");
                    Game game = gameMapper.selectById(gameId);
                    if (game != null) {
                        RecommendVO.RecommendItem ri = new RecommendVO.RecommendItem();
                        ri.setGameId(gameId);
                        ri.setName(game.getName());
                        ri.setCoverUrl(game.getCoverUrl());
                        ri.setMetacritic(game.getMetacritic());
                        ri.setGenres(game.getGenres());
                        ri.setReason(item.getStr("reason", "精选推荐"));
                        items.add(ri);
                    }
                }
            }

            result.setGames(items);
            result.setSummary(summary);

        } catch (Exception e) {
            log.error("AI 推荐失败", e);
            // 降级：返回协同过滤推荐
            List<GameVO> fallback = collaborativeFilterRecommend(userId, 5);
            List<RecommendVO.RecommendItem> items = fallback.stream().map(g -> {
                RecommendVO.RecommendItem ri = new RecommendVO.RecommendItem();
                ri.setGameId(g.getId());
                ri.setName(g.getName());
                ri.setCoverUrl(g.getCoverUrl());
                ri.setMetacritic(g.getMetacritic());
                ri.setReason("基于您的游戏偏好推荐");
                return ri;
            }).collect(Collectors.toList());
            result.setGames(items);
            result.setSummary("AI 服务暂时不可用，已为您切换为智能推荐。");
        }

        return result;
    }

    // ============ 随机推荐 ============

    @Override
    public GameVO randomRecommend() {
        // 获取高分游戏池（评分 >= 80）
        List<Game> pool = gameMapper.selectList(
                new LambdaQueryWrapper<Game>()
                        .isNotNull(Game::getMetacritic)
                        .ge(Game::getMetacritic, 80)
                        .isNotNull(Game::getCoverUrl)
                        .last("LIMIT 500")
        );

        if (pool.isEmpty()) {
            return null;
        }

        // 随机选择
        Random random = new Random();
        Game game = pool.get(random.nextInt(pool.size()));
        return toGameVO(game);
    }

    // ============ 通义千问 API 调用 ============

    private String callQwenApi(String systemPrompt, String userPrompt) {
        if (qwenApiKey == null || qwenApiKey.isEmpty() || qwenApiKey.startsWith("YOUR_")) {
            throw new RuntimeException("通义千问 API Key 未配置");
        }

        String url = qwenBaseUrl + "/chat/completions";

        JSONObject requestBody = new JSONObject();
        requestBody.set("model", qwenModel);
        requestBody.set("messages", new JSONArray()
                .put(new JSONObject().set("role", "system").set("content", systemPrompt))
                .put(new JSONObject().set("role", "user").set("content", userPrompt))
        );
        requestBody.set("temperature", 0.7);
        requestBody.set("max_tokens", 1000);

        String response = HttpRequest.post(url)
                .header("Authorization", "Bearer " + qwenApiKey)
                .header("Content-Type", "application/json")
                .body(requestBody.toString())
                .timeout(30000)
                .execute()
                .body();

        // 解析返回
        JSONObject resp = JSONUtil.parseObj(response);
        JSONArray choices = resp.getJSONArray("choices");
        if (choices != null && !choices.isEmpty()) {
            String content = choices.getJSONObject(0).getJSONObject("message").getStr("content");
            // 提取 JSON（可能被 markdown 包裹）
            content = content.trim();
            if (content.startsWith("```json")) {
                content = content.substring(7);
            }
            if (content.startsWith("```")) {
                content = content.substring(3);
            }
            if (content.endsWith("```")) {
                content = content.substring(0, content.length() - 3);
            }
            return content.trim();
        }

        throw new RuntimeException("API 返回格式异常: " + response);
    }

    // ============ 工具方法 ============

    private List<String> parseJsonArray(String json) {
        if (json == null || json.isEmpty()) return new java.util.ArrayList<>();
        try {
            cn.hutool.json.JSONArray arr = JSONUtil.parseArray(json);
            List<String> result = new java.util.ArrayList<>();
            for (int i = 0; i < arr.size(); i++) {
                result.add(arr.getStr(i));
            }
            return result;
        } catch (Exception e) {
            return new java.util.ArrayList<>();
        }
    }

    private GameVO toGameVO(Game game) {
        GameVO vo = new GameVO();
        vo.setId(game.getId());
        vo.setAppid(game.getAppid());
        vo.setName(game.getName());
        vo.setCoverUrl(game.getCoverUrl());
        vo.setMetacritic(game.getMetacritic());
        vo.setRating(game.getRating());
        vo.setPrice(game.getPrice());
        vo.setReleaseDate(game.getReleaseDate());
        vo.setGenres(parseJsonArray(game.getGenres()));
        vo.setPlatforms(parseJsonArray(game.getPlatforms()));
        return vo;
    }
}
