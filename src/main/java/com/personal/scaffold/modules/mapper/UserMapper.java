package com.personal.scaffold.modules.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.personal.scaffold.modules.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<SysUser> {
}
