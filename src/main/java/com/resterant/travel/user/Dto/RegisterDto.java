package com.resterant.travel.user.Dto;

import lombok.Data;

/**
 * 用户注册请求 DTO
 */
public class RegisterDto {
    
    /**
     * 用户名
     */
    private String username;
    
    /**
     * 密码
     */
    private String password;
    
    /**
     * 确认密码
     */
    private String confirmPassword;

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getConfirmPassword() { return confirmPassword; }
    public void setConfirmPassword(String confirmPassword) { this.confirmPassword = confirmPassword; }
}
/*
* {
    "username":"xy",
    "password":"123456",
    "confirmPassword":"123456"

}*/