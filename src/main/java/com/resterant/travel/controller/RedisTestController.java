package com.resterant.travel.controller;

import com.resterant.travel.commen.response.Result;
import com.resterant.travel.service.RedisExampleService;
import org.springframework.web.bind.annotation.*;

import java.util.concurrent.TimeUnit;

/**
 * Redis 测试接口
 * 用于测试 Redis 的 set 和 get 功能
 */
@RestController
@RequestMapping("/redis")
public class RedisTestController {

    private final RedisExampleService redisExampleService;

    public RedisTestController(RedisExampleService redisExampleService) {
        this.redisExampleService = redisExampleService;
    }

    /**
     * 设置值
     * POST /redis/set?key=xxx&value=xxx
     */
    @PostMapping("/set")
    public Result<Void> set(@RequestParam String key, @RequestParam String value) {
        redisExampleService.setWithTemplate(key, value);
        return Result.success();
    }

    /**
     * 设置值（带过期时间）
     * POST /redis/setWithExpire?key=xxx&value=xxx&timeout=60
     */
    @PostMapping("/setWithExpire")
    public Result<Void> setWithExpire(
            @RequestParam String key, 
            @RequestParam String value,
            @RequestParam(defaultValue = "60") long timeout) {
        redisExampleService.setWithTemplateAndExpire(key, value, timeout, TimeUnit.SECONDS);
        return Result.success();
    }

    /**
     * 获取值
     * GET /redis/get?key=xxx
     */
    @GetMapping("/get")
    public Result<String> get(@RequestParam String key) {
        String value = redisExampleService.getWithTemplate(key);
        return Result.success(value);
    }

    /**
     * 删除值
     * DELETE /redis/delete?key=xxx
     */
    @DeleteMapping("/delete")
    public Result<Void> delete(@RequestParam String key) {
        redisExampleService.deleteWithTemplate(key);
        return Result.success();
    }

    /**
     * 计数器 +1
     * POST /redis/increment?key=xxx
     */
    @PostMapping("/increment")
    public Result<Long> increment(@RequestParam String key) {
        Long count = redisExampleService.incrementCounter(key);
        return Result.success(count);
    }

    /**
     * 获取计数器值
     * GET /redis/counter?key=xxx
     */
    @GetMapping("/counter")
    public Result<Long> getCounter(@RequestParam String key) {
        Long count = redisExampleService.getCounter(key);
        return Result.success(count);
    }

    /**
     * 缓存用户信息示例
     * POST /redis/cacheUser?userId=1&info=xxx
     */
    @PostMapping("/cacheUser")
    public Result<Void> cacheUser(@RequestParam Long userId, @RequestParam String info) {
        redisExampleService.cacheUserInfo(userId, info);
        return Result.success();
    }

    /**
     * 获取用户信息示例
     * GET /redis/getUser?userId=1
     */
    @GetMapping("/getUser")
    public Result<String> getUser(@RequestParam Long userId) {
        String info = redisExampleService.getUserInfo(userId);
        return Result.success(info);
    }
}
