package com.gamehub.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.gamehub.entity.BrowseHistory;
import com.gamehub.entity.Game;
import com.gamehub.mapper.BrowseHistoryMapper;
import com.gamehub.mapper.GameMapper;
import com.gamehub.service.BrowseHistoryService;
import com.gamehub.vo.GameVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 浏览历史服务实现
 */
@Service
@RequiredArgsConstructor
public class BrowseHistoryServiceImpl implements BrowseHistoryService {

    private final BrowseHistoryMapper historyMapper;
    private final GameMapper gameMapper;

    @Override
    public void record(Long userId, Long gameId) {
        // 删除旧记录（保持每个游戏只保留最新一条）
        historyMapper.delete(new LambdaQueryWrapper<BrowseHistory>()
                .eq(BrowseHistory::getUserId, userId)
                .eq(BrowseHistory::getGameId, gameId));
        // 插入新记录
        BrowseHistory history = new BrowseHistory();
        history.setUserId(userId);
        history.setGameId(gameId);
        historyMapper.insert(history);
    }

    @Override
    public List<GameVO> getRecentHistory(Long userId, int limit) {
        List<BrowseHistory> histories = historyMapper.selectList(
                new LambdaQueryWrapper<BrowseHistory>()
                        .eq(BrowseHistory::getUserId, userId)
                        .orderByDesc(BrowseHistory::getBrowseTime)
                        .last("LIMIT " + limit));

        return histories.stream().map(h -> {
            Game game = gameMapper.selectById(h.getGameId());
            if (game == null) return null;
            GameVO vo = new GameVO();
            vo.setId(game.getId());
            vo.setAppid(game.getAppid());
            vo.setName(game.getName());
            vo.setCoverUrl(game.getCoverUrl());
            vo.setMetacritic(game.getMetacritic());
            try {
                cn.hutool.json.JSONArray arr = cn.hutool.json.JSONUtil.parseArray(game.getGenres());
                java.util.List<String> list = new java.util.ArrayList<>();
                for (int i = 0; i < arr.size(); i++) list.add(arr.getStr(i));
                vo.setGenres(list);
            } catch (Exception e) { vo.setGenres(new java.util.ArrayList<>()); }
            return vo;
        }).filter(vo -> vo != null).collect(Collectors.toList());
    }
}
