package com.resterant.travel.user.controller;

import com.resterant.travel.commen.response.Result;
import com.resterant.travel.user.Dto.RegisterDto;
import com.resterant.travel.user.Dto.UpdateUserDto;
import com.resterant.travel.user.Dto.UserDto;
import com.resterant.travel.user.service.UserService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 用户控制器
 */
@RestController
@RequestMapping("/user")
public class UserController {
    
    private final UserService userService;
    
    public UserController(UserService userService) {
        this.userService = userService;
    }
    
    /**
     * 用户注册
     * POST /user/register
     */
    @PostMapping("/register")
    public Result<Void> register(@RequestBody RegisterDto registerDto) {
        try {
            userService.register(registerDto);
            return Result.success();
        } catch (IllegalArgumentException e) {
            return Result.fail(e.getMessage());
        }
    }
    
    /**
     * 根据ID获取用户信息
     * GET /user/{id}
     */
    @GetMapping("/{id}")
    public Result<UserDto> getUserById(@PathVariable Long id) {
        try {
            UserDto userDto = userService.getUserById(id);
            return Result.success(userDto);
        } catch (IllegalArgumentException e) {
            return Result.fail(e.getMessage());
        }
    }
    
    /**
     * 根据用户名获取用户信息
     * GET /user/username/{username}
     */
    @GetMapping("/username/{username}")
    public Result<UserDto> getUserByUsername(@PathVariable String username) {
        try {
            UserDto userDto = userService.getUserByUsername(username);
            return Result.success(userDto);
        } catch (IllegalArgumentException e) {
            return Result.fail(e.getMessage());
        }
    }
    
    /**
     * 获取所有用户列表
     * GET /user/list
     */
    @GetMapping("/list")
    public Result<List<UserDto>> getAllUsers() {
        List<UserDto> users = userService.getAllUsers();
        return Result.success(users);
    }
    
    /**
     * 更新用户信息
     * PUT /user/{id}
     */
    @PutMapping("/{id}")
    public Result<UserDto> updateUser(@PathVariable Long id, @RequestBody UpdateUserDto updateDto) {
        try {
            UserDto userDto = userService.updateUser(id, updateDto);
            return Result.success(userDto);
        } catch (IllegalArgumentException e) {
            return Result.fail(e.getMessage());
        }
    }
    
    /**
     * 删除用户
     * DELETE /user/{id}
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteUser(@PathVariable Long id) {
        try {
            userService.deleteUser(id);
            return Result.success();
        } catch (IllegalArgumentException e) {
            return Result.fail(e.getMessage());
        }
    }
}
