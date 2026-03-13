package com.hotelshare.service.impl;

import com.hotelshare.dto.UserLoginDTO;
import com.hotelshare.dto.UserRegisterDTO;
import com.hotelshare.entity.User;
import com.hotelshare.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
public class UserServiceImplTest {

    @Autowired
    private UserService userService;

    private UserRegisterDTO registerDTO;
    private UserLoginDTO loginDTO;

    @BeforeEach
    public void setUp() {
        long timestamp = System.currentTimeMillis();
        // 准备注册数据
        registerDTO = new UserRegisterDTO();
        registerDTO.setUsername("test" + timestamp); // 确保用户名长度符合要求
        registerDTO.setPassword("123456");
        registerDTO.setPhone("138" + timestamp % 1000000000); // 确保手机号唯一
        registerDTO.setEmail("test" + timestamp + "@example.com"); // 确保邮箱唯一

        // 准备登录数据
        loginDTO = new UserLoginDTO();
        loginDTO.setUsername(registerDTO.getUsername());
        loginDTO.setPassword(registerDTO.getPassword());
    }

    @Test
    public void testRegister() {
        // 测试注册功能
        User user = new User();
        user.setUsername(registerDTO.getUsername());
        user.setPassword(registerDTO.getPassword());
        user.setPhone(registerDTO.getPhone());
        user.setEmail(registerDTO.getEmail());

        boolean saved = userService.save(user);
        assertTrue(saved);

        // 验证用户是否存在
        User existingUser = userService.getByUsername(registerDTO.getUsername());
        assertNotNull(existingUser);
        assertEquals(registerDTO.getUsername(), existingUser.getUsername());
        assertEquals(registerDTO.getPhone(), existingUser.getPhone());
        assertEquals(registerDTO.getEmail(), existingUser.getEmail());
    }

    @Test
    public void testGetByUsername() {
        // 先注册一个用户
        User user = new User();
        user.setUsername(registerDTO.getUsername());
        user.setPassword(registerDTO.getPassword());
        user.setPhone(registerDTO.getPhone());
        user.setEmail(registerDTO.getEmail());
        userService.save(user);

        // 测试通过用户名获取用户
        User existingUser = userService.getByUsername(registerDTO.getUsername());
        assertNotNull(existingUser);
        assertEquals(registerDTO.getUsername(), existingUser.getUsername());
    }

    @Test
    public void testGetUserByPhone() {
        // 先注册一个用户
        User user = new User();
        user.setUsername(registerDTO.getUsername());
        user.setPassword(registerDTO.getPassword());
        user.setPhone(registerDTO.getPhone());
        user.setEmail(registerDTO.getEmail());
        userService.save(user);

        // 测试通过手机号获取用户
        User existingUser = userService.getUserByPhone(registerDTO.getPhone());
        assertNotNull(existingUser);
        assertEquals(registerDTO.getPhone(), existingUser.getPhone());
    }

    @Test
    public void testGetUserByEmail() {
        // 先注册一个用户
        User user = new User();
        user.setUsername(registerDTO.getUsername());
        user.setPassword(registerDTO.getPassword());
        user.setPhone(registerDTO.getPhone());
        user.setEmail(registerDTO.getEmail());
        userService.save(user);

        // 测试通过邮箱获取用户
        User existingUser = userService.getUserByEmail(registerDTO.getEmail());
        assertNotNull(existingUser);
        assertEquals(registerDTO.getEmail(), existingUser.getEmail());
    }

    @Test
    public void testGetById() {
        // 先注册一个用户
        User user = new User();
        user.setUsername(registerDTO.getUsername());
        user.setPassword(registerDTO.getPassword());
        user.setPhone(registerDTO.getPhone());
        user.setEmail(registerDTO.getEmail());
        userService.save(user);

        // 测试通过ID获取用户
        User existingUser = userService.getById(user.getUserId());
        assertNotNull(existingUser);
        assertEquals(user.getUserId(), existingUser.getUserId());
    }
}
