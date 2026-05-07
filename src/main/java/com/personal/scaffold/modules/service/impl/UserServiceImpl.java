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
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, SysUser> implements UserService {
    @Override
    public Long createUser(UserDTO userDTO) {
        checkUsernameUnique(userDTO.getUsername(), null);
        SysUser sysUser = new SysUser();
        BeanUtils.copyProperties(userDTO, sysUser);
        save(sysUser);
        return sysUser.getId();
    }

    @Override
    public void updateUser(Long id, UserDTO userDTO) {
        SysUser oldUser = getById(id);
        if (oldUser == null) {
            throw new BusinessException(ResultCode.USER_NOT_EXIST);
        }
        checkUsernameUnique(userDTO.getUsername(), id);
        SysUser sysUser = new SysUser();
        BeanUtils.copyProperties(userDTO, sysUser);
        sysUser.setId(id);
        updateById(sysUser);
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
                .orderByDesc(SysUser::getCreateTime);
        return page(new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize()), wrapper);
    }

    private void checkUsernameUnique(String username, Long excludeId) {
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, username)
                .ne(excludeId != null, SysUser::getId, excludeId);
        if (count(wrapper) > 0) {
            throw new BusinessException(ResultCode.USER_ALREADY_EXIST);
        }
    }
}
