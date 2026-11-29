package com.personal.scaffold.modules.dto;

import com.personal.scaffold.modules.entity.SysUser;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "用户查询结果")
public record UserResponse(
        Long id,
        String username,
        String nickname,
        String phone,
        LocalDateTime createTime,
        LocalDateTime updateTime,
        Integer isDeleted
) {
    public static UserResponse from(SysUser user) {
        return new UserResponse(user.getId(), user.getUsername(), user.getNickname(), user.getPhone(),
                user.getCreateTime(), user.getUpdateTime(), user.getIsDeleted());
    }
}
