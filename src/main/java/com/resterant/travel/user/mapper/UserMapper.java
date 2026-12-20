package com.resterant.travel.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.resterant.travel.login.LoginDto;
import com.resterant.travel.user.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface UserMapper extends BaseMapper<User> {
    @Select("SELECT user_id,username,password from user where username=#{username} and password=#{password}")
    LoginDto selectByUsernameAndPassword(User user);
}
