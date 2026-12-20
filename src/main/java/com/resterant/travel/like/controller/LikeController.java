package com.resterant.travel.like.controller;

import com.resterant.travel.commen.response.Result;
import com.resterant.travel.like.service.LikeService;
import org.springframework.web.bind.annotation.*;

/**
 * 点赞控制器
 */
@RestController
@RequestMapping("/like")
public class LikeController {
    
    private final LikeService likeService;
    
    public LikeController(LikeService likeService) {
        this.likeService = likeService;
    }
    
    /**
     * 点赞帖子
     * POST /like/post/{postId}
     */
    @PostMapping("/post/{postId}")
    public Result<Void> likePost(@PathVariable Long postId) {
        try {
            likeService.likePost(postId);
            return Result.success();
        } catch (RuntimeException e) {
            return Result.fail(e.getMessage());
        }
    }
    
    /**
     * 取消点赞
     * DELETE /like/post/{postId}
     */
    @DeleteMapping("/post/{postId}")
    public Result<Void> unlikePost(@PathVariable Long postId) {
        try {
            likeService.unlikePost(postId);
            return Result.success();
        } catch (RuntimeException e) {
            return Result.fail(e.getMessage());
        }
    }
    
    /**
     * 获取帖子点赞数
     * GET /like/post/{postId}/count
     */
    @GetMapping("/post/{postId}/count")
    public Result<Long> getPostLikeCount(@PathVariable Long postId) {
        Long count = likeService.getPostLikeCount(postId);
        return Result.success(count);
    }
    

}
