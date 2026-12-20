package com.resterant.travel.comment.controller;

import com.resterant.travel.comment.Dto.CommentDto;
import com.resterant.travel.comment.Dto.CreateCommentDto;
import com.resterant.travel.comment.service.CommentService;
import com.resterant.travel.commen.response.Result;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 评论控制器
 */
@RestController
@RequestMapping("/comment")
public class CommentController {
    
    private final CommentService commentService;
    
    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }
    
    /**
     * 创建评论/回复
     * POST /comment/add
     */
    @PostMapping("/add")
    public Result<Void> addComment(@RequestBody CreateCommentDto dto) {
        try {
            commentService.createComment(dto);
            return Result.success();
        } catch (RuntimeException e) {
            return Result.fail(e.getMessage());
        }
    }
    
    /**
     * 获取帖子的评论列表
     * GET /comment/post/{postId}
     */
    @GetMapping("/post/{postId}")
    public Result<List<CommentDto>> getCommentsByPostId(@PathVariable Long postId) {
        List<CommentDto> comments = commentService.getCommentsByPostId(postId);
        return Result.success(comments);
    }

    /**
     * 获取自己发表过的评论
     * GET /comment/post/{postId}
     */
    @GetMapping("/own")
    public Result<List<CommentDto>> getCommentsByUserId(Long userId) {
        List<CommentDto>list = commentService.getCommentsByUserId();
        return Result.success(list);
    }

    /**
     * 删除评论
     * DELETE /comment/{id}
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteComment(@PathVariable Long id) {
        try {
            commentService.deleteComment(id);
            return Result.success();
        } catch (RuntimeException e) {
            return Result.fail(e.getMessage());
        }
    }
}
