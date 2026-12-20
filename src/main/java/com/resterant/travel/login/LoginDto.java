package com.resterant.travel.login;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

public class LoginDto {
  Long userId;
  String userName;
  String password;
  String token;

  public LoginDto() {}

  public LoginDto(Long userId, String userName, String password, String token) {
    this.userId = userId; this.userName = userName; this.password = password; this.token = token;
  }

  public Long getUserId() { return userId; }
  public void setUserId(Long userId) { this.userId = userId; }
  public String getUserName() { return userName; }
  public void setUserName(String userName) { this.userName = userName; }
  public String getPassword() { return password; }
  public void setPassword(String password) { this.password = password; }
  public String getToken() { return token; }
  public void setToken(String token) { this.token = token; }
}
