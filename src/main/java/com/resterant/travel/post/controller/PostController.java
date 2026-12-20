package com.resterant.travel.post.controller;

import com.resterant.travel.commen.response.PageResult;
import com.resterant.travel.commen.response.Result;
import com.resterant.travel.post.Dto.PostDto;
import com.resterant.travel.post.Dto.RequestPost;
import com.resterant.travel.post.service.PostService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/post")
public class PostController
{
    private final PostService postService;

    public PostController(PostService postService)
    {
        this.postService = postService;
    }

    @PostMapping("/add")
    public Result<PostDto> addPost(@RequestBody RequestPost requestPost)
    {
        return Result.success(postService.addPost(requestPost));
    }

    @GetMapping("/get")
    public Result<PostDto> getPost(@RequestParam Long id)
    {
        return Result.success(postService.getPost(id));
    }

    @GetMapping("/address")
    public Result<List<PostDto>> getPostByAddress(@RequestParam String address)
    {
        return Result.success(postService.getPostsByAddress(address));
    }

    /**
     * 社区信息流（分页）
     * GET /post/list?page=1&size=10&sort=latest|hot&address=武汉
     */
    @GetMapping("/list")
    public Result<PageResult<PostDto>> listPosts(@RequestParam(defaultValue = "1") int page,
                                                 @RequestParam(defaultValue = "10") int size,
                                                 @RequestParam(defaultValue = "latest") String sort,
                                                 @RequestParam(required = false) String address)
    {
        return Result.success(postService.listFeed(page, size, sort, address));
    }

    /**
     * 我发布的帖子（分页）
     * GET /post/my?page=1&size=10
     */
    @GetMapping("/my")
    public Result<PageResult<PostDto>> myPosts(@RequestParam(defaultValue = "1") int page,
                                               @RequestParam(defaultValue = "10") int size)
    {
        return Result.success(postService.getMyPosts(page, size));
    }

    /**
     * 获取热门帖子列表（Top 10）
     */
    @GetMapping("/hot")
    public Result<List<PostDto>> getHotPosts()
    {
        return Result.success(postService.getHotPosts());
    }

    @GetMapping("/delete")
    public Result<Void> deletePost(@RequestParam Long id)
    {
        postService.deletePost(id);
        return Result.success();
    }
}
