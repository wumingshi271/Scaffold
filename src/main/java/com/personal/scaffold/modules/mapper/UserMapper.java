package com.personal.scaffold.modules.mapper;

import com.personal.scaffold.modules.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface UserMapper {
    void insert(SysUser user);
    int update(SysUser user);
    int delete(@Param("id") Long id);
    SysUser findById(@Param("id") Long id);
    List<SysUser> list();
    long count(@Param("username") String username);
    List<SysUser> page(@Param("username") String username, @Param("limit") long limit,
                       @Param("offset") long offset);
}
