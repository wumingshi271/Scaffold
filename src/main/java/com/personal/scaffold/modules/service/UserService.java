package com.personal.scaffold.modules.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.personal.scaffold.modules.dto.UserDTO;
import com.personal.scaffold.modules.dto.UserPageQueryDTO;
import com.personal.scaffold.modules.entity.SysUser;

public interface UserService extends IService<SysUser> {
    Long createUser(UserDTO userDTO);

    void updateUser(Long id, UserDTO userDTO);

    void deleteUser(Long id);

    SysUser getUser(Long id);

    IPage<SysUser> pageUsers(UserPageQueryDTO queryDTO);
}
