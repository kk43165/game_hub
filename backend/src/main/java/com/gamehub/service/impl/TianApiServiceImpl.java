package com.gamehub.service.impl;

import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.gamehub.entity.News;
import com.gamehub.mapper.NewsMapper;
import com.gamehub.service.TianApiService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

/**
 * 天聚数行资讯服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TianApiServiceImpl implements TianApiService {

    private final NewsMapper newsMapper;

    @Value("${gamehub.external-api.tianapi.key:}")
    private String apiKey;

    @Value("${gamehub.external-api.tianapi.base-url:https://apis.tianapi.com}")
    private String baseUrl;

    private static final String[] CATEGORIES = {"game", "esports"};
    private static final String[] CATEGORY_NAMES = {"游戏资讯", "电竞资讯"};
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    public Map<String, Object> fetchAndSaveNews() {
        Map<String, Object> result = new HashMap<>();
        int totalFetched = 0;
        int totalSaved = 0;

        if (apiKey == null || apiKey.isEmpty() || apiKey.startsWith("YOUR_")) {
            result.put("error", "天聚数行 API Key 未配置");
            return result;
        }

        for (int i = 0; i < CATEGORIES.length; i++) {
            String category = CATEGORIES[i];
            String categoryName = CATEGORY_NAMES[i];

            try {
                String url = baseUrl + "/" + category + "/index?key=" + apiKey + "&num=20";
                String response = HttpUtil.get(url, 15000);
                JSONObject json = JSONUtil.parseObj(response);

                if (json.getInt("code") != 200) {
                    log.warn("拉取 {} 失败: {}", categoryName, json.getStr("msg"));
                    continue;
                }

                JSONArray newsList = json.getJSONObject("result").getJSONArray("newslist");
                int fetched = newsList.size();
                totalFetched += fetched;

                int saved = 0;
                for (int j = 0; j < newsList.size(); j++) {
                    JSONObject item = newsList.getJSONObject(j);
                    String title = item.getStr("title", "").trim();
                    if (title.isEmpty()) continue;

                    // 检查是否已存在
                    Long count = newsMapper.selectCount(
                            new LambdaQueryWrapper<News>().eq(News::getTitle, title));
                    if (count > 0) continue;

                    // 解析时间
                    LocalDateTime publishTime;
                    try {
                        String ctime = item.getStr("ctime", "");
                        publishTime = LocalDateTime.parse(ctime, FORMATTER);
                    } catch (Exception e) {
                        publishTime = LocalDateTime.now();
                    }

                    // 保存
                    News news = new News();
                    news.setTitle(title);
                    news.setSource(item.getStr("source", ""));
                    news.setUrl(item.getStr("url", ""));
                    news.setPicUrl(item.getStr("picUrl", ""));
                    news.setContent(item.getStr("description", ""));
                    news.setCategory(categoryName);
                    news.setPublishTime(publishTime);
                    newsMapper.insert(news);
                    saved++;
                }
                totalSaved += saved;
                log.info("拉取 {} 完成: 获取 {} 条, 新增 {} 条", categoryName, fetched, saved);

                // 避免请求过快
                Thread.sleep(500);

            } catch (Exception e) {
                log.error("拉取 {} 异常: {}", categoryName, e.getMessage());
            }
        }

        result.put("fetched", totalFetched);
        result.put("saved", totalSaved);
        return result;
    }
}
