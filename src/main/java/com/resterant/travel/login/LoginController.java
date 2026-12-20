package com.resterant.travel.login;

import com.resterant.travel.commen.response.Result;
import com.resterant.travel.user.entity.User;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/login")
public class LoginController {
    private final LoginService loginService;
    public LoginController(LoginService loginService) {
        this.loginService = loginService;
    }
    @PostMapping
    public Result<LoginDto> login(@RequestBody User user)
    {
    LoginDto dto= loginService.login(user);
  if(dto!=null)
  {
      return Result.success(dto);
  }
  return Result.fail("用户名或者密码错误");
    }
}
