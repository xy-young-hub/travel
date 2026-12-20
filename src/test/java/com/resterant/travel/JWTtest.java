package com.resterant.travel;

import com.resterant.travel.utils.JwtUtils;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

public class JWTtest
{


@Test
    public void generateJWT()
    {
        Map<String,Object> maps = new HashMap<String,Object>();
        maps.put("username","admin");
        maps.put("password","admin");

        String jwt = JwtUtils.generateToken(maps);
        Assertions.assertNotNull(jwt);
        Assertions.assertFalse(jwt.isBlank());
    }
    @Test
    void TestParseJWT()
    {
        // 先创建一个有效的token用于测试解析
        Map<String,Object> maps = new HashMap<String,Object>();
        maps.put("username","admin");
        maps.put("password","admin");

        String token = JwtUtils.generateToken(maps);

        // 然后解析这个token
        Claims claims = JwtUtils.parseToken(token);
        Assertions.assertEquals("admin", claims.get("username"));
        Assertions.assertEquals("admin", claims.get("password"));
    }


}
