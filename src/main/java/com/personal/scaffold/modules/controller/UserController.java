package com.personal.scaffold.modules.controller;

import com.personal.scaffold.common.result.Result;
import com.personal.scaffold.modules.dto.PageResult;
import com.personal.scaffold.modules.dto.UserDTO;
import com.personal.scaffold.modules.dto.UserPageQueryDTO;
import com.personal.scaffold.modules.dto.UserResponse;
import com.personal.scaffold.modules.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/user")
@Tag(name = "用户接口")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @Operation(summary = "新增用户")
    @PostMapping({"", "/add"})
    public Result<Long> add(@Valid @RequestBody UserDTO userDTO) {
        return Result.success(userService.createUser(userDTO));
    }

    @Operation(summary = "删除用户")
    @DeleteMapping({"/{id}", "/delete/{id}"})
    public Result<?> delete(@PathVariable Long id) {
        userService.deleteUser(id);
        return Result.success();
    }

    @Operation(summary = "修改用户")
    @PutMapping({"/{id}", "/update/{id}"})
    public Result<?> update(@PathVariable Long id, @Valid @RequestBody UserDTO userDTO) {
        userService.updateUser(id, userDTO);
        return Result.success();
    }

    @Deprecated
    @Operation(summary = "查询所有用户", description = "新调用方请使用 GET /user/page", deprecated = true)
    @GetMapping("/list")
    public Result<List<UserResponse>> list() {
        return Result.success(userService.listUsers().stream().map(UserResponse::from).toList());
    }

    @Operation(summary = "分页查询用户")
    @GetMapping("/page")
    public Result<PageResult<UserResponse>> page(@Valid UserPageQueryDTO queryDTO) {
        return Result.success(userService.pageUsers(queryDTO).map(UserResponse::from));
    }

    @Operation(summary = "根据ID查询")
    @GetMapping({"/{id}", "/get/{id}"})
    public Result<UserResponse> get(@PathVariable Long id) {
        return Result.success(UserResponse.from(userService.getUser(id)));
    }
}
