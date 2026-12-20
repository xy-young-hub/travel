package com.resterant.travel.user.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.resterant.travel.user.Dto.RegisterDto;
import com.resterant.travel.user.Dto.UpdateUserDto;
import com.resterant.travel.user.Dto.UserDto;
import com.resterant.travel.user.entity.User;
import com.resterant.travel.user.mapper.UserMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 用户服务类
 */
@Service
public class UserService {
    
    private final UserMapper userMapper;
    
    public UserService(UserMapper userMapper) {
        this.userMapper = userMapper;
    }
    
    /**
     * 用户注册
     */
    public void register(RegisterDto registerDto) {
        // 1. 校验参数
        if (registerDto.getUsername() == null || registerDto.getUsername().trim().isEmpty()) {
            throw new IllegalArgumentException("用户名不能为空");
        }
        if (registerDto.getPassword() == null || registerDto.getPassword().length() < 6) {
            throw new IllegalArgumentException("密码长度不能少于6位");
        }
        if (!registerDto.getPassword().equals(registerDto.getConfirmPassword())) {
            throw new IllegalArgumentException("两次密码输入不一致");
        }
        
        // 2. 检查用户名是否已存在
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getUsername, registerDto.getUsername());
        Long count = userMapper.selectCount(queryWrapper);
        if (count > 0) {
            throw new IllegalArgumentException("用户名已存在");
        }
        
        // 3. 创建用户
        User user = new User();
        user.setUsername(registerDto.getUsername());
        user.setPassword(registerDto.getPassword()); // TODO: 后续需要加密
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        
        userMapper.insert(user);
    }
    
    /**
     * 根据ID获取用户信息
     */
    public UserDto getUserById(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new IllegalArgumentException("用户不存在");
        }
        return convertToDto(user);
    }
    
    /**
     * 根据用户名获取用户信息
     */
    public UserDto getUserByUsername(String username) {
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getUsername, username);
        User user = userMapper.selectOne(queryWrapper);
        if (user == null) {
            throw new IllegalArgumentException("用户不存在");
        }
        return convertToDto(user);
    }
    
    /**
     * 获取所有用户列表
     */
    public List<UserDto> getAllUsers() {
        List<User> users = userMapper.selectList(null);
        return users.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    /**
     * 更新用户信息
     */
    public UserDto updateUser(Long userId, UpdateUserDto updateDto) {
        // 1. 查询用户是否存在
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new IllegalArgumentException("用户不存在");
        }
        
        // 2. 更新用户名
        if (updateDto.getUsername() != null && !updateDto.getUsername().trim().isEmpty()) {
            // 检查新用户名是否已被使用
            LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(User::getUsername, updateDto.getUsername());
            queryWrapper.ne(User::getUserId, userId);
            Long count = userMapper.selectCount(queryWrapper);
            if (count > 0) {
                throw new IllegalArgumentException("用户名已存在");
            }
            user.setUsername(updateDto.getUsername());
        }
        
        // 3. 更新密码（如果提供了新密码）
        if (updateDto.getPassword() != null && !updateDto.getPassword().isEmpty()) {
            if (updateDto.getPassword().length() < 6) {
                throw new IllegalArgumentException("密码长度不能少于6位");
            }
            user.setPassword(updateDto.getPassword()); // TODO: 后续需要加密
        }
        
        // 4. 保存更新
        user.setUpdatedAt(LocalDateTime.now());
        userMapper.updateById(user);
        
        return convertToDto(user);
    }
    
    /**
     * 删除用户
     */
    public void deleteUser(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new IllegalArgumentException("用户不存在");
        }
        userMapper.deleteById(userId);
    }
    
    /**
     * 实体转 DTO
     */
    private UserDto convertToDto(User user) {
        UserDto dto = new UserDto();
        dto.setUserId(user.getUserId());
        dto.setUsername(user.getUsername());
        dto.setCreatedAt(user.getCreatedAt());
        dto.setUpdatedAt(user.getUpdatedAt());
        return dto;
    }
}
