package com.gamehub.controller;

import com.gamehub.common.result.Result;
import com.gamehub.dto.RecommendRequest;
import com.gamehub.service.RecommendService;
import com.gamehub.vo.GameVO;
import com.gamehub.vo.RecommendVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.List;

/**
 * 推荐 Controller
 */
@RestController
@RequestMapping("/recommend")
@Api(tags = "游戏推荐")
@RequiredArgsConstructor
public class RecommendController {

    private final RecommendService recommendService;

    /**
     * 协同过滤推荐（猜你喜欢）
     */
    @GetMapping("/collaborative")
    @ApiOperation("协同过滤推荐（猜你喜欢）")
    public Result<List<GameVO>> collaborativeRecommend(
            HttpServletRequest request,
            @RequestParam(defaultValue = "10") int limit) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(recommendService.collaborativeFilterRecommend(userId, limit));
    }

    /**
     * AI 对话式推荐
     */
    @PostMapping("/ai")
    @ApiOperation("AI 对话式智能推荐")
    public Result<RecommendVO> aiRecommend(
            HttpServletRequest request,
            @Valid @RequestBody RecommendRequest req) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(recommendService.aiRecommend(userId, req.getPreference()));
    }

    /**
     * 随机推荐（今天玩什么）
     */
    @GetMapping("/random")
    @ApiOperation("随机推荐一款高分游戏")
    public Result<GameVO> randomRecommend() {
        GameVO game = recommendService.randomRecommend();
        if (game == null) {
            return Result.error("暂无推荐");
        }
        return Result.success(game);
    }
}
