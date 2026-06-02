package org.example.nowspringboot1.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.example.nowspringboot1.entities.LoginSession;

@Mapper
//mapper接口，对应资源端xml文件，提供数据库访问方法，sql语句
public interface LoginSessionMapper {
    int insert(LoginSession session);

    LoginSession findByToken(String token);
}

