package com.personal.scaffold.modules.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.personal.scaffold.common.constant.ResultCode;
import com.personal.scaffold.common.exception.BusinessException;
import com.personal.scaffold.modules.dto.UserDTO;
import com.personal.scaffold.modules.dto.UserPageQueryDTO;
import com.personal.scaffold.modules.entity.SysUser;
import com.personal.scaffold.modules.mapper.UserMapper;
import com.personal.scaffold.modules.service.UserService;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, SysUser> implements UserService {
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public Long createUser(UserDTO userDTO) {
        SysUser sysUser = userForWrite(userDTO);
        try {
            save(sysUser);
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
            if (!updateById(sysUser)) {
                throw new BusinessException(ResultCode.USER_NOT_EXIST);
            }
        } catch (DuplicateKeyException e) {
            throw new BusinessException(ResultCode.USER_ALREADY_EXIST);
        }
    }

    @Override
    public void deleteUser(Long id) {
        if (!removeById(id)) {
            throw new BusinessException(ResultCode.USER_NOT_EXIST);
        }
    }

    @Override
    public SysUser getUser(Long id) {
        SysUser sysUser = getById(id);
        if (sysUser == null) {
            throw new BusinessException(ResultCode.USER_NOT_EXIST);
        }
        return sysUser;
    }

    @Override
    public IPage<SysUser> pageUsers(UserPageQueryDTO queryDTO) {
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<SysUser>()
                .like(StrUtil.isNotBlank(queryDTO.getUsername()), SysUser::getUsername, queryDTO.getUsername())
                .orderByDesc(SysUser::getCreateTime, SysUser::getId);
        return page(new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize()), wrapper);
    }

    private SysUser userForWrite(UserDTO dto) {
        SysUser user = new SysUser();
        user.setUsername(dto.getUsername());
        user.setNickname(dto.getNickname());
        user.setPhone(dto.getPhone());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setPasswordHashed(true);
        return user;
    }
}
