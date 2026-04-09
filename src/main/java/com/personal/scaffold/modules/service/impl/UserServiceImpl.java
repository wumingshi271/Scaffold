package com.personal.scaffold.modules.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.personal.scaffold.modules.entity.SysUser;
import com.personal.scaffold.modules.mapper.UserMapper;
import com.personal.scaffold.modules.service.UserService;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, SysUser> implements UserService {
}
