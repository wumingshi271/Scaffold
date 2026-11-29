package com.personal.scaffold.modules.service.impl;

import cn.hutool.core.util.StrUtil;
import com.personal.scaffold.common.constant.ResultCode;
import com.personal.scaffold.common.exception.BusinessException;
import com.personal.scaffold.modules.dto.PageResult;
import com.personal.scaffold.modules.dto.UserDTO;
import com.personal.scaffold.modules.dto.UserPageQueryDTO;
import com.personal.scaffold.modules.entity.SysUser;
import com.personal.scaffold.modules.mapper.UserMapper;
import com.personal.scaffold.modules.service.UserService;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserServiceImpl implements UserService {
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(UserMapper userMapper, PasswordEncoder passwordEncoder) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public Long createUser(UserDTO userDTO) {
        SysUser sysUser = userForWrite(userDTO);
        try {
            userMapper.insert(sysUser);
        } catch (DuplicateKeyException e) {
            throw new BusinessException(ResultCode.USER_ALREADY_EXIST);
        }
        return sysUser.getId();
    }

    @Override
    public void updateUser(Long id, UserDTO userDTO) {
        SysUser sysUser = userForWrite(userDTO);
        sysUser.setId(id);
        try {
            if (userMapper.update(sysUser) == 0) {
                throw new BusinessException(ResultCode.USER_NOT_EXIST);
            }
        } catch (DuplicateKeyException e) {
            throw new BusinessException(ResultCode.USER_ALREADY_EXIST);
        }
    }

    @Override
    public void deleteUser(Long id) {
        if (userMapper.delete(id) == 0) {
            throw new BusinessException(ResultCode.USER_NOT_EXIST);
        }
    }

    @Override
    public SysUser getUser(Long id) {
        SysUser sysUser = userMapper.findById(id);
        if (sysUser == null) {
            throw new BusinessException(ResultCode.USER_NOT_EXIST);
        }
        return sysUser;
    }

    @Override
    public List<SysUser> listUsers() {
        return userMapper.list();
    }

    @Override
    public PageResult<SysUser> pageUsers(UserPageQueryDTO queryDTO) {
        String username = StrUtil.isBlank(queryDTO.getUsername()) ? null : queryDTO.getUsername();
        long size = queryDTO.getPageSize();
        long current = queryDTO.getPageNum();
        long total = userMapper.count(username);
        long pages = total == 0 ? 0 : (total - 1) / size + 1;
        List<SysUser> records = current > pages
                ? List.of()
                : userMapper.page(username, size, (current - 1) * size);
        return new PageResult<>(records, total, size, current, pages);
    }

    private SysUser userForWrite(UserDTO dto) {
        SysUser user = new SysUser();
        user.setUsername(dto.getUsername());
        user.setNickname(dto.getNickname());
        user.setPhone(dto.getPhone());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        return user;
    }
}
