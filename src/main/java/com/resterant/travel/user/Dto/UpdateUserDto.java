package com.resterant.travel.user.Dto;

import lombok.Data;

/**
 * 用户更新请求 DTO
 */
public class UpdateUserDto {
    
    /**
     * 用户名
     */
    private String username;
    
    /**
     * 密码（可选，不传则不修改）
     */
    private String password;

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}
