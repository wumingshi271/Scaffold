package com.personal.scaffold.modules.service;

import com.personal.scaffold.modules.dto.PageResult;
import com.personal.scaffold.modules.dto.UserDTO;
import com.personal.scaffold.modules.dto.UserPageQueryDTO;
import com.personal.scaffold.modules.entity.SysUser;

import java.util.List;

public interface UserService {
    Long createUser(UserDTO userDTO);
    void updateUser(Long id, UserDTO userDTO);
    void deleteUser(Long id);
    SysUser getUser(Long id);
    List<SysUser> listUsers();
    PageResult<SysUser> pageUsers(UserPageQueryDTO queryDTO);
}
