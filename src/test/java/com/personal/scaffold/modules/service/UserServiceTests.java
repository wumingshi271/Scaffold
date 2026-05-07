package com.personal.scaffold.modules.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.personal.scaffold.common.exception.BusinessException;
import com.personal.scaffold.modules.dto.UserDTO;
import com.personal.scaffold.modules.dto.UserPageQueryDTO;
import com.personal.scaffold.modules.entity.SysUser;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class UserServiceTests {
    @Autowired
    private UserService userService;

    @Test
    void createUpdatePageAndDeleteUser() {
        UserDTO createDTO = userDTO("zhangsan", "123456", "张三", "13800000000");

        Long id = userService.createUser(createDTO);
        SysUser created = userService.getUser(id);

        assertThat(created.getUsername()).isEqualTo("zhangsan");
        assertThat(created.getCreateTime()).isNotNull();

        UserDTO updateDTO = userDTO("lisi", "abcdef", "李四", "13900000000");
        userService.updateUser(id, updateDTO);

        SysUser updated = userService.getUser(id);
        assertThat(updated.getUsername()).isEqualTo("lisi");
        assertThat(updated.getNickname()).isEqualTo("李四");

        UserPageQueryDTO queryDTO = new UserPageQueryDTO();
        queryDTO.setUsername("li");
        IPage<SysUser> page = userService.pageUsers(queryDTO);
        assertThat(page.getRecords()).extracting(SysUser::getUsername).contains("lisi");

        userService.deleteUser(id);
        assertThatThrownBy(() -> userService.getUser(id)).isInstanceOf(BusinessException.class);
    }

    @Test
    void createUserRejectsDuplicateUsername() {
        userService.createUser(userDTO("duplicate", "123456", null, null));

        assertThatThrownBy(() -> userService.createUser(userDTO("duplicate", "abcdef", null, null)))
                .isInstanceOf(BusinessException.class);
    }

    private UserDTO userDTO(String username, String password, String nickname, String phone) {
        UserDTO userDTO = new UserDTO();
        userDTO.setUsername(username);
        userDTO.setPassword(password);
        userDTO.setNickname(nickname);
        userDTO.setPhone(phone);
        return userDTO;
    }
}
