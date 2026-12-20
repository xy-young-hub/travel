package com.resterant.travel.login;
import com.resterant.travel.utils.JwtUtils;
import com.resterant.travel.user.entity.User;
import com.resterant.travel.user.mapper.UserMapper;
import com.resterant.travel.utils.TokenInterceptor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import static com.resterant.travel.utils.RedisConstants.LOGIN_USER_KEY;

@Service
public class LoginService {
    private final UserMapper userMapper;
    private final RedisTemplate<String, Object> redisTemplate;
   // private final TokenInterceptor tokenInterceptor;

    public LoginService(UserMapper userMapper, RedisTemplate<String, Object> redisTemplate, TokenInterceptor tokenInterceptor) {
        this.userMapper = userMapper;
        this.redisTemplate = redisTemplate;
       // this.tokenInterceptor = tokenInterceptor;
    }

    public LoginDto login(User user) {

        LoginDto loginDto= userMapper.selectByUsernameAndPassword(user);
        if (loginDto != null) {
            Map<String, Object> map = new HashMap<>();
            map.put("userId", loginDto.getUserId());
            map.put("userName", loginDto.getUserName());
            map.put("password", loginDto.getPassword());
            String token = JwtUtils.generateToken(map);

            loginDto.setToken(token);
            String key=LOGIN_USER_KEY+token;
            Map<String,Object>usermap=new HashMap<>();
            usermap.put("userId", loginDto.getUserId());
            redisTemplate.opsForHash().putAll(key, usermap);
            redisTemplate.expire(
                    key,
                    30,
                    TimeUnit.MINUTES
            );

            return loginDto;
        }
        return null;

    }
}
