package com.personal.scaffold.modules.controller;

import com.personal.scaffold.common.result.Result;
import com.personal.scaffold.modules.dto.UserDTO;
import com.personal.scaffold.modules.entity.SysUser;
import com.personal.scaffold.modules.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.apache.catalina.User;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user")
@Tag(name = "用户接口")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @Operation(summary = "新增用户")
    @PostMapping("/add")
    public Result<?> add(@Validated @RequestBody UserDTO userDTO) {
        SysUser sysUser = new SysUser();
        BeanUtils.copyProperties(userDTO, sysUser);
        userService.save(sysUser);
        return Result.success();
    }

    @Operation(summary = "删除用户")
    @DeleteMapping("/delete/{id}")
    public Result<?> delete(@PathVariable Integer id) {
        userService.removeById(id);
        return Result.success();
    }

    @Operation(summary = "修改用户")
    @PutMapping("/update")
    public Result<?> update(@Validated @RequestBody UserDTO userDTO) {
        SysUser sysUser = new SysUser();
        BeanUtils.copyProperties(userDTO, sysUser);
        userService.save(sysUser);
        return Result.success();
    }

    @Operation(summary = "查询所有")
    @GetMapping("/list")
    public Result<?> list() {
        return Result.success(userService.list());
    }

    @Operation(summary = "根据ID查询")
    @GetMapping("/get/{id}")
    public Result<?> get(@PathVariable Integer id) {
        return Result.success(userService.getById(id));
    }

}
